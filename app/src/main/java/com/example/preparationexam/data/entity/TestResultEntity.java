package com.example.preparationexam.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "test_results")
public class TestResultEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public long topicId;
    public int correctAnswers;
    public int totalAnswers;
    public long timestamp;
}
