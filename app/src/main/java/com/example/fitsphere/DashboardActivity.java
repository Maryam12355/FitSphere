package com.example.fitsphere;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class DashboardActivity extends AppCompatActivity {

    Button btnWorkout, btnProgress, btnAI;
    Button btnThemeToggle, btnResetActivity;

    TextView tvDashboardSteps;

    SharedPreferences preferences;
    SharedPreferences themePreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        themePreferences = getSharedPreferences(
                "FitSphereSettings",
                Context.MODE_PRIVATE
        );

        int savedMode = themePreferences.getInt(
                "theme_mode",
                AppCompatDelegate.MODE_NIGHT_YES
        );

        AppCompatDelegate.setDefaultNightMode(savedMode);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        btnWorkout = findViewById(R.id.btnWorkout);
        btnProgress = findViewById(R.id.btnProgress);
        btnAI = findViewById(R.id.btnAI);

        btnThemeToggle = findViewById(R.id.btnThemeToggle);
        btnResetActivity = findViewById(R.id.btnResetActivity);

        tvDashboardSteps = findViewById(R.id.tvDashboardSteps);

        preferences = getSharedPreferences(
                "FitSphereSteps",
                Context.MODE_PRIVATE
        );

        loadSteps();
        updateThemeIcon(savedMode);

        // Theme Toggle
        btnThemeToggle.setOnClickListener(v -> {

            int currentMode = themePreferences.getInt(
                    "theme_mode",
                    AppCompatDelegate.MODE_NIGHT_YES
            );

            int newMode;

            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                newMode = AppCompatDelegate.MODE_NIGHT_NO;
            } else {
                newMode = AppCompatDelegate.MODE_NIGHT_YES;
            }

            themePreferences.edit()
                    .putInt("theme_mode", newMode)
                    .apply();

            AppCompatDelegate.setDefaultNightMode(newMode);
        });

        // Workout Button
        btnWorkout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    WorkoutActivity.class
            );
            startActivity(intent);
        });

        // Progress Button
        btnProgress.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    ProgressActivity.class
            );
            startActivity(intent);
        });

        // AI Recommendation Button
        btnAI.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    AIRecommendationActivity.class
            );
            startActivity(intent);
        });

        // Reset Daily Activity Button
        btnResetActivity.setOnClickListener(v -> {

            new AlertDialog.Builder(DashboardActivity.this)
                    .setTitle("Reset Daily Activity?")
                    .setMessage(
                            "Are you sure you want to reset today's steps and calories?"
                    )
                    .setPositiveButton("Reset", (dialog, which) -> {

                        preferences.edit()
                                .putInt("dailySteps", 0)
                                .putInt("estimatedSteps", 0)
                                .putFloat("baseline", -1f)
                                .putFloat("dailyCalories", 0f)
                                .apply();

                        loadSteps();

                        new AlertDialog.Builder(DashboardActivity.this)
                                .setMessage("Your daily activity has been reset successfully!")
                                .setPositiveButton("OK", null)
                                .show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void updateThemeIcon(int mode) {

        if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
            btnThemeToggle.setText("☾");
        } else {
            btnThemeToggle.setText("☀");
        }
    }

    private void loadSteps() {

        int steps = preferences.getInt("dailySteps", 0);

        tvDashboardSteps.setText(steps + " Steps");
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (preferences != null && tvDashboardSteps != null) {
            loadSteps();
        }
    }
}
