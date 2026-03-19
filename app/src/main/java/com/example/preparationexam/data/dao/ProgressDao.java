package com.example.preparationexam.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.preparationexam.data.entity.ProgressEntity;
import com.example.preparationexam.data.model.ExamProgressItem;
import com.example.preparationexam.data.model.SubjectProgressItem;
import com.example.preparationexam.data.model.SubtopicListItem;
import com.example.preparationexam.data.model.ThemeProgressItem;
import com.example.preparationexam.data.model.WeakTopicItem;

import java.util.List;

@Dao
public interface ProgressDao {
    @Insert
    long insert(ProgressEntity progress);

    @Update
    void update(ProgressEntity progress);

    @Query("SELECT * FROM progress WHERE userId = :userId AND topicId = :topicId LIMIT 1")
    ProgressEntity find(long userId, long topicId);

    @Query("SELECT t.examType AS examType, IFNULL(ROUND(AVG(p.bestScore)), 0) AS progressPercent FROM topics t LEFT JOIN progress p ON p.topicId = t.id AND p.userId = :userId GROUP BY t.examType")
    List<ExamProgressItem> getExamProgress(long userId);

    @Query("SELECT :examType AS examType, :subject AS subject, IFNULL(ROUND(AVG(p.bestScore)), 0) AS progressPercent FROM topics t LEFT JOIN progress p ON p.topicId = t.id AND p.userId = :userId WHERE t.examType = :examType AND t.subject = :subject")
    SubjectProgressItem getSubjectProgress(long userId, String examType, String subject);

    @Query("SELECT t.theme AS theme, IFNULL(ROUND(AVG(p.bestScore)), 0) AS progressPercent FROM topics t LEFT JOIN progress p ON p.topicId = t.id AND p.userId = :userId WHERE t.examType = :examType AND t.subject = :subject GROUP BY t.theme")
    List<ThemeProgressItem> getThemeProgress(long userId, String examType, String subject);

    @Query("SELECT t.id AS topicId, t.subtopic AS subtopic, t.examType AS examType, IFNULL(p.bestScore, 0) AS progressPercent, t.difficulty AS difficulty, t.theory AS theory FROM topics t LEFT JOIN progress p ON p.topicId = t.id AND p.userId = :userId WHERE t.examType = :examType AND t.subject = :subject AND t.theme = :theme ORDER BY t.subtopic")
    List<SubtopicListItem> getSubtopics(long userId, String examType, String subject, String theme);

    @Query("SELECT COUNT(*) FROM topics WHERE examType = :examType AND subject = :subject")
    int getTotalTopicsCount(String examType, String subject);

    @Query("SELECT COUNT(*) FROM progress p INNER JOIN topics t ON t.id = p.topicId WHERE p.userId = :userId AND t.examType = :examType AND t.subject = :subject AND p.completed = 1")
    int getCompletedTopicsCount(long userId, String examType, String subject);

    @Query("SELECT t.subtopic AS subtopic, IFNULL(p.bestScore, 0) AS bestScore FROM topics t LEFT JOIN progress p ON p.topicId = t.id AND p.userId = :userId WHERE t.examType = :examType AND t.subject = :subject ORDER BY IFNULL(p.bestScore, 0) ASC, t.subtopic ASC LIMIT :limit")
    List<WeakTopicItem> getWeakTopics(long userId, String examType, String subject, int limit);
}
