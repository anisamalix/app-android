package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private TextView tv_title;
    private ImageButton btn_sort;
    private TabLayout tab_layout;
    private RecyclerView recycler_view;
    private BottomNavigationView bottom_navigation;
    private DatabaseHelper db_helper;
    private RequestAdapter adapter;
    private List<Request> current_requests;
    private int current_sort = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db_helper = new DatabaseHelper(this);
        initViews();
        setupWindowInsets();
        loadAllRequests();
        setupListeners();
    }

    private void initViews() {
        tv_title = findViewById(R.id.tv_title);
        btn_sort = findViewById(R.id.btn_sort);
        tab_layout = findViewById(R.id.tab_layout);
        recycler_view = findViewById(R.id.recycler_view);
        bottom_navigation = findViewById(R.id.bottom_navigation);
        recycler_view.setLayoutManager(new LinearLayoutManager(this));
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

    private void loadAllRequests() {
        current_requests = db_helper.getAllRequests();
        adapter = new RequestAdapter(this, current_requests);
        recycler_view.setAdapter(adapter);
        tv_title.setText(getString(R.string.all_requests));
    }

    private void loadRequestsByType(String type) {
        current_requests = db_helper.getRequestsByType(type);
        adapter.updateData(current_requests);

        if (type.equals("tire")) {
            tv_title.setText(getString(R.string.tire_service));
        } else if (type.equals("paint")) {
            tv_title.setText(getString(R.string.paint_service));
        }
    }

    private void sortRequests(int sort_type) {
        if (current_requests == null || current_requests.isEmpty()) return;

        switch (sort_type) {
            case 0:
                Collections.sort(current_requests, (r1, r2) -> {
                    String date1 = r1.getDate() + " " + r1.getTime();
                    String date2 = r2.getDate() + " " + r2.getTime();
                    return date2.compareTo(date1);
                });
                break;
            case 1:
                Collections.sort(current_requests, (r1, r2) -> {
                    String date1 = r1.getDate() + " " + r1.getTime();
                    String date2 = r2.getDate() + " " + r2.getTime();
                    return date1.compareTo(date2);
                });
                break;
            case 2:
                Collections.sort(current_requests, (r1, r2) ->
                        r1.getClient_name().compareToIgnoreCase(r2.getClient_name()));
                break;
        }
        adapter.updateData(current_requests);
    }

    private void showSortDialog() {
        String[] sort_options = {
                getString(R.string.sort_date_desc),
                getString(R.string.sort_date_asc),
                getString(R.string.sort_name)
        };

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.sort))
                .setSingleChoiceItems(sort_options, current_sort, (dialog, which) -> {
                    current_sort = which;
                    sortRequests(current_sort);
                    dialog.dismiss();
                })
                .show();
    }

    private void setupListeners() {
        btn_sort.setOnClickListener(v -> showSortDialog());

        tab_layout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0:
                        loadAllRequests();
                        break;
                    case 1:
                        loadRequestsByType("tire");
                        break;
                    case 2:
                        loadRequestsByType("paint");
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        bottom_navigation.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_create) {
                Intent intent = new Intent(MainActivity.this, CreateRequestActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                return true;
            } else if (id == R.id.nav_statistics) {
                Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllRequests();
        bottom_navigation.setSelectedItemId(R.id.nav_home);
    }
}
