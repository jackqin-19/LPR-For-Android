package com.example.lpr.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.lpr.database.LicensePlateDao;
import com.example.lpr.database.LicensePlateDatabase;
import com.example.lpr.model.HistoryRecord;
import com.example.lpr.model.LicensePlateResult;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 数据仓库类，处理数据库操作
 */
public class LicensePlateRepository {
    private final LicensePlateDao licensePlateDao;
    private final ExecutorService executorService;
    
    public LicensePlateRepository(Context context) {
        LicensePlateDatabase database = LicensePlateDatabase.getInstance(context);
        licensePlateDao = database.licensePlateDao();
        executorService = Executors.newFixedThreadPool(2);
    }
    
    // 获取所有历史记录
    public LiveData<List<HistoryRecord>> getAllHistoryRecords() {
        return licensePlateDao.getAllHistoryRecords();
    }
    
    // 根据历史记录ID获取车牌结果
    public LiveData<List<LicensePlateResult>> getLicensePlatesByHistoryId(long historyId) {
        return licensePlateDao.getLicensePlatesByHistoryId(historyId);
    }
    
    // 根据ID获取历史记录
    public LiveData<HistoryRecord> getHistoryById(long historyId) {
        return licensePlateDao.getHistoryById(historyId);
    }
    
    // 保存识别结果
    public void saveRecognitionResult(HistoryRecord record, List<LicensePlateResult> results) {
        executorService.execute(() -> {
            licensePlateDao.saveRecognitionResult(record, results);
        });
    }
    
    // 删除单条历史记录
    public void deleteHistoryRecord(long id) {
        executorService.execute(() -> {
            licensePlateDao.deleteHistoryRecord(id);
        });
    }
    
    // 清空所有历史记录
    public void deleteAllHistoryRecords() {
        executorService.execute(() -> {
            licensePlateDao.deleteAllHistoryRecords();
        });
    }
}