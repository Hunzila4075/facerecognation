package com.my.first.facerecognation.db;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.my.first.facerecognation.model.EmotionRecord;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EmotionRepository {
    private final EmotionDao emotionDao;
    private final LiveData<List<EmotionRecord>> allRecords;
    private final ExecutorService executorService;

    public EmotionRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        emotionDao = db.emotionDao();
        allRecords = emotionDao.getAllRecords();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<EmotionRecord>> getAllRecords() {
        return allRecords;
    }

    public LiveData<List<EmotionDao.EmotionCount>> getEmotionCounts() {
        return emotionDao.getEmotionCounts();
    }

    public void insert(EmotionRecord record) {
        executorService.execute(() -> emotionDao.insert(record));
    }

    public void deleteAll() {
        executorService.execute(emotionDao::deleteAll);
    }
}
