package com.example.finalbuilding.activities;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.finalbuilding.R;

public class NetworkActivity extends AppCompatActivity {

    private ImageView ivStatus;
    private TextView tvStatus, tvDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Connectivity Check");
        }

        ivStatus = findViewById(R.id.ivNetworkIcon);
        tvStatus = findViewById(R.id.tvNetworkStatus);
        tvDetails = findViewById(R.id.tvNetworkDetails);
        Button btnRefresh = findViewById(R.id.btnCheckNetwork);

        btnRefresh.setOnClickListener(v -> checkConnectivity());

        checkConnectivity();
    }

    private void checkConnectivity() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        
        if (cm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
            if (capabilities != null) {
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    updateUI("WiFi Connected", "High-speed site network active", android.R.drawable.presence_online);
                } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                    updateUI("Mobile Data Active", "Connected via cellular network", android.R.drawable.presence_away);
                } else {
                    updateUI("Connected", "Internet access available", android.R.drawable.presence_online);
                }
            } else {
                updateUI("Disconnected", "No active site network found", android.R.drawable.presence_busy);
            }
        } else {
            // Deprecated way for older devices
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            if (activeNetwork != null && activeNetwork.isConnectedOrConnecting()) {
                updateUI("Connected", activeNetwork.getTypeName() + " active", android.R.drawable.presence_online);
            } else {
                updateUI("Disconnected", "No active site network found", android.R.drawable.presence_busy);
            }
        }
    }

    private void updateUI(String status, String details, int iconRes) {
        tvStatus.setText(status);
        tvDetails.setText(details);
        ivStatus.setImageResource(iconRes);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
