package com.example.preparationexam.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "topics")
public class TopicEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String examType;
    public String subject;
    public String theme;
    public String subtopic;
    public String theory;
    public int difficulty;
}
