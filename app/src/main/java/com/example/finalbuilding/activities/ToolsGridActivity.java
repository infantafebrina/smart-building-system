package com.example.finalbuilding.activities;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import com.example.finalbuilding.adapters.EquipmentAdapter;
import com.example.finalbuilding.database.DatabaseHelper;
import com.example.finalbuilding.models.Equipment;
import com.example.finalbuilding.models.Project;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class ToolsGridActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvEquipment;
    private EquipmentAdapter adapter;
    private List<Project> projectsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tools_grid);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Equipment Log");
        }

        dbHelper = new DatabaseHelper(this);
        rvEquipment = findViewById(R.id.rvEquipment);
        rvEquipment.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fabAdd = findViewById(R.id.fabAddEquipment);
        fabAdd.setOnClickListener(v -> showAddEquipmentDialog());

        loadEquipment();
        loadProjects();
    }

    private void loadProjects() {
        projectsList.clear();
        Cursor cursor = dbHelper.getAllProjects();
        if (cursor.moveToFirst()) {
            do {
                projectsList.add(new Project(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_LOCATION)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_PROGRESS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_DESC))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    private void showAddEquipmentDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_equipment, null);
        EditText etName = view.findViewById(R.id.etEquipmentName);
        EditText etTotal = view.findViewById(R.id.etTotalCount);
        EditText etWorking = view.findViewById(R.id.etWorkingCount);
        Spinner spProject = view.findViewById(R.id.spEquipmentProject);

        List<String> projectNames = new ArrayList<>();
        for (Project p : projectsList) projectNames.add(p.getName());
        ArrayAdapter<String> pAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
        pAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProject.setAdapter(pAdapter);

        new AlertDialog.Builder(this)
                .setTitle("Add New Equipment")
                .setView(view)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = etName.getText().toString();
                    String totalStr = etTotal.getText().toString();
                    String workingStr = etWorking.getText().toString();
                    
                    if (!name.isEmpty() && !totalStr.isEmpty() && !workingStr.isEmpty() && !projectsList.isEmpty()) {
                        int total = Integer.parseInt(totalStr);
                        int working = Integer.parseInt(workingStr);
                        int projectId = projectsList.get(spProject.getSelectedItemPosition()).getId();
                        
                        dbHelper.insertEquipment(name, total, working, projectId);
                        loadEquipment();
                        Toast.makeText(this, "Equipment Added", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadEquipment() {
        List<Equipment> list = new ArrayList<>();
        Cursor cursor = dbHelper.getAllEquipment();
        
        if (cursor.moveToFirst()) {
            do {
                list.add(new Equipment(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_E_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_E_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_E_COUNT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_E_WORKING)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_E_PROJECT_ID))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new EquipmentAdapter(list, this::showEditDialog);
        rvEquipment.setAdapter(adapter);
    }

    private void showEditDialog(Equipment equipment) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_equipment, null);
        EditText etTotal = view.findViewById(R.id.etTotalCount);
        EditText etWorking = view.findViewById(R.id.etWorkingCount);
        
        etTotal.setText(String.valueOf(equipment.getTotalCount()));
        etWorking.setText(String.valueOf(equipment.getWorkingCount()));

        new AlertDialog.Builder(this)
                .setTitle("Edit " + equipment.getName())
                .setView(view)
                .setPositiveButton("Update", (dialog, which) -> {
                    int total = Integer.parseInt(etTotal.getText().toString());
                    int working = Integer.parseInt(etWorking.getText().toString());
                    if (dbHelper.updateEquipment(equipment.getId(), total, working)) {
                        loadEquipment();
                        Toast.makeText(this, "Equipment Updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
