package com.example.finalbuilding.activities;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.finalbuilding.R;
import com.example.finalbuilding.database.DatabaseHelper;
import com.example.finalbuilding.models.Project;
import java.util.ArrayList;
import java.util.List;

public class AddWorkerActivity extends AppCompatActivity {

    private EditText etName, etRole;
    private RadioGroup rgType;
    private CheckBox cbSafety;
    private Spinner spProject;
    private Button btnSubmit;
    private DatabaseHelper dbHelper;
    private List<Project> projectsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_worker);

        dbHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.etWorkerName);
        etRole = findViewById(R.id.etWorkerRole);
        rgType = findViewById(R.id.rgWorkerType);
        cbSafety = findViewById(R.id.cbSafety);
        spProject = findViewById(R.id.spWorkerProject);
        btnSubmit = findViewById(R.id.btnSubmitWorker);

        loadProjects();
        btnSubmit.setOnClickListener(v -> saveWorker());
    }

    private void loadProjects() {
        projectsList.clear();
        Cursor cursor = dbHelper.getAllProjects();
        List<String> projectNames = new ArrayList<>();
        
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
                projectNames.add(p.getName());
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProject.setAdapter(adapter);
    }

    private void saveWorker() {
        String name = etName.getText().toString().trim();
        String role = etRole.getText().toString().trim();
        int selectedTypeId = rgType.getCheckedRadioButtonId();
        RadioButton rbSelected = findViewById(selectedTypeId);
        String type = rbSelected != null ? rbSelected.getText().toString() : "Full-time";
        boolean isSafe = cbSafety.isChecked();

        if (name.isEmpty() || role.isEmpty() || projectsList.isEmpty()) {
            Toast.makeText(this, "Please fill all fields and select a project", Toast.LENGTH_SHORT).show();
            return;
        }

        int projectIndex = spProject.getSelectedItemPosition();
        int projectId = projectsList.get(projectIndex).getId();

        long id = dbHelper.insertWorker(name, role, type, isSafe, projectId);

        if (id > 0) {
            Toast.makeText(this, "Worker registered successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving worker", Toast.LENGTH_SHORT).show();
        }
    }
}
