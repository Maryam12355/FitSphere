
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

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProgressActivity extends AppCompatActivity
        implements SensorEventListener {

    TextView tvSteps, tvCalories, tvWorkouts, tvGoal;

    SensorManager sensorManager;
    Sensor stepSensor;

    SharedPreferences preferences;
    float baseline = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        tvSteps = findViewById(R.id.tvSteps);
        tvCalories = findViewById(R.id.tvCalories);
        tvWorkouts = findViewById(R.id.tvWorkouts);
        tvGoal = findViewById(R.id.tvGoal);

        tvCalories.setText("0 kcal");
        tvWorkouts.setText("0 Workouts");
        tvGoal.setText("10,000 Steps");

        preferences = getSharedPreferences(
                "FitSphereSteps", Context.MODE_PRIVATE);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        stepSensor = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_COUNTER);

        if (stepSensor == null) {
            tvSteps.setText("Step sensor not available");
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)
                        != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                    100
            );

        } else {
            startStepCounter();
        }
    }

    private void startStepCounter() {
        sensorManager.registerListener(
                this,
                stepSensor,
                SensorManager.SENSOR_DELAY_NORMAL
        );
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {

            float totalSteps = event.values[0];

            String today = new SimpleDateFormat(
                    "yyyy-MM-dd", Locale.getDefault()
            ).format(new Date());

            String savedDate = preferences.getString("date", "");
            float savedBaseline = preferences.getFloat("baseline", -1);

            if (!today.equals(savedDate) ||
                    savedBaseline < 0 ||
                    totalSteps < savedBaseline) {

                baseline = totalSteps;

                preferences.edit()
                        .putString("date", today)
                        .putFloat("baseline", baseline)
                        .apply();

            } else {
                baseline = savedBaseline;
            }

            int dailySteps = Math.max(
                    0, (int) (totalSteps - baseline));

            tvSteps.setText(dailySteps + " Steps");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No action required
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (stepSensor != null &&
                (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                        checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)
                                == PackageManager.PERMISSION_GRANTED)) {

            startStepCounter();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == 100 &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startStepCounter();
        } else {
            tvSteps.setText("Permission required for step counting");
        }
    }
}
