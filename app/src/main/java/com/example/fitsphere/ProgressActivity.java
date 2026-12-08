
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
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProgressActivity extends AppCompatActivity
        implements SensorEventListener {

    private static final String TAG = "FitSphereSensor";
    private static final int PERMISSION_REQUEST = 100;

    TextView tvSteps, tvCalories, tvWorkouts, tvGoal;

    SensorManager sensorManager;
    Sensor stepSensor, detectorSensor, accelerometer;

    SharedPreferences preferences;

    Handler handler = new Handler(Looper.getMainLooper());

    boolean listenerRegistered = false;
    boolean receivedDedicatedEvent = false;

    // 1 = Step Counter
    // 2 = Step Detector
    // 3 = Accelerometer
    int activeMode = 0;

    float baseline = -1;
    int estimatedSteps = 0;

    float gravityX, gravityY, gravityZ;
    boolean gravityInitialized = false;

    long lastStepTime = 0;

    final float STEP_THRESHOLD = 1.0f;
    final long STEP_DELAY = 400;

    Runnable fallbackRunnable = () -> {
        if (!receivedDedicatedEvent && activeMode == 1) {
            Log.d(TAG, "No Step Counter event. Trying fallback.");
            startStepDetector();
        }
    };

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

        tvCalories.setText("0 kcal");
        tvWorkouts.setText("0 Workouts");
        tvGoal.setText("10,000 Steps");

        updateSteps(preferences.getInt("dailySteps", estimatedSteps));

        sensorManager = (SensorManager)
                getSystemService(Context.SENSOR_SERVICE);

        stepSensor = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_COUNTER
        );

        detectorSensor = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_DETECTOR
        );

        accelerometer = sensorManager.getDefaultSensor(
                Sensor.TYPE_ACCELEROMETER
        );

        Log.d(TAG, "Step Counter available: " + (stepSensor != null));
        Log.d(TAG, "Step Detector available: " + (detectorSensor != null));
        Log.d(TAG, "Accelerometer available: " + (accelerometer != null));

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
                    .putFloat("baseline", -1)
                    .putInt("estimatedSteps", 0)
                    .putInt("dailySteps", 0)
                    .apply();
        }

        baseline = preferences.getFloat("baseline", -1);

        estimatedSteps = preferences.getInt(
                "estimatedSteps",
                0
        );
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

        if (listenerRegistered) {
            return;
        }

        receivedDedicatedEvent = false;

        if (stepSensor != null) {

            activeMode = 1;

            listenerRegistered = sensorManager.registerListener(
                    this,
                    stepSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
            );

            Log.d(TAG, "Step Counter registration: " + listenerRegistered);

            if (listenerRegistered) {

                updateSteps(
                        preferences.getInt("dailySteps", estimatedSteps)
                );

                handler.removeCallbacks(fallbackRunnable);
                handler.postDelayed(fallbackRunnable, 8000);

                return;
            }
        }

        startStepDetector();
    }

    private void startStepDetector() {

        handler.removeCallbacks(fallbackRunnable);

        if (listenerRegistered) {
            sensorManager.unregisterListener(this);
            listenerRegistered = false;
        }

        if (detectorSensor != null) {

            activeMode = 2;

            listenerRegistered = sensorManager.registerListener(
                    this,
                    detectorSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
            );

            Log.d(TAG, "Step Detector registration: " + listenerRegistered);

            if (listenerRegistered) {
                updateSteps(estimatedSteps);
                return;
            }
        }

        startAccelerometer();
    }

    private void startAccelerometer() {

        if (listenerRegistered) {
            sensorManager.unregisterListener(this);
            listenerRegistered = false;
        }

        if (accelerometer == null) {
            activeMode = 0;
            tvSteps.setText("No suitable sensor available");
            Log.e(TAG, "No suitable sensor available");
            return;
        }

        activeMode = 3;

        gravityInitialized = false;
        lastStepTime = 0;

        listenerRegistered = sensorManager.registerListener(
                this,
                accelerometer,
                SensorManager.SENSOR_DELAY_GAME
        );

        Log.d(TAG, "Accelerometer registration: " + listenerRegistered);

        if (listenerRegistered) {
            updateSteps(estimatedSteps);
        } else {
            tvSteps.setText("Unable to start sensor");
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (activeMode == 1 &&
                event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {

            receivedDedicatedEvent = true;
            handler.removeCallbacks(fallbackRunnable);

            float totalSteps = event.values[0];

            Log.d(TAG, "STEP COUNTER READING: " + totalSteps);

            if (baseline < 0 || totalSteps < baseline) {

                baseline = totalSteps;

                preferences.edit()
                        .putFloat("baseline", baseline)
                        .apply();
            }

            int dailySteps = Math.max(
                    0,
                    (int) (totalSteps - baseline)
            );

            updateSteps(dailySteps);

            Log.d(TAG, "Today's steps: " + dailySteps);
        }

        else if (activeMode == 2 &&
                event.sensor.getType() == Sensor.TYPE_STEP_DETECTOR) {

            estimatedSteps++;

            saveEstimatedSteps();
            updateSteps(estimatedSteps);

            Log.d(TAG, "STEP DETECTED: " + estimatedSteps);
        }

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

            estimatedSteps++;
            lastStepTime = currentTime;

            saveEstimatedSteps();
            updateSteps(estimatedSteps);

            Log.d(TAG, "ACCELEROMETER STEP: " + estimatedSteps);
        }
    }

    private void saveEstimatedSteps() {

        preferences.edit()
                .putInt("estimatedSteps", estimatedSteps)
                .putInt("dailySteps", estimatedSteps)
                .apply();
    }

    private void updateSteps(int steps) {

        tvSteps.setText(steps + " Steps");

        preferences.edit()
                .putInt("dailySteps", steps)
                .apply();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No action required.
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sensorManager != null &&
                !listenerRegistered &&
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

        handler.removeCallbacks(fallbackRunnable);

        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
            listenerRegistered = false;
        }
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
            Log.e(TAG, "Activity recognition permission denied");
        }
    }
}
