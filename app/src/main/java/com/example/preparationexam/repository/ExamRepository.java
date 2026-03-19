package com.example.preparationexam.repository;

import android.content.Context;

import com.example.preparationexam.data.AppDatabase;
import com.example.preparationexam.data.dao.ProgressDao;
import com.example.preparationexam.data.dao.QuestionDao;
import com.example.preparationexam.data.dao.TestResultDao;
import com.example.preparationexam.data.dao.TopicDao;
import com.example.preparationexam.data.dao.UserDao;
import com.example.preparationexam.data.entity.ProgressEntity;
import com.example.preparationexam.data.entity.QuestionEntity;
import com.example.preparationexam.data.entity.TestResultEntity;
import com.example.preparationexam.data.entity.TopicEntity;
import com.example.preparationexam.data.entity.UserEntity;
import com.example.preparationexam.data.model.ExamProgressItem;
import com.example.preparationexam.data.model.LastTestResultItem;
import com.example.preparationexam.data.model.StatisticsSummary;
import com.example.preparationexam.data.model.SubjectProgressItem;
import com.example.preparationexam.data.model.SubtopicListItem;
import com.example.preparationexam.data.model.ThemeProgressItem;
import com.example.preparationexam.data.model.WeakTopicItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExamRepository {

    public interface Callback<T> {
        void onResult(T result);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final UserDao userDao;
    private final TopicDao topicDao;
    private final QuestionDao questionDao;
    private final ProgressDao progressDao;
    private final TestResultDao testResultDao;

    public ExamRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        userDao = db.userDao();
        topicDao = db.topicDao();
        questionDao = db.questionDao();
        progressDao = db.progressDao();
        testResultDao = db.testResultDao();
    }

    public void registerUser(String name,
                             String email,
                             String password,
                             String examType,
                             String selectedSubjects,
                             Callback<Long> callback) {
        executor.execute(() -> {
            UserEntity existing = userDao.findByEmail(email);
            if (existing != null) {
                callback.onResult(-1L);
                return;
            }
            UserEntity user = new UserEntity();
            user.name = name;
            user.email = email;
            user.password = password;
            user.examType = examType;
            user.selectedSubjects = selectedSubjects;
            long id = userDao.insert(user);
            callback.onResult(id);
        });
    }

    public void updateUserSubjects(long userId, String selectedSubjects, Callback<Boolean> callback) {
        executor.execute(() -> {
            userDao.updateSelectedSubjects(userId, selectedSubjects);
            callback.onResult(true);
        });
    }

    public void getSelectedSubjects(long userId, Callback<String> callback) {
        executor.execute(() -> {
            UserEntity user = userDao.findById(userId);
            callback.onResult(user == null ? "" : user.selectedSubjects);
        });
    }

    public void getExamProgress(long userId, Callback<List<ExamProgressItem>> callback) {
        executor.execute(() -> callback.onResult(progressDao.getExamProgress(userId)));
    }

    public void getSelectedSubjectProgress(long userId, Callback<List<SubjectProgressItem>> callback) {
        executor.execute(() -> {
            UserEntity user = userDao.findById(userId);
            List<SubjectProgressItem> items = new ArrayList<>();
            if (user == null || user.selectedSubjects == null || user.selectedSubjects.trim().isEmpty()) {
                callback.onResult(items);
                return;
            }

            String[] subjects = user.selectedSubjects.split(",");
            for (String rawSubject : subjects) {
                String subject = rawSubject.trim();
                if (subject.isEmpty()) {
                    continue;
                }

                SubjectProgressItem item = progressDao.getSubjectProgress(userId, user.examType, subject);
                if (item == null) {
                    item = new SubjectProgressItem();
                    item.examType = user.examType;
                    item.subject = subject;
                    item.progressPercent = 0;
                }
                items.add(item);
            }
            callback.onResult(items);
        });
    }

    public void getStatisticsSummary(long userId, Callback<StatisticsSummary> callback) {
        executor.execute(() -> {
            StatisticsSummary summary = new StatisticsSummary();
            UserEntity user = userDao.findById(userId);
            if (user == null) {
                summary.userName = "";
                summary.examType = "";
                summary.weakTopicsText = "Нет данных";
                callback.onResult(summary);
                return;
            }

            summary.userName = user.name == null ? "" : user.name;
            summary.examType = user.examType == null ? "" : user.examType;

            String[] subjects = user.selectedSubjects == null ? new String[0] : user.selectedSubjects.split(",");
            int completedTopics = 0;
            int totalTopics = 0;
            int progressSum = 0;
            int subjectCount = 0;
            List<String> weakTopicLines = new ArrayList<>();

            for (String rawSubject : subjects) {
                String subject = rawSubject.trim();
                if (subject.isEmpty()) {
                    continue;
                }

                int subjectTotalTopics = progressDao.getTotalTopicsCount(user.examType, subject);
                int subjectCompletedTopics = progressDao.getCompletedTopicsCount(userId, user.examType, subject);
                SubjectProgressItem subjectProgress = progressDao.getSubjectProgress(userId, user.examType, subject);

                totalTopics += subjectTotalTopics;
                completedTopics += subjectCompletedTopics;
                progressSum += subjectProgress == null ? 0 : subjectProgress.progressPercent;
                subjectCount++;

                if (weakTopicLines.size() < 3) {
                    List<WeakTopicItem> weakTopics = progressDao.getWeakTopics(userId, user.examType, subject, 3);
                    for (WeakTopicItem weakTopic : weakTopics) {
                        if (weakTopicLines.size() == 3) {
                            break;
                        }
                        if (weakTopic != null && weakTopic.subtopic != null && !weakTopic.subtopic.trim().isEmpty()) {
                            weakTopicLines.add("• " + weakTopic.subtopic.trim());
                        }
                    }
                }
            }

            summary.completedTopicsCount = completedTopics;
            summary.totalTopicsCount = totalTopics;
            summary.overallProgressPercent = subjectCount == 0 ? 0 : Math.round(progressSum / (float) subjectCount);
            summary.testsCount = testResultDao.getTestsCount(userId);
            summary.averageResultPercent = testResultDao.getAveragePercent(userId);
            summary.lastTestResult = testResultDao.getLastResult(userId);
            summary.weakTopicsText = weakTopicLines.isEmpty() ? "Нет данных" : joinLines(weakTopicLines);

            callback.onResult(summary);
        });
    }

    public void getThemeProgress(long userId, String examType, String subject, Callback<List<ThemeProgressItem>> callback) {
        executor.execute(() -> callback.onResult(progressDao.getThemeProgress(userId, examType, subject)));
    }

    public void getSubtopics(long userId, String examType, String subject, String theme, Callback<List<SubtopicListItem>> callback) {
        executor.execute(() -> callback.onResult(progressDao.getSubtopics(userId, examType, subject, theme)));
    }

    public void getTopicById(long topicId, Callback<TopicEntity> callback) {
        executor.execute(() -> callback.onResult(topicDao.getById(topicId)));
    }

    public void getQuestionsForTopic(long topicId, Callback<List<QuestionEntity>> callback) {
        executor.execute(() -> callback.onResult(questionDao.getByTopic(topicId)));
    }

    public void getRandomQuestions(String examType, String subject, String theme, Callback<List<QuestionEntity>> callback) {
        executor.execute(() -> {
            List<QuestionEntity> questions;
            if (theme == null || "ALL".equals(theme)) {
                questions = questionDao.getRandomBySubject(examType, subject);
            } else {
                questions = questionDao.getRandomByTheme(examType, subject, theme);
            }
            callback.onResult(questions);
        });
    }

    public void saveTestResult(long userId, long topicId, int correct, int total) {
        executor.execute(() -> {
            TestResultEntity result = new TestResultEntity();
            result.userId = userId;
            result.topicId = topicId;
            result.correctAnswers = correct;
            result.totalAnswers = total;
            result.timestamp = System.currentTimeMillis();
            testResultDao.insert(result);

            int scorePercent = total == 0 ? 0 : Math.round((correct * 100f) / total);
            updateTopicProgress(userId, topicId, scorePercent);
        });
    }

    public void saveGroupedTestResult(long userId, Map<Long, int[]> groupedScores, int totalCorrect, int total) {
        executor.execute(() -> {
            TestResultEntity result = new TestResultEntity();
            result.userId = userId;
            result.topicId = -1;
            result.correctAnswers = totalCorrect;
            result.totalAnswers = total;
            result.timestamp = System.currentTimeMillis();
            testResultDao.insert(result);

            for (Map.Entry<Long, int[]> entry : groupedScores.entrySet()) {
                long topicId = entry.getKey();
                int[] values = entry.getValue();
                int scorePercent = values[1] == 0 ? 0 : Math.round((values[0] * 100f) / values[1]);
                updateTopicProgress(userId, topicId, scorePercent);
            }
        });
    }

    private void updateTopicProgress(long userId, long topicId, int scorePercent) {
        ProgressEntity progress = progressDao.find(userId, topicId);
        if (progress == null) {
            progress = new ProgressEntity();
            progress.userId = userId;
            progress.topicId = topicId;
            progress.totalTasks = 5;
            progress.lastScore = scorePercent;
            progress.bestScore = scorePercent;
            progress.completedTasks = Math.round(progress.bestScore * progress.totalTasks / 100f);
            progress.completed = progress.bestScore >= 80;
            progressDao.insert(progress);
        } else {
            progress.lastScore = scorePercent;
            if (scorePercent > progress.bestScore) {
                progress.bestScore = scorePercent;
            }
            progress.completedTasks = Math.round(progress.bestScore * progress.totalTasks / 100f);
            progress.completed = progress.bestScore >= 80;
            progressDao.update(progress);
        }
    }

    private String joinLines(List<String> items) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(items.get(i));
        }
        return builder.toString();
    }
}
