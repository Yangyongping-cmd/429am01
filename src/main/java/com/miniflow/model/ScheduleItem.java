package com.miniflow.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class ScheduleItem {
    private int id;
    private String title;
    private String description;
    private LocalDate date;
    private LocalTime time;
    private boolean completed;
    
    public ScheduleItem() {
        this.date = LocalDate.now();
        this.completed = false;
    }
    
    public ScheduleItem(String title, LocalDate date) {
        this();
        this.title = title;
        this.date = date;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public LocalTime getTime() {
        return time;
    }
    
    public void setTime(LocalTime time) {
        this.time = time;
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
