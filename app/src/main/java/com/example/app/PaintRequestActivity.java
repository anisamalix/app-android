package com.example.app;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class PaintRequestActivity extends AppCompatActivity {
    private TextInputEditText et_owner_name, et_phone, et_car_model, et_desired_color;
    private MaterialButton btn_select_date, btn_submit;
    private TextView tv_selected_date;
    private String selected_date = "";
    private DatabaseHelper db_helper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paint_request);

        db_helper = new DatabaseHelper(this);
        initViews();
        setupListeners();
    }

    private void initViews() {
        et_owner_name = findViewById(R.id.et_owner_name);
        et_phone = findViewById(R.id.et_phone);
        et_car_model = findViewById(R.id.et_car_model);
        et_desired_color = findViewById(R.id.et_desired_color);
        btn_select_date = findViewById(R.id.btn_select_date);
        btn_submit = findViewById(R.id.btn_submit);
        tv_selected_date = findViewById(R.id.tv_selected_date);
    }

    private void setupListeners() {
        btn_select_date.setOnClickListener(v -> showDatePicker());
        btn_submit.setOnClickListener(v -> createPaintRequest());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog date_picker = new DatePickerDialog(this, (view, year1, month1, day_of_month) -> {
            selected_date = String.format("%02d.%02d.%d", day_of_month, month1 + 1, year1);
            tv_selected_date.setText("Дата покраски: " + selected_date);
            tv_selected_date.setVisibility(TextView.VISIBLE);
        }, year, month, day);
        date_picker.show();
    }

    private void createPaintRequest() {
        String owner_name = et_owner_name.getText().toString().trim();
        String phone = et_phone.getText().toString().trim();
        String car_model = et_car_model.getText().toString().trim();
        String desired_color = et_desired_color.getText().toString().trim();

        if (owner_name.isEmpty() || phone.isEmpty() || car_model.isEmpty() || desired_color.isEmpty() || selected_date.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        Request request = new Request();
        request.setClient_name(owner_name);
        request.setPhone(phone);
        request.setCar_model(car_model);
        request.setDescription("Покраска в цвет: " + desired_color);
        request.setDate(selected_date);
        request.setTime("00:00");
        request.setStatus("in_progress");
        request.setType("paint");

        long result = db_helper.addRequest(request);
        if (result > 0) {
            Toast.makeText(this, "Заявка на покраску создана", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Ошибка создания заявки", Toast.LENGTH_SHORT).show();
        }
    }
}
