package com.example.preparationexam.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.preparationexam.data.model.StatisticsSummary;
import com.example.preparationexam.repository.ExamRepository;

public class StatisticsViewModel extends AndroidViewModel {
    private final MutableLiveData<StatisticsSummary> statistics = new MutableLiveData<>();
    private final ExamRepository repository;

    public StatisticsViewModel(@NonNull Application application) {
        super(application);
        repository = new ExamRepository(application);
    }

    public LiveData<StatisticsSummary> getStatistics() {
        return statistics;
    }

    public void load(long userId) {
        repository.getStatisticsSummary(userId, statistics::postValue);
    }
}
