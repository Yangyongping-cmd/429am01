package com.miniflow.model;

import java.time.LocalDateTime;

public class TodoItem {
    private int id;
    private String content;
    private boolean completed;
    private LocalDateTime createTime;
    private LocalDateTime completeTime;
    private int priority;
    
    public TodoItem() {
        this.createTime = LocalDateTime.now();
        this.completed = false;
        this.priority = 2;
    }
    
    public TodoItem(String content) {
        this();
        this.content = content;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public void setCompleted(boolean completed) {
        this.completed = completed;
        if (completed) {
            this.completeTime = LocalDateTime.now();
        }
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getCompleteTime() {
        return completeTime;
    }
    
    public void setCompleteTime(LocalDateTime completeTime) {
        this.completeTime = completeTime;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        if (priority < 1) priority = 1;
        if (priority > 3) priority = 3;
        this.priority = priority;
    }
    
    public String getPriorityText() {
        switch (priority) {
            case 1: return "低";
            case 2: return "中";
            case 3: return "高";
            default: return "中";
        }
    }
}
