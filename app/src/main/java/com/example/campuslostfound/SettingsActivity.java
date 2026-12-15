package com.example.campuslostfound;

import android.os.Bundle;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Switch themeSwitch = findViewById(R.id.themeSwitch);

        themeSwitch.setChecked(ThemeManager.isDarkMode(this));

        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ThemeManager.toggleTheme(this);
        });
    }
}
