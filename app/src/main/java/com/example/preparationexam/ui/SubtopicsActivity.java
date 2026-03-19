package com.example.preparationexam.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preparationexam.R;
import com.example.preparationexam.ui.adapter.SubtopicAdapter;
import com.example.preparationexam.util.Constants;
import com.example.preparationexam.viewmodel.SubtopicsViewModel;

public class SubtopicsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subtopics);

        long userId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, -1);
        String examType = getIntent().getStringExtra(Constants.EXTRA_EXAM_TYPE);
        String subject = getIntent().getStringExtra(Constants.EXTRA_SUBJECT);
        String theme = getIntent().getStringExtra(Constants.EXTRA_THEME);

        if (userId == -1 || examType == null || subject == null || theme == null) {
            finish();
            return;
        }

        TextView tvTitle = findViewById(R.id.tvSubtopicsTitle);
        TextView tvEmpty = findViewById(R.id.tvSubtopicsEmpty);
        tvTitle.setText("Подтемы: " + theme);

        RecyclerView recyclerView = findViewById(R.id.rvSubtopics);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        SubtopicAdapter adapter = new SubtopicAdapter(item -> {
            Intent intent = new Intent(this, TheoryActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            intent.putExtra(Constants.EXTRA_TOPIC_ID, item.topicId);
            intent.putExtra(Constants.EXTRA_EXAM_TYPE, examType);
            intent.putExtra(Constants.EXTRA_SUBJECT, subject);
            intent.putExtra(Constants.EXTRA_THEME, theme);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        SubtopicsViewModel viewModel = new ViewModelProvider(this).get(SubtopicsViewModel.class);
        viewModel.getSubtopics().observe(this, items -> {
            adapter.submit(items);
            boolean isEmpty = items == null || items.isEmpty();
            recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });
        viewModel.load(userId, examType, subject, theme);
    }
}
