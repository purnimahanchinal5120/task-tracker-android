package com.example.task_tracking_app.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.task_tracking_app.R;
import com.example.task_tracking_app.database.AppDatabase;
import com.example.task_tracking_app.database.TaskEntity;

import java.util.Calendar;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    List<TaskEntity> taskList;

    public TaskAdapter(List<TaskEntity> taskList) {
        this.taskList = taskList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvStatus, tvTime, tvStartDate, tvEndDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStartDate = itemView.findViewById(R.id.tvStartDate);
            tvEndDate = itemView.findViewById(R.id.tvEndDate);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        TaskEntity task = taskList.get(position);

        holder.tvName.setText("Task: " + task.taskName);
        holder.tvStatus.setText("Status: " + task.status);
        holder.tvTime.setText("Time: " + task.timeTaken + " days");
        holder.tvStartDate.setText("Start: " + formatDate(task.startDate));
        holder.tvEndDate.setText("End: " + formatDate(task.endDate));

        // 🔥 Edit on click
        holder.itemView.setOnClickListener(v -> {

            View dialogView = LayoutInflater.from(v.getContext())
                    .inflate(R.layout.dialog_edit_task, null);

            EditText etName = dialogView.findViewById(R.id.etEditName);
            Button btnStart = dialogView.findViewById(R.id.btnEditStart);
            Button btnEnd = dialogView.findViewById(R.id.btnEditEnd);
            Spinner spinner = dialogView.findViewById(R.id.spinnerEditStatus);

            etName.setText(task.taskName);

            String[] statusList = {"New", "In Progress", "Blocker", "Completed"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    v.getContext(),
                    android.R.layout.simple_spinner_dropdown_item,
                    statusList
            );
            spinner.setAdapter(adapter);

            for (int i = 0; i < statusList.length; i++) {
                if (statusList[i].equals(task.status)) {
                    spinner.setSelection(i);
                    break;
                }
            }

            long[] start = {task.startDate};
            long[] end = {task.endDate};

            btnStart.setText(formatDate(start[0]));
            btnEnd.setText(formatDate(end[0]));

            btnStart.setOnClickListener(view -> {
                Calendar cal = Calendar.getInstance();
                new DatePickerDialog(v.getContext(), (d, y, m, day) -> {
                    cal.set(y, m, day);
                    start[0] = cal.getTimeInMillis();
                    btnStart.setText(formatDate(start[0]));
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            });

            btnEnd.setOnClickListener(view -> {
                Calendar cal = Calendar.getInstance();
                new DatePickerDialog(v.getContext(), (d, y, m, day) -> {
                    cal.set(y, m, day);
                    end[0] = cal.getTimeInMillis();
                    btnEnd.setText(formatDate(end[0]));
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            });

            new AlertDialog.Builder(v.getContext())
                    .setView(dialogView)
                    .setPositiveButton("Update", (dialog, which) -> {

                        task.taskName = etName.getText().toString();
                        task.status = spinner.getSelectedItem().toString();
                        task.startDate = start[0];
                        task.endDate = end[0];

                        long diff = end[0] - start[0];
                        task.timeTaken = diff / (1000 * 60 * 60 * 24);

                        AppDatabase db = AppDatabase.getInstance(v.getContext());
                        db.taskDao().updateTask(task);

                        notifyItemChanged(position);

                        Toast.makeText(v.getContext(), "Task Updated", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null);
            AlertDialog dialog = new AlertDialog.Builder(v.getContext())
                    .setView(dialogView)
                    .setPositiveButton("Update", null)
                    .setNegativeButton("Cancel", null)
                    .create();

            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(Color.parseColor("#033564"));

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(Color.GRAY);
        });
    }

    private String formatDate(long time) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(time);
        return cal.get(Calendar.DAY_OF_MONTH) + "/" +
                (cal.get(Calendar.MONTH) + 1) + "/" +
                cal.get(Calendar.YEAR);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}