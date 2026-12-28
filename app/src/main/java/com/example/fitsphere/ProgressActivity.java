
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
import android.os.SystemClock;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProgressActivity extends AppCompatActivity
        implements SensorEventListener {

    private static final int PERMISSION_REQUEST = 100;

    TextView tvSteps, tvCalories, tvWorkouts, tvGoal;

    SensorManager sensorManager;
    Sensor stepDetector, stepCounter, accelerometer;

    SharedPreferences preferences;

    int dailySteps = 0;
    int activeMode = 0;

    float baseline = -1;

    float gravityX, gravityY, gravityZ;
    boolean gravityInitialized = false;

    long lastStepTime = 0;

    final float STEP_THRESHOLD = 1.2f;
    final long STEP_DELAY = 350;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        tvSteps = findViewById(R.id.tvSteps);
        tvCalories = findViewById(R.id.tvCalories);
        tvWorkouts = findViewById(R.id.tvWorkouts);
        tvGoal = findViewById(R.id.tvGoal);

        preferences = getSharedPreferences(
                "FitSphereSteps",
                Context.MODE_PRIVATE
        );

        loadDailyData();

        tvWorkouts.setText("0 Workouts");
        tvGoal.setText("10,000 Steps");

        updateDisplay();

        sensorManager = (SensorManager)
                getSystemService(Context.SENSOR_SERVICE);

        stepDetector = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_DETECTOR
        );

        stepCounter = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_COUNTER
        );

        accelerometer = sensorManager.getDefaultSensor(
                Sensor.TYPE_ACCELEROMETER
        );

        checkPermissionAndStart();
    }

    private void loadDailyData() {

        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        String savedDate = preferences.getString("date", "");

        if (!today.equals(savedDate)) {

            preferences.edit()
                    .putString("date", today)
                    .putInt("dailySteps", 0)
                    .putInt("estimatedSteps", 0)
                    .putFloat("baseline", -1)
                    .apply();
        }

        dailySteps = preferences.getInt("dailySteps", 0);

        baseline = preferences.getFloat("baseline", -1);
    }

    private void checkPermissionAndStart() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                checkSelfPermission(
                        Manifest.permission.ACTIVITY_RECOGNITION
                ) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{
                            Manifest.permission.ACTIVITY_RECOGNITION
                    },
                    PERMISSION_REQUEST
            );

        } else {
            startStepTracking();
        }
    }

    private void startStepTracking() {

        // First priority: Step Detector
        if (stepDetector != null) {

            boolean registered = sensorManager.registerListener(
                    this,
                    stepDetector,
                    SensorManager.SENSOR_DELAY_NORMAL
            );

            if (registered) {
                activeMode = 1;
                return;
            }
        }

        // Second priority: Step Counter
        if (stepCounter != null) {

            boolean registered = sensorManager.registerListener(
                    this,
                    stepCounter,
                    SensorManager.SENSOR_DELAY_NORMAL
            );

            if (registered) {
                activeMode = 2;
                return;
            }
        }

        // Third priority: Accelerometer
        if (accelerometer != null) {

            activeMode = 3;
            gravityInitialized = false;
            lastStepTime = 0;

            boolean registered = sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME
            );

            if (!registered) {
                activeMode = 0;
                tvSteps.setText("Unable to start sensor");
            }

        } else {
            activeMode = 0;
            tvSteps.setText("No suitable sensor available");
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        // Step Detector: One event means one detected step
        if (activeMode == 1 &&
                event.sensor.getType() == Sensor.TYPE_STEP_DETECTOR) {

            dailySteps++;

            saveAndUpdate();
        }

        // Step Counter: Total steps since device boot
        else if (activeMode == 2 &&
                event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {

            float totalSteps = event.values[0];

            if (baseline < 0 || totalSteps < baseline) {

                baseline = totalSteps - dailySteps;

                preferences.edit()
                        .putFloat("baseline", baseline)
                        .apply();
            }

            int newSteps = Math.max(
                    0,
                    (int) (totalSteps - baseline)
            );

            dailySteps = Math.max(dailySteps, newSteps);

            saveAndUpdate();
        }

        // Accelerometer fallback
        else if (activeMode == 3 &&
                event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {

            detectSteps(event);
        }
    }

    private void detectSteps(SensorEvent event) {

        final float alpha = 0.8f;

        if (!gravityInitialized) {

            gravityX = event.values[0];
            gravityY = event.values[1];
            gravityZ = event.values[2];

            gravityInitialized = true;
            return;
        }

        gravityX = alpha * gravityX +
                (1 - alpha) * event.values[0];

        gravityY = alpha * gravityY +
                (1 - alpha) * event.values[1];

        gravityZ = alpha * gravityZ +
                (1 - alpha) * event.values[2];

        float x = event.values[0] - gravityX;
        float y = event.values[1] - gravityY;
        float z = event.values[2] - gravityZ;

        float magnitude = (float) Math.sqrt(
                x * x + y * y + z * z
        );

        long currentTime = SystemClock.elapsedRealtime();

        if (magnitude > STEP_THRESHOLD &&
                currentTime - lastStepTime > STEP_DELAY) {

            dailySteps++;
            lastStepTime = currentTime;

            saveAndUpdate();
        }
    }

    private void saveAndUpdate() {

        preferences.edit()
                .putInt("dailySteps", dailySteps)
                .putInt("estimatedSteps", dailySteps)
                .apply();

        updateDisplay();
    }

    private void updateDisplay() {

        // Display steps
        tvSteps.setText(dailySteps + " Steps");

        // Estimated calories
        double calories = dailySteps * 0.04;

        tvCalories.setText(
                String.format(
                        Locale.getDefault(),
                        "%.1f kcal",
                        calories
                )
        );
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No action required
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sensorManager != null &&
                activeMode == 0 &&
                (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                        checkSelfPermission(
                                Manifest.permission.ACTIVITY_RECOGNITION
                        ) == PackageManager.PERMISSION_GRANTED)) {

            startStepTracking();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }

        activeMode = 0;
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == PERMISSION_REQUEST &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startStepTracking();

        } else {
            tvSteps.setText("Activity permission required");
        }
    }
}
