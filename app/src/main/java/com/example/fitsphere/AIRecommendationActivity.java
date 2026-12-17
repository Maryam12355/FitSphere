
package com.example.fitsphere;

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AIRecommendationActivity extends AppCompatActivity {

    private Spinner spinnerGoal, spinnerLevel;
    private EditText etSteps, etAge, etWeight, etHeight, etDuration;
    private Button btnGetRecommendation;
    private TextView tvRecommendation;

    private OrtEnvironment environment;
    private OrtSession session;

    private final String[] goals = {
            "General Fitness", "Muscle Building", "Weight Loss"
    };

    private final String[] levels = {
            "Advanced", "Beginner", "Intermediate"
    };

    private final String[] recommendations = {
            "Advanced Full Body Workout",
            "Advanced Strength Training",
            "Basic Strength Training",
            "Brisk Walking and Cycling",
            "Full Body Fitness Circuit",
            "Progressive Strength Workout",
            "Running and HIIT",
            "Walking and Light Cardio",
            "Walking and Stretching"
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

        setupSpinners();
        loadModel();

        btnGetRecommendation.setOnClickListener(v ->
                generatePlan()
        );
    }

    private void setupSpinners() {
        ArrayAdapter<String> goalAdapter =
                new ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_spinner_item,
                        goals
                ) {
                    @Override
                    public View getView(int position, View convertView,
                                        ViewGroup parent) {
                        TextView view = (TextView) super.getView(
                                position, convertView, parent);
                        view.setTextColor(Color.WHITE);
                        return view;
                    }

                    @Override
                    public View getDropDownView(int position,
                                                View convertView,
                                                ViewGroup parent) {
                        TextView view = (TextView) super.getDropDownView(
                                position, convertView, parent);
                        view.setTextColor(Color.WHITE);
                        view.setBackgroundColor(Color.rgb(32, 42, 66));
                        return view;
                    }
                };

        goalAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerGoal.setAdapter(goalAdapter);

        ArrayAdapter<String> levelAdapter =
                new ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_spinner_item,
                        levels
                ) {
                    @Override
                    public View getView(int position, View convertView,
                                        ViewGroup parent) {
                        TextView view = (TextView) super.getView(
                                position, convertView, parent);
                        view.setTextColor(Color.WHITE);
                        return view;
                    }

                    @Override
                    public View getDropDownView(int position,
                                                View convertView,
                                                ViewGroup parent) {
                        TextView view = (TextView) super.getDropDownView(
                                position, convertView, parent);
                        view.setTextColor(Color.WHITE);
                        view.setBackgroundColor(Color.rgb(32, 42, 66));
                        return view;
                    }
                };

        levelAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerLevel.setAdapter(levelAdapter);
    }

    private void loadModel() {
        try {
            environment = OrtEnvironment.getEnvironment();

            byte[] modelBytes;

            try (InputStream input =
                         getAssets().open("fitsphere_model.onnx");
                 ByteArrayOutputStream buffer =
                         new ByteArrayOutputStream()) {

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

            Toast.makeText(this, "AI Model Loaded",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            tvRecommendation.setText(
                    "AI MODEL ERROR\n\n" + e.getMessage());
            btnGetRecommendation.setEnabled(false);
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
                showError("Please fill in all seven inputs.");
                return;
            }

            int goalCode = goal.equals("General Fitness") ? 0
                    : goal.equals("Muscle Building") ? 1 : 2;

            int levelCode = level.equals("Advanced") ? 0
                    : level.equals("Beginner") ? 1 : 2;

            float steps = Float.parseFloat(etSteps.getText().toString().trim());
            float age = Float.parseFloat(etAge.getText().toString().trim());
            float weight = Float.parseFloat(etWeight.getText().toString().trim());
            float height = Float.parseFloat(etHeight.getText().toString().trim());
            int duration = Integer.parseInt(etDuration.getText().toString().trim());

            if (steps < 0 || steps > 100000
                    || age < 13 || age > 100
                    || weight < 25 || weight > 300
                    || height < 100 || height > 250
                    || duration < 10 || duration > 180) {
                showError("Please enter values within the allowed ranges. Duration must be 10–180 minutes.");
                return;
            }

            float[] features = {
                    goalCode, levelCode, steps,
                    age, weight, height, duration
            };

            long[] shape = {1, 7};
            long predictedClass;

            try (OnnxTensor tensor = OnnxTensor.createTensor(
                    environment, FloatBuffer.wrap(features), shape);
                 OrtSession.Result result = session.run(
                         Collections.singletonMap("float_input", tensor))) {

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
                                    + output.getClass().getName());
                }
            }

            if (predictedClass < 0
                    || predictedClass >= recommendations.length) {
                throw new IllegalStateException("Invalid prediction.");
            }

            String category = recommendations[(int) predictedClass];

            String plan = buildWorkoutPlan(
                    goal, level, category, duration);

            String resultText =
                    "YOUR AI FITNESS COACH\n\n"
                            + "AI PREDICTION\n"
                            + category
                            + "\n\nFITNESS PROFILE\n"
                            + "Goal: " + goal
                            + "\nLevel: " + level
                            + "\nDaily Steps: " + (int) steps
                            + "\nAge: " + (int) age
                            + "\nWeight: " + weight + " kg"
                            + "\nHeight: " + height + " cm"
                            + "\n\nPERSONALIZED WORKOUT PLAN\n"
                            + "Total Duration: " + duration + " minutes\n\n"
                            + plan
                            + "\n\nFollow a comfortable pace. Stop if you feel pain, dizziness or unusual discomfort.";

            tvRecommendation.setText(resultText);

        } catch (NumberFormatException e) {
            showError("Please enter valid numbers in all fields.");
        } catch (Exception e) {
            tvRecommendation.setText(
                    "RECOMMENDATION ERROR\n\n" + e.getMessage());
            Toast.makeText(this, "AI prediction failed",
                    Toast.LENGTH_LONG).show();
        }
    }

    private String buildWorkoutPlan(String goal, String level,
                                    String category, int totalMinutes) {

        List<String> exercises = new ArrayList<>();

        exercises.add("Warm-up | Gentle marching and arm circles");

        if (goal.equals("Weight Loss")) {
            exercises.add("Brisk Walking | Walk at a comfortable, steady pace");
            exercises.add("Low-impact Marching | March in place");
            exercises.add("Bodyweight Squats | Controlled squats");
        } else if (goal.equals("Muscle Building")) {
            exercises.add("Bodyweight Squats | Lower-body strength");
            exercises.add("Wall or Knee Push-ups | Upper-body strength");
            exercises.add("Glute Bridges | Hip and glute strength");
        } else {
            exercises.add("Brisk Walking | Comfortable cardio");
            exercises.add("Bodyweight Squats | Lower-body movement");
            exercises.add("Wall Push-ups | Upper-body movement");
        }

        exercises.add("Cool-down | Gentle stretching");

        int warmup = Math.max(2, totalMinutes / 6);
        int cooldown = Math.max(2, totalMinutes / 6);
        int remaining = totalMinutes - warmup - cooldown;
        int mainCount = exercises.size() - 2;
        int each = remaining / mainCount;
        int extra = remaining % mainCount;

        StringBuilder plan = new StringBuilder();

        plan.append("1. ").append(exercises.get(0))
                .append("\nDuration: ").append(warmup)
                .append(" minutes\n\n");

        for (int i = 1; i <= mainCount; i++) {
            int minutes = each + (i <= extra ? 1 : 0);

            plan.append(i + 1).append(". ")
                    .append(exercises.get(i))
                    .append("\nDuration: ").append(minutes)
                    .append(" minutes\n");

            if (goal.equals("Muscle Building")) {
                plan.append("Suggested sets: ")
                        .append(level.equals("Beginner") ? "2" : "3")
                        .append(" | Reps: ")
                        .append(level.equals("Advanced") ? "12" : "8–10")
                        .append("\n");
            } else {
                plan.append("Keep a steady, comfortable pace.\n");
            }

            plan.append("\n");
        }

        plan.append(mainCount + 2).append(". ")
                .append(exercises.get(exercises.size() - 1))
                .append("\nDuration: ").append(cooldown)
                .append(" minutes\n");

        plan.append("\nFitness category selected by AI: ")
                .append(category);

        return plan.toString();
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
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
