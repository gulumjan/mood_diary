package com.example.mooddiary.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mooddiary.R;
import com.example.mooddiary.database.MoodEntry;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.MoodViewHolder> {

    private List<MoodEntry> moodEntries;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(MoodEntry entry);
        void onItemLongClick(MoodEntry entry);
    }

    public MoodAdapter(List<MoodEntry> moodEntries) {
        this.moodEntries = moodEntries;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mood, parent, false);
        return new MoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MoodViewHolder holder, int position) {
        MoodEntry entry = moodEntries.get(position);
        holder.bind(entry);
    }

    @Override
    public int getItemCount() {
        return moodEntries.size();
    }

    public void updateData(List<MoodEntry> newEntries) {
        this.moodEntries = newEntries;
        notifyDataSetChanged();
    }

    class MoodViewHolder extends RecyclerView.ViewHolder {
        TextView tvMood, tvDate, tvNote, tvMoodEmoji;

        MoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMood = itemView.findViewById(R.id.tvMood);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvMoodEmoji = itemView.findViewById(R.id.tvMoodEmoji);
        }

        void bind(MoodEntry entry) {
            tvMood.setText(entry.getMood());

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            tvDate.setText(dateFormat.format(new Date(entry.getTimestamp())));

            if (entry.getNote() != null && !entry.getNote().isEmpty()) {
                tvNote.setText(entry.getNote());
                tvNote.setVisibility(View.VISIBLE);
            } else {
                tvNote.setVisibility(View.GONE);
            }

            // Set emoji based on mood
            String emoji = getMoodEmoji(entry.getMoodValue());
            tvMoodEmoji.setText(emoji);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(entry);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onItemLongClick(entry);
                    return true;
                }
                return false;
            });
        }

        private String getMoodEmoji(int moodValue) {
            switch (moodValue) {
                case 5: return "😄";
                case 4: return "🙂";
                case 3: return "😐";
                case 2: return "😔";
                case 1: return "😢";
                default: return "😐";
            }
        }
    }
}