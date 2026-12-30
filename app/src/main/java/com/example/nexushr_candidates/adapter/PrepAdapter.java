package com.example.nexushr_candidates.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nexushr_candidates.R;
import com.example.nexushr_candidates.model.PrepTopic;

import java.util.ArrayList;
import java.util.List;

public class PrepAdapter extends RecyclerView.Adapter<PrepAdapter.PrepViewHolder> {

    public interface OnProgressChangeListener {
        void onProgressChanged(int completedCount, int totalCount);
    }

    private List<PrepTopic> topicList = new ArrayList<>();
    private final OnProgressChangeListener progressChangeListener;

    public PrepAdapter(OnProgressChangeListener listener) {
        this.progressChangeListener = listener;
    }

    public void setTopicList(List<PrepTopic> newTopics) {
        this.topicList = newTopics != null ? newTopics : new ArrayList<>();
        notifyDataSetChanged();
        notifyProgress();
    }

    public void notifyProgress() {
        if (progressChangeListener != null) {
            int completedCount = 0;
            for (PrepTopic topic : topicList) {
                if (topic.isCompleted()) {
                    completedCount++;
                }
            }
            progressChangeListener.onProgressChanged(completedCount, topicList.size());
        }
    }

    @NonNull
    @Override
    public PrepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_prep_topic, parent, false);
        return new PrepViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PrepViewHolder holder, int position) {
        PrepTopic topic = topicList.get(position);

        holder.tvTopicTitle.setText(topic.getTitle());
        holder.tvCategoryChip.setText(topic.getCategory());
        holder.tvExplanation.setText(topic.getExplanation());

        // Checkbox status
        holder.cbTopic.setOnCheckedChangeListener(null);
        holder.cbTopic.setChecked(topic.isCompleted());
        holder.cbTopic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            topic.setCompleted(isChecked);
            notifyProgress();
        });

        // Expand/Collapse status
        boolean isExpanded = topic.isExpanded();
        holder.layoutExplanation.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.ivExpandIcon.setRotation(isExpanded ? 180f : 0f);

        // Card Click -> Toggle Expand
        holder.itemView.setOnClickListener(v -> {
            topic.setExpanded(!topic.isExpanded());
            notifyItemChanged(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return topicList.size();
    }

    static class PrepViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbTopic;
        TextView tvTopicTitle, tvCategoryChip, tvExplanation;
        ImageView ivExpandIcon;
        LinearLayout layoutExplanation;

        public PrepViewHolder(@NonNull View itemView) {
            super(itemView);
            cbTopic = itemView.findViewById(R.id.cbTopic);
            tvTopicTitle = itemView.findViewById(R.id.tvTopicTitle);
            tvCategoryChip = itemView.findViewById(R.id.tvCategoryChip);
            tvExplanation = itemView.findViewById(R.id.tvExplanation);
            ivExpandIcon = itemView.findViewById(R.id.ivExpandIcon);
            layoutExplanation = itemView.findViewById(R.id.layoutExplanation);
        }
    }
}