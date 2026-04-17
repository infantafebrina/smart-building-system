package com.example.finalbuilding.activities;

import android.Manifest;
import android.app.DownloadManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.VideoView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import com.example.finalbuilding.adapters.DashboardAdapter;
import com.example.finalbuilding.adapters.ProjectAdapter;
import com.example.finalbuilding.database.DatabaseHelper;
import com.example.finalbuilding.models.DashboardItem;
import com.example.finalbuilding.models.Project;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_PICK_HEADER_IMAGE = 201;
    private static final int REQUEST_PICK_HEADER_VIDEO = 202;
    private static final String CONSTRUCTION_IMAGE_URL =
            "https://images.pexels.com/photos/1216589/pexels-photo-1216589.jpeg";
    private static final String CONSTRUCTION_VIDEO_URL =
            "https://videos.pexels.com/video-files/3195394/3195394-sd_640_360_25fps.mp4";

    private VideoView videoView;
    private ImageView headerImageView;
    private RecyclerView rvDashboard, rvProjects;
    private DashboardAdapter dashboardAdapter;
    private ProjectAdapter projectAdapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if(getSupportActionBar() != null) {
            getSupportActionBar().setTitle("BuildSmart");
            // Removed HomeAsUpIndicator and setDisplayHomeAsUpEnabled to remove the extra icon
        }

        checkNotificationPermission();
        initViews();
        setupProjectList();
        setupDashboard();
        setupSearch();
        
        setupHeaderImage();
    }

    private void setupHeaderImage() {
        headerImageView = findViewById(R.id.headerImageView);
        headerImageView.setVisibility(View.VISIBLE);
        headerImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        headerImageView.setPadding(0, 0, 0, 0);
        
        int resId = getResources().getIdentifier("construction_site", "drawable", getPackageName());
        if (resId != 0) {
            headerImageView.setImageResource(resId);
        } else {
            headerImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        
        if (videoView != null) {
            videoView.setVisibility(View.GONE);
        }
    }

    private void initViews() {
        videoView = findViewById(R.id.headerVideoView);
        headerImageView = findViewById(R.id.headerImageView);
        rvProjects = findViewById(R.id.rvProjects);
        rvDashboard = findViewById(R.id.dashboardRecyclerView);
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        View btnAddImage = findViewById(R.id.btnAddHeaderImage);
        View btnAddVideo = findViewById(R.id.btnAddHeaderVideo);
        View btnDownloadMedia = findViewById(R.id.btnDownloadHeaderMedia);
        
        fab.setOnClickListener(v -> showAddProjectDialog());
        btnAddImage.setOnClickListener(v -> pickHeaderImage());
        btnAddVideo.setOnClickListener(v -> pickHeaderVideo());
        btnDownloadMedia.setOnClickListener(v -> showDownloadMediaOptions());
    }

    private void pickHeaderImage() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select construction image"), REQUEST_PICK_HEADER_IMAGE);
    }

    private void pickHeaderVideo() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("video/*");
        startActivityForResult(Intent.createChooser(intent, "Select construction video"), REQUEST_PICK_HEADER_VIDEO);
    }

    private void showDownloadMediaOptions() {
        String[] options = {"Download Construction Image", "Download Construction Video"};
        new AlertDialog.Builder(this)
                .setTitle("Download Sample Media")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        downloadHeaderMedia(CONSTRUCTION_IMAGE_URL, "construction_image.jpg");
                    } else {
                        downloadHeaderMedia(CONSTRUCTION_VIDEO_URL, "construction_video.mp4");
                    }
                })
                .show();
    }

    private void downloadHeaderMedia(String url, String fileName) {
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        request.setTitle("BuildSmart Media Download");
        request.setDescription(fileName);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);

        DownloadManager downloadManager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        if (downloadManager != null) {
            downloadManager.enqueue(request);
            Toast.makeText(this, "Downloading " + fileName + " to Downloads", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Unable to start download", Toast.LENGTH_SHORT).show();
        }
    }

    private void showAddProjectDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_project, null);
        EditText etName = view.findViewById(R.id.etProjectName);
        EditText etLocation = view.findViewById(R.id.etProjectLocation);
        EditText etDesc = view.findViewById(R.id.etProjectDesc);

        new AlertDialog.Builder(this)
                .setTitle("Add New Project")
                .setView(view)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = etName.getText().toString();
                    String loc = etLocation.getText().toString();
                    String desc = etDesc.getText().toString();
                    if (!name.isEmpty()) {
                        dbHelper.insertProject(name, loc, 0, desc);
                        loadAllProjects();
                        Toast.makeText(this, "Project Added", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupProjectList() {
        rvProjects.setLayoutManager(new LinearLayoutManager(this)); 
        loadAllProjects();
    }

    private void loadAllProjects() {
        List<Project> projects = new ArrayList<>();
        Cursor cursor = dbHelper.getAllProjects();
        if (cursor.moveToFirst()) {
            do {
                projects.add(new Project(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_LOCATION)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_PROGRESS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_DESC))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        if (projectAdapter == null) {
            projectAdapter = new ProjectAdapter(projects, project -> {
                Intent intent = new Intent(this, ProjectDetailActivity.class);
                intent.putExtra("PROJECT_ID", project.getId());
                startActivity(intent);
            });
            rvProjects.setAdapter(projectAdapter);
        } else {
            projectAdapter.updateList(projects);
        }
    }

    private void setupDashboard() {
        List<DashboardItem> items = new ArrayList<>();
        items.add(new DashboardItem("Worker Management", android.R.drawable.ic_menu_my_calendar));
        items.add(new DashboardItem("Equipment Log", android.R.drawable.ic_menu_preferences));
        items.add(new DashboardItem("Attendance", android.R.drawable.ic_menu_agenda));
        items.add(new DashboardItem("Material Tracking", android.R.drawable.ic_menu_manage));
        items.add(new DashboardItem("Project Gallery", android.R.drawable.ic_menu_gallery));
        items.add(new DashboardItem("Site Schedule", android.R.drawable.ic_menu_today));

        dashboardAdapter = new DashboardAdapter(items, item -> {
            switch (item.getTitle()) {
                case "Worker Management": startActivity(new Intent(this, AddWorkerActivity.class)); break;
                case "Equipment Log": startActivity(new Intent(this, ToolsGridActivity.class)); break;
                case "Attendance": startActivity(new Intent(this, AttendanceActivity.class)); break;
                case "Material Tracking": startActivity(new Intent(this, MaterialTrackingActivity.class)); break;
                case "Project Gallery": startActivity(new Intent(this, MultimediaActivity.class)); break;
                case "Site Schedule": startActivity(new Intent(this, ScheduleActivity.class)); break;
            }
        });

        rvDashboard.setLayoutManager(new GridLayoutManager(this, 2));
        rvDashboard.setAdapter(dashboardAdapter);
    }

    private void setupSearch() {
        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterProjects(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    loadAllProjects();
                } else {
                    filterProjects(newText);
                }
                return true;
            }
        });
    }

    private void filterProjects(String query) {
        List<Project> filteredList = new ArrayList<>();
        Cursor cursor = dbHelper.searchProjects(query);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                filteredList.add(new Project(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_LOCATION)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_PROGRESS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_P_DESC))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        if (projectAdapter != null) {
            projectAdapter.updateList(filteredList);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_home) {
            showSchedulesDialog();
            return true;
        } else if (id == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.menu_team) {
            startActivity(new Intent(this, TeamMembersActivity.class));
            return true;
        } else if (id == R.id.menu_project) {
            startActivity(new Intent(this, ProjectDescriptionActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showSchedulesDialog() {
        Cursor cursor = dbHelper.getAllSchedules();
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No visits scheduled", Toast.LENGTH_SHORT).show();
            cursor.close();
            return;
        }

        StringBuilder schedules = new StringBuilder();
        if (cursor.moveToFirst()) {
            do {
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_S_DATE));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_S_TIME));
                String purpose = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_S_PURPOSE));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_S_LOCATION));
                schedules.append("Date: ").append(date)
                         .append("\nTime: ").append(time)
                         .append("\nLocation: ").append(location)
                         .append("\nPurpose: ").append(purpose)
                         .append("\n\n");
            } while (cursor.moveToNext());
        }
        cursor.close();

        new AlertDialog.Builder(this)
                .setTitle("Saved Schedules")
                .setMessage(schedules.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllProjects();
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }

        Uri selectedUri = data.getData();
        if (requestCode == REQUEST_PICK_HEADER_IMAGE) {
            headerImageView.setImageURI(selectedUri);
            headerImageView.setVisibility(View.VISIBLE);
            videoView.stopPlayback();
            videoView.setVisibility(View.GONE);
            Toast.makeText(this, "Header image updated", Toast.LENGTH_SHORT).show();
        } else if (requestCode == REQUEST_PICK_HEADER_VIDEO) {
            videoView.setVideoURI(selectedUri);
            videoView.setOnPreparedListener(mp -> mp.setLooping(true));
            videoView.start();
            videoView.setVisibility(View.VISIBLE);
            headerImageView.setVisibility(View.GONE);
            Toast.makeText(this, "Header video updated", Toast.LENGTH_SHORT).show();
        }
    }
}
