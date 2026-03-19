package com.example.preparationexam.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preparationexam.R;
import com.example.preparationexam.ui.adapter.SubjectThemeAdapter;
import com.example.preparationexam.util.Constants;
import com.example.preparationexam.viewmodel.SubjectViewModel;

public class SubjectActivity extends AppCompatActivity {

    private long userId;
    private String examType;
    private String subject;
    private String selectedTheme;
    private TextView tvSelectedTheme;
    private SubjectThemeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        userId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, -1);
        examType = getIntent().getStringExtra(Constants.EXTRA_EXAM_TYPE);
        subject = getIntent().getStringExtra(Constants.EXTRA_SUBJECT);
        if (userId == -1 || examType == null || subject == null) {
            finish();
            return;
        }

        TextView tvHeader = findViewById(R.id.tvSubjectHeader);
        tvSelectedTheme = findViewById(R.id.tvSelectedTheme);
        TextView tvThemesEmpty = findViewById(R.id.tvThemesEmpty);
        Button btnGeneralTest = findViewById(R.id.btnGeneralTest);
        Button btnThemeTest = findViewById(R.id.btnThemeTest);
        RecyclerView rvThemes = findViewById(R.id.rvThemes);

        tvHeader.setText("Предмет: " + subject + " (" + examType + ")");
        updateSelectedTheme();

        rvThemes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectThemeAdapter(new SubjectThemeAdapter.Listener() {
            @Override
            public void onThemeSelected(String theme) {
                selectedTheme = theme;
                updateSelectedTheme();
                adapter.setSelectedTheme(theme);
            }

            @Override
            public void onThemeOpen(String theme) {
                selectedTheme = theme;
                updateSelectedTheme();
                adapter.setSelectedTheme(theme);
                openSubtopics(theme);
            }
        });
        rvThemes.setAdapter(adapter);

        SubjectViewModel viewModel = new ViewModelProvider(this).get(SubjectViewModel.class);
        viewModel.getThemeProgress().observe(this, items -> {
            adapter.submit(items);
            adapter.setSelectedTheme(selectedTheme);

            boolean isEmpty = items == null || items.isEmpty();
            rvThemes.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            tvThemesEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });
        viewModel.load(userId, examType, subject);

        btnGeneralTest.setOnClickListener(v -> {
            Intent intent = new Intent(this, TestActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            intent.putExtra(Constants.EXTRA_EXAM_TYPE, examType);
            intent.putExtra(Constants.EXTRA_SUBJECT, subject);
            intent.putExtra(Constants.EXTRA_THEME, Constants.THEME_ALL);
            intent.putExtra(Constants.EXTRA_TOPIC_ID, -1L);
            startActivity(intent);
        });

        btnThemeTest.setOnClickListener(v -> {
            if (selectedTheme == null || selectedTheme.isEmpty()) {
                Toast.makeText(this, "Сначала выберите тему", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, TestActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            intent.putExtra(Constants.EXTRA_EXAM_TYPE, examType);
            intent.putExtra(Constants.EXTRA_SUBJECT, subject);
            intent.putExtra(Constants.EXTRA_THEME, selectedTheme);
            intent.putExtra(Constants.EXTRA_TOPIC_ID, -1L);
            startActivity(intent);
        });
    }

    private void openSubtopics(String theme) {
        Intent intent = new Intent(this, SubtopicsActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ID, userId);
        intent.putExtra(Constants.EXTRA_EXAM_TYPE, examType);
        intent.putExtra(Constants.EXTRA_SUBJECT, subject);
        intent.putExtra(Constants.EXTRA_THEME, theme);
        startActivity(intent);
    }

    private void updateSelectedTheme() {
        if (selectedTheme == null || selectedTheme.trim().isEmpty()) {
            tvSelectedTheme.setText("Выбранная тема: не выбрана");
            return;
        }
        tvSelectedTheme.setText("Выбранная тема: " + selectedTheme);
    }
}
