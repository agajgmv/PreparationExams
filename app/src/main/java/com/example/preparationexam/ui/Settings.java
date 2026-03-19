package com.example.preparationexam.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.preparationexam.R;

import java.io.File;

public class Settings extends AppCompatActivity {

    Switch switchTheme;
    Spinner spinnerFontSize;
    SharedPreferences prefs;
    Button btnResetProgress;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("app_settings", MODE_PRIVATE);


        switchTheme = findViewById(R.id.switchTheme);
        spinnerFontSize = findViewById(R.id.spinnerFontSize);
        btnResetProgress = findViewById(R.id.btnResetProgress);


        loadTheme();


        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                saveTheme(true);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                saveTheme(false);
            }
            recreate();
        });

        btnResetProgress.setOnClickListener(v -> showResetConfirmationDialog());

    }


    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_progress_title)
                .setMessage(R.string.reset_progress_message)
                .setPositiveButton(R.string.reset_progress_confirm, (dialog, which) -> resetProgress())
                .setNegativeButton(R.string.reset_progress_cancel, null)
                .setCancelable(false)
                .show();
    }

    private void resetProgress() {
        try {
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            clearInternalStorage();
            //resetUserStats();

            showResetSuccessMessage();
            recreate();
        } catch (Exception e) {
            showResetErrorMessage();
            e.printStackTrace();
        }
    }

    private void clearInternalStorage() {
        File internalDir = getFilesDir();
        if (internalDir.exists()) {
            for (File file : internalDir.listFiles()) {
                file.delete();
            }
        }
    }

    private void showResetSuccessMessage() {
        Toast.makeText(
                        this, "Прогресс успешно сброшен!", Toast.LENGTH_SHORT)
                .show();
    }

    private void showResetErrorMessage() {
        Toast.makeText
                        (this, "Ошибка при сбросе прогресса", Toast.LENGTH_LONG)
                .show();
    }


    private void loadTheme() {
        SharedPreferences prefs = getSharedPreferences("app_settings", MODE_PRIVATE);
        boolean isDarkTheme = prefs.getBoolean("dark_theme", false);
        switchTheme.setChecked(isDarkTheme);
    }

    private void saveTheme(boolean isDark) {
        SharedPreferences.Editor editor = getSharedPreferences("app_settings", MODE_PRIVATE).edit();
        editor.putBoolean("dark_theme", isDark);
        editor.apply();
    }


}