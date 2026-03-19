package com.example.preparationexam.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.preparationexam.data.entity.TopicEntity;

import java.util.List;

@Dao
public interface TopicDao {
    @Insert
    void insertAll(List<TopicEntity> topics);

    @Query("SELECT COUNT(*) FROM topics")
    int count();

    @Query("SELECT * FROM topics WHERE examType = :examType AND subject = :subject AND theme = :theme ORDER BY subtopic")
    List<TopicEntity> getByTheme(String examType, String subject, String theme);

    @Query("SELECT * FROM topics WHERE examType = :examType AND subject = :subject ORDER BY theme, subtopic")
    List<TopicEntity> getBySubject(String examType, String subject);

    @Query("SELECT * FROM topics WHERE id = :topicId LIMIT 1")
    TopicEntity getById(long topicId);
}
