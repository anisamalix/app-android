package com.example.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class CreateRequestActivity extends AppCompatActivity {
    private MaterialButtonToggleGroup toggle_type;
    private MaterialButton btn_tire, btn_paint;
    private TextInputEditText et_client_name, et_phone, et_car_model, et_description;
    private MaterialButton btn_select_date, btn_select_time, btn_submit;
    private TextView tv_selected_datetime;
    private BottomNavigationView bottom_navigation;
    private String selected_date = "";
    private String selected_time = "";
    private String selected_type = "tire";
    private DatabaseHelper db_helper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_request);

        db_helper = new DatabaseHelper(this);
        initViews();
        setupWindowInsets();
        setupListeners();
    }

    private void initViews() {
        toggle_type = findViewById(R.id.toggle_type);
        btn_tire = findViewById(R.id.btn_tire);
        btn_paint = findViewById(R.id.btn_paint);
        et_client_name = findViewById(R.id.et_client_name);
        et_phone = findViewById(R.id.et_phone);
        et_car_model = findViewById(R.id.et_car_model);
        et_description = findViewById(R.id.et_description);
        btn_select_date = findViewById(R.id.btn_select_date);
        btn_select_time = findViewById(R.id.btn_select_time);
        btn_submit = findViewById(R.id.btn_submit);
        tv_selected_datetime = findViewById(R.id.tv_selected_datetime);
        bottom_navigation = findViewById(R.id.bottom_navigation);
        bottom_navigation.setSelectedItemId(R.id.nav_create);

        toggle_type.check(R.id.btn_tire);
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

    private void setupListeners() {
        toggle_type.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_tire) {
                    selected_type = "tire";
                } else if (checkedId == R.id.btn_paint) {
                    selected_type = "paint";
                }
            }
        });

        btn_select_date.setOnClickListener(v -> showDatePicker());
        btn_select_time.setOnClickListener(v -> showTimePicker());
        btn_submit.setOnClickListener(v -> createRequest());

        bottom_navigation.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(CreateRequestActivity.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_create) {
                return true;
            } else if (id == R.id.nav_statistics) {
                Intent intent = new Intent(CreateRequestActivity.this, StatisticsActivity.class);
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
            tv_selected_datetime.setText("Выбрано: " + selected_date + " " + selected_time);
            tv_selected_datetime.setVisibility(TextView.VISIBLE);
        }
    }

    private void createRequest() {
        String client_name = et_client_name.getText().toString().trim();
        String phone = et_phone.getText().toString().trim();
        String car_model = et_car_model.getText().toString().trim();
        String description = et_description.getText().toString().trim();

        if (client_name.isEmpty() || phone.isEmpty() || car_model.isEmpty() || selected_date.isEmpty() || selected_time.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        Request request = new Request();
        request.setClient_name(client_name);
        request.setPhone(phone);
        request.setCar_model(car_model);
        request.setDescription(description);
        request.setDate(selected_date);
        request.setTime(selected_time);
        request.setStatus("in_progress");
        request.setType(selected_type);

        long result = db_helper.addRequest(request);
        if (result > 0) {
            Toast.makeText(this, "Заявка создана", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(CreateRequestActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        } else {
            Toast.makeText(this, "Ошибка создания заявки", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
