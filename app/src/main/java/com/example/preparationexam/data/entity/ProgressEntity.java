package com.example.preparationexam.data.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "progress", indices = {@Index(value = {"userId", "topicId"}, unique = true)})
public class ProgressEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public long topicId;
    public int completedTasks;
    public int totalTasks;
    public int lastScore;
    public int bestScore;
    public boolean completed;
}
