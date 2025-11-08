package com.example.lpr.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import static androidx.room.ForeignKey.CASCADE;

/**
 * 车牌识别结果数据模型
 */
@Entity(tableName = "license_plates",
        foreignKeys = @ForeignKey(entity = HistoryRecord.class,
                parentColumns = "id",
                childColumns = "historyId",
                onDelete = CASCADE))
public class LicensePlateResult {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private long historyId;
    
    @SerializedName("number")
    private String plateNumber;
    
    @SerializedName("color")
    private String plateColor;
    
    @SerializedName("type")
    private String plateType;
    
    private float confidence;
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public long getHistoryId() {
        return historyId;
    }
    
    public void setHistoryId(long historyId) {
        this.historyId = historyId;
    }
    
    public String getPlateNumber() {
        return plateNumber;
    }
    
    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }
    
    public String getPlateColor() {
        return plateColor;
    }
    
    public void setPlateColor(String plateColor) {
        this.plateColor = plateColor;
    }
    
    public String getPlateType() {
        return plateType;
    }
    
    public void setPlateType(String plateType) {
        this.plateType = plateType;
    }
    
    public float getConfidence() {
        return confidence;
    }
    
    public void setConfidence(float confidence) {
        this.confidence = confidence;
    }
}