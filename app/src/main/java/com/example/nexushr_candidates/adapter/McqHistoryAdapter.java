package com.example.nexushr_candidates.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nexushr_candidates.R;
import com.example.nexushr_candidates.model.McqAttemptHistory;

import java.util.ArrayList;
import java.util.List;

public class McqHistoryAdapter extends RecyclerView.Adapter<McqHistoryAdapter.HistoryViewHolder> {

    private List<McqAttemptHistory> historyList = new ArrayList<>();

    public McqHistoryAdapter() {
    }

    public void setHistoryList(List<McqAttemptHistory> newHistory) {
        this.historyList = newHistory != null ? newHistory : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mcq_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        McqAttemptHistory history = historyList.get(position);

        holder.tvHistoryDate.setText(history.getDate());
        holder.tvHistoryStatus.setText(history.getStatus());
        holder.tvHistoryRoleLevel.setText("Role: " + history.getJobRole() + " (" + history.getJobLevel() + ")");
        holder.tvHistoryScore.setText("Score: " + history.getScorePercentage() + "% (" + history.getCorrectAnswers() + "/" + history.getTotalQuestions() + ")");

        if ("PASSED".equalsIgnoreCase(history.getStatus())) {
            holder.tvHistoryStatus.setTextColor(android.graphics.Color.parseColor("#059669"));
        } else {
            holder.tvHistoryStatus.setTextColor(android.graphics.Color.parseColor("#DC2626"));
        }
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvHistoryDate, tvHistoryStatus, tvHistoryRoleLevel, tvHistoryScore;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHistoryDate = itemView.findViewById(R.id.tvHistoryDate);
            tvHistoryStatus = itemView.findViewById(R.id.tvHistoryStatus);
            tvHistoryRoleLevel = itemView.findViewById(R.id.tvHistoryRoleLevel);
            tvHistoryScore = itemView.findViewById(R.id.tvHistoryScore);
        }
    }
}