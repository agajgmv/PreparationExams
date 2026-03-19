package com.example.preparationexam.data;

import android.content.Context;
import android.database.Cursor;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

@Database(
        entities = {UserEntity.class, TopicEntity.class, QuestionEntity.class, ProgressEntity.class, TestResultEntity.class},
        version = 8,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();

    public abstract TopicDao topicDao();

    public abstract QuestionDao questionDao();

    public abstract ProgressDao progressDao();

    public abstract TestResultDao testResultDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    Context appContext = context.getApplicationContext();
                    INSTANCE = Room.databaseBuilder(appContext, AppDatabase.class, "exam_prep.db")
                            .fallbackToDestructiveMigration()
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    Executors.newSingleThreadExecutor().execute(() -> seedData(appContext, db));
                                }

                                @Override
                                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        if (isTopicsEmpty(db)) {
                                            seedData(appContext, db);
                                        }
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static boolean isTopicsEmpty(SupportSQLiteDatabase db) {
        try (Cursor cursor = db.query("SELECT COUNT(*) FROM topics")) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0) == 0;
            }
            return true;
        }
    }

    private static void seedData(Context context, SupportSQLiteDatabase db) {
        String script = loadSeedScript(context);
        String[] statements = script.split(";");
        for (String statement : statements) {
            String sql = statement.trim();
            if (!sql.isEmpty()) {
                db.execSQL(sql);
            }
        }
    }

    private static String loadSeedScript(Context context) {
        try (InputStream stream = context.getAssets().open("seed_data.sql");
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
            return builder.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load seed_data.sql", e);
        }
    }
}
