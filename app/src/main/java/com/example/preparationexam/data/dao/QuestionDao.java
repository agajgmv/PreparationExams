package com.example.preparationexam.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.preparationexam.data.entity.QuestionEntity;

import java.util.List;

@Dao
public interface QuestionDao {
    @Insert
    void insertAll(List<QuestionEntity> questions);

    @Query("SELECT * FROM questions WHERE topicId = :topicId")
    List<QuestionEntity> getByTopic(long topicId);

    @Query("SELECT q.* FROM questions q INNER JOIN topics t ON t.id = q.topicId WHERE t.examType = :examType AND t.subject = :subject ORDER BY RANDOM() LIMIT 5")
    List<QuestionEntity> getRandomBySubject(String examType, String subject);

    @Query("SELECT q.* FROM questions q INNER JOIN topics t ON t.id = q.topicId WHERE t.examType = :examType AND t.subject = :subject AND t.theme = :theme ORDER BY RANDOM() LIMIT 5")
    List<QuestionEntity> getRandomByTheme(String examType, String subject, String theme);
}
