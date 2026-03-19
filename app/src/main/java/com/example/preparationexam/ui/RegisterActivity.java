package com.example.preparationexam.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.preparationexam.R;
import com.example.preparationexam.util.Constants;
import com.example.preparationexam.util.ValidationUtils;
import com.example.preparationexam.viewmodel.RegisterViewModel;

import java.util.ArrayList;
import java.util.List;

public class RegisterActivity extends AppCompatActivity {

    private RegisterViewModel viewModel;

    private EditText etName;
    private EditText etEmail;
    private EditText etPassword;
    private View tilName;
    private View tilEmail;
    private View tilPassword;
    private TextView tvTitle;
    private TextView tvExamLabel;
    private TextView tvSelectedSubjects;
    private RadioGroup rgExam;
    private Spinner spinnerSubjects;
    private Button btnRegister;

    private final List<String> selectedSubjects = new ArrayList<>();
    private final List<String> availableSubjects = new ArrayList<>();

    private long editableUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        bindViews();

        editableUserId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, -1);
        boolean isSubjectsEditMode = editableUserId != -1;
        configureScreenMode(isSubjectsEditMode);

        viewModel = new ViewModelProvider(this).get(RegisterViewModel.class);
        observeViewModel();

        btnRegister.setOnClickListener(v -> {
            String selectedSubjectsValue = collectSelectedSubjects();
            if (selectedSubjectsValue.isEmpty()) {
                Toast.makeText(this, "Выберите хотя бы один предмет", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isSubjectsEditMode) {
                viewModel.updateSubjects(editableUserId, selectedSubjectsValue);
                return;
            }

            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!ValidationUtils.isValidEmail(email)) {
                Toast.makeText(this, "Некорректный email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!ValidationUtils.isValidPassword(password)) {
                Toast.makeText(this, "Некорректный пароль", Toast.LENGTH_SHORT).show();
                return;
            }
            if (rgExam.getCheckedRadioButtonId() == -1) {
                Toast.makeText(this, "Выберите тип экзамена", Toast.LENGTH_SHORT).show();
                return;
            }

            String examType = rgExam.getCheckedRadioButtonId() == R.id.rbOge ? "ОГЭ" : "ЕГЭ";
            viewModel.register(name, email, password, examType, selectedSubjectsValue);
        });
    }

    private void bindViews() {
        tvTitle = findViewById(R.id.tvRegisterTitle);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tvExamLabel = findViewById(R.id.tvExamTypeLabel);
        tvSelectedSubjects = findViewById(R.id.tvSelectedSubjects);
        rgExam = findViewById(R.id.rgExamType);
        spinnerSubjects = findViewById(R.id.spinnerSubjects);
        btnRegister = findViewById(R.id.btnRegister);
        setupSubjectsSpinner();
    }

    private void configureScreenMode(boolean isSubjectsEditMode) {
        if (!isSubjectsEditMode) {
            return;
        }

        tvTitle.setText("Выбор предметов");
        tilName.setVisibility(View.GONE);
        tilEmail.setVisibility(View.GONE);
        tilPassword.setVisibility(View.GONE);
        tvExamLabel.setVisibility(View.GONE);
        rgExam.setVisibility(View.GONE);
        btnRegister.setText("Сохранить предметы");
    }

    private void observeViewModel() {
        viewModel.getRegisterResult().observe(this, userId -> {
            if (userId == null) {
                return;
            }
            if (userId < 0) {
                Toast.makeText(this, "Пользователь с таким email уже существует", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            startActivity(intent);
            finish();
        });

        viewModel.getSubjectsUpdateResult().observe(this, updated -> {
            if (updated == null || !updated) {
                return;
            }
            Toast.makeText(this, "Предметы сохранены", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void setupSubjectsSpinner() {
        availableSubjects.clear();
        availableSubjects.add("Выберите предмет");
        availableSubjects.add("Математика");
        availableSubjects.add("Русский язык");
        availableSubjects.add("Литература");
        availableSubjects.add("География");
        availableSubjects.add("История");
        availableSubjects.add("Физика");
        availableSubjects.add("Информатика");
        availableSubjects.add("Биология");
        availableSubjects.add("Химия");
        availableSubjects.add("Обществознание");
        availableSubjects.add("Иностранные языки");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                availableSubjects
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubjects.setAdapter(adapter);
        spinnerSubjects.setSelection(0, false);
        spinnerSubjects.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    return;
                }

                String subject = availableSubjects.get(position);
                if (!selectedSubjects.contains(subject)) {
                    selectedSubjects.add(subject);
                    updateSelectedSubjectsText();
                } else {
                    Toast.makeText(RegisterActivity.this, "Предмет уже добавлен", Toast.LENGTH_SHORT).show();
                }

                spinnerSubjects.post(() -> spinnerSubjects.setSelection(0, false));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        updateSelectedSubjectsText();
    }

    private void updateSelectedSubjectsText() {
        if (selectedSubjects.isEmpty()) {
            tvSelectedSubjects.setText("Выбранные предметы: ничего не выбрано");
            return;
        }
        tvSelectedSubjects.setText("Выбранные предметы: " + String.join(", ", selectedSubjects));
    }

    private String collectSelectedSubjects() {
        return String.join(",", selectedSubjects);
    }
}
