package com.example.lpr;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.example.lpr.api.ApiUtils;
import com.example.lpr.api.BaiduApiService;
import com.example.lpr.api.TokenResponse;
import com.example.lpr.utils.Constants;
import com.example.lpr.utils.PermissionUtils;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    
    private Button btnCamera, btnGallery, btnHistory;
    private CheckBox cbMultiDetect;
    private TextView tvApiStatus;
    private ImageView ivPreview;
    
    private String currentImagePath;
    private boolean isMultiDetect = false; // 使用默认值false
    private String accessToken = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        setupListeners();
        checkPermissions();
        requestAccessToken();
    }
    
    private void initViews() {
        btnCamera = findViewById(R.id.btn_camera);
        btnGallery = findViewById(R.id.btn_gallery);
        btnHistory = findViewById(R.id.btn_history);
        cbMultiDetect = findViewById(R.id.cb_multi_detect);
        tvApiStatus = findViewById(R.id.tv_api_status);
        ivPreview = findViewById(R.id.iv_preview);
        
        cbMultiDetect.setChecked(isMultiDetect);
    }
    
    private void setupListeners() {
        btnCamera.setOnClickListener(v -> handleCameraClick());
        btnGallery.setOnClickListener(v -> handleGalleryClick());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        
        cbMultiDetect.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isMultiDetect = isChecked;
        });
    }
    
    private void checkPermissions() {
        // 检查并请求相机权限
        if (!PermissionUtils.hasCameraPermission(this)) {
            PermissionUtils.requestCameraPermission(this, Constants.REQUEST_CAMERA_PERMISSION);
        }
        
        // 检查并请求存储权限
        if (!PermissionUtils.hasStoragePermission(this)) {
            PermissionUtils.requestStoragePermission(this, Constants.REQUEST_STORAGE_PERMISSION);
        }
    }
    
    private void requestAccessToken() {
        tvApiStatus.setText(getString(R.string.api_status_connecting));
        
        BaiduApiService apiService = ApiUtils.getApiService();
        Call<TokenResponse> call = apiService.getAccessToken(
                "client_credentials",
                Constants.API_KEY,
                Constants.SECRET_KEY
        );
        
        call.enqueue(new Callback<TokenResponse>() {
            @Override
            public void onResponse(Call<TokenResponse> call, Response<TokenResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getAccessToken() != null) {
                    accessToken = response.body().getAccessToken();
                    tvApiStatus.setText(getString(R.string.api_status_connected));
                    tvApiStatus.setTextColor(getResources().getColor(R.color.success_color));
                    Log.d(TAG, "获取AccessToken成功");
                } else {
                    tvApiStatus.setText(getString(R.string.api_status_failed));
                    tvApiStatus.setTextColor(getResources().getColor(R.color.error_color));
                    Log.e(TAG, "获取AccessToken失败: " + response.message());
                    showToast(getString(R.string.error_api_connection_failed));
                }
            }
            
            @Override
            public void onFailure(Call<TokenResponse> call, Throwable t) {
                tvApiStatus.setText(getString(R.string.api_status_failed));
                tvApiStatus.setTextColor(getResources().getColor(R.color.error_color));
                Log.e(TAG, "获取AccessToken异常: " + t.getMessage());
                showToast(getString(R.string.error_network_exception));
            }
        });
    }
    
    private void handleCameraClick() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {
                showToast(getString(R.string.permission_camera_rationale));
            }
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.CAMERA}, Constants.REQUEST_CAMERA_PERMISSION);
            return;
        }
        
        dispatchTakePictureIntent();
    }
    
    private void handleGalleryClick() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, 
                    Manifest.permission.READ_EXTERNAL_STORAGE)) {
                showToast(getString(R.string.permission_storage_rationale));
            }
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, Constants.REQUEST_STORAGE_PERMISSION);
            return;
        }
        
        dispatchPickImageIntent();
    }
    
    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
                currentImagePath = photoFile.getAbsolutePath();
            } catch (IOException ex) {
                Log.e(TAG, "创建照片文件失败", ex);
                showToast(getString(R.string.error_image_processing_exception));
                return;
            }
            
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.example.lpr.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, Constants.REQUEST_CAPTURE_IMAGE);
            }
        } else {
            showToast("未找到相机应用");
        }
    }
    
    private void dispatchPickImageIntent() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, Constants.REQUEST_PICK_IMAGE);
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode != RESULT_OK) {
            return;
        }
        
        switch (requestCode) {
            case Constants.REQUEST_CAPTURE_IMAGE:
                if (currentImagePath != null) {
                    // 创建缩略图并显示预览
                    try {
                        Bitmap thumbnail = ApiUtils.createThumbnail(currentImagePath, Constants.DEFAULT_THUMBNAIL_SIZE);
                        if (thumbnail != null) {
                            ivPreview.setImageBitmap(thumbnail);
                        } else {
                            // 如果缩略图创建失败，使用原图
                            Glide.with(this).load(currentImagePath).into(ivPreview);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "创建缩略图失败", e);
                        Glide.with(this).load(currentImagePath).into(ivPreview);
                    }
                    // 开始识别
                    startRecognition(currentImagePath);
                }
                break;
                
            case Constants.REQUEST_PICK_IMAGE:
                if (data != null && data.getData() != null) {
                    Uri imageUri = data.getData();
                    try {
                        // 保存URI为文件路径
                        String imagePath = ApiUtils.getPathFromUri(this, imageUri);
                        if (imagePath != null) {
                            currentImagePath = imagePath;
                            // 创建缩略图并显示预览
                            Bitmap thumbnail = ApiUtils.createThumbnail(currentImagePath, Constants.DEFAULT_THUMBNAIL_SIZE);
                            if (thumbnail != null) {
                                ivPreview.setImageBitmap(thumbnail);
                            } else {
                                // 如果缩略图创建失败，使用原图
                                Glide.with(this).load(imageUri).into(ivPreview);
                            }
                            // 开始识别
                            startRecognition(currentImagePath);
                        } else {
                            showToast(getString(R.string.error_image_loading_failed));
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "处理选择的图片失败", e);
                        showToast(getString(R.string.error_image_processing_exception));
                    }
                }
                break;
        }
    }
    
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        currentImagePath = image.getAbsolutePath();
        return image;
    }
    
    private void startRecognition(String imagePath) {
        if (accessToken == null) {
            showToast(getString(R.string.error_api_not_connected));
            return;
        }
        
        Intent intent = new Intent(MainActivity.this, ResultActivity.class);
        intent.putExtra(Constants.KEY_IMAGE_PATH, imagePath);
        intent.putExtra(Constants.KEY_MULTI_DETECT, isMultiDetect);
        intent.putExtra("access_token", accessToken);
        startActivity(intent);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        switch (requestCode) {
            case Constants.REQUEST_CAMERA_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    showToast(getString(R.string.permission_camera_granted));
                } else {
                    showToast(getString(R.string.permission_camera_denied));
                }
                break;
                
            case Constants.REQUEST_STORAGE_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    showToast(getString(R.string.permission_storage_granted));
                } else {
                    showToast(getString(R.string.permission_storage_denied));
                }
                break;
        }
    }
    
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // 重置预览图
        ivPreview.setImageResource(R.drawable.ic_placeholder);
        // 如果accessToken为空，重新请求
        if (accessToken == null) {
            requestAccessToken();
        }
    }
}