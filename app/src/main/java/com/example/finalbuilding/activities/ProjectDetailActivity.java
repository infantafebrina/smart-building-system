package com.example.finalbuilding.activities;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import com.example.finalbuilding.adapters.MediaAdapter;
import com.example.finalbuilding.database.DatabaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class ProjectDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int projectId;
    private RecyclerView rvMedia;
    private MediaAdapter mediaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        dbHelper = new DatabaseHelper(this);
        projectId = getIntent().getIntExtra("PROJECT_ID", -1);

        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        FloatingActionButton fabCamera = findViewById(R.id.fabCamera);
        fabCamera.setOnClickListener(v -> {
            Intent intent = new Intent(this, CameraActivity.class);
            intent.putExtra("PROJECT_ID", projectId);
            startActivity(intent);
        });

        loadProjectData();
    }

    private void loadProjectData() {
        Cursor cursor = dbHelper.getProjectById(projectId);
        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_NAME));
            String loc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_LOCATION));
            
            TextView tvName = findViewById(R.id.tvDetailName);
            TextView tvLoc = findViewById(R.id.tvDetailLocation);
            tvName.setText(name);
            tvLoc.setText(loc);
            
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(name);
            }
        }
        cursor.close();

        // Count workers
        Cursor workers = dbHelper.getWorkersByProject(projectId);
        ((TextView) findViewById(R.id.tvWorkerCount)).setText(String.valueOf(workers.getCount()));
        workers.close();

        // Count materials
        Cursor materials = dbHelper.getMaterialsByProject(projectId);
        ((TextView) findViewById(R.id.tvMaterialCount)).setText(String.valueOf(materials.getCount()));
        materials.close();
        
        setupMediaGrid();
    }

    private void setupMediaGrid() {
        rvMedia = findViewById(R.id.rvProjectMedia);
        rvMedia.setLayoutManager(new GridLayoutManager(this, 3));
        
        List<String> mediaPaths = new ArrayList<>();
        Cursor cursor = dbHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_PROJECT_MEDIA,
                new String[]{DatabaseHelper.COLUMN_PM_PATH},
                DatabaseHelper.COLUMN_PM_PROJECT_ID + "=?",
                new String[]{String.valueOf(projectId)},
                null, null, DatabaseHelper.COLUMN_PM_TIMESTAMP + " DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                mediaPaths.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();

        mediaAdapter = new MediaAdapter(mediaPaths);
        rvMedia.setAdapter(mediaAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProjectData();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
