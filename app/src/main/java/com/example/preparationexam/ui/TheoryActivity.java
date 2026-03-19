package com.example.preparationexam.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.preparationexam.R;
import com.example.preparationexam.util.Constants;
import com.example.preparationexam.viewmodel.TheoryViewModel;

public class TheoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theory);

        long userId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, -1);
        long topicId = getIntent().getLongExtra(Constants.EXTRA_TOPIC_ID, -1);
        String examType = getIntent().getStringExtra(Constants.EXTRA_EXAM_TYPE);
        String subject = getIntent().getStringExtra(Constants.EXTRA_SUBJECT);

        if (userId == -1 || topicId == -1 || examType == null || subject == null) {
            finish();
            return;
        }

        TextView tvTheoryTitle = findViewById(R.id.tvTheoryTitle);
        TextView tvTheoryContent = findViewById(R.id.tvTheoryContent);
        Button btnToTest = findViewById(R.id.btnToTest);

        TheoryViewModel viewModel = new ViewModelProvider(this).get(TheoryViewModel.class);
        viewModel.getTopic().observe(this, topic -> {
            if (topic == null) {
                return;
            }
            tvTheoryTitle.setText(topic.subtopic);
            tvTheoryContent.setText(topic.theory);
        });
        viewModel.load(topicId);

        btnToTest.setOnClickListener(v -> {
            Intent intent = new Intent(this, TestActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            intent.putExtra(Constants.EXTRA_TOPIC_ID, topicId);
            intent.putExtra(Constants.EXTRA_EXAM_TYPE, examType);
            intent.putExtra(Constants.EXTRA_SUBJECT, subject);
            intent.putExtra(Constants.EXTRA_THEME, getIntent().getStringExtra(Constants.EXTRA_THEME));
            startActivity(intent);
        });
    }
}