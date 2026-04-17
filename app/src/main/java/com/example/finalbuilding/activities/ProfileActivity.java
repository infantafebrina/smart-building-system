package com.example.finalbuilding.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.finalbuilding.R;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvRole;
    private EditText etName;
    private Switch swTheme;
    private Button btnSave;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_settings);

        prefs = getSharedPreferences("BuildSmartPrefs", MODE_PRIVATE);

        initViews();
        loadSettings();
    }

    private void initViews() {
        tvName = findViewById(R.id.tvProfileName);
        etName = findViewById(R.id.etUpdateName);
        swTheme = findViewById(R.id.swDarkMode);
        btnSave = findViewById(R.id.btnSaveSettings);

        btnSave.setOnClickListener(v -> saveSettings());
    }

    private void loadSettings() {
        String name = prefs.getString("user_name", "John Doe");
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);

        tvName.setText(name);
        etName.setText(name);
        swTheme.setChecked(isDarkMode);
    }

    private void saveSettings() {
        String newName = etName.getText().toString();
        boolean isDarkMode = swTheme.isChecked();

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user_name", newName);
        editor.putBoolean("dark_mode", isDarkMode);
        editor.apply();

        tvName.setText(newName);
        
        // Apply theme change
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        Toast.makeText(this, "Settings Saved!", Toast.LENGTH_SHORT).show();
    }
}
