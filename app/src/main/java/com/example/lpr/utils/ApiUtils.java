package com.example.lpr.utils;

import android.content.Context;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;

import com.example.lpr.api.BaiduApiService;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * API和网络请求工具类
 */
public class ApiUtils {
    private static Retrofit retrofit;
    private static final String BASE_URL = "https://aip.baidubce.com/";
    
    /**
     * 获取Retrofit实例
     */
    public static BaiduApiService getApiService() {
        if (retrofit == null) {
            // 创建日志拦截器
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            // 创建OkHttpClient
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build();
            
            // 创建Retrofit实例
        retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return retrofit.create(BaiduApiService.class);
    }
    
    /**
     * 压缩图片并转换为Base64编码
     */
    public static String compressAndEncodeImage(String imagePath) {
        try {
            // 压缩图片
            Bitmap bitmap = compressImage(imagePath);
            
            // 转换为Base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
            byte[] imageBytes = baos.toByteArray();
            baos.close();
            
            return Base64.encodeToString(imageBytes, Base64.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 压缩图片，确保图片大小不超过4MB
     */
    private static Bitmap compressImage(String imagePath) {
        // 首先获取图片的原始尺寸
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(imagePath, options);
        
        // 计算缩放比例
        int scaleFactor = 1;
        int maxDimension = 1920; // 最大尺寸
        
        int width = options.outWidth;
        int height = options.outHeight;
        
        if (width > maxDimension || height > maxDimension) {
            int widthRatio = Math.round((float) width / (float) maxDimension);
            int heightRatio = Math.round((float) height / (float) maxDimension);
            scaleFactor = Math.min(widthRatio, heightRatio);
        }
        
        // 使用计算的缩放比例加载图片
        options.inJustDecodeBounds = false;
        options.inSampleSize = scaleFactor;
        options.inPreferredConfig = Bitmap.Config.RGB_565; // 减少内存占用
        
        return BitmapFactory.decodeFile(imagePath, options);
    }
    
    /**
     * 创建临时图片文件
     */
    public static File createImageFile(Context context) throws IOException {
        // 创建时间戳文件名
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        
        // 获取存储目录
        File storageDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), Constants.IMAGE_DIRECTORY);
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }
        
        // 创建临时文件
        File image = File.createTempFile(
                imageFileName,
                ".jpg",
                storageDir
        );
        
        return image;
    }
    
    /**
     * 创建缩略图
     */
    public static String createThumbnail(String originalPath, Context context) throws IOException {
        // 加载原始图片
        Bitmap originalBitmap = BitmapFactory.decodeFile(originalPath);
        
        // 计算缩略图尺寸
        int thumbnailWidth = 150;
        int thumbnailHeight = 150;
        
        // 创建缩略图
        Bitmap thumbnail = Bitmap.createScaledBitmap(
                originalBitmap,
                thumbnailWidth,
                thumbnailHeight,
                true
        );
        
        // 保存缩略图
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String thumbnailFileName = "THUMB_" + timeStamp + ".jpg";
        File storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File thumbnailFile = new File(storageDir, thumbnailFileName);
        
        // 写入文件
        FileOutputStream fos = new FileOutputStream(thumbnailFile);
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 80, fos);
        fos.close();
        
        // 释放资源
        originalBitmap.recycle();
        thumbnail.recycle();
        
        return thumbnailFile.getAbsolutePath();
    }
    
    /**
     * 将图片保存到相册
     * @param context 上下文
     * @param imagePath 图片路径
     * @return 是否保存成功
     */
    public static boolean saveImageToGallery(Context context, String imagePath) {
        try {
            // 解码图片
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            if (bitmap == null) {
                return false;
            }
            
            // 保存到相册
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                // Android 10及以上使用MediaStore
                android.content.ContentResolver resolver = context.getContentResolver();
                android.content.ContentValues contentValues = new android.content.ContentValues();
                contentValues.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, "LPR_" + System.currentTimeMillis() + ".jpg");
                contentValues.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                contentValues.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + File.separator + Constants.IMAGE_DIRECTORY);
                
                android.net.Uri imageUri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                if (imageUri == null) {
                    bitmap.recycle();
                    return false;
                }
                
                java.io.OutputStream outputStream = resolver.openOutputStream(imageUri);
                if (outputStream == null) {
                    bitmap.recycle();
                    return false;
                }
                
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                outputStream.close();
                bitmap.recycle();
                
                return true;
            } else {
                // Android 9及以下使用传统方法
                String savePath = Environment.getExternalStorageDirectory().getPath() + 
                                 File.separator + Environment.DIRECTORY_PICTURES + 
                                 File.separator + Constants.IMAGE_DIRECTORY + File.separator;
                
                File dir = new File(savePath);
                if (!dir.exists()) {
                    if (!dir.mkdirs()) {
                        bitmap.recycle();
                        return false;
                    }
                }
                
                String fileName = "LPR_" + System.currentTimeMillis() + ".jpg";
                File imageFile = new File(savePath + fileName);
                
                FileOutputStream outputStream = new FileOutputStream(imageFile);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                outputStream.flush();
                outputStream.close();
                bitmap.recycle();
                
                // 通知相册更新
                android.media.MediaScannerConnection.scanFile(context, new String[]{imageFile.getAbsolutePath()}, null, null);
                
                return true;
            }
        } catch (Exception e) {
            android.util.Log.e("ApiUtils", "保存图片到相册失败", e);
            return false;
        }
    }
    
    /**
     * 格式化日期时间
     */
    public static String formatDateTime(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(date);
    }
}