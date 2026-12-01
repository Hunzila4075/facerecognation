package com.my.first.facerecognation.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.my.first.facerecognation.model.EmotionRecord;
import java.util.List;

@Dao
public interface EmotionDao {
    @Insert
    void insert(EmotionRecord record);

    @Query("SELECT * FROM emotion_history ORDER BY timestamp DESC")
    LiveData<List<EmotionRecord>> getAllRecords();

    @Query("SELECT * FROM emotion_history WHERE emotion = :emotionName ORDER BY timestamp DESC")
    LiveData<List<EmotionRecord>> getRecordsByEmotion(String emotionName);

    @Query("SELECT emotion, COUNT(*) as count FROM emotion_history GROUP BY emotion")
    LiveData<List<EmotionCount>> getEmotionCounts();

    @Query("DELETE FROM emotion_history")
    void deleteAll();

    class EmotionCount {
        public String emotion;
        public int count;
    }
}
