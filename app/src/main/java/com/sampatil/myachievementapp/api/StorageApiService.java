package com.sampatil.myachievementapp.api;

import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface StorageApiService {
    @PUT("storage/v1/object/achievements-files/{filename}")
    Call<ResponseBody> uploadFile(@Header("Authorization") String token,
                                  @Path("filename") String filename,
                                  @Header("Content-Type") String contentType,
                                  @Body RequestBody file);
}
