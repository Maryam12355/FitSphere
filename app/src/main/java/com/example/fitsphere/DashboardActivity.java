
package com.example.fitsphere;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    Button btnWorkout, btnProgress, btnAI;
    TextView tvDashboardSteps;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        btnWorkout = findViewById(R.id.btnWorkout);
        btnProgress = findViewById(R.id.btnProgress);
        btnAI = findViewById(R.id.btnAI);
        tvDashboardSteps = findViewById(R.id.tvDashboardSteps);

        preferences = getSharedPreferences(
                "FitSphereSteps",
                Context.MODE_PRIVATE
        );

        loadSteps();

        // Workout button
        btnWorkout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    WorkoutActivity.class
            );
            startActivity(intent);
        });

        // Progress button
        btnProgress.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    ProgressActivity.class
            );
            startActivity(intent);
        });

        // AI Recommendation button
        btnAI.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    AIRecommendationActivity.class
            );
            startActivity(intent);
        });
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
