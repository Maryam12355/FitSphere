
package com.example.fitsphere;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.Collections;

public class AIRecommendationActivity extends AppCompatActivity {

    private Spinner spinnerGoal, spinnerLevel;
    private EditText etSteps, etAge, etWeight, etHeight, etDuration;
    private Button btnGetRecommendation;
    private TextView tvRecommendation;

    private OrtEnvironment environment;
    private OrtSession session;
    private SharedPreferences progressPreferences;

    private final String[] goals = {
            "General Fitness", "Muscle Building", "Weight Loss"
    };

    private final String[] levels = {
            "Advanced", "Beginner", "Intermediate"
    };

    // LabelEncoder sorts recommendation names alphabetically.
    private final String[] recommendations = {
            "Advanced Full Body Workout",
            "Advanced Strength Training",
            "Basic Strength Training",
            "Bodyweight Strength Training",
            "Brisk Walking and Cycling",
            "Controlled Strength and Mobility",
            "Full Body Fitness Circuit",
            "Low Impact Cardio and Walking",
            "Mobility and Balanced Fitness",
            "Progressive Strength Workout",
            "Running and Cardio Intervals",
            "Walking and Light Cardio",
            "Walking and Stretching",
            "Youth Cardio and Active Walking",
            "Youth Full Body Fitness"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_recommendation);

        spinnerGoal = findViewById(R.id.spinnerGoal);
        spinnerLevel = findViewById(R.id.spinnerLevel);

        etSteps = findViewById(R.id.etSteps);
        etAge = findViewById(R.id.etAge);
        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        etDuration = findViewById(R.id.etDuration);

        btnGetRecommendation = findViewById(R.id.btnGetRecommendation);
        tvRecommendation = findViewById(R.id.tvRecommendation);

        progressPreferences = getSharedPreferences(
                "FitSphereProgress", MODE_PRIVATE
        );

        setupSpinners();
        loadModel();

        btnGetRecommendation.setOnClickListener(v -> generatePlan());
    }

    private void setupSpinners() {

        ArrayAdapter<String> goalAdapter = createAdapter(goals);
        spinnerGoal.setAdapter(goalAdapter);

        ArrayAdapter<String> levelAdapter = createAdapter(levels);
        spinnerLevel.setAdapter(levelAdapter);
    }

    private ArrayAdapter<String> createAdapter(String[] items) {

        return new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                items
        ) {
            @Override
            public View getView(int position, View convertView,
                                ViewGroup parent) {

                TextView view = (TextView) super.getView(
                        position, convertView, parent
                );

                view.setTextColor(Color.WHITE);
                return view;
            }

            @Override
            public View getDropDownView(int position,
                                        View convertView,
                                        ViewGroup parent) {

                TextView view = (TextView) super.getDropDownView(
                        position, convertView, parent
                );

                view.setTextColor(Color.WHITE);
                view.setBackgroundColor(Color.rgb(32, 42, 66));

                return view;
            }
        };
    }

    private void loadModel() {

        try {
            environment = OrtEnvironment.getEnvironment();

            byte[] modelBytes;

            try (
                    InputStream input =
                            getAssets().open("fitsphere_model.onnx");

                    ByteArrayOutputStream buffer =
                            new ByteArrayOutputStream()
            ) {

                byte[] data = new byte[4096];
                int count;

                while ((count = input.read(data)) != -1) {
                    buffer.write(data, 0, count);
                }

                modelBytes = buffer.toByteArray();
            }

            OrtSession.SessionOptions options =
                    new OrtSession.SessionOptions();

            try {
                session = environment.createSession(modelBytes, options);
            } finally {
                options.close();
            }

            Toast.makeText(
                    this,
                    "Hybrid AI Model Loaded Successfully",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            tvRecommendation.setText(
                    "AI MODEL ERROR\n\n" + e.getMessage()
            );

            btnGetRecommendation.setEnabled(false);
        }
    }

    private String getAgeGroup(int age) {

        if (age >= 13 && age <= 19) {
            return "13-19";
        } else if (age >= 20 && age <= 29) {
            return "20-29";
        } else if (age >= 30 && age <= 39) {
            return "30-39";
        } else if (age >= 40 && age <= 49) {
            return "40-49";
        } else if (age >= 50 && age <= 70) {
            return "50+";
        }

        throw new IllegalArgumentException(
                "Age must be between 13 and 70."
        );
    }

    private int getAgeGroupCode(String ageGroup) {

        switch (ageGroup) {
            case "13-19":
                return 0;
            case "20-29":
                return 1;
            case "30-39":
                return 2;
            case "40-49":
                return 3;
            case "50+":
                return 4;
            default:
                throw new IllegalArgumentException(
                        "Invalid age group."
                );
        }
    }

    private int getGoalCode(String goal) {

        switch (goal) {
            case "General Fitness":
                return 0;
            case "Muscle Building":
                return 1;
            case "Weight Loss":
                return 2;
            default:
                throw new IllegalArgumentException("Invalid goal.");
        }
    }

    private int getLevelCode(String level) {

        switch (level) {
            case "Advanced":
                return 0;
            case "Beginner":
                return 1;
            case "Intermediate":
                return 2;
            default:
                throw new IllegalArgumentException("Invalid level.");
        }
    }

    private void generatePlan() {

        if (session == null) {
            showError("AI model is not loaded.");
            return;
        }

        try {

            String goal = spinnerGoal.getSelectedItem().toString();
            String level = spinnerLevel.getSelectedItem().toString();

            if (etSteps.getText().toString().trim().isEmpty()
                    || etAge.getText().toString().trim().isEmpty()
                    || etWeight.getText().toString().trim().isEmpty()
                    || etHeight.getText().toString().trim().isEmpty()
                    || etDuration.getText().toString().trim().isEmpty()) {

                showError("Please fill in all five numeric fields.");
                return;
            }

            int steps = Integer.parseInt(
                    etSteps.getText().toString().trim()
            );

            int age = Integer.parseInt(
                    etAge.getText().toString().trim()
            );

            float weight = Float.parseFloat(
                    etWeight.getText().toString().trim()
            );

            float height = Float.parseFloat(
                    etHeight.getText().toString().trim()
            );

            int duration = Integer.parseInt(
                    etDuration.getText().toString().trim()
            );

            if (steps < 0 || steps > 15000
                    || age < 13 || age > 70
                    || weight < 25 || weight > 300
                    || height < 100 || height > 250
                    || duration < 10 || duration > 60) {

                showError(
                        "Enter valid values. Age: 13-70, Steps: 0-15000, "
                                + "Duration: 10-60 minutes."
                );
                return;
            }

            String ageGroup = getAgeGroup(age);

            int goalCode = getGoalCode(goal);
            int levelCode = getLevelCode(level);
            int ageGroupCode = getAgeGroupCode(ageGroup);

            // Previous activity stored from the last AI session.
            int previousSteps = progressPreferences.getInt(
                    "previous_steps",
                    steps
            );

            // New model expects exactly 9 inputs.
            float[] features = {
                    goalCode,
                    levelCode,
                    ageGroupCode,
                    steps,
                    age,
                    weight,
                    height,
                    duration,
                    previousSteps
            };

            long[] shape = {1, 9};

            long predictedClass;

            try (
                    OnnxTensor tensor = OnnxTensor.createTensor(
                            environment,
                            FloatBuffer.wrap(features),
                            shape
                    );

                    OrtSession.Result result = session.run(
                            Collections.singletonMap(
                                    "float_input",
                                    tensor
                            )
                    )
            ) {

                Object output = result.get(0).getValue();

                if (output instanceof long[]) {
                    predictedClass = ((long[]) output)[0];

                } else if (output instanceof long[][]) {
                    predictedClass = ((long[][]) output)[0][0];

                } else if (output instanceof int[]) {
                    predictedClass = ((int[]) output)[0];

                } else if (output instanceof int[][]) {
                    predictedClass = ((int[][]) output)[0][0];

                } else {
                    throw new IllegalStateException(
                            "Unsupported model output: "
                                    + output.getClass().getName()
                    );
                }
            }

            if (predictedClass < 0
                    || predictedClass >= recommendations.length) {

                throw new IllegalStateException(
                        "Invalid AI prediction: " + predictedClass
                );
            }

            String category =
                    recommendations[(int) predictedClass];

            String progressStatus;

            if (steps > previousSteps) {
                progressStatus = "Your recorded steps have increased.";
            } else if (steps < previousSteps) {
                progressStatus = "Your recorded steps have decreased.";
            } else {
                progressStatus = "Your recorded steps are unchanged.";
            }

            String workoutPlan = buildWorkoutPlan(
                    goal, level, ageGroup, duration
            );

            String resultText =
                    "YOUR FITNESS JOURNEY STARTS HERE\n\n"
                            + "AI PREDICTION\n"
                            + category
                            + "\n\nAGE GROUP ANALYSIS\n"
                            + "Age: " + age
                            + "\nAge Group: " + ageGroup
                            + "\n\nFITNESS PROFILE\n"
                            + "Goal: " + goal
                            + "\nLevel: " + level
                            + "\nDaily Steps: " + steps
                            + "\nPrevious Recorded Steps: " + previousSteps
                            + "\nWeight: " + weight + " kg"
                            + "\nHeight: " + height + " cm"
                            + "\n\nPROGRESS ANALYSIS\n"
                            + progressStatus
                            + "\n\nPERSONALIZED WORKOUT PLAN\n"
                            + "Total Duration: " + duration + " minutes\n\n"
                            + workoutPlan
                            + "\n\nExercise at a comfortable pace. "
                            + "Stop if you feel pain, dizziness or unusual discomfort.";

            tvRecommendation.setText(resultText);

            // Save current steps for the next AI recommendation.
            progressPreferences.edit()
                    .putInt("previous_steps", steps)
                    .apply();

        } catch (NumberFormatException e) {

            showError("Please enter valid numbers.");

        } catch (Exception e) {

            tvRecommendation.setText(
                    "RECOMMENDATION ERROR\n\n" + e.getMessage()
            );

            Toast.makeText(
                    this,
                    "AI prediction failed",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String buildWorkoutPlan(
            String goal,
            String level,
            String ageGroup,
            int totalMinutes
    ) {

        StringBuilder plan = new StringBuilder();

        int warmup = Math.max(2, totalMinutes / 6);
        int cooldown = Math.max(2, totalMinutes / 6);

        int remaining = totalMinutes - warmup - cooldown;
        int each = remaining / 3;
        int extra = remaining % 3;

        plan.append("1. Warm-up\n");
        plan.append("Gentle marching and arm circles\n");
        plan.append("Duration: ").append(warmup).append(" minutes\n\n");

        String exercise1;
        String exercise2;
        String exercise3;

        if (ageGroup.equals("13-19")) {

            exercise1 = "Brisk Walking";
            exercise2 = "Bodyweight Squats";
            exercise3 = "Light Full Body Movements";

        } else if (ageGroup.equals("40-49")
                || ageGroup.equals("50+")) {

            exercise1 = "Comfortable Walking";
            exercise2 = "Chair Squats";
            exercise3 = "Gentle Mobility Exercises";

        } else if (goal.equals("Weight Loss")) {

            exercise1 = "Brisk Walking";
            exercise2 = "Low-impact Marching";
            exercise3 = "Controlled Bodyweight Squats";

        } else if (goal.equals("Muscle Building")) {

            exercise1 = "Bodyweight Squats";
            exercise2 = "Wall or Knee Push-ups";
            exercise3 = "Glute Bridges";

        } else {

            exercise1 = "Brisk Walking";
            exercise2 = "Controlled Squats";
            exercise3 = "Wall Push-ups";
        }

        String[] exercises = {
                exercise1, exercise2, exercise3
        };

        for (int i = 0; i < exercises.length; i++) {

            int minutes = each + (i < extra ? 1 : 0);

            plan.append(i + 2)
                    .append(". ")
                    .append(exercises[i])
                    .append("\nDuration: ")
                    .append(minutes)
                    .append(" minutes\n");

            if (ageGroup.equals("13-19")
                    || ageGroup.equals("50+")) {

                plan.append(
                        "Use controlled movements and comfortable intensity.\n\n"
                );

            } else if (goal.equals("Muscle Building")) {

                plan.append("Suggested sets: ")
                        .append(level.equals("Beginner") ? "2" : "3")
                        .append(" | Reps: ")
                        .append(level.equals("Advanced") ? "12" : "8-10")
                        .append("\n\n");

            } else {

                plan.append(
                        "Maintain a comfortable and steady pace.\n\n"
                );
            }
        }

        plan.append("5. Cool-down\n");
        plan.append("Gentle stretching and breathing\n");
        plan.append("Duration: ").append(cooldown).append(" minutes");

        return plan.toString();
    }

    private void showError(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (session != null) {
            try {
                session.close();
            } catch (Exception ignored) {
            }
        }
    }
}
