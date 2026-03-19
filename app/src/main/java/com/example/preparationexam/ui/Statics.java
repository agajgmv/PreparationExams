package com.example.preparationexam.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.preparationexam.R;
import com.example.preparationexam.data.model.LastTestResultItem;
import com.example.preparationexam.data.model.StatisticsSummary;
import com.example.preparationexam.util.Constants;
import com.example.preparationexam.viewmodel.StatisticsViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Statics extends AppCompatActivity {

    private TextView tvUserName;
    private TextView tvExamDate;
    private ProgressBar pbOverallProgress;
    private TextView tvOverallProgressValue;
    private TextView tvTopicsValue;
    private TextView tvTestsValue;
    private TextView tvAverageResult;
    private TextView tvWeakTopics;
    private TextView tvLastResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_statics);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        long userId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, -1L);
        if (userId == -1L) {
            finish();
            return;
        }

        bindViews();

        Button btnRepeatMistakes = findViewById(R.id.btnRepeatMistakes);
        btnRepeatMistakes.setOnClickListener(v -> Toast.makeText(this, "Повторение ошибок пока не реализовано", Toast.LENGTH_SHORT).show());

        StatisticsViewModel viewModel = new ViewModelProvider(this).get(StatisticsViewModel.class);
        viewModel.getStatistics().observe(this, this::renderStatistics);
        viewModel.load(userId);
    }

    private void bindViews() {
        tvUserName = findViewById(R.id.tvUserName);
        tvExamDate = findViewById(R.id.tvExamDate);
        pbOverallProgress = findViewById(R.id.pbOverallProgress);
        tvOverallProgressValue = findViewById(R.id.tvOverallProgressValue);
        tvTopicsValue = findViewById(R.id.tvTopicsValue);
        tvTestsValue = findViewById(R.id.tvTestsValue);
        tvAverageResult = findViewById(R.id.tvAverageResult);
        tvWeakTopics = findViewById(R.id.tvWeakTopics);
        tvLastResult = findViewById(R.id.tvLastResult);
    }

    private void renderStatistics(StatisticsSummary summary) {
        if (summary == null) {
            return;
        }

        tvUserName.setText(summary.userName == null || summary.userName.trim().isEmpty()
                ? "Пользователь"
                : summary.userName);

        tvExamDate.setText(summary.examType == null || summary.examType.trim().isEmpty()
                ? "Экзамен не выбран"
                : "Экзамен: " + summary.examType);

        pbOverallProgress.setProgress(summary.overallProgressPercent);
        tvOverallProgressValue.setText(summary.overallProgressPercent + "%");
        tvTopicsValue.setText(summary.completedTopicsCount + " / " + summary.totalTopicsCount);
        tvTestsValue.setText(String.valueOf(summary.testsCount));
        tvAverageResult.setText(summary.averageResultPercent + "%");
        tvWeakTopics.setText(summary.weakTopicsText == null || summary.weakTopicsText.trim().isEmpty()
                ? "Нет данных"
                : summary.weakTopicsText);
        tvLastResult.setText(formatLastResult(summary.lastTestResult));
    }

    private String formatLastResult(LastTestResultItem item) {
        if (item == null) {
            return "Тесты еще не проходились";
        }

        String date = new SimpleDateFormat("dd MMMM yyyy", new Locale("ru")).format(new Date(item.timestamp));
        return date + " • " + item.correctAnswers + " из " + item.totalAnswers;
    }
}
