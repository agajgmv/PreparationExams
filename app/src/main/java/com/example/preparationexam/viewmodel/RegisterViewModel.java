package com.example.preparationexam.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.preparationexam.repository.ExamRepository;

public class RegisterViewModel extends AndroidViewModel {

    private final MutableLiveData<Long> registerResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> subjectsUpdateResult = new MutableLiveData<>();
    private final ExamRepository repository;

    public RegisterViewModel(@NonNull Application application) {
        super(application);
        repository = new ExamRepository(application);
    }

    public LiveData<Long> getRegisterResult() {
        return registerResult;
    }

    public LiveData<Boolean> getSubjectsUpdateResult() {
        return subjectsUpdateResult;
    }

    public void register(String name,
                         String email,
                         String password,
                         String examType,
                         String selectedSubjects) {
        repository.registerUser(name, email, password, examType, selectedSubjects, id -> registerResult.postValue(id));
    }

    public void updateSubjects(long userId, String selectedSubjects) {
        repository.updateUserSubjects(userId, selectedSubjects, result -> subjectsUpdateResult.postValue(result));
    }
}
