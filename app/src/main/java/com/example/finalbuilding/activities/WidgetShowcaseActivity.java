package com.example.finalbuilding.activities;

import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import com.example.finalbuilding.adapters.DashboardAdapter;
import com.example.finalbuilding.models.DashboardItem;
import java.util.ArrayList;
import java.util.List;

public class WidgetShowcaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_widget_showcase);

        setupSpinner();
        setupListView();
        setupGridView();
        setupRecyclerView();
        setupWebView();
        
        findViewById(R.id.sampleButton).setOnClickListener(v -> 
            Toast.makeText(this, "Button Clicked!", Toast.LENGTH_SHORT).show());
    }

    private void setupSpinner() {
        Spinner spinner = findViewById(R.id.sampleSpinner);
        String[] items = {"Cement", "Bricks", "Steel", "Wood"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void setupListView() {
        ListView listView = findViewById(R.id.sampleListView);
        String[] items = {"Worker 1", "Worker 2", "Worker 3", "Worker 4", "Worker 5"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        listView.setAdapter(adapter);
    }

    private void setupGridView() {
        GridView gridView = findViewById(R.id.sampleGridView);
        String[] items = {"A", "B", "C", "D", "E", "F", "G", "H", "I"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        gridView.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        RecyclerView rv = findViewById(R.id.sampleRecyclerView);
        List<DashboardItem> items = new ArrayList<>();
        items.add(new DashboardItem("Recycler Item 1", android.R.drawable.ic_menu_gallery));
        items.add(new DashboardItem("Recycler Item 2", android.R.drawable.ic_menu_gallery));
        items.add(new DashboardItem("Recycler Item 3", android.R.drawable.ic_menu_gallery));

        DashboardAdapter adapter = new DashboardAdapter(items, item -> 
            Toast.makeText(this, item.getTitle(), Toast.LENGTH_SHORT).show());
        
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(adapter);
    }

    private void setupWebView() {
        WebView webView = findViewById(R.id.sampleWebView);
        webView.setWebViewClient(new WebViewClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("https://www.google.com");
    }
}
