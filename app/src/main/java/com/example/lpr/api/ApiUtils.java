package com.example.lpr.api;

import android.content.Context;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;

import com.example.lpr.utils.Constants;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * API工具类，提供API服务和图片处理功能
 */
public class ApiUtils {
    private static final String TAG = "ApiUtils";
    private static Retrofit retrofit = null;

    /**
     * 获取API服务实例
     */
    public static BaiduApiService getApiService() {
        if (retrofit == null) {
            // 创建日志拦截器
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY); // 记录请求和响应的完整内容
            
            // 创建OkHttpClient并添加日志拦截器
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build();
            
            // 创建Gson实例，自定义配置
            Gson gson = new GsonBuilder()
                    .setLenient() // 设置宽松模式，增强兼容性
                    .create();
            
            retrofit = new Retrofit.Builder()
                    .baseUrl(Constants.BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();
        }
        return retrofit.create(BaiduApiService.class);
    }

    /**
     * 将图片URI转换为文件路径
     */
    public static String getPathFromUri(Context context, Uri uri) {
        if (uri == null) {
            return null;
        }

        // 直接从URI获取文件路径
        String path = null;
        String[] projection = {MediaStore.Images.Media.DATA};

        try (Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                path = cursor.getString(columnIndex);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting path from URI", e);
            // 如果传统方式失败，尝试读取URI并保存为临时文件
            path = saveUriToTempFile(context, uri);
        }

        return path;
    }

    /**
     * 将URI保存为临时文件
     */
    private static String saveUriToTempFile(Context context, Uri uri) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                return null;
            }

            File tempFile = File.createTempFile(
                    "temp_image_", 
                    ".jpg", 
                    context.getExternalCacheDir()
            );

            try (OutputStream outputStream = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }

            inputStream.close();
            return tempFile.getAbsolutePath();
        } catch (IOException e) {
            Log.e(TAG, "Failed to save URI to temp file", e);
            return null;
        }
    }

    /**
     * 将图片转换为Base64编码
     */
    public static String imageToBase64(String imagePath) {
        try {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            if (bitmap == null) {
                return null;
            }

            // 压缩图片以适应API要求
            bitmap = compressBitmap(bitmap);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
            byte[] bytes = baos.toByteArray();
            bitmap.recycle();

            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            Log.e(TAG, "Error converting image to Base64", e);
            return null;
        }
    }

    /**
     * 压缩图片以适应API要求
     */
    private static Bitmap compressBitmap(Bitmap bitmap) {
        int maxWidth = Constants.MAX_IMAGE_WIDTH;
        int maxHeight = Constants.MAX_IMAGE_HEIGHT;

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float scaleWidth = ((float) maxWidth) / width;
        float scaleHeight = ((float) maxHeight) / height;
        float scale = Math.min(scaleWidth, scaleHeight);

        if (scale < 1) {
            Matrix matrix = new Matrix();
            matrix.postScale(scale, scale);
            return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true);
        }

        return bitmap;
    }

    /**
     * 创建缩略图
     */
    public static Bitmap createThumbnail(String imagePath, int size) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(imagePath, options);

            int width = options.outWidth;
            int height = options.outHeight;
            int inSampleSize = 1;

            if (height > size || width > size) {
                final int halfHeight = height / 2;
                final int halfWidth = width / 2;

                while ((halfHeight / inSampleSize) >= size
                        && (halfWidth / inSampleSize) >= size) {
                    inSampleSize *= 2;
                }
            }

            options.inSampleSize = inSampleSize;
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeFile(imagePath, options);
        } catch (Exception e) {
            Log.e(TAG, "Error creating thumbnail", e);
            return null;
        }
    }

    /**
     * 保存图片到相册
     */
    public static boolean saveImageToGallery(Context context, String imagePath) {
        try {
            // 读取原始图片
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            if (bitmap == null) {
                Log.e(TAG, "Failed to decode bitmap from path: " + imagePath);
                return false;
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = "LPR_" + timeStamp + ".jpg";
            boolean saved;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10及以上使用MediaStore
                ContentResolver resolver = context.getContentResolver();
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, imageFileName);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + File.separator + Constants.IMAGE_SAVE_DIR);

                Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                if (imageUri == null) {
                    bitmap.recycle();
                    Log.e(TAG, "Failed to insert image URI");
                    return false;
                }

                try (OutputStream outputStream = resolver.openOutputStream(imageUri)) {
                    saved = bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                }

                // 通知媒体扫描器
                if (saved) {
                    MediaScannerConnection.scanFile(
                            context, 
                            new String[]{imageUri.toString()}, 
                            new String[]{"image/jpeg"}, 
                            null
                    );
                }
            } else {
                // 低版本使用传统文件保存
                File picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
                File saveDir = new File(picturesDir, Constants.IMAGE_SAVE_DIR);
                if (!saveDir.exists() && !saveDir.mkdirs()) {
                    bitmap.recycle();
                    Log.e(TAG, "Failed to create directory: " + saveDir.getAbsolutePath());
                    return false;
                }

                File imageFile = new File(saveDir, imageFileName);
                try (FileOutputStream outputStream = new FileOutputStream(imageFile)) {
                    saved = bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                }

                // 通知媒体扫描器
                if (saved) {
                    MediaScannerConnection.scanFile(
                            context, 
                            new String[]{imageFile.getAbsolutePath()}, 
                            new String[]{"image/jpeg"}, 
                            null
                    );
                }
            }

            bitmap.recycle();
            return saved;
        } catch (Exception e) {
            Log.e(TAG, "Error saving image to gallery", e);
            return false;
        }
    }
}