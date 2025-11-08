package com.example.lpr.api;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * 百度AI API接口定义
 */
public interface BaiduApiService {
    
    /**
     * 获取Access Token
     * @param grantType 固定值：client_credentials
     * @param clientId API Key
     * @param clientSecret Secret Key
     * @return Token响应
     */
    @FormUrlEncoded
    @POST("oauth/2.0/token")
    Call<TokenResponse> getAccessToken(
            @Field("grant_type") String grantType,
            @Field("client_id") String clientId,
            @Field("client_secret") String clientSecret
    );
    
    /**
     * 车牌识别API
     * @param accessToken 访问令牌
     * @param image Base64编码的图片数据
     * @param multiDetect 是否多车牌识别（字符串："true"/"false"）
     * @return 识别结果
     */
    @FormUrlEncoded
    @POST("rest/2.0/ocr/v1/license_plate")
    Call<LicensePlateResponse> recognizeLicensePlate(
            @Query("access_token") String accessToken,
            @Field("multi_detect") String multiDetect,
            @Field("image") String image
    );
}