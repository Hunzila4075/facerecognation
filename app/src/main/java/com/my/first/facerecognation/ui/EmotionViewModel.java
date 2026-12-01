package com.my.first.facerecognation.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.my.first.facerecognation.db.EmotionDao;
import com.my.first.facerecognation.db.EmotionRepository;
import com.my.first.facerecognation.model.EmotionRecord;
import java.util.List;

public class EmotionViewModel extends AndroidViewModel {
    private final EmotionRepository repository;
    private final LiveData<List<EmotionRecord>> allRecords;
    private final LiveData<List<EmotionDao.EmotionCount>> emotionCounts;

    public EmotionViewModel(@NonNull Application application) {
        super(application);
        repository = new EmotionRepository(application);
        allRecords = repository.getAllRecords();
        emotionCounts = repository.getEmotionCounts();
    }

    public LiveData<List<EmotionRecord>> getAllRecords() {
        return allRecords;
    }

    public LiveData<List<EmotionDao.EmotionCount>> getEmotionCounts() {
        return emotionCounts;
    }

    public void insert(EmotionRecord record) {
        repository.insert(record);
    }

    public void clearHistory() {
        repository.deleteAll();
    }
}
