package com.example.mooddiary.adapter;

import android.content.res.ColorStateList;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mooddiary.R;
import com.example.mooddiary.database.MoodEntry;
import com.google.android.material.card.MaterialCardView;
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
        MaterialCardView noteContainer;
        View moodIndicator;

        MoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMood = itemView.findViewById(R.id.tvMood);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvMoodEmoji = itemView.findViewById(R.id.tvMoodEmoji);
            noteContainer = itemView.findViewById(R.id.noteContainer);
            moodIndicator = itemView.findViewById(R.id.moodIndicator);
        }

        void bind(MoodEntry entry) {
            tvMood.setText(entry.getMood());

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            tvDate.setText(dateFormat.format(new Date(entry.getTimestamp())));

            // Handle note visibility
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.GINGERBREAD) {
                if (entry.getNote() != null && !entry.getNote().isEmpty()) {
                    tvNote.setText(entry.getNote());
                    noteContainer.setVisibility(View.VISIBLE);
                } else {
                    noteContainer.setVisibility(View.GONE);
                }
            }

            // Set emoji based on mood
            String emoji = getMoodEmoji(entry.getMoodValue());
            tvMoodEmoji.setText(emoji);

            // Set mood indicator color
            int color = getMoodColor(entry.getMoodValue());
            if (moodIndicator != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    moodIndicator.setBackgroundTintList(
                            ColorStateList.valueOf(color)
                    );
                }
            }

            // Click listeners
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

        private int getMoodColor(int moodValue) {
            switch (moodValue) {
                case 5: return 0xFF4CAF50; // Green
                case 4: return 0xFF8BC34A; // Light Green
                case 3: return 0xFFFFC107; // Amber
                case 2: return 0xFFFF9800; // Orange
                case 1: return 0xFFF44336; // Red
                default: return 0xFF9E9E9E; // Grey
            }
        }
    }
}