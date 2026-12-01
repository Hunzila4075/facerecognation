package com.my.first.facerecognation.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "emotion_history")
public class EmotionRecord {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String emotion;
    private float confidence;
    private long timestamp;
    private int faceId;

    public EmotionRecord(String emotion, float confidence, long timestamp, int faceId) {
        this.emotion = emotion;
        this.confidence = confidence;
        this.timestamp = timestamp;
        this.faceId = faceId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEmotion() { return emotion; }
    public float getConfidence() { return confidence; }
    public long getTimestamp() { return timestamp; }
    public int getFaceId() { return faceId; }
}
