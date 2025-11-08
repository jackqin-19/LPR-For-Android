package com.example.lpr.utils;

/**
 * 常量类，存储API配置和其他常量
 */
public class Constants {
    // 请求码
    public static final int REQUEST_CAMERA_PERMISSION = 100;
    public static final int REQUEST_STORAGE_PERMISSION = 101;
    public static final int REQUEST_WRITE_EXTERNAL_STORAGE = 1003;
    
    // 活动请求码
    public static final int REQUEST_CAPTURE_IMAGE = 2001;
    public static final int REQUEST_PICK_IMAGE = 2002;
    
    // 图片处理相关
    public static final int MAX_IMAGE_WIDTH = 1920;
    public static final int MAX_IMAGE_HEIGHT = 1080;
    public static final int MAX_IMAGE_SIZE = 4 * 1024 * 1024; // 4MB
    
    // 意图传参键名
    public static final String KEY_PLATE_RESULTS = "plate_results";
    public static final String KEY_ORIGINAL_IMAGE_PATH = "original_image_path";
    public static final String KEY_CROPPED_IMAGE_PATH = "cropped_image_path";
    public static final String KEY_HISTORY_ID = "history_id";
    public static final String KEY_IMAGE_PATH = "image_path";
    public static final String KEY_MULTI_DETECT = "multi_detect";
    
    // 默认配置
    public static final boolean DEFAULT_MULTI_DETECT = false; // 默认关闭多车牌识别
    public static final int DEFAULT_THUMBNAIL_SIZE = 200;
    
    // 百度AI平台配置 - 请替换为您自己的API Key和Secret Key
    public static final String API_KEY = "";
    public static final String SECRET_KEY = "";
    
    // 百度API端点
    public static final String BASE_URL = "https://aip.baidubce.com";
    public static final String TOKEN_URL = "/oauth/2.0/token";
    public static final String LICENSE_PLATE_RECOGNIZE_URL = "/rest/2.0/ocr/v1/license_plate";
    
    // 数据库配置
    public static final String DATABASE_NAME = "license_plate.db";
    public static final int DATABASE_VERSION = 1;
    
    // 图片保存目录
    public static final String IMAGE_DIRECTORY = "LPR";
    public static final String IMAGE_SAVE_DIR = "LPR_Images";
    
    // 历史记录限制
    public static final int MAX_HISTORY_RECORDS = 100;
    
    // 识别结果状态码
    public static final int RECOGNITION_SUCCESS = 0;
    public static final int RECOGNITION_FAILED = -1;
    public static final int RECOGNITION_NO_PLATE = -2;
    
    // 识别超时时间（毫秒）
    public static final long RECOGNITION_TIMEOUT = 30000;
    
    // 识别置信度阈值
    public static final float CONFIDENCE_THRESHOLD = 0.7f;
}