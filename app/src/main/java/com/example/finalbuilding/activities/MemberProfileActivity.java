package com.example.finalbuilding.activities;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.finalbuilding.R;

public class MemberProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Member Profile");
        }

        TextView tvName = findViewById(R.id.tvProfileMemberName);
        TextView tvRole = findViewById(R.id.tvProfileMemberRole);
        TextView tvDesc = findViewById(R.id.tvProfileMemberDesc);

        // Get data from intent
        String name = getIntent().getStringExtra("NAME");
        String role = getIntent().getStringExtra("ROLE");
        String desc = getIntent().getStringExtra("DESC");

        if (name != null) tvName.setText(name);
        if (role != null) tvRole.setText(role);
        if (desc != null) tvDesc.setText(desc);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
