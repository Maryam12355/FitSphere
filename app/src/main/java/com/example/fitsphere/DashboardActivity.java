
package com.example.fitsphere;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    Button btnWorkout, btnProgress, btnAI;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        btnWorkout = findViewById(R.id.btnWorkout);
        btnProgress = findViewById(R.id.btnProgress);
        btnAI = findViewById(R.id.btnAI);

        // Open Workout Plans Screen
        btnWorkout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    WorkoutActivity.class
            );
            startActivity(intent);
        });

        btnProgress.setOnClickListener(v ->
                Toast.makeText(this,
                        "Progress Tracking Coming Soon!",
                        Toast.LENGTH_SHORT).show());

        btnAI.setOnClickListener(v ->
                Toast.makeText(this,
                        "AI Recommendations Coming Soon!",
                        Toast.LENGTH_SHORT).show());
    }
}
