package com.example.task_tracking_app.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String taskName;
    public long startDate;
    public long endDate;
    public String status;
    public long timeTaken;
}