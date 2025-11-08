package com.example.lpr;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lpr.api.ApiUtils;
import com.example.lpr.api.BaiduApiService;
import com.example.lpr.api.LicensePlateResponse;
import com.example.lpr.model.HistoryRecord;
import com.example.lpr.model.LicensePlateResult;
import com.example.lpr.utils.Constants;
import com.example.lpr.viewmodel.LicensePlateViewModel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResultActivity extends AppCompatActivity {
    private static final String TAG = "ResultActivity";
    
    private ImageView ivOriginalImage;
    private TextView tvSinglePlateNumber, tvSinglePlateColor, tvSinglePlateType, tvSinglePlateConfidence;
    private TextView tvPlateCount, tvErrorMessage, tvErrorHint;
    private CardView layoutSingleResult, layoutError; // 修正为CardView类型
    private LinearLayout layoutMultipleResults;
    private RecyclerView rvPlateList; // 明确为RecyclerView类型
    private Button btnCopySingle, btnCopyAll, btnTryAgain;
    private ProgressBar progressBar;
    
    private String originalImagePath;
    private String croppedImagePath;
    private String accessToken;
    private boolean isMultiDetect;
    
    private LicensePlateViewModel viewModel;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        
        viewModel = new ViewModelProvider(this).get(LicensePlateViewModel.class);
        
        initViews();
        getIntentData();
        
        // 检查是否从历史记录进入
        if (getIntent().hasExtra(Constants.KEY_HISTORY_ID)) {
            long historyId = getIntent().getLongExtra(Constants.KEY_HISTORY_ID, -1);
            if (historyId != -1) {
                loadHistoryResult(historyId);
                return;
            }
        }
        
        // 正常识别流程
        displayOriginalImage();
        startRecognition();
    }
    
    private void initViews() {
        // 初始化图片视图
        ivOriginalImage = findViewById(R.id.iv_original_image);
        
        // 初始化错误消息相关视图
        tvErrorMessage = findViewById(R.id.tv_error_message);
        tvErrorHint = findViewById(R.id.tv_error_hint);
        
        // 初始化布局容器
        layoutSingleResult = findViewById(R.id.ll_single_result); // CardView类型
        layoutMultipleResults = findViewById(R.id.ll_multi_result); // LinearLayout类型
        layoutError = findViewById(R.id.ll_error); // CardView类型
        
        // 初始化单车牌结果的文本视图
        tvSinglePlateNumber = findViewById(R.id.tv_single_plate_number);
        tvSinglePlateColor = findViewById(R.id.tv_single_plate_color);
        tvSinglePlateType = findViewById(R.id.tv_single_plate_type);
        tvSinglePlateConfidence = findViewById(R.id.tv_single_plate_confidence);
        
        // 初始化多车牌相关视图
        tvPlateCount = findViewById(R.id.tv_plate_count);
        rvPlateList = findViewById(R.id.rv_plate_list);
        
        // 初始化按钮
        btnCopySingle = findViewById(R.id.btn_copy_single);
        btnCopyAll = findViewById(R.id.btn_copy_all);
        btnTryAgain = findViewById(R.id.btn_try_again);
        progressBar = findViewById(R.id.progress_bar);
        
        // 设置按钮点击事件
        btnCopySingle.setOnClickListener(v -> copyToClipboard());
        btnCopyAll.setOnClickListener(v -> copyAllToClipboard());
        btnTryAgain.setOnClickListener(v -> finish());
        
        // 为原始图片添加长按保存功能
        ivOriginalImage.setOnLongClickListener(v -> {
            saveImageToGallery();
            return true;
        });
        
        // 初始化所有视图的可见性
        layoutSingleResult.setVisibility(View.GONE);
        layoutMultipleResults.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);
    }
    
    private void getIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            originalImagePath = intent.getStringExtra(Constants.KEY_IMAGE_PATH);
            croppedImagePath = intent.getStringExtra(Constants.KEY_IMAGE_PATH); // 使用相同的路径
            accessToken = intent.getStringExtra("access_token");
            isMultiDetect = intent.getBooleanExtra(Constants.KEY_MULTI_DETECT, false);
        }
    }
    
    private void loadHistoryResult(long historyId) {
        showProgress(true);
        
        // 获取历史记录
        viewModel.getHistoryById(historyId).observe(this, historyRecord -> {
            if (historyRecord != null) {
                originalImagePath = historyRecord.getOriginalImagePath();
                displayOriginalImage();
            }
        });
        
        // 获取车牌结果 - 修复方法名
        viewModel.getLicensePlatesByHistoryId(historyId).observe(this, plateResults -> {
            showProgress(false);
            if (plateResults != null && !plateResults.isEmpty()) {
                if (plateResults.size() == 1) {
                    showSingleResult(plateResults.get(0));
                } else {
                    showMultipleResults(plateResults);
                }
            } else {
                showError("未找到车牌识别结果");
            }
        });
    }
    
    private void displayOriginalImage() {
        try {
            // 加载并显示原始图片
            Bitmap bitmap = ApiUtils.createThumbnail(originalImagePath, 800);
            ivOriginalImage.setImageBitmap(bitmap);
        } catch (Exception e) {
            Log.e(TAG, "显示图片失败", e);
            showError("图片加载失败");
        }
    }
    
    private void startRecognition() {
        showProgress(true);
        
        // 压缩图片并进行Base64编码
        executorService.execute(() -> {
            try {
                String imageBase64 = ApiUtils.imageToBase64(croppedImagePath);
                if (imageBase64 == null) {
                    runOnUiThread(() -> {
                        showProgress(false);
                        showError("图片编码失败");
                    });
                    return;
                }
                
                // 调用百度API进行车牌识别
                recognizeLicensePlate(imageBase64);
            } catch (Exception e) {
                Log.e(TAG, "图片处理异常", e);
                runOnUiThread(() -> {
                    showProgress(false);
                    showError("图片处理异常");
                });
            }
        });
    }
    
    private void recognizeLicensePlate(String imageBase64) {
        BaiduApiService apiService = ApiUtils.getApiService();
        // 将布尔值转换为字符串格式"true"/"false"传递给API
        Call<LicensePlateResponse> call = apiService.recognizeLicensePlate(
                accessToken,  // accessToken作为@Query参数
                String.valueOf(isMultiDetect),  // 转换为字符串格式
                imageBase64  // 纯image字符串，不是带前缀的
        );
        
        call.enqueue(new Callback<LicensePlateResponse>() {
            @Override
            public void onResponse(Call<LicensePlateResponse> call, Response<LicensePlateResponse> response) {
                showProgress(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    LicensePlateResponse licensePlateResponse = response.body();
                    
                    if (licensePlateResponse.getErrorCode() == 0) {
                        // 识别成功
                        List<LicensePlateResult> plateResults = licensePlateResponse.toLicensePlateResults();
                        // 添加日志记录识别结果数量
                        Log.d(TAG, "识别结果数量: " + (plateResults != null ? plateResults.size() : 0));
                        Log.d(TAG, "isMultiDetect参数值: " + isMultiDetect);
                        Log.d(TAG, "API返回的wordsResultNum: " + licensePlateResponse.getWordsResultNum());
                        
                        if (plateResults != null && !plateResults.isEmpty()) {
                            // 保存识别结果到数据库
                            saveRecognitionResult(plateResults);
                            
                            // 显示识别结果
                            if (plateResults.size() == 1) {
                                showSingleResult(plateResults.get(0));
                            } else {
                                showMultipleResults(plateResults);
                            }
                        } else {
                            showError("未能识别到车牌");
                        }
                    } else {
                        showError("识别失败: " + licensePlateResponse.getErrorMsg());
                    }
                } else {
                    showError("API调用失败: " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<LicensePlateResponse> call, Throwable t) {
                showProgress(false);
                Log.e(TAG, "网络请求失败", t);
                showError("网络请求失败: " + t.getMessage());
            }
        });
    }
    
    private void showSingleResult(LicensePlateResult result) {
        // 切换视图可见性
        layoutSingleResult.setVisibility(View.VISIBLE);
        layoutMultipleResults.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        
        // 设置车牌信息
        tvSinglePlateNumber.setText(result.getPlateNumber());
        tvSinglePlateColor.setText(getPlateColorText(result.getPlateColor()));
        tvSinglePlateType.setText(getPlateTypeText(result.getPlateType()));
        tvSinglePlateConfidence.setText(String.format(getString(R.string.confidence_format), result.getConfidence() * 100));
        
        // 隐藏进度条
        progressBar.setVisibility(View.GONE);
    }
    
    private void showMultipleResults(List<LicensePlateResult> results) {
        // 切换视图可见性
        layoutSingleResult.setVisibility(View.GONE);
        layoutMultipleResults.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        
        // 设置车牌数量
        tvPlateCount.setText(String.format("共识别到 %d 个车牌", results.size()));
        
        // 设置RecyclerView适配器
        rvPlateList.setAdapter(new PlateResultAdapter(results));
        
        // 隐藏进度条
        progressBar.setVisibility(View.GONE);
    }
    
    private void showError(String errorMessage) {
        // 切换视图可见性
        layoutSingleResult.setVisibility(View.GONE);
        layoutMultipleResults.setVisibility(View.GONE);
        layoutError.setVisibility(View.VISIBLE);
        
        // 设置错误消息
        tvErrorMessage.setText(errorMessage);
        
        // 隐藏进度条
        progressBar.setVisibility(View.GONE);
    }
    
    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
    
    private void copyToClipboard() {
        if (tvSinglePlateNumber != null) {
            String plateNumber = tvSinglePlateNumber.getText().toString();
            copyToClipboard(plateNumber);
        }
    }
    
    private void copyAllToClipboard() {
        // 实现复制所有车牌的逻辑
        StringBuilder allPlates = new StringBuilder();
        if (rvPlateList != null && rvPlateList.getAdapter() != null) {
            PlateResultAdapter adapter = (PlateResultAdapter) rvPlateList.getAdapter();
            for (LicensePlateResult result : adapter.results) {
                allPlates.append(result.getPlateNumber()).append("\n");
            }
            if (allPlates.length() > 0) {
                copyToClipboard(allPlates.toString().trim());
            }
        }
    }
    
    private void copyToClipboard(String text) {
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clipData = ClipData.newPlainText("车牌号码", text);
        clipboardManager.setPrimaryClip(clipData);
        showToast(getString(R.string.toast_copied));
    }
    
    private String getPlateColorText(String color) {
        // 根据颜色代码返回中文名称
        if (color == null) return "未知颜色";
        switch (color.toLowerCase()) {
            case "blue": return "蓝色";
            case "yellow": return "黄色";
            case "black": return "黑色";
            case "white": return "白色";
            case "green": return "绿色";
            default: return color;
        }
    }
    
    private int getImageBackgroundResource(String color) {
        // 根据车牌颜色返回对应的背景drawable
        if (color == null) return R.drawable.plate_background_blue;
        switch (color.toLowerCase()) {
            case "blue": return R.drawable.plate_background_blue;
            case "yellow": return R.drawable.plate_background_yellow;
            case "black": return R.drawable.plate_background_black;
            case "white": return R.drawable.plate_background_white;
            case "green": return R.drawable.plate_background_green;
            default: return R.drawable.plate_background_blue;
        }
    }
    
    private String getPlateTypeText(String type) {
        // 根据类型代码返回中文名称
        if (type == null) return "未知类型";
        // 这里可以根据实际API返回的类型代码进行映射
        return type;
    }
    
    private void saveRecognitionResult(List<LicensePlateResult> plateResults) {
        try {
            // 创建历史记录
            HistoryRecord historyRecord = new HistoryRecord();
            historyRecord.setTimestamp(System.currentTimeMillis());
            
            // 生成缩略图 - 简化调用，跳过缩略图生成
//            String thumbnailPath = ApiUtils.createThumbnail(originalImagePath, this);
//            if (thumbnailPath != null) {
//                historyRecord.setThumbnailPath(thumbnailPath);
//            }
            historyRecord.setImagePath(originalImagePath);
            historyRecord.setPlateCount(plateResults.size());
            
            // 保存到数据库
            viewModel.saveRecognitionResult(historyRecord, plateResults);
            
        } catch (Exception e) {
            Log.e(TAG, "保存识别结果失败", e);
        }
    }
    
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    private void saveImageToGallery() {
        if (originalImagePath == null) {
            showToast(getString(R.string.error_no_image_to_save));
            return;
        }
        
        executorService.execute(() -> {
            try {
                boolean success = ApiUtils.saveImageToGallery(this, originalImagePath);
                runOnUiThread(() -> {
                    if (success) {
                        showToast(getString(R.string.toast_image_saved));
                    } else {
                        showToast(getString(R.string.toast_image_save_failed));
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "保存图片失败", e);
                runOnUiThread(() -> showToast(getString(R.string.toast_image_save_failed)));
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
    
    // 添加内部适配器类处理多结果展示
    private class PlateResultAdapter extends RecyclerView.Adapter<PlateResultAdapter.ViewHolder> {
        private List<LicensePlateResult> results;
        
        public PlateResultAdapter(List<LicensePlateResult> results) {
            this.results = results;
        }
        
        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_plate_result, parent, false);
            return new ViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            LicensePlateResult result = results.get(position);
            holder.tvNumber.setText(result.getPlateNumber());
            holder.tvColor.setText(getPlateColorText(result.getPlateColor()));
            holder.tvType.setText(getPlateTypeText(result.getPlateType()));
        }
        
        @Override
        public int getItemCount() {
            return results.size();
        }
        
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNumber, tvColor, tvType;
            
            ViewHolder(View itemView) {
                super(itemView);
                try {
                    tvNumber = itemView.findViewById(R.id.tv_item_plate_number);
                    tvColor = itemView.findViewById(R.id.tv_item_plate_color);
                    tvType = itemView.findViewById(R.id.tv_item_plate_type);
                } catch (Exception e) {
                    // 忽略错误
                }
            }
        }
    }
}