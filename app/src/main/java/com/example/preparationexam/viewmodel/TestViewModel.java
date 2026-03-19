package com.example.preparationexam.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.preparationexam.data.entity.QuestionEntity;
import com.example.preparationexam.repository.ExamRepository;

import java.util.List;
import java.util.Map;

public class TestViewModel extends AndroidViewModel {

    private final MutableLiveData<List<QuestionEntity>> questions = new MutableLiveData<>();
    private final ExamRepository repository;

    public TestViewModel(@NonNull Application application) {
        super(application);
        repository = new ExamRepository(application);
    }

    public LiveData<List<QuestionEntity>> getQuestions() {
        return questions;
    }

    public void loadTopicQuestions(long topicId) {
        repository.getQuestionsForTopic(topicId, list -> questions.postValue(list));
    }

    public void loadRandomQuestions(String examType, String subject, String theme) {
        repository.getRandomQuestions(examType, subject, theme, list -> questions.postValue(list));
    }

    public void saveTopicResult(long userId, long topicId, int correct, int total) {
        repository.saveTestResult(userId, topicId, correct, total);
    }

    public void saveGroupedResult(long userId, Map<Long, int[]> groupedScores, int totalCorrect, int total) {
        repository.saveGroupedTestResult(userId, groupedScores, totalCorrect, total);
    }
}
