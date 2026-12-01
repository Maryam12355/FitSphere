
package com.example.fitsphere;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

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

        btnWorkout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    WorkoutActivity.class
            );
            startActivity(intent);
        });

        btnProgress.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    ProgressActivity.class
            );
            startActivity(intent);
        });

        btnAI.setOnClickListener(v -> {
            Toast.makeText(
                    DashboardActivity.this,
                    "AI Recommendations Coming Soon!",
                    Toast.LENGTH_SHORT
            ).show();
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
