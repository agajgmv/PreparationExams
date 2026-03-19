package com.example.preparationexam.data.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions", indices = {@Index(value = {"topicId"})})
public class QuestionEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long topicId;
    public String questionText;
    public String optionA;
    public String optionB;
    public String optionC;
    public String optionD;
    public int correctOption;
}
