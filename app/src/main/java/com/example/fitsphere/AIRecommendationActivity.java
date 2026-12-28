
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

import org.json.JSONArray;
import org.json.JSONObject;

import org.tensorflow.lite.Interpreter;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Locale;

public class AIRecommendationActivity extends AppCompatActivity {

    private Spinner spinnerGoal, spinnerLevel;
    private EditText etSteps, etAge, etWeight, etHeight, etDuration;
    private Button btnGetRecommendation;
    private TextView tvRecommendation;

    private Interpreter tflite;

    private JSONArray inputFeatures;
    private JSONArray scalerMean;
    private JSONArray scalerScale;
    private JSONObject planMapping;

    private SharedPreferences progressPreferences;

    private final String[] goals = {
            "General Fitness",
            "Muscle Building",
            "Weight Loss"
    };

    private final String[] levels = {
            "Advanced",
            "Beginner",
            "Intermediate"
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

        btnGetRecommendation =
                findViewById(R.id.btnGetRecommendation);

        tvRecommendation =
                findViewById(R.id.tvRecommendation);

        progressPreferences = getSharedPreferences(
                "FitSphereProgress",
                MODE_PRIVATE
        );

        setupSpinners();
        loadModel();

        btnGetRecommendation.setOnClickListener(
                v -> generatePlan()
        );
    }

    private void setupSpinners() {

        spinnerGoal.setAdapter(createAdapter(goals));
        spinnerLevel.setAdapter(createAdapter(levels));
    }

    private ArrayAdapter<String> createAdapter(String[] items) {

        return new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                items
        ) {

            @Override
            public View getView(
                    int position,
                    View convertView,
                    ViewGroup parent
            ) {

                TextView view = (TextView) super.getView(
                        position, convertView, parent
                );

                view.setTextColor(Color.WHITE);
                return view;
            }

            @Override
            public View getDropDownView(
                    int position,
                    View convertView,
                    ViewGroup parent
            ) {

                TextView view = (TextView) super.getDropDownView(
                        position, convertView, parent
                );

                view.setTextColor(Color.WHITE);
                view.setBackgroundColor(Color.rgb(32, 42, 66));

                return view;
            }
        };
    }

    // Load TFLite model and metadata.
    private void loadModel() {

        try {

            byte[] modelBytes =
                    readAsset("fitsphere_model.tflite");

            ByteBuffer modelBuffer =
                    ByteBuffer.allocateDirect(modelBytes.length);

            modelBuffer.order(ByteOrder.nativeOrder());
            modelBuffer.put(modelBytes);
            modelBuffer.rewind();

            Interpreter.Options options =
                    new Interpreter.Options();

            options.setNumThreads(2);

            tflite = new Interpreter(modelBuffer, options);

            String metadataText = new String(
                    readAsset("fitsphere_metadata.json"),
                    java.nio.charset.StandardCharsets.UTF_8
            );

            JSONObject metadata =
                    new JSONObject(metadataText);

            inputFeatures =
                    metadata.getJSONArray("input_features");

            scalerMean =
                    metadata.getJSONArray("scaler_mean");

            scalerScale =
                    metadata.getJSONArray("scaler_scale");

            planMapping =
                    metadata.getJSONObject("plan_mapping");

            if (inputFeatures.length() != 14
                    || planMapping.length() != 54) {

                throw new IllegalStateException(
                        "Model metadata does not match expected dimensions."
                );
            }

            tvRecommendation.setText(
                    "TensorFlow Lite AI Model Loaded Successfully!\n\n"
                            + "Input Features: 14\n"
                            + "Workout Classes: 54\n"
                            + "Model: FitSphere Neural Network"
            );

            Toast.makeText(
                    this,
                    "New FitSphere AI Loaded Successfully",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            tvRecommendation.setText(
                    "AI MODEL ERROR\n\n" + e.getMessage()
            );

            btnGetRecommendation.setEnabled(false);
        }
    }

    private byte[] readAsset(String fileName) throws Exception {

        try (
                InputStream input = getAssets().open(fileName);
                ByteArrayOutputStream buffer =
                        new ByteArrayOutputStream()
        ) {

            byte[] data = new byte[4096];
            int count;

            while ((count = input.read(data)) != -1) {
                buffer.write(data, 0, count);
            }

            return buffer.toByteArray();
        }
    }

    // Dataset age groups.
    private String getAgeGroup(int age) {

        if (age >= 18 && age <= 30) {
            return "Young";
        }

        if (age >= 31 && age <= 45) {
            return "Adult";
        }

        if (age >= 46 && age <= 60) {
            return "Older";
        }

        throw new IllegalArgumentException(
                "Age must be between 18 and 60."
        );
    }

    // Prepare the exact 14 features in metadata order.
    private float[] prepareFeatures(
            String goal,
            String level,
            String ageGroup,
            int age,
            float weight,
            float height,
            int steps,
            int duration
    ) throws Exception {

        float[] features = new float[14];

        for (int i = 0; i < inputFeatures.length(); i++) {

            String featureName =
                    inputFeatures.getString(i);

            float value = 0f;

            switch (featureName) {

                case "Age":
                    value = age;
                    break;

                case "Weight":
                    value = weight;
                    break;

                case "Height":
                    value = height;
                    break;

                case "Daily_Steps":
                    value = steps;
                    break;

                case "Duration":
                    value = duration;
                    break;

                default:

                    if (featureName.startsWith("Goal_")) {

                        value = featureName
                                .substring(5)
                                .equals(goal) ? 1f : 0f;

                    } else if (featureName.startsWith("Level_")) {

                        value = featureName
                                .substring(6)
                                .equals(level) ? 1f : 0f;

                    } else if (featureName.startsWith("Age_Group_")) {

                        value = featureName
                                .substring(10)
                                .equals(ageGroup) ? 1f : 0f;
                    }
                    break;
            }

            float mean = (float) scalerMean.getDouble(i);
            float scale = (float) scalerScale.getDouble(i);

            features[i] = (value - mean) / scale;
        }

        return features;
    }

    private void generatePlan() {

        if (tflite == null) {
            showError("AI model is not loaded.");
            return;
        }

        try {

            String goal =
                    spinnerGoal.getSelectedItem().toString();

            String level =
                    spinnerLevel.getSelectedItem().toString();

            if (etSteps.getText().toString().trim().isEmpty()
                    || etAge.getText().toString().trim().isEmpty()
                    || etWeight.getText().toString().trim().isEmpty()
                    || etHeight.getText().toString().trim().isEmpty()
                    || etDuration.getText().toString().trim().isEmpty()) {

                showError("Please fill all fields.");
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

            String ageGroup = getAgeGroup(age);

            if (steps < 1000 || steps > 15000
                    || weight < 45 || weight > 100
                    || height < 150 || height > 190
                    || duration < 15 || duration > 45
                    || (ageGroup.equals("Older") && duration > 30)) {

                showError(
                        "Use the supported training ranges:\n"
                                + "Steps: 1000-15000\n"
                                + "Weight: 45-100 kg\n"
                                + "Height: 150-190 cm\n"
                                + "Duration: 15-45 minutes\n"
                                + "Older group: maximum 30 minutes."
                );

                return;
            }

            // Prepare normalized input.
            float[] features = prepareFeatures(
                    goal,
                    level,
                    ageGroup,
                    age,
                    weight,
                    height,
                    steps,
                    duration
            );

            float[][] input = new float[1][14];
            input[0] = features;

            float[][] output =
                    new float[1][planMapping.length()];

            // Run TensorFlow Lite prediction.
            tflite.run(input, output);

            // Find highest probability class.
            int predictedClass = 0;
            float highestProbability = output[0][0];

            for (int i = 1; i < output[0].length; i++) {

                if (output[0][i] > highestProbability) {

                    highestProbability = output[0][i];
                    predictedClass = i;
                }
            }

            // Read predicted workout from JSON.
            JSONObject selectedPlan =
                    planMapping.getJSONObject(
                            String.valueOf(predictedClass)
                    );

            String planId =
                    selectedPlan.getString("Plan_ID");

            String exercises =
                    selectedPlan.getString("Exercises");

            int previousSteps = progressPreferences.getInt(
                    "previous_steps",
                    steps
            );

            String progressStatus;

            if (steps > previousSteps) {
                progressStatus = "Your recorded steps have increased.";
            } else if (steps < previousSteps) {
                progressStatus = "Your recorded steps have decreased.";
            } else {
                progressStatus = "Your recorded steps are unchanged.";
            }

            String workoutPlan = buildWorkoutPlan(
                    exercises,
                    duration
            );

            String resultText =
                    "YOUR FITNESS JOURNEY STARTS HERE\n\n"
                            + "AI PREDICTION\n"
                            + planId.replace("_", " ")
                            + "\n\nAGE GROUP ANALYSIS\n"
                            + "Age: " + age
                            + "\nAge Group: " + ageGroup
                            + "\n\nFITNESS PROFILE\n"
                            + "Goal: " + goal
                            + "\nLevel: " + level
                            + "\nDaily Steps: " + steps
                            + "\nWeight: " + weight + " kg"
                            + "\nHeight: " + height + " cm"
                            + "\n\nPROGRESS ANALYSIS\n"
                            + progressStatus
                            + "\n\nPERSONALIZED WORKOUT PLAN\n"
                            + "Total Duration: " + duration + " minutes\n\n"
                            + workoutPlan
                            + "\n\nFollow a comfortable pace. "
                            + "Stop if you feel pain, dizziness "
                            + "or unusual discomfort.";

            tvRecommendation.setText(resultText);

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

    // Display exercises selected by the trained model.
    private String buildWorkoutPlan(
            String exercises,
            int totalMinutes
    ) {

        StringBuilder plan = new StringBuilder();

        String[] exerciseList = exercises.split(",");

        int warmup = Math.max(2, totalMinutes / 6);
        int cooldown = Math.max(2, totalMinutes / 6);

        int remaining = totalMinutes - warmup - cooldown;

        int each = remaining / exerciseList.length;
        int extra = remaining % exerciseList.length;

        plan.append("1. Warm-up\n");
        plan.append("Gentle marching and arm circles\n");
        plan.append("Duration: ")
                .append(warmup)
                .append(" minutes\n\n");

        for (int i = 0; i < exerciseList.length; i++) {

            int minutes = each + (i < extra ? 1 : 0);

            plan.append(i + 2)
                    .append(". ")
                    .append(exerciseList[i].trim())
                    .append("\nDuration: ")
                    .append(minutes)
                    .append(" minutes\n\n");
        }

        plan.append("Cool-down\n");
        plan.append("Gentle stretching and breathing\n");
        plan.append("Duration: ")
                .append(cooldown)
                .append(" minutes");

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

        if (tflite != null) {
            tflite.close();
            tflite = null;
        }

        super.onDestroy();
    }
}
