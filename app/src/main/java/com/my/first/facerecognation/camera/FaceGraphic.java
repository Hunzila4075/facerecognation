package com.my.first.facerecognation.camera;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceLandmark;

/**
 * Graphic instance for rendering face position, bounding box, and landmarks within an associated
 * graphic overlay view.
 */
public class FaceGraphic extends GraphicOverlay.Graphic {
    private static final float FACE_POSITION_RADIUS = 4.0f;
    private static final float ID_TEXT_SIZE = 30.0f;
    private static final float ID_Y_OFFSET = 40.0f;
    private static final float BOX_STROKE_WIDTH = 5.0f;

    private final Paint facePositionPaint;
    private final Paint idPaint;
    private final Paint boxPaint;
    private final Paint landmarkPaint;

    private volatile Face face;
    private String emotionLabel = "";
    private float smileProb = -1.0f;
    private float leftEyeOpenProb = -1.0f;
    private float rightEyeOpenProb = -1.0f;
    private float headEulerAngleX = 0;
    private float headEulerAngleY = 0;
    private float headEulerAngleZ = 0;

    public FaceGraphic(GraphicOverlay overlay, Face face) {
        super(overlay);
        this.face = face;

        final int selectedColor = Color.GREEN;

        facePositionPaint = new Paint();
        facePositionPaint.setColor(selectedColor);

        idPaint = new Paint();
        idPaint.setColor(selectedColor);
        idPaint.setTextSize(ID_TEXT_SIZE);

        boxPaint = new Paint();
        boxPaint.setColor(selectedColor);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(BOX_STROKE_WIDTH);

        landmarkPaint = new Paint();
        landmarkPaint.setColor(Color.RED);
        landmarkPaint.setStyle(Paint.Style.FILL);
    }

    public void setEmotionLabel(String label) {
        this.emotionLabel = label;
    }

    public void setSmileProb(float smileProb) {
        this.smileProb = smileProb;
    }

    public void setEyeOpenProbs(float left, float right) {
        this.leftEyeOpenProb = left;
        this.rightEyeOpenProb = right;
    }

    public void setHeadAngles(float x, float y, float z) {
        this.headEulerAngleX = x;
        this.headEulerAngleY = y;
        this.headEulerAngleZ = z;
    }

    @Override
    public void draw(Canvas canvas) {
        Face face = this.face;
        if (face == null) {
            return;
        }

        // Draws a circle at the position of the detected face, with the face's track id below it.
        float x = translateX(face.getBoundingBox().centerX());
        float y = translateY(face.getBoundingBox().centerY());
        canvas.drawCircle(x, y, FACE_POSITION_RADIUS, facePositionPaint);

        // Calculate and draw the bounding box of the face.
        float x1 = translateX(face.getBoundingBox().left);
        float x2 = translateX(face.getBoundingBox().right);
        float y1 = translateY(face.getBoundingBox().top);
        float y2 = translateY(face.getBoundingBox().bottom);
        
        float left = Math.min(x1, x2);
        float right = Math.max(x1, x2);
        float top = Math.min(y1, y2);
        float bottom = Math.max(y1, y2);

        canvas.drawRect(left, top, right, bottom, boxPaint);

        // Draw emotion and ID
        canvas.drawText("ID: " + face.getTrackingId(), left, top - ID_Y_OFFSET * 5, idPaint);
        if (!emotionLabel.isEmpty()) {
            canvas.drawText("Emotion: " + emotionLabel, left, top - ID_Y_OFFSET * 4, idPaint);
        }

        if (smileProb >= 0) {
            canvas.drawText(String.format(java.util.Locale.US, "Smile: %.2f", smileProb), left, top - ID_Y_OFFSET * 3, idPaint);
        }

        if (leftEyeOpenProb >= 0 && rightEyeOpenProb >= 0) {
            canvas.drawText(String.format(java.util.Locale.US, "Eyes: L%.2f R%.2f", leftEyeOpenProb, rightEyeOpenProb), left, top - ID_Y_OFFSET * 2, idPaint);
        }

        String pose = getPoseString();
        canvas.drawText("Pose: " + pose, left, top - ID_Y_OFFSET, idPaint);

        // Draw landmarks
        drawLandmark(canvas, face, FaceLandmark.LEFT_EYE);
        drawLandmark(canvas, face, FaceLandmark.RIGHT_EYE);
        drawLandmark(canvas, face, FaceLandmark.LEFT_CHEEK);
        drawLandmark(canvas, face, FaceLandmark.RIGHT_CHEEK);
        drawLandmark(canvas, face, FaceLandmark.NOSE_BASE);
        drawLandmark(canvas, face, FaceLandmark.MOUTH_LEFT);
        drawLandmark(canvas, face, FaceLandmark.MOUTH_RIGHT);
        drawLandmark(canvas, face, FaceLandmark.MOUTH_BOTTOM);
        drawLandmark(canvas, face, FaceLandmark.LEFT_EAR);
        drawLandmark(canvas, face, FaceLandmark.RIGHT_EAR);
    }

    private String getPoseString() {
        StringBuilder sb = new StringBuilder();
        if (headEulerAngleY > 20) sb.append("Right ");
        else if (headEulerAngleY < -20) sb.append("Left ");
        else sb.append("Straight ");

        if (headEulerAngleX > 15) sb.append("Up");
        else if (headEulerAngleX < -15) sb.append("Down");
        
        return sb.toString().trim();
    }

    private void drawLandmark(Canvas canvas, Face face, int landmarkType) {
        FaceLandmark landmark = face.getLandmark(landmarkType);
        if (landmark != null) {
            canvas.drawCircle(
                    translateX(landmark.getPosition().x),
                    translateY(landmark.getPosition().y),
                    FACE_POSITION_RADIUS,
                    landmarkPaint);
        }
    }
}
