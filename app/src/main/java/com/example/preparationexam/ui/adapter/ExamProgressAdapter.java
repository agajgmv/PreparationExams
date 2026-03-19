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
import com.example.preparationexam.data.model.SubjectProgressItem;

import java.util.ArrayList;
import java.util.List;

public class ExamProgressAdapter extends RecyclerView.Adapter<ExamProgressAdapter.ExamViewHolder> {

    public interface OnSubjectClickListener {
        void onOpenSubject(SubjectProgressItem item);
    }

    public interface OnSubjectsSelectClickListener {
        void onOpenSubjectsSelection();
    }

    private final List<SubjectProgressItem> items = new ArrayList<>();
    private final OnSubjectClickListener subjectClickListener;
    private final OnSubjectsSelectClickListener subjectsClickListener;

    public ExamProgressAdapter(OnSubjectClickListener subjectClickListener,
                               OnSubjectsSelectClickListener subjectsClickListener) {
        this.subjectClickListener = subjectClickListener;
        this.subjectsClickListener = subjectsClickListener;
    }

    public void submit(List<SubjectProgressItem> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exam_progress, parent, false);
        return new ExamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        SubjectProgressItem item = items.get(position);
        holder.examTitle.setText(item.subject + " (" + item.examType + ")");
        holder.progressBar.setProgress(item.progressPercent);
        holder.percentText.setText(item.progressPercent + "%");
        holder.openSubjectBtn.setOnClickListener(v -> subjectClickListener.onOpenSubject(item));
        holder.chooseSubjectsBtn.setOnClickListener(v -> subjectsClickListener.onOpenSubjectsSelection());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ExamViewHolder extends RecyclerView.ViewHolder {
        TextView examTitle;
        ProgressBar progressBar;
        TextView percentText;
        Button openSubjectBtn;
        Button chooseSubjectsBtn;

        ExamViewHolder(@NonNull View itemView) {
            super(itemView);
            examTitle = itemView.findViewById(R.id.tvExamTitle);
            progressBar = itemView.findViewById(R.id.pbExam);
            percentText = itemView.findViewById(R.id.tvExamPercent);
            openSubjectBtn = itemView.findViewById(R.id.btnOpenSubject);
            chooseSubjectsBtn = itemView.findViewById(R.id.btnChooseSubjects);
        }
    }
}