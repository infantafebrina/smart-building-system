package com.example.finalbuilding.activities;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import com.example.finalbuilding.database.DatabaseHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvAttendance;
    private AttendanceAdapter adapter;
    private List<WorkerAttendance> workerList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Worker Attendance");
        }

        dbHelper = new DatabaseHelper(this);
        rvAttendance = findViewById(R.id.rvWorkerAttendance);
        rvAttendance.setLayoutManager(new LinearLayoutManager(this));

        loadWorkers();
    }

    private void loadWorkers() {
        workerList.clear();
        Cursor cursor = dbHelper.getAllWorkers();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_W_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_W_NAME));
                
                boolean isPresent = false;
                Cursor attCursor = dbHelper.getActiveAttendance(id, today);
                if (attCursor.getCount() > 0) isPresent = true;
                attCursor.close();

                workerList.add(new WorkerAttendance(id, name, isPresent));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new AttendanceAdapter(workerList);
        rvAttendance.setAdapter(adapter);
    }

    private class WorkerAttendance {
        int id;
        String name;
        boolean isPresent;
        WorkerAttendance(int id, String name, boolean isPresent) {
            this.id = id;
            this.name = name;
            this.isPresent = isPresent;
        }
    }

    private class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {
        private List<WorkerAttendance> list;
        AttendanceAdapter(List<WorkerAttendance> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            WorkerAttendance w = list.get(position);
            holder.tvName.setText(w.name);
            holder.btnMark.setText(w.isPresent ? "Check Out" : "Check In");
            holder.btnMark.setOnClickListener(v -> {
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                long currentTime = System.currentTimeMillis();

                if (!w.isPresent) {
                    dbHelper.markAttendance(w.id, today, currentTime);
                    Toast.makeText(AttendanceActivity.this, w.name + " Checked In", Toast.LENGTH_SHORT).show();
                } else {
                    Cursor c = dbHelper.getActiveAttendance(w.id, today);
                    if (c.moveToFirst()) {
                        long entryTime = c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_A_ENTRY_TIME));
                        double hours = (double) (currentTime - entryTime) / (1000 * 60 * 60);
                        dbHelper.markDeparture(w.id, today, currentTime, hours);
                        Toast.makeText(AttendanceActivity.this, String.format(Locale.getDefault(), "Checked Out. Hours: %.2f", hours), Toast.LENGTH_LONG).show();
                    }
                    c.close();
                }
                loadWorkers();
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName;
            Button btnMark;
            ViewHolder(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvAttendanceWorkerName);
                btnMark = v.findViewById(R.id.btnMarkAttendance);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
