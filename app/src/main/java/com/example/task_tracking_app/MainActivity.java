package com.example.task_tracking_app;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.task_tracking_app.database.AppDatabase;
import com.example.task_tracking_app.database.TaskEntity;
import com.example.task_tracking_app.ui.TaskAdapter;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    EditText etTaskName;
    Button btnStartDate, btnEndDate, btnSave;
    Spinner spinnerStatus;
    RecyclerView recyclerView;

    long startDate = 0, endDate = 0;

    AppDatabase db;
    TaskAdapter adapter;

    String[] statusList = {"New", "In Progress", "Blocker", "Completed"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        etTaskName = findViewById(R.id.etTaskName);
        btnStartDate = findViewById(R.id.btnStartDate);
        btnEndDate = findViewById(R.id.btnEndDate);
        btnSave = findViewById(R.id.btnSave);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        recyclerView = findViewById(R.id.recyclerView);

        db = AppDatabase.getInstance(this);

        // Setup spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                statusList
        );
        spinnerStatus.setAdapter(spinnerAdapter);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadTasks();

        // Start date picker
        btnStartDate.setOnClickListener(v -> pickDate(true));

        // End date picker
        btnEndDate.setOnClickListener(v -> pickDate(false));

        // Save task
        btnSave.setOnClickListener(v -> saveTask());
    }

    private void pickDate(boolean isStart) {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            calendar.set(year, month, day);
            long selectedDate = calendar.getTimeInMillis();

            if (isStart) {
                startDate = selectedDate;
                btnStartDate.setText("Start: " + day + "/" + (month + 1) + "/" + year);
            } else {

                if (startDate != 0 && selectedDate < startDate) {
                    Toast.makeText(this, "Select date after Start Date", Toast.LENGTH_SHORT).show();
                    return;
                }

                endDate = selectedDate;
                btnEndDate.setText("End: " + day + "/" + (month + 1) + "/" + year);
            }

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

// ✅ ADD THIS
        if (!isStart && startDate != 0) {
            dialog.getDatePicker().setMinDate(startDate);
        }

        dialog.show();
    }

    private void saveTask() {
        String name = etTaskName.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();

        if (name.isEmpty() || startDate == 0 || endDate == 0) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (endDate < startDate) {
            Toast.makeText(this, "End date cannot be before Start date", Toast.LENGTH_SHORT).show();
            return;
        }

        long diff = endDate - startDate;
        long days = diff / (1000 * 60 * 60 * 24);

        TaskEntity task = new TaskEntity();
        task.taskName = name;
        task.startDate = startDate;
        task.endDate = endDate;
        task.status = status;
        task.timeTaken = days;

        db.taskDao().insertTask(task);

        Toast.makeText(this, "Task Saved", Toast.LENGTH_SHORT).show();

        // Clear fields
        etTaskName.setText("");
        btnStartDate.setText("Select Start Date");
        btnEndDate.setText("Select End Date");

        startDate = 0;
        endDate = 0;

        loadTasks();
    }

    private void loadTasks() {
        List<TaskEntity> tasks = db.taskDao().getAllTasks();

        adapter = new TaskAdapter(tasks);
        recyclerView.setAdapter(adapter);
    }
}