package com.example.preparationexam.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.preparationexam.data.model.ThemeProgressItem;
import com.example.preparationexam.repository.ExamRepository;

import java.util.List;

public class SubjectViewModel extends AndroidViewModel {

    private final MutableLiveData<List<ThemeProgressItem>> themeProgress = new MutableLiveData<>();
    private final ExamRepository repository;

    public SubjectViewModel(@NonNull Application application) {
        super(application);
        repository = new ExamRepository(application);
    }

    public LiveData<List<ThemeProgressItem>> getThemeProgress() {
        return themeProgress;
    }

    public void load(long userId, String examType, String subject) {
        repository.getThemeProgress(userId, examType, subject, items -> themeProgress.postValue(items));
    }
}
