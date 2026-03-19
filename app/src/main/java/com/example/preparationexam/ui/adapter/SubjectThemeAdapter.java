package com.example.preparationexam.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preparationexam.R;
import com.example.preparationexam.data.model.ThemeProgressItem;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class SubjectThemeAdapter extends RecyclerView.Adapter<SubjectThemeAdapter.ThemeViewHolder> {

    public interface Listener {
        void onThemeSelected(String theme);

        void onThemeOpen(String theme);
    }

    private final List<ThemeProgressItem> items = new ArrayList<>();
    private final Listener listener;
    private String selectedTheme;

    public SubjectThemeAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<ThemeProgressItem> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    public void setSelectedTheme(String selectedTheme) {
        this.selectedTheme = selectedTheme;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ThemeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject_theme, parent, false);
        return new ThemeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ThemeViewHolder holder, int position) {
        ThemeProgressItem item = items.get(position);
        boolean isSelected = item.theme.equals(selectedTheme);

        holder.title.setText(item.theme);
        holder.progressBar.setProgress(item.progressPercent);
        holder.progressText.setText("Прогресс: " + item.progressPercent + "%");
        holder.cardView.setStrokeWidth(isSelected ? 4 : 1);

        View.OnClickListener selectListener = v -> listener.onThemeSelected(item.theme);
        holder.cardView.setOnClickListener(selectListener);
        holder.itemView.setOnClickListener(selectListener);
        holder.openButton.setOnClickListener(v -> listener.onThemeOpen(item.theme));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ThemeViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView cardView;
        final TextView title;
        final ProgressBar progressBar;
        final TextView progressText;
        final Button openButton;

        ThemeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardTheme);
            title = itemView.findViewById(R.id.tvThemeTitle);
            progressBar = itemView.findViewById(R.id.pbThemeProgress);
            progressText = itemView.findViewById(R.id.tvThemeProgress);
            openButton = itemView.findViewById(R.id.btnOpenSubtopics);
        }
    }
}
