package com.example.preparationexam.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.preparationexam.data.entity.TestResultEntity;
import com.example.preparationexam.data.model.LastTestResultItem;

@Dao
public interface TestResultDao {
    @Insert
    long insert(TestResultEntity result);

    @Query("SELECT COUNT(*) FROM test_results WHERE userId = :userId")
    int getTestsCount(long userId);

    @Query("SELECT IFNULL(ROUND(AVG(CASE WHEN totalAnswers = 0 THEN 0 ELSE (correctAnswers * 100.0) / totalAnswers END)), 0) FROM test_results WHERE userId = :userId")
    int getAveragePercent(long userId);

    @Query("SELECT correctAnswers, totalAnswers, timestamp FROM test_results WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    LastTestResultItem getLastResult(long userId);
}
