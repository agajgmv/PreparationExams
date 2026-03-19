package com.example.preparationexam.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.preparationexam.R;
import com.example.preparationexam.data.entity.QuestionEntity;
import com.example.preparationexam.util.Constants;
import com.example.preparationexam.viewmodel.TestViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestActivity extends AppCompatActivity {

    private TestViewModel viewModel;
    private List<QuestionEntity> questions = new ArrayList<>();
    private int currentIndex = 0;
    private int correctAnswers = 0;

    private long userId;
    private long topicId;
    private String examType;
    private String subject;
    private String theme;

    private TextView tvQuestionCounter;
    private TextView tvQuestion;
    private RadioGroup rgAnswers;
    private RadioButton rbA;
    private RadioButton rbB;
    private RadioButton rbC;
    private RadioButton rbD;
    private Button btnNext;

    private View quizContainer;
    private View resultContainer;
    private TextView tvResult;

    private final Map<Long, int[]> groupedScores = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        userId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, -1);
        topicId = getIntent().getLongExtra(Constants.EXTRA_TOPIC_ID, -1);
        examType = getIntent().getStringExtra(Constants.EXTRA_EXAM_TYPE);
        subject = getIntent().getStringExtra(Constants.EXTRA_SUBJECT);
        theme = getIntent().getStringExtra(Constants.EXTRA_THEME);

        if (userId == -1 || examType == null || (topicId <= 0 && subject == null)) {
            finish();
            return;
        }

        quizContainer = findViewById(R.id.quizContainer);
        resultContainer = findViewById(R.id.resultContainer);

        tvQuestionCounter = findViewById(R.id.tvQuestionCounter);
        tvQuestion = findViewById(R.id.tvQuestion);
        rgAnswers = findViewById(R.id.rgAnswers);
        rbA = findViewById(R.id.rbOptionA);
        rbB = findViewById(R.id.rbOptionB);
        rbC = findViewById(R.id.rbOptionC);
        rbD = findViewById(R.id.rbOptionD);
        btnNext = findViewById(R.id.btnNextQuestion);
        tvResult = findViewById(R.id.tvFinalResult);

        Button btnProfile = findViewById(R.id.btnToProfile);
        Button btnRetry = findViewById(R.id.btnRetry);

        viewModel = new ViewModelProvider(this).get(TestViewModel.class);
        viewModel.getQuestions().observe(this, loaded -> {
            questions.clear();
            if (loaded != null) {
                questions.addAll(loaded);
            }
            if (questions.isEmpty()) {
                Toast.makeText(this, "Вопросы не найдены", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            if (questions.size() > 5) {
                questions = new ArrayList<>(questions.subList(0, 5));
            }
            showQuestion();
        });

        if (topicId > 0) {
            viewModel.loadTopicQuestions(topicId);
        } else {
            viewModel.loadRandomQuestions(examType, subject, theme);
        }

        btnNext.setOnClickListener(v -> {
            int selectedId = rgAnswers.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Выберите ответ", Toast.LENGTH_SHORT).show();
                return;
            }

            QuestionEntity currentQuestion = questions.get(currentIndex);
            int selectedOption = selectedId == R.id.rbOptionA ? 1
                    : selectedId == R.id.rbOptionB ? 2
                    : selectedId == R.id.rbOptionC ? 3 : 4;

            int[] topicStats = groupedScores.computeIfAbsent(currentQuestion.topicId, key -> new int[]{0, 0});
            topicStats[1] += 1;
            if (selectedOption == currentQuestion.correctOption) {
                correctAnswers++;
                topicStats[0] += 1;
            }

            currentIndex++;
            if (currentIndex < questions.size()) {
                showQuestion();
            } else {
                finishTest();
            }
        });

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        btnRetry.setOnClickListener(v -> recreate());
    }

    private void showQuestion() {
        QuestionEntity question = questions.get(currentIndex);
        tvQuestionCounter.setText("Вопрос " + (currentIndex + 1) + "/" + questions.size());
        tvQuestion.setText(question.questionText);
        rbA.setText(question.optionA);
        rbB.setText(question.optionB);
        rbC.setText(question.optionC);
        rbD.setText(question.optionD);
        rgAnswers.clearCheck();

        if (currentIndex == questions.size() - 1) {
            btnNext.setText("Завершить");
        } else {
            btnNext.setText("Далее");
        }
    }

    private void finishTest() {
        quizContainer.setVisibility(View.GONE);
        resultContainer.setVisibility(View.VISIBLE);

        tvResult.setText("Результат: " + correctAnswers + "/" + questions.size());

        if (topicId > 0) {
            viewModel.saveTopicResult(userId, topicId, correctAnswers, questions.size());
        } else {
            viewModel.saveGroupedResult(userId, groupedScores, correctAnswers, questions.size());
        }
    }
}