package com.example.preparationexam.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.preparationexam.data.model.SubtopicListItem;
import com.example.preparationexam.repository.ExamRepository;

import java.util.List;

public class SubtopicsViewModel extends AndroidViewModel {

    private final MutableLiveData<List<SubtopicListItem>> subtopics = new MutableLiveData<>();
    private final ExamRepository repository;

    public SubtopicsViewModel(@NonNull Application application) {
        super(application);
        repository = new ExamRepository(application);
    }

    public LiveData<List<SubtopicListItem>> getSubtopics() {
        return subtopics;
    }

    public void load(long userId, String examType, String subject, String theme) {
        repository.getSubtopics(userId, examType, subject, theme, list -> subtopics.postValue(list));
    }
}
