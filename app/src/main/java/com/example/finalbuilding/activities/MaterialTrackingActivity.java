package com.example.finalbuilding.activities;

import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.finalbuilding.R;
import com.example.finalbuilding.database.DatabaseHelper;
import com.example.finalbuilding.models.Project;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MaterialTrackingActivity extends AppCompatActivity {

    private EditText etName, etQty, etCost;
    private Spinner spProject;
    private Button btnAdd;
    private TableLayout tableMaterials;
    private TextView tvGrandTotal;
    private DatabaseHelper dbHelper;
    private double grandTotal = 0;
    private List<Project> projectsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_material_tracking);

        dbHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.etMaterialName);
        etQty = findViewById(R.id.etQuantity);
        etCost = findViewById(R.id.etCost);
        spProject = findViewById(R.id.spMaterialProject);
        btnAdd = findViewById(R.id.btnAddMaterial);
        tableMaterials = findViewById(R.id.tableMaterials);
        tvGrandTotal = findViewById(R.id.tvGrandTotal);

        loadProjects();
        btnAdd.setOnClickListener(v -> saveAndAddMaterial());

        loadMaterialsFromDb();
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

    private void saveAndAddMaterial() {
        String name = etName.getText().toString().trim();
        String qtyStr = etQty.getText().toString().trim();
        String costStr = etCost.getText().toString().trim();

        if (name.isEmpty() || qtyStr.isEmpty() || costStr.isEmpty() || projectsList.isEmpty()) {
            Toast.makeText(this, "Please fill all fields and select a project", Toast.LENGTH_SHORT).show();
            return;
        }

        int qty = Integer.parseInt(qtyStr);
        double costPerUnit = Double.parseDouble(costStr);
        double totalRowCost = qty * costPerUnit;

        int projectId = projectsList.get(spProject.getSelectedItemPosition()).getId();

        long id = dbHelper.insertMaterial(name, qty, costPerUnit, projectId);

        if (id > 0) {
            addTableRow(name, qty, totalRowCost);
            updateGrandTotal(totalRowCost);
            clearInputs();
        } else {
            Toast.makeText(this, "Error saving material", Toast.LENGTH_SHORT).show();
        }
    }

    private void addTableRow(String name, int qty, double totalCost) {
        TableRow row = new TableRow(this);
        row.setPadding(8, 16, 8, 16);
        
        if (tableMaterials.getChildCount() % 2 == 0) {
            row.setBackgroundColor(getResources().getColor(R.color.background));
        }

        TextView tvMat = new TextView(this);
        tvMat.setText(name);
        tvMat.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f));
        tvMat.setTextColor(getResources().getColor(R.color.textColor));

        TextView tvQ = new TextView(this);
        tvQ.setText(String.valueOf(qty));
        tvQ.setGravity(Gravity.CENTER);
        tvQ.setPadding(16, 0, 16, 0);
        tvQ.setTextColor(getResources().getColor(R.color.textColor));

        TextView tvC = new TextView(this);
        tvC.setText(String.format(Locale.getDefault(), "$%.2f", totalCost));
        tvC.setGravity(Gravity.END);
        tvC.setTextColor(getResources().getColor(R.color.primary));
        tvC.setTypeface(null, Typeface.BOLD);

        row.addView(tvMat);
        row.addView(tvQ);
        row.addView(tvC);

        tableMaterials.addView(row);
    }

    private void loadMaterialsFromDb() {
        Cursor cursor = dbHelper.getAllMaterials();
        grandTotal = 0;
        // Clear existing rows except header
        int childCount = tableMaterials.getChildCount();
        if (childCount > 1) {
            tableMaterials.removeViews(1, childCount - 1);
        }

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_M_NAME));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_M_QTY));
                double cost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_M_COST));
                double rowTotal = qty * cost;

                addTableRow(name, qty, rowTotal);
                grandTotal += rowTotal;
            } while (cursor.moveToNext());
        }
        cursor.close();
        tvGrandTotal.setText(String.format(Locale.getDefault(), "$%.2f", grandTotal));
    }

    private void updateGrandTotal(double rowCost) {
        grandTotal += rowCost;
        tvGrandTotal.setText(String.format(Locale.getDefault(), "$%.2f", grandTotal));
    }

    private void clearInputs() {
        etName.setText("");
        etQty.setText("");
        etCost.setText("");
        etName.requestFocus();
    }
}
