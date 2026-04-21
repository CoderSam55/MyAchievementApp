package com.sampatil.myachievementapp.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.sampatil.myachievementapp.R;
import com.sampatil.myachievementapp.databinding.ActivityStudentDashboardBinding;
import com.sampatil.myachievementapp.utils.SessionManager;

public class StudentDashboardActivity extends AppCompatActivity {
    private ActivityStudentDashboardBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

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

        binding.btnUpload.setOnClickListener(v -> 
            startActivity(new Intent(this, UploadAchievementActivity.class)));

        binding.btnMyAchievements.setOnClickListener(v -> 
            startActivity(new Intent(this, MyAchievementsActivity.class)));
    }
}
