package com.sampatil.myachievementapp.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.sampatil.myachievementapp.api.ApiClient;
import com.sampatil.myachievementapp.api.SupabaseApiService;
import com.sampatil.myachievementapp.databinding.ActivityAchievementDetailBinding;
import com.sampatil.myachievementapp.models.Achievement;
import com.sampatil.myachievementapp.models.User;
import com.sampatil.myachievementapp.utils.SessionManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AchievementDetailActivity extends AppCompatActivity {
    private ActivityAchievementDetailBinding binding;
    private SessionManager sessionManager;
    private SupabaseApiService apiService;
    private String achievementId;
    private Achievement currentAchievement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAchievementDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(SupabaseApiService.class);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        achievementId = getIntent().getStringExtra("ACHIEVEMENT_ID");
        if (achievementId != null) {
            loadAchievementDetails();
        }

        binding.btnApprove.setOnClickListener(v -> updateStatus("approved"));
        binding.btnReject.setOnClickListener(v -> updateStatus("rejected"));
        binding.btnDelete.setOnClickListener(v -> deleteAchievement());
    }

    private void loadAchievementDetails() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + sessionManager.getToken();

        apiService.getAchievementById(authHeader, "eq." + achievementId, "*").enqueue(new Callback<List<Achievement>>() {
            @Override
            public void onResponse(Call<List<Achievement>> call, Response<List<Achievement>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    currentAchievement = response.body().get(0);
                    loadStudentName(authHeader, currentAchievement.getStudentId());
                } else {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(AchievementDetailActivity.this, "Failed to load details", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Achievement>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AchievementDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadStudentName(String authHeader, String studentId) {
        apiService.getUserById(authHeader, "eq." + studentId, "name").enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                binding.progressBar.setVisibility(View.GONE);
                String studentName = "Unknown Student";
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    studentName = response.body().get(0).getName();
                }
                displayData(studentName);
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                displayData("Unknown Student");
            }
        });
    }

    private void displayData(String studentName) {
        binding.tvStudentName.setText(studentName);
        binding.tvTitle.setText(currentAchievement.getTitle());
        binding.tvCategoryDate.setText(currentAchievement.getCategory() + " • " + currentAchievement.getDate());
        binding.tvDescription.setText(currentAchievement.getDescription());

        String fileUrl = currentAchievement.getFileUrl();
        if (fileUrl != null) {
            if (fileUrl.toLowerCase().endsWith(".pdf")) {
                binding.btnOpenPdf.setVisibility(View.VISIBLE);
                binding.imageView.setVisibility(View.GONE);
                binding.btnOpenPdf.setOnClickListener(v -> {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(fileUrl));
                    startActivity(browserIntent);
                });
            } else {
                binding.imageView.setVisibility(View.VISIBLE);
                binding.btnOpenPdf.setVisibility(View.GONE);
                Glide.with(this).load(fileUrl).into(binding.imageView);
            }
        }

        String status = currentAchievement.getStatus() != null ? currentAchievement.getStatus().toLowerCase() : "pending";
        if (status.equals("pending")) {
            if ("teacher".equals(sessionManager.getRole())) {
                binding.layoutAction.setVisibility(View.VISIBLE);
                binding.tvStatusBadge.setVisibility(View.GONE);
            } else {
                binding.layoutAction.setVisibility(View.GONE);
                binding.tvStatusBadge.setVisibility(View.VISIBLE);
                binding.tvStatusBadge.setText("PENDING");
                
                GradientDrawable bgShape = (GradientDrawable) binding.tvStatusBadge.getBackground();
                bgShape.setColor(Color.parseColor("#FFC107"));
                binding.tvStatusBadge.setTextColor(Color.BLACK);
            }
            binding.tvReadOnlyRemark.setVisibility(View.GONE);
        } else {
            binding.layoutAction.setVisibility(View.GONE);
            binding.tvStatusBadge.setVisibility(View.VISIBLE);
            binding.tvStatusBadge.setText(status.toUpperCase());
            
            GradientDrawable bgShape = (GradientDrawable) binding.tvStatusBadge.getBackground();
            if (status.equals("approved")) {
                bgShape.setColor(Color.parseColor("#4CAF50"));
                binding.tvStatusBadge.setTextColor(Color.WHITE);
                binding.btnDelete.setVisibility(View.GONE);
            } else if (status.equals("rejected")) {
                bgShape.setColor(Color.parseColor("#F44336"));
                binding.tvStatusBadge.setTextColor(Color.WHITE);
                binding.btnDelete.setVisibility(View.VISIBLE);
            }
            
            if (currentAchievement.getRemark() != null && !currentAchievement.getRemark().isEmpty()) {
                binding.tvReadOnlyRemark.setVisibility(View.VISIBLE);
                binding.tvReadOnlyRemark.setText("Remark: " + currentAchievement.getRemark());
            } else {
                binding.tvReadOnlyRemark.setVisibility(View.GONE);
            }
        }
    }

    private void updateStatus(String status) {
        String remark = binding.etRemark.getText().toString().trim();
        
        binding.progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + sessionManager.getToken();
        
        Map<String, String> body = new HashMap<>();
        body.put("status", status);
        if (!remark.isEmpty()) {
            body.put("remark", remark);
        }

        apiService.updateAchievementStatus(authHeader, "eq." + achievementId, body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AchievementDetailActivity.this, "Achievement " + status + "!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AchievementDetailActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AchievementDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteAchievement() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + sessionManager.getToken();

        apiService.deleteAchievement(authHeader, "eq." + achievementId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AchievementDetailActivity.this, "Certificate deleted!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AchievementDetailActivity.this, "Failed to delete certificate", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AchievementDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
