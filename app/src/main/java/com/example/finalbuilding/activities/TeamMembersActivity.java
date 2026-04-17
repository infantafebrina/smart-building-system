package com.example.finalbuilding.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import java.util.ArrayList;
import java.util.List;

public class TeamMembersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_members);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("BuildSmart Team");
        }

        RecyclerView rv = findViewById(R.id.rvTeamMembers);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<TeamMember> team = new ArrayList<>();
        team.add(new TeamMember("Alex Johnson", "Lead Architect", "10+ years experience in urban planning and structural design. Alex leads the technical vision of BuildSmart."));
        team.add(new TeamMember("Maria Garcia", "Project Manager", "Certified PMP with focus on sustainable construction and agile methodologies. Maria ensures everything is on schedule."));
        team.add(new TeamMember("David Smith", "Site Supervisor", "Expert in safety protocols and resource allocation. David has managed over 50 large-scale construction sites."));
        team.add(new TeamMember("Sarah Lee", "Civil Engineer", "Specializes in structural integrity and modern materials. Sarah is responsible for the core calculation engine of the system."));

        rv.setAdapter(new TeamAdapter(team));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private static class TeamMember {
        String name, role, desc;
        TeamMember(String n, String r, String d) { name = n; role = r; desc = d; }
    }

    private class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.ViewHolder> {
        private List<TeamMember> members;
        TeamAdapter(List<TeamMember> members) { this.members = members; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_team_member, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            TeamMember m = members.get(position);
            holder.name.setText(m.name);
            holder.role.setText(m.role);
            
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(TeamMembersActivity.this, MemberProfileActivity.class);
                intent.putExtra("NAME", m.name);
                intent.putExtra("ROLE", m.role);
                intent.putExtra("DESC", m.desc);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return members.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView name, role;
            ViewHolder(View v) {
                super(v);
                name = v.findViewById(R.id.tvMemberName);
                role = v.findViewById(R.id.tvMemberRole);
            }
        }
    }
}
