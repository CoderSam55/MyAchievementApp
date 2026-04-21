package com.sampatil.myachievementapp.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sampatil.myachievementapp.R;
import com.sampatil.myachievementapp.api.ApiClient;
import com.sampatil.myachievementapp.api.SupabaseApiService;
import com.sampatil.myachievementapp.models.Achievement;
import com.sampatil.myachievementapp.models.User;
import com.sampatil.myachievementapp.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherAchievementAdapter extends RecyclerView.Adapter<TeacherAchievementAdapter.ViewHolder> {
    private final Context context;
    private final List<Achievement> achievements;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Achievement achievement);
    }

    public TeacherAchievementAdapter(Context context, List<Achievement> achievements, OnItemClickListener listener) {
        this.context = context;
        this.achievements = achievements;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_teacher_achievement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Achievement achievement = achievements.get(position);
        holder.tvTitle.setText(achievement.getTitle());
        holder.tvCategory.setText(achievement.getCategory());
        holder.tvDate.setText(achievement.getDate());
        
        // Fetch student name
        SupabaseApiService apiService = ApiClient.getClient().create(SupabaseApiService.class);
        SessionManager sessionManager = new SessionManager(context);
        String authHeader = "Bearer " + sessionManager.getToken();
        
        holder.tvStudentName.setText("Student: Loading...");
        apiService.getUserById(authHeader, "eq." + achievement.getStudentId(), "name").enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    holder.tvStudentName.setText("Student: " + response.body().get(0).getName());
                } else {
                    holder.tvStudentName.setText("Student: Unknown");
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                holder.tvStudentName.setText("Student: Unknown");
            }
        });
        
        String status = achievement.getStatus() != null ? achievement.getStatus() : "pending";
        holder.tvStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1));
        
        GradientDrawable bgShape = (GradientDrawable) holder.tvStatus.getBackground();
        switch (status.toLowerCase()) {
            case "approved":
                bgShape.setColor(Color.parseColor("#4CAF50")); // Green
                holder.tvStatus.setTextColor(Color.WHITE);
                break;
            case "rejected":
                bgShape.setColor(Color.parseColor("#F44336")); // Red
                holder.tvStatus.setTextColor(Color.WHITE);
                break;
            default: // pending
                bgShape.setColor(Color.parseColor("#FFC107")); // Amber
                holder.tvStatus.setTextColor(Color.BLACK);
                break;
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(achievement));
    }

    @Override
    public int getItemCount() {
        return achievements.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvStudentName, tvCategory, tvDate, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
