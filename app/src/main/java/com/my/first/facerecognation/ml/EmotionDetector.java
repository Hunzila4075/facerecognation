package com.my.first.facerecognation.ml;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.util.Log;
import org.tensorflow.lite.Interpreter;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Detects emotions using a TFLite model.
 */
public class EmotionDetector {
    private static final String TAG = "EmotionDetector";
    private static final String MODEL_FILE = "emotion_model.tflite";
    
    private static final int INPUT_SIZE = 48; 
    private static final int PIXEL_SIZE = 1; // Grayscale
    
    private Interpreter interpreter;
    private final String[] labels = {"Angry", "Disgust", "Fear", "Happy", "Sad", "Surprise", "Neutral", "Confused"};

    public EmotionDetector(Context context) throws IOException {
        try {
            ByteBuffer modelBuffer = loadModelFile(context);
            Interpreter.Options options = new Interpreter.Options();
            options.setNumThreads(4);
            interpreter = new Interpreter(modelBuffer, options);
            Log.d(TAG, "Emotion model loaded successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to load emotion model: " + e.getMessage());
            // Rethrow as IOException with clear instructions
            throw new IOException("Missing 'emotion_model.tflite' in app/src/main/assets/. " +
                    "Please ensure the model file is present.", e);
        }
    }

    private ByteBuffer loadModelFile(Context context) throws IOException {
        AssetFileDescriptor fileDescriptor = context.getAssets().openFd(MODEL_FILE);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    public List<Map.Entry<String, Float>> detectEmotion(Bitmap bitmap) {
        if (interpreter == null || bitmap == null) return new ArrayList<>();
        
        try {
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true);
            ByteBuffer inputBuffer = convertBitmapToByteBuffer(resizedBitmap);
            
            float[][] output = new float[1][labels.length];
            interpreter.run(inputBuffer, output);
            
            return getSortedResult(output);
        } catch (Exception e) {
            Log.e(TAG, "Emotion detection failed", e);
            return new ArrayList<>();
        }
    }

    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * PIXEL_SIZE);
        byteBuffer.order(ByteOrder.nativeOrder());
        int[] intValues = new int[INPUT_SIZE * INPUT_SIZE];
        bitmap.getPixels(intValues, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        
        for (int pixelValue : intValues) {
            float r = ((pixelValue >> 16) & 0xFF);
            float g = ((pixelValue >> 8) & 0xFF);
            float b = (pixelValue & 0xFF);
            float gray = (r + g + b) / 3.0f / 255.0f;
            byteBuffer.putFloat(gray);
        }
        return byteBuffer;
    }

    private List<Map.Entry<String, Float>> getSortedResult(float[][] output) {
        PriorityQueue<Map.Entry<String, Float>> pq = new PriorityQueue<>(
                labels.length,
                (o1, o2) -> o2.getValue().compareTo(o1.getValue())
        );

        for (int i = 0; i < labels.length; i++) {
            pq.add(new AbstractMap.SimpleEntry<>(labels[i], output[0][i]));
        }

        final List<Map.Entry<String, Float>> result = new ArrayList<>();
        while (!pq.isEmpty()) {
            result.add(pq.poll());
        }
        return result;
    }

    public void close() {
        if (interpreter != null) {
            interpreter.close();
            interpreter = null;
        }
    }
}
