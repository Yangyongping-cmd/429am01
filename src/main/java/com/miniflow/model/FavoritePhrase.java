package com.miniflow.model;

import java.time.LocalDateTime;

public class FavoritePhrase {
    private int id;
    private String content;
    private String category;
    private LocalDateTime createTime;
    
    public FavoritePhrase() {
        this.createTime = LocalDateTime.now();
        this.category = "默认";
    }
    
    public FavoritePhrase(String content) {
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
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
