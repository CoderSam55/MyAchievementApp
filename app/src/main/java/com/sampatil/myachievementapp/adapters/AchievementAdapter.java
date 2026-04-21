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
import com.sampatil.myachievementapp.models.Achievement;

import java.util.List;

public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.ViewHolder> {
    private final Context context;
    private final List<Achievement> achievements;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Achievement achievement);
    }

    public AchievementAdapter(Context context, List<Achievement> achievements, OnItemClickListener listener) {
        this.context = context;
        this.achievements = achievements;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_achievement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Achievement achievement = achievements.get(position);
        holder.tvTitle.setText(achievement.getTitle());
        holder.tvCategory.setText(achievement.getCategory());
        holder.tvDate.setText(achievement.getDate());
        
        String status = achievement.getStatus() != null ? achievement.getStatus() : "pending";
        holder.tvStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1));
        
        GradientDrawable bgShape = (GradientDrawable) holder.tvStatus.getBackground();
        switch (status.toLowerCase()) {
            case "approved":
                bgShape.setColor(Color.parseColor("#4CAF50")); // Green
                holder.tvStatus.setTextColor(Color.WHITE);
                holder.tvRemark.setVisibility(View.GONE);
                break;
            case "rejected":
                bgShape.setColor(Color.parseColor("#F44336")); // Red
                holder.tvStatus.setTextColor(Color.WHITE);
                if (achievement.getRemark() != null && !achievement.getRemark().isEmpty()) {
                    holder.tvRemark.setVisibility(View.VISIBLE);
                    holder.tvRemark.setText("Remark: " + achievement.getRemark());
                } else {
                    holder.tvRemark.setVisibility(View.GONE);
                }
                break;
            default: // pending
                bgShape.setColor(Color.parseColor("#FFC107")); // Amber
                holder.tvStatus.setTextColor(Color.BLACK);
                holder.tvRemark.setVisibility(View.GONE);
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(achievement);
            }
        });
    }

    @Override
    public int getItemCount() {
        return achievements.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDate, tvStatus, tvRemark;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvRemark = itemView.findViewById(R.id.tvRemark);
        }
    }
}
