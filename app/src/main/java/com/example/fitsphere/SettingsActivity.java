package com.example.fitsphere;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SettingsActivity extends AppCompatActivity {

    RadioGroup themeRadioGroup;
    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        themeRadioGroup = findViewById(R.id.themeRadioGroup);

        preferences = getSharedPreferences("FitSphereSettings", MODE_PRIVATE);

        int savedMode = preferences.getInt("theme_mode",
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        if (savedMode == AppCompatDelegate.MODE_NIGHT_NO) {
            themeRadioGroup.check(R.id.lightMode);
        } else if (savedMode == AppCompatDelegate.MODE_NIGHT_YES) {
            themeRadioGroup.check(R.id.darkMode);
        } else {
            themeRadioGroup.check(R.id.systemMode);
        }

        themeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {

            int mode;

            if (checkedId == R.id.lightMode) {
                mode = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (checkedId == R.id.darkMode) {
                mode = AppCompatDelegate.MODE_NIGHT_YES;
            } else {
                mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            }

            preferences.edit()
                    .putInt("theme_mode", mode)
                    .apply();

            AppCompatDelegate.setDefaultNightMode(mode);
        });
    }
}
