package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class StatisticsActivity extends AppCompatActivity {
    private TextView tv_total_count, tv_in_progress_count, tv_completed_count;
    private RecyclerView recycler_active, recycler_completed;
    private BottomNavigationView bottom_navigation;
    private DatabaseHelper db_helper;
    private RequestAdapter active_adapter, completed_adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        db_helper = new DatabaseHelper(this);
        initViews();
        setupWindowInsets();
        loadStatistics();
        setupListeners();
    }

    private void initViews() {
        tv_total_count = findViewById(R.id.tv_total_count);
        tv_in_progress_count = findViewById(R.id.tv_in_progress_count);
        tv_completed_count = findViewById(R.id.tv_completed_count);
        recycler_active = findViewById(R.id.recycler_active);
        recycler_completed = findViewById(R.id.recycler_completed);
        bottom_navigation = findViewById(R.id.bottom_navigation);

        recycler_active.setLayoutManager(new LinearLayoutManager(this));
        recycler_completed.setLayoutManager(new LinearLayoutManager(this));

        bottom_navigation.setSelectedItemId(R.id.nav_statistics);
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            int bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(0, top, 0, 0);
            bottom_navigation.setPadding(0, 0, 0, bottom);
            return insets;
        });
    }

    private void loadStatistics() {
        int total = db_helper.getTotalCount();
        int in_progress = db_helper.getCountByStatus("in_progress");
        int completed = db_helper.getCountByStatus("completed");

        tv_total_count.setText(String.valueOf(total));
        tv_in_progress_count.setText(String.valueOf(in_progress));
        tv_completed_count.setText(String.valueOf(completed));

        List<Request> active_requests = db_helper.getRequestsByStatus("in_progress");
        active_adapter = new RequestAdapter(this, active_requests);
        recycler_active.setAdapter(active_adapter);

        List<Request> completed_requests = db_helper.getRequestsByStatus("completed");
        completed_adapter = new RequestAdapter(this, completed_requests);
        recycler_completed.setAdapter(completed_adapter);
    }

    private void setupListeners() {
        bottom_navigation.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(StatisticsActivity.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_create) {
                Intent intent = new Intent(StatisticsActivity.this, CreateRequestActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_statistics) {
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
