package com.example.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class EditRequestActivity extends AppCompatActivity {
    private TextInputEditText et_client_name, et_phone, et_car_model, et_description;
    private MaterialButton btn_select_date, btn_select_time, btn_save, btn_delete, btn_mark_completed;
    private TextView tv_selected_datetime;
    private BottomNavigationView bottom_navigation;
    private String selected_date = "";
    private String selected_time = "";
    private DatabaseHelper db_helper;
    private int request_id;
    private Request current_request;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_request);

        db_helper = new DatabaseHelper(this);
        request_id = getIntent().getIntExtra("request_id", -1);

        if (request_id == -1) {
            Toast.makeText(this, "Ошибка загрузки заявки", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupWindowInsets();
        loadRequestData();
        setupListeners();
    }

    private void initViews() {
        et_client_name = findViewById(R.id.et_client_name);
        et_phone = findViewById(R.id.et_phone);
        et_car_model = findViewById(R.id.et_car_model);
        et_description = findViewById(R.id.et_description);
        btn_select_date = findViewById(R.id.btn_select_date);
        btn_select_time = findViewById(R.id.btn_select_time);
        btn_save = findViewById(R.id.btn_save);
        btn_delete = findViewById(R.id.btn_delete);
        btn_mark_completed = findViewById(R.id.btn_mark_completed);
        tv_selected_datetime = findViewById(R.id.tv_selected_datetime);
        bottom_navigation = findViewById(R.id.bottom_navigation);
        bottom_navigation.setSelectedItemId(R.id.nav_home);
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

    private void loadRequestData() {
        current_request = db_helper.getRequest(request_id);
        if (current_request != null) {
            et_client_name.setText(current_request.getClient_name());
            et_phone.setText(current_request.getPhone());
            et_car_model.setText(current_request.getCar_model());
            et_description.setText(current_request.getDescription());
            selected_date = current_request.getDate();
            selected_time = current_request.getTime();
            updateDateTimeDisplay();
        }
    }

    private void setupListeners() {
        btn_select_date.setOnClickListener(v -> showDatePicker());
        btn_select_time.setOnClickListener(v -> showTimePicker());
        btn_save.setOnClickListener(v -> saveChanges());
        btn_delete.setOnClickListener(v -> confirmDelete());
        btn_mark_completed.setOnClickListener(v -> markCompleted());

        bottom_navigation.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(EditRequestActivity.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_create) {
                Intent intent = new Intent(EditRequestActivity.this, CreateRequestActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_statistics) {
                Intent intent = new Intent(EditRequestActivity.this, StatisticsActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
                return true;
            }
            return false;
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog date_picker = new DatePickerDialog(this, (view, year1, month1, day_of_month) -> {
            selected_date = String.format("%02d.%02d.%d", day_of_month, month1 + 1, year1);
            updateDateTimeDisplay();
        }, year, month, day);
        date_picker.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog time_picker = new TimePickerDialog(this, (view, hour_of_day, minute1) -> {
            selected_time = String.format("%02d:%02d", hour_of_day, minute1);
            updateDateTimeDisplay();
        }, hour, minute, true);
        time_picker.show();
    }

    private void updateDateTimeDisplay() {
        if (!selected_date.isEmpty() && !selected_time.isEmpty()) {
            tv_selected_datetime.setText("Дата: " + selected_date + " " + selected_time);
            tv_selected_datetime.setVisibility(TextView.VISIBLE);
        }
    }

    private void markCompleted() {
        current_request.setStatus("completed");
        db_helper.updateRequest(current_request);
        Toast.makeText(this, "Заявка отмечена как выполненная", Toast.LENGTH_SHORT).show();
        finish();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    private void saveChanges() {
        String client_name = et_client_name.getText().toString().trim();
        String phone = et_phone.getText().toString().trim();
        String car_model = et_car_model.getText().toString().trim();
        String description = et_description.getText().toString().trim();

        if (client_name.isEmpty() || phone.isEmpty() || car_model.isEmpty() || selected_date.isEmpty() || selected_time.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        current_request.setClient_name(client_name);
        current_request.setPhone(phone);
        current_request.setCar_model(car_model);
        current_request.setDescription(description);
        current_request.setDate(selected_date);
        current_request.setTime(selected_time);

        int result = db_helper.updateRequest(current_request);
        if (result > 0) {
            Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show();
            finish();
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        } else {
            Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Удалить заявку?")
                .setMessage("Это действие нельзя отменить")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    db_helper.deleteRequest(request_id);
                    Toast.makeText(this, "Заявка удалена", Toast.LENGTH_SHORT).show();
                    finish();
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
