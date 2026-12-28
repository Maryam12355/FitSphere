
package com.example.fitsphere;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProgressActivity extends AppCompatActivity
        implements SensorEventListener {

    private TextView tvSteps, tvCalories, tvWorkouts, tvGoal;

    private SensorManager sensorManager;
    private Sensor accelerometer, stepDetector, stepCounter;

    private int dailySteps = 0;
    private int activeMode = 0;

    private float baseline = -1;

    private float gravityX = 0;
    private float gravityY = 0;
    private float gravityZ = 0;

    private float filteredMagnitude = 0;

    private boolean gravityInitialized = false;
    private boolean aboveThreshold = false;

    private long lastStepTime = 0;

    private static final float STEP_THRESHOLD = 1.1f;
    private static final float RESET_THRESHOLD = 0.65f;
    private static final long STEP_DELAY = 300;

    private static final int PERMISSION_REQUEST_CODE = 100;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        tvSteps = findViewById(R.id.tvSteps);
        tvCalories = findViewById(R.id.tvCalories);
        tvWorkouts = findViewById(R.id.tvWorkouts);
        tvGoal = findViewById(R.id.tvGoal);

        sensorManager = (SensorManager)
                getSystemService(Context.SENSOR_SERVICE);

        preferences = getSharedPreferences(
                "FitSphereSteps",
                MODE_PRIVATE
        );

        accelerometer = sensorManager.getDefaultSensor(
                Sensor.TYPE_ACCELEROMETER
        );

        stepDetector = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_DETECTOR
        );

        stepCounter = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_COUNTER
        );

        loadDailyData();
        updateDisplay();

        checkPermissionAndStart();
    }

    private void loadDailyData() {

        String today = new SimpleDateFormat(
                "yyyyMMdd",
                Locale.getDefault()
        ).format(new Date());

        String savedDate = preferences.getString("date", "");

        if (!today.equals(savedDate)) {

            dailySteps = 0;
            baseline = -1;

            preferences.edit()
                    .putString("date", today)
                    .putInt("dailySteps", 0)
                    .putInt("estimatedSteps", 0)
                    .putFloat("baseline", -1)
                    .apply();

        } else {

            dailySteps = preferences.getInt("dailySteps", 0);
            baseline = preferences.getFloat("baseline", -1);
        }
    }

    private void checkPermissionAndStart() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.ACTIVITY_RECOGNITION
                        },
                        PERMISSION_REQUEST_CODE
                );

                return;
            }
        }

        startStepTracking();
    }

    private void startStepTracking() {

        sensorManager.unregisterListener(this);
        activeMode = 0;

        // First priority: Accelerometer

        if (accelerometer != null) {

            boolean registered = sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME
            );

            if (registered) {

                activeMode = 3;

                gravityInitialized = false;
                aboveThreshold = false;
                filteredMagnitude = 0;

                Toast.makeText(
                        this,
                        "Accelerometer Active - Tracking Started",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }
        }

        // Second priority: Step Detector

        if (stepDetector != null) {

            boolean registered = sensorManager.registerListener(
                    this,
                    stepDetector,
                    SensorManager.SENSOR_DELAY_FASTEST,
                    0
            );

            if (registered) {

                activeMode = 1;

                Toast.makeText(
                        this,
                        "Step Detector Active",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }
        }

        // Third priority: Step Counter

        if (stepCounter != null) {

            boolean registered = sensorManager.registerListener(
                    this,
                    stepCounter,
                    SensorManager.SENSOR_DELAY_FASTEST,
                    0
            );

            if (registered) {

                activeMode = 2;

                Toast.makeText(
                        this,
                        "Step Counter Active",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }
        }

        Toast.makeText(
                this,
                "No Step Sensor Available",
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER
                && activeMode == 3) {

            detectSteps(event.values);

        } else if (event.sensor.getType() == Sensor.TYPE_STEP_DETECTOR
                && activeMode == 1) {

            dailySteps++;
            saveAndUpdate();

        } else if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER
                && activeMode == 2) {

            float totalSteps = event.values[0];

            if (baseline < 0 || totalSteps < baseline) {

                baseline = totalSteps - dailySteps;

                preferences.edit()
                        .putFloat("baseline", baseline)
                        .apply();
            }

            int newSteps = Math.max(
                    0,
                    Math.round(totalSteps - baseline)
            );

            if (newSteps > dailySteps) {

                dailySteps = newSteps;
                saveAndUpdate();
            }
        }
    }

    private void detectSteps(float[] values) {

        float alpha = 0.8f;

        if (!gravityInitialized) {

            gravityX = values[0];
            gravityY = values[1];
            gravityZ = values[2];

            gravityInitialized = true;
            return;
        }

        gravityX = alpha * gravityX
                + (1 - alpha) * values[0];

        gravityY = alpha * gravityY
                + (1 - alpha) * values[1];

        gravityZ = alpha * gravityZ
                + (1 - alpha) * values[2];

        float linearX = values[0] - gravityX;
        float linearY = values[1] - gravityY;
        float linearZ = values[2] - gravityZ;

        float magnitude = (float) Math.sqrt(
                linearX * linearX
                        + linearY * linearY
                        + linearZ * linearZ
        );

        filteredMagnitude = 0.7f * filteredMagnitude
                + 0.3f * magnitude;

        long currentTime = System.currentTimeMillis();

        if (filteredMagnitude > STEP_THRESHOLD
                && !aboveThreshold) {

            aboveThreshold = true;

            if (currentTime - lastStepTime >= STEP_DELAY) {

                dailySteps++;
                lastStepTime = currentTime;

                saveAndUpdate();
            }
        }

        if (filteredMagnitude < RESET_THRESHOLD) {
            aboveThreshold = false;
        }
    }

    private void saveAndUpdate() {

        preferences.edit()
                .putInt("dailySteps", dailySteps)
                .putInt("estimatedSteps", dailySteps)
                .putFloat("baseline", baseline)
                .apply();

        updateDisplay();
    }

    private void updateDisplay() {

        tvSteps.setText(dailySteps + " Steps");

        float calories = dailySteps * 0.04f;

        tvCalories.setText(
                String.format(
                        Locale.getDefault(),
                        "%.1f Calories",
                        calories
                )
        );

        tvWorkouts.setText("0 Workouts");

        if (dailySteps >= 10000) {
            tvGoal.setText("Goal Completed!");
        } else {
            tvGoal.setText("10,000 Steps");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                || ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED) {

            startStepTracking();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        sensorManager.unregisterListener(this);
        activeMode = 0;
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == PERMISSION_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startStepTracking();
        }
    }
}
