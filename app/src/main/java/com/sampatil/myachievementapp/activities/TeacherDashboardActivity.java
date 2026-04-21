package com.sampatil.myachievementapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.sampatil.myachievementapp.R;
import com.sampatil.myachievementapp.adapters.TeacherAchievementAdapter;
import com.sampatil.myachievementapp.api.ApiClient;
import com.sampatil.myachievementapp.api.SupabaseApiService;
import com.sampatil.myachievementapp.databinding.ActivityTeacherDashboardBinding;
import com.sampatil.myachievementapp.models.Achievement;
import com.sampatil.myachievementapp.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherDashboardActivity extends AppCompatActivity {
    private ActivityTeacherDashboardBinding binding;
    private SessionManager sessionManager;
    private SupabaseApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTeacherDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(SupabaseApiService.class);

        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                sessionManager.clearSession();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }
            return false;
        });

        binding.tvWelcome.setText("Welcome, " + sessionManager.getName());

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAchievements();
    }

    private void loadAchievements() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + sessionManager.getToken();
        String teacherIdFilter = "eq." + sessionManager.getUid();

        apiService.getTeacherAchievements(authHeader, teacherIdFilter, "*").enqueue(new Callback<List<Achievement>>() {
            @Override
            public void onResponse(Call<List<Achievement>> call, Response<List<Achievement>> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    TeacherAchievementAdapter adapter = new TeacherAchievementAdapter(
                        TeacherDashboardActivity.this, 
                        response.body(), 
                        achievement -> {
                            Intent intent = new Intent(TeacherDashboardActivity.this, AchievementDetailActivity.class);
                            intent.putExtra("ACHIEVEMENT_ID", achievement.getId());
                            startActivity(intent);
                        });
                    binding.recyclerView.setAdapter(adapter);
                } else {
                    Toast.makeText(TeacherDashboardActivity.this, "Failed to load achievements", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Achievement>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(TeacherDashboardActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
