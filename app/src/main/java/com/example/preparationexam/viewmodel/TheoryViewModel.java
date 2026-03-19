package com.example.preparationexam.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.preparationexam.data.entity.TopicEntity;
import com.example.preparationexam.repository.ExamRepository;

public class TheoryViewModel extends AndroidViewModel {

    private final MutableLiveData<TopicEntity> topic = new MutableLiveData<>();
    private final ExamRepository repository;

    public TheoryViewModel(@NonNull Application application) {
        super(application);
        repository = new ExamRepository(application);
    }

    public LiveData<TopicEntity> getTopic() {
        return topic;
    }

    public void load(long topicId) {
        repository.getTopicById(topicId, data -> topic.postValue(data));
    }
}
