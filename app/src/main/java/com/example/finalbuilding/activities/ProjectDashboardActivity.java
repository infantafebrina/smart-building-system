package com.example.finalbuilding.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import com.example.finalbuilding.adapters.DashboardAdapter;
import com.example.finalbuilding.models.DashboardItem;
import com.example.finalbuilding.services.MonitoringService;
import java.util.ArrayList;
import java.util.List;

public class ProjectDashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvPercent;
    private DashboardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_dashboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Project Insights");
        }

        progressBar = findViewById(R.id.pbProject);
        tvPercent = findViewById(R.id.tvProgressPercent);
        recyclerView = findViewById(R.id.rvModules);

        Button btnStart = findViewById(R.id.btnStartService);
        Button btnStop = findViewById(R.id.btnStopService);

        btnStart.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(this, MonitoringService.class);
            ContextCompat.startForegroundService(this, serviceIntent);
        });

        btnStop.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(this, MonitoringService.class);
            stopService(serviceIntent);
        });

        setupModuleList();
    }

    private void setupModuleList() {
        List<DashboardItem> items = new ArrayList<>();
        items.add(new DashboardItem("Workers", android.R.drawable.ic_menu_my_calendar));
        items.add(new DashboardItem("Materials", android.R.drawable.ic_menu_manage));
        items.add(new DashboardItem("SMS Alerts", android.R.drawable.ic_menu_send));
        items.add(new DashboardItem("Site Map", android.R.drawable.ic_menu_mapmode));

        adapter = new DashboardAdapter(items, item -> {
            switch (item.getTitle()) {
                case "Workers":
                    startActivity(new Intent(this, AddWorkerActivity.class));
                    break;
                case "Materials":
                    startActivity(new Intent(this, MaterialTrackingActivity.class));
                    break;
                case "SMS Alerts":
                    startActivity(new Intent(this, SmsActivity.class));
                    break;
                case "Site Map":
                    startActivity(new Intent(this, LocationActivity.class));
                    break;
            }
        });

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(adapter);
        
        updateProgress(65);
    }

    private void updateProgress(int progress) {
        progressBar.setProgress(progress);
        tvPercent.setText(progress + "%");
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
