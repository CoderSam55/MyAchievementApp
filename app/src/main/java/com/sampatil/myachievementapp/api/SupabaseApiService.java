package com.sampatil.myachievementapp.api;

import com.sampatil.myachievementapp.models.Achievement;
import com.sampatil.myachievementapp.models.AuthResponse;
import com.sampatil.myachievementapp.models.User;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseApiService {
    @POST("auth/v1/signup")
    Call<AuthResponse> signUp(@Body Map<String, String> body);

    @POST("auth/v1/token")
    Call<AuthResponse> signIn(@Query("grant_type") String grantType, @Body Map<String, String> body);

    @POST("rest/v1/users")
    Call<Void> createUser(@Header("Authorization") String token,
                          @Header("Prefer") String prefer,
                          @Body User user);

    @GET("rest/v1/users")
    Call<List<User>> getUserById(@Header("Authorization") String token,
                                 @Query("id") String idFilter,
                                 @Query("select") String select);

    @GET("rest/v1/users")
    Call<List<User>> getTeachers(@Header("Authorization") String token,
                                 @Query("role") String roleFilter,
                                 @Query("select") String select);

    @POST("rest/v1/achievements")
    Call<Void> createAchievement(@Header("Authorization") String token,
                                 @Header("Prefer") String prefer,
                                 @Body Achievement achievement);

    @GET("rest/v1/achievements")
    Call<List<Achievement>> getStudentAchievements(@Header("Authorization") String token,
                                                   @Query("student_id") String studentIdFilter,
                                                   @Query("select") String select);

    @GET("rest/v1/achievements")
    Call<List<Achievement>> getTeacherAchievements(@Header("Authorization") String token,
                                                   @Query("teacher_id") String teacherIdFilter,
                                                   @Query("select") String select);

    @GET("rest/v1/achievements")
    Call<List<Achievement>> getAchievementById(@Header("Authorization") String token,
                                               @Query("id") String idFilter,
                                               @Query("select") String select);

    @PATCH("rest/v1/achievements")
    Call<Void> updateAchievementStatus(@Header("Authorization") String token,
                                       @Query("id") String idFilter,
                                       @Body Map<String, String> body);

    @retrofit2.http.DELETE("rest/v1/achievements")
    Call<Void> deleteAchievement(@Header("Authorization") String token,
                                 @Query("id") String idFilter);
}
