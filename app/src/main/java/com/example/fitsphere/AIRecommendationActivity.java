package com.example.fitsphere;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AIRecommendationActivity extends AppCompatActivity {

    Spinner spinnerGoal, spinnerLevel;
    Button btnGetRecommendation;
    TextView tvRecommendation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_recommendation);

        spinnerGoal = findViewById(R.id.spinnerGoal);
        spinnerLevel = findViewById(R.id.spinnerLevel);
        btnGetRecommendation = findViewById(R.id.btnGetRecommendation);
        tvRecommendation = findViewById(R.id.tvRecommendation);

        String[] goals = {
                "Weight Loss",
                "Muscle Building",
                "General Fitness"
        };

        String[] levels = {
                "Beginner",
                "Intermediate",
                "Advanced"
        };

        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, goals);
        goalAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerGoal.setAdapter(goalAdapter);

        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, levels);
        levelAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerLevel.setAdapter(levelAdapter);

        btnGetRecommendation.setOnClickListener(v -> generateRecommendation());
    }

    private void generateRecommendation() {

        String goal = spinnerGoal.getSelectedItem().toString();
        String level = spinnerLevel.getSelectedItem().toString();

        SharedPreferences preferences =
                getSharedPreferences("FitSphereSteps", MODE_PRIVATE);

        int steps = preferences.getInt("dailySteps", 0);

        String recommendation;

        if (goal.equals("Weight Loss")) {

            recommendation = "Recommended Plan:\n\n"
                    + "1. Brisk Walking - 20 minutes\n"
                    + "2. Jumping Jacks - 3 sets of 15\n"
                    + "3. Cycling - 15 minutes\n"
                    + "4. Plank - 3 sets\n";

        } else if (goal.equals("Muscle Building")) {

            recommendation = "Recommended Plan:\n\n"
                    + "1. Push-ups - 3 sets\n"
                    + "2. Squats - 3 sets of 12\n"
                    + "3. Lunges - 3 sets of 10\n"
                    + "4. Plank - 3 sets\n";

        } else {

            recommendation = "Recommended Plan:\n\n"
                    + "1. Walking - 20 minutes\n"
                    + "2. Stretching - 10 minutes\n"
                    + "3. Squats - 2 sets of 10\n"
                    + "4. Light Cycling - 10 minutes\n";
        }

        if (level.equals("Beginner")) {
            recommendation += "\nStart slowly and take proper rest.";
        } else if (level.equals("Intermediate")) {
            recommendation += "\nTry 3 sets and gradually increase intensity.";
        } else {
            recommendation += "\nIncrease intensity carefully and maintain proper form.";
        }

        recommendation += "\n\nYour daily steps: " + steps;

        tvRecommendation.setText(recommendation);
    }
}