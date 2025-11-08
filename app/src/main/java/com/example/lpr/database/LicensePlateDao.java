package com.example.lpr.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.lpr.model.HistoryRecord;
import com.example.lpr.model.LicensePlateResult;

import java.util.List;

/**
 * 数据库访问接口
 */
@Dao
public interface LicensePlateDao {
    // 历史记录操作
    @Insert
    long insertHistoryRecord(HistoryRecord record);
    
    @Query("SELECT * FROM history_records ORDER BY timestamp DESC")
    LiveData<List<HistoryRecord>> getAllHistoryRecords();
    
    @Query("DELETE FROM history_records WHERE id = :id")
    void deleteHistoryRecord(long id);
    
    @Query("DELETE FROM history_records")
    void deleteAllHistoryRecords();
    
    // 车牌结果操作
    @Insert
    void insertLicensePlateResults(List<LicensePlateResult> results);
    
    @Query("SELECT * FROM license_plates WHERE historyId = :historyId")
    LiveData<List<LicensePlateResult>> getLicensePlatesByHistoryId(long historyId);
    
    // 根据ID获取历史记录
    @Query("SELECT * FROM history_records WHERE id = :historyId")
    LiveData<HistoryRecord> getHistoryById(long historyId);
    
    @Query("SELECT * FROM license_plates WHERE id = :id")
    LicensePlateResult getLicensePlateById(int id);
    
    @Transaction
    default void saveRecognitionResult(HistoryRecord record, List<LicensePlateResult> results) {
        long historyId = insertHistoryRecord(record);
        for (LicensePlateResult result : results) {
            result.setHistoryId(historyId);
        }
        insertLicensePlateResults(results);
    }
}