package com.example.preparationexam.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preparationexam.R;
import com.example.preparationexam.data.model.SubtopicListItem;

import java.util.ArrayList;
import java.util.List;

public class SubtopicAdapter extends RecyclerView.Adapter<SubtopicAdapter.SubtopicViewHolder> {

    public interface OnTheoryClick {
        void onClick(SubtopicListItem item);
    }

    private final List<SubtopicListItem> items = new ArrayList<>();
    private final OnTheoryClick listener;

    public SubtopicAdapter(OnTheoryClick listener) {
        this.listener = listener;
    }

    public void submit(List<SubtopicListItem> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SubtopicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subtopic, parent, false);
        return new SubtopicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubtopicViewHolder holder, int position) {
        SubtopicListItem item = items.get(position);
        holder.title.setText(item.subtopic);
        holder.examType.setText(item.examType);
        holder.progressBar.setProgress(item.progressPercent);
        if (item.progressPercent < 100) {
            holder.progressText.setText("Прогресс: " + item.progressPercent + "%");
        } else {
            holder.progressText.setText("Завершено");
        }
        holder.ratingBar.setRating(item.difficulty);
        holder.difficultyText.setText("Сложность: " + item.difficulty + "/5");
        holder.theoryBtn.setOnClickListener(v -> listener.onClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SubtopicViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView examType;
        ProgressBar progressBar;
        TextView progressText;
        RatingBar ratingBar;
        TextView difficultyText;
        Button theoryBtn;

        SubtopicViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvSubtopicTitle);
            examType = itemView.findViewById(R.id.tvSubtopicExam);
            progressBar = itemView.findViewById(R.id.pbSubtopic);
            progressText = itemView.findViewById(R.id.tvSubtopicProgress);
            ratingBar = itemView.findViewById(R.id.rbDifficulty);
            difficultyText = itemView.findViewById(R.id.tvDifficulty);
            theoryBtn = itemView.findViewById(R.id.btnTheory);
        }
    }
}
