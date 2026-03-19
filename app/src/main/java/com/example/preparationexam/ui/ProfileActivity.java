package com.example.preparationexam.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preparationexam.R;
import com.example.preparationexam.ui.adapter.ExamProgressAdapter;
import com.example.preparationexam.util.Constants;
import com.example.preparationexam.viewmodel.ProfileViewModel;

public class ProfileActivity extends AppCompatActivity {

    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, -1);
        if (userId == -1) {
            finish();
            return;
        }

        TextView tvSelectedSubjects = findViewById(R.id.tvSelectedSubjects);
        Button btnOpenStatistics = findViewById(R.id.btnOpenStatistics);

        RecyclerView recyclerView = findViewById(R.id.rvExams);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnOpenStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(this, Statics.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            startActivity(intent);
        });

        ExamProgressAdapter adapter = new ExamProgressAdapter(item -> {
            Intent intent = new Intent(this, SubjectActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            intent.putExtra(Constants.EXTRA_EXAM_TYPE, item.examType);
            intent.putExtra(Constants.EXTRA_SUBJECT, item.subject);
            startActivity(intent);
        }, () -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        ProfileViewModel viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        viewModel.getSubjectProgress().observe(this, adapter::submit);
        viewModel.getSelectedSubjects().observe(this, subjects -> {
            if (subjects == null || subjects.trim().isEmpty()) {
                tvSelectedSubjects.setText("Выбранные предметы: не выбраны");
            } else {
                tvSelectedSubjects.setText("Выбранные предметы: " + subjects.replace(",", ", "));
            }
        });
        viewModel.load(userId);
    }
}
