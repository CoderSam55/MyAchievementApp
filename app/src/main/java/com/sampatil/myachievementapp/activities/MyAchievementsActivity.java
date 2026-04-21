package com.sampatil.myachievementapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.sampatil.myachievementapp.adapters.AchievementAdapter;
import com.sampatil.myachievementapp.api.ApiClient;
import com.sampatil.myachievementapp.api.SupabaseApiService;
import com.sampatil.myachievementapp.databinding.ActivityMyAchievementsBinding;
import com.sampatil.myachievementapp.models.Achievement;
import com.sampatil.myachievementapp.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyAchievementsActivity extends AppCompatActivity {
    private ActivityMyAchievementsBinding binding;
    private SessionManager sessionManager;
    private SupabaseApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyAchievementsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(SupabaseApiService.class);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadMyAchievements();
    }

    private void loadMyAchievements() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + sessionManager.getToken();
        String studentIdFilter = "eq." + sessionManager.getUid();

        apiService.getStudentAchievements(authHeader, studentIdFilter, "*").enqueue(new Callback<List<Achievement>>() {
            @Override
            public void onResponse(Call<List<Achievement>> call, Response<List<Achievement>> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    AchievementAdapter adapter = new AchievementAdapter(MyAchievementsActivity.this, response.body(), achievement -> {
                        android.content.Intent intent = new android.content.Intent(MyAchievementsActivity.this, AchievementDetailActivity.class);
                        intent.putExtra("ACHIEVEMENT_ID", achievement.getId());
                        startActivity(intent);
                    });
                    binding.recyclerView.setAdapter(adapter);
                } else {
                    Toast.makeText(MyAchievementsActivity.this, "Failed to load achievements", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Achievement>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(MyAchievementsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
