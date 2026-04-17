package com.example.finalbuilding.activities;

import android.database.Cursor;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import com.example.finalbuilding.adapters.GalleryAdapter;
import com.example.finalbuilding.database.DatabaseHelper;
import java.util.ArrayList;
import java.util.List;

public class MultimediaActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvGallery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multimedia);

        dbHelper = new DatabaseHelper(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Project Gallery");
        }

        rvGallery = findViewById(R.id.rvGallery);
        rvGallery.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGallery();
    }

    private void loadGallery() {
        List<GalleryAdapter.GalleryItem> items = new ArrayList<>();
        Cursor cursor = dbHelper.getAllMediaWithProjectInfo();
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String path = cursor.getString(0);
                String timestamp = cursor.getString(1);
                String projectName = cursor.getString(2);
                items.add(new GalleryAdapter.GalleryItem(path, projectName, timestamp));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        GalleryAdapter adapter = new GalleryAdapter(items);
        rvGallery.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
