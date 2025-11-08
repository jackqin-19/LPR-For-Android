package com.example.lpr.api;

import com.example.lpr.model.LicensePlateResult;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * 车牌识别响应数据模型
 */
public class LicensePlateResponse {
    @SerializedName("error_code")
    private int errorCode;
    
    @SerializedName("error_msg")
    private String errorMsg;
    
    @SerializedName("log_id")
    private long logId;
    
    @SerializedName("words_result")
    private List<PlateResult> wordsResult; // 修正为列表类型，与JSON结构匹配
    
    @SerializedName("words_result_num")
    private int wordsResultNum;
    
    @SerializedName("words_results")
    private List<PlateResult> wordsResults; // 备用字段，保持向后兼容
    
    // Getters and Setters
    public int getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(int errorCode) {
        this.errorCode = errorCode;
    }
    
    public String getErrorMsg() {
        return errorMsg;
    }
    
    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }
    
    public long getLogId() {
        return logId;
    }
    
    public void setLogId(long logId) {
        this.logId = logId;
    }
    
    public List<PlateResult> getWordsResult() {
        return wordsResult;
    }
    
    public void setWordsResult(List<PlateResult> wordsResult) {
        this.wordsResult = wordsResult;
    }
    
    public int getWordsResultNum() {
        return wordsResultNum;
    }
    
    public void setWordsResultNum(int wordsResultNum) {
        this.wordsResultNum = wordsResultNum;
    }
    
    public List<PlateResult> getWordsResults() {
        return wordsResults;
    }
    
    public void setWordsResults(List<PlateResult> wordsResults) {
        this.wordsResults = wordsResults;
    }
    
    public boolean isSuccess() {
        return errorCode == 0;
    }
    
    // 转换为应用模型
    public List<LicensePlateResult> toLicensePlateResults() {
        List<LicensePlateResult> results = new ArrayList<>();
        
        // 优先使用wordsResult列表（与最新JSON结构匹配）
        if (wordsResult != null && !wordsResult.isEmpty()) {
            for (PlateResult plateResult : wordsResult) {
                LicensePlateResult result = new LicensePlateResult();
                result.setPlateNumber(plateResult.getNumber());
                result.setPlateColor(plateResult.getColor());
                result.setPlateType(plateResult.getType()); // 会使用默认值
                result.setConfidence(plateResult.getAverageConfidence()); // 使用API返回的置信度
                results.add(result);
            }
        } 
        // 保留对wordsResults的支持，保持向后兼容
        else if (wordsResults != null && !wordsResults.isEmpty()) {
            for (PlateResult plateResult : wordsResults) {
                LicensePlateResult result = new LicensePlateResult();
                result.setPlateNumber(plateResult.getNumber());
                result.setPlateColor(plateResult.getColor());
                result.setPlateType(plateResult.getType()); // 会使用默认值
                result.setConfidence(plateResult.getAverageConfidence()); // 使用API返回的置信度
                results.add(result);
            }
        }
        
        return results;
    }
    
    /**
     * 单个车牌结果内部类
     */
    public static class PlateResult {
        @SerializedName("number")
        private String number;
        
        @SerializedName("color")
        private String color;
        
        @SerializedName("type")
        private String type; // API可能不返回此字段
        
        @SerializedName("probability")
        private float[] probability; // 新增置信度数组
        
        // Getters and Setters
        public String getNumber() {
            return number;
        }
        
        public void setNumber(String number) {
            this.number = number;
        }
        
        public String getColor() {
            return color;
        }
        
        public void setColor(String color) {
            this.color = color;
        }
        
        public String getType() {
            return type != null ? type : "普通"; // 提供默认值
        }
        
        public void setType(String type) {
            this.type = type;
        }
        
        public float[] getProbability() {
            return probability;
        }
        
        public void setProbability(float[] probability) {
            this.probability = probability;
        }
        
        // 计算平均置信度
        public float getAverageConfidence() {
            if (probability == null || probability.length == 0) {
                return 0.95f; // 默认置信度
            }
            
            float sum = 0;
            for (float p : probability) {
                sum += p;
            }
            return sum / probability.length;
        }
    }
}