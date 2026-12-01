package com.my.first.facerecognation.ml;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;
import androidx.camera.core.ImageProxy;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.my.first.facerecognation.camera.FaceGraphic;
import com.my.first.facerecognation.camera.GraphicOverlay;
import com.my.first.facerecognation.util.BitmapUtils;
import com.my.first.facerecognation.db.EmotionRepository;
import com.my.first.facerecognation.model.EmotionRecord;
import java.util.List;
import java.util.Map;

/**
 * Processor for detecting faces and recognizing emotions in real-time.
 */
public class FaceDetectorProcessor {
    private static final String TAG = "FaceDetectorProcessor";
    private final FaceDetector detector;
    private final EmotionDetector emotionDetector;
    private final EmotionRepository repository;
    private long lastSaveTime = 0;
    private static final long SAVE_INTERVAL_MS = 3000;

    public interface FaceDetectionListener {
        void onFacesDetected(int count, String topEmotion);
    }

    private FaceDetectionListener listener;

    public FaceDetectorProcessor(EmotionDetector emotionDetector, EmotionRepository repository) {
        this.emotionDetector = emotionDetector;
        this.repository = repository;
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .enableTracking()
                .build();
        detector = FaceDetection.getClient(options);
    }

    public void setListener(FaceDetectionListener listener) {
        this.listener = listener;
    }

    public void stop() {
        detector.close();
    }

    public Task<List<Face>> detectInImage(InputImage image) {
        return detector.process(image);
    }

    @androidx.annotation.OptIn(markerClass = androidx.camera.core.ExperimentalGetImage.class)
    public void processImageProxy(ImageProxy image, GraphicOverlay graphicOverlay) {
        if (image.getImage() == null) {
            image.close();
            return;
        }

        InputImage inputImage = InputImage.fromMediaImage(
                image.getImage(),
                image.getImageInfo().getRotationDegrees()
        );

        detectInImage(inputImage)
                .addOnSuccessListener(faces -> {
                    graphicOverlay.clear();
                    
                    // Handle rotation for correct scaling on the overlay
                    int rotation = image.getImageInfo().getRotationDegrees();
                    if (rotation == 0 || rotation == 180) {
                        graphicOverlay.setCameraInfo(image.getWidth(), image.getHeight(), true);
                    } else {
                        graphicOverlay.setCameraInfo(image.getHeight(), image.getWidth(), true);
                    }

                    if (listener != null) {
                        listener.onFacesDetected(faces.size(), faces.isEmpty() ? "-" : "Detecting...");
                    }

                    if (faces.isEmpty()) {
                        return;
                    }

                    Bitmap fullBitmap = (emotionDetector != null) ? BitmapUtils.getBitmap(image) : null;
                    String mainEmotion = "-";

                    for (Face face : faces) {
                        FaceGraphic faceGraphic = new FaceGraphic(graphicOverlay, face);
                        
                        // Apply ML Kit properties
                        float smilingProb = face.getSmilingProbability() != null ? face.getSmilingProbability() : -1.0f;
                        if (smilingProb >= 0) {
                            faceGraphic.setSmileProb(smilingProb);
                        }
                        if (face.getLeftEyeOpenProbability() != null && face.getRightEyeOpenProbability() != null) {
                            faceGraphic.setEyeOpenProbs(face.getLeftEyeOpenProbability(), face.getRightEyeOpenProbability());
                        }
                        faceGraphic.setHeadAngles(
                                face.getHeadEulerAngleX(),
                                face.getHeadEulerAngleY(),
                                face.getHeadEulerAngleZ()
                        );

                        String detectedEmotion = null;
                        float confidence = 0.0f;

                        // TFLite Emotion Recognition
                        if (emotionDetector != null && fullBitmap != null) {
                            Rect boundingBox = face.getBoundingBox();
                            Bitmap faceBitmap = BitmapUtils.cropRectFromBitmap(fullBitmap, boundingBox);
                            if (faceBitmap != null) {
                                List<Map.Entry<String, Float>> emotions = emotionDetector.detectEmotion(faceBitmap);
                                if (!emotions.isEmpty()) {
                                    Map.Entry<String, Float> topEmotion = emotions.get(0);
                                    detectedEmotion = topEmotion.getKey();
                                    confidence = topEmotion.getValue();
                                }
                            }
                        }

                        // Fallback to ML Kit based basic emotion detection if TFLite model is missing
                        if (detectedEmotion == null) {
                            if (smilingProb > 0.5f) {
                                detectedEmotion = "Happy";
                                confidence = smilingProb;
                            } else if (smilingProb >= 0 && smilingProb <= 0.5f) {
                                detectedEmotion = "Neutral";
                                confidence = 1.0f - smilingProb;
                            } else {
                                detectedEmotion = "Neutral";
                                confidence = 0.5f;
                            }
                        }

                        if (detectedEmotion != null) {
                            mainEmotion = detectedEmotion;
                            String label = String.format(java.util.Locale.US, "%s (%.0f%%)",
                                    detectedEmotion, confidence * 100);
                            faceGraphic.setEmotionLabel(label);

                            // Save to DB
                            long currentTime = System.currentTimeMillis();
                            if (repository != null && currentTime - lastSaveTime > SAVE_INTERVAL_MS) {
                                repository.insert(new EmotionRecord(
                                        detectedEmotion,
                                        confidence,
                                        currentTime,
                                        face.getTrackingId() != null ? face.getTrackingId() : -1
                                ));
                                lastSaveTime = currentTime;
                            }
                        }

                        graphicOverlay.add(faceGraphic);
                    }

                    if (listener != null && !faces.isEmpty()) {
                        listener.onFacesDetected(faces.size(), mainEmotion);
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Face detection failed", e))
                .addOnCompleteListener(task -> image.close());
    }
}
