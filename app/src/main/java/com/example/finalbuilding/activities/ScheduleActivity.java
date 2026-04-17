package com.example.finalbuilding.activities;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.finalbuilding.R;
import com.example.finalbuilding.database.DatabaseHelper;
import com.example.finalbuilding.models.Project;
import com.example.finalbuilding.utils.AlarmReceiver;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ScheduleActivity extends AppCompatActivity {

    private Button btnPickDate, btnPickTime, btnSchedule;
    private TextView tvSelectedDateTime;
    private Spinner spProjects;
    private EditText etPurpose, etCustomLocation;
    private Calendar calendar;
    private SimpleDateFormat dateTimeFormat;
    private DatabaseHelper dbHelper;
    private List<Project> projectsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        dbHelper = new DatabaseHelper(this);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnSchedule = findViewById(R.id.btnSchedule);
        tvSelectedDateTime = findViewById(R.id.tvSelectedDateTime);
        spProjects = findViewById(R.id.spScheduleProject);
        etPurpose = findViewById(R.id.etVisitPurpose);
        etCustomLocation = findViewById(R.id.etVisitLocation);

        calendar = Calendar.getInstance();
        dateTimeFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

        loadProjects();
        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickTime.setOnClickListener(v -> showTimePicker());
        btnSchedule.setOnClickListener(v -> saveAndSchedule());
    }

    private void loadProjects() {
        Cursor cursor = dbHelper.getAllProjects();
        List<String> names = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                Project p = new Project(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_LOCATION)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_PROGRESS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_DESC))
                );
                projectsList.add(p);
                names.add(p.getName() + " (" + p.getLocation() + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProjects.setAdapter(adapter);
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            updateLabel();
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
    }

    private void updateLabel() {
        tvSelectedDateTime.setText("Scheduled for: " + dateTimeFormat.format(calendar.getTime()));
    }

    private void saveAndSchedule() {
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this, "Please select a future time", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (projectsList.isEmpty()) {
            Toast.makeText(this, "No projects available", Toast.LENGTH_SHORT).show();
            return;
        }

        Project selectedProject = projectsList.get(spProjects.getSelectedItemPosition());
        int projectId = selectedProject.getId();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.getTime());
        String purpose = etPurpose.getText().toString();
        String location = etCustomLocation.getText().toString();
        
        if (location.isEmpty()) {
            location = selectedProject.getLocation();
        }

        dbHelper.insertSchedule(projectId, date, time, purpose, location);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("title", "Site Visit: " + selectedProject.getName());
        intent.putExtra("message", "Location: " + location + "\nPurpose: " + purpose);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, (int)System.currentTimeMillis(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            Toast.makeText(this, "Scheduled for " + location, Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
