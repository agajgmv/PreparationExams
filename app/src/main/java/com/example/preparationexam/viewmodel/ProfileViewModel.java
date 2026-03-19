package com.example.preparationexam.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.preparationexam.data.model.SubjectProgressItem;
import com.example.preparationexam.repository.ExamRepository;

import java.util.List;

public class ProfileViewModel extends AndroidViewModel {
    private final MutableLiveData<List<SubjectProgressItem>> subjectProgress = new MutableLiveData<>();
    private final MutableLiveData<String> selectedSubjects = new MutableLiveData<>();
    private final ExamRepository repository;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repository = new ExamRepository(application);
    }

    public LiveData<List<SubjectProgressItem>> getSubjectProgress() {
        return subjectProgress;
    }

    public LiveData<String> getSelectedSubjects() {
        return selectedSubjects;
    }

    public void load(long userId) {
        repository.getSelectedSubjectProgress(userId, list -> subjectProgress.postValue(list));
        repository.getSelectedSubjects(userId, subjects -> selectedSubjects.postValue(subjects));
    }
}