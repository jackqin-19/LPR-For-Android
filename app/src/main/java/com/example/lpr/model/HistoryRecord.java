package com.example.lpr.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 识别历史记录数据模型
 */
@Entity(tableName = "history_records")
public class HistoryRecord {
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String imagePath; // 修改为更通用的命名
    private String thumbnailPath;
    private long timestamp; // 修改为long类型，便于处理
    private int plateCount;
    private String errorMessage; // 添加错误消息字段
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    // 为兼容性添加原始字段的getter/setter
    public String getOriginalImagePath() {
        return imagePath;
    }
    
    public void setOriginalImagePath(String originalImagePath) {
        this.imagePath = originalImagePath;
    }
    
    public String getThumbnailPath() {
        return thumbnailPath;
    }
    
    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    // 为兼容性添加Date类型的getter/setter
    public Date getTimestampDate() {
        return new Date(timestamp);
    }
    
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp.getTime();
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    // 获取格式化的日期时间
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
    
    // 判断是否为错误记录
    public boolean isErrorRecord() {
        return errorMessage != null && !errorMessage.isEmpty();
    }
    
    public int getPlateCount() {
        return plateCount;
    }
    
    public void setPlateCount(int plateCount) {
        this.plateCount = plateCount;
    }
}