package com.example.lpr.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.lpr.model.HistoryRecord;
import com.example.lpr.model.LicensePlateResult;
import com.example.lpr.repository.LicensePlateRepository;

import java.util.List;

/**
 * ViewModel类，连接UI和数据仓库
 */
public class LicensePlateViewModel extends AndroidViewModel {
    private final LicensePlateRepository repository;
    
    public LicensePlateViewModel(@NonNull Application application) {
        super(application);
        repository = new LicensePlateRepository(application);
    }
    
    // 获取所有历史记录
    public LiveData<List<HistoryRecord>> getAllHistoryRecords() {
        return repository.getAllHistoryRecords();
    }
    
    // 根据历史记录ID获取车牌结果
    public LiveData<List<LicensePlateResult>> getLicensePlatesByHistoryId(long historyId) {
        return repository.getLicensePlatesByHistoryId(historyId);
    }
    
    // 根据历史记录ID获取结果
    public LiveData<HistoryRecord> getHistoryById(long historyId) {
        return repository.getHistoryById(historyId);
    }
    
    // 保存识别结果
    public void saveRecognitionResult(HistoryRecord record, List<LicensePlateResult> results) {
        repository.saveRecognitionResult(record, results);
    }
    
    // 删除单条历史记录
    public void deleteHistoryRecord(long id) {
        repository.deleteHistoryRecord(id);
    }
    
    // 清空所有历史记录
    public void deleteAllHistoryRecords() {
        repository.deleteAllHistoryRecords();
    }
}