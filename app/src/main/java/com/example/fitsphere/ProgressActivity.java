
package com.example.fitsphere;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.TextView;

public class ProgressActivity extends AppCompatActivity {

    TextView tvSteps, tvCalories, tvWorkouts, tvGoal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        tvSteps = findViewById(R.id.tvSteps);
        tvCalories = findViewById(R.id.tvCalories);
        tvWorkouts = findViewById(R.id.tvWorkouts);
        tvGoal = findViewById(R.id.tvGoal);

        tvSteps.setText("0 Steps");
        tvCalories.setText("0 kcal");
        tvWorkouts.setText("0 Workouts");
        tvGoal.setText("10,000 Steps");
    }
}
