package com.example.mooddiary;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.example.mooddiary.adapter.MoodAdapter;
import com.example.mooddiary.database.MoodDatabase;
import com.example.mooddiary.database.MoodEntry;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MoodAdapter adapter;
    private MoodDatabase database;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("История записей");
        }

        initViews();
        database = MoodDatabase.getInstance(this);
        loadMoodEntries();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadMoodEntries() {
        List<MoodEntry> entries = database.moodDao().getAllMoodEntries();

        if (entries.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            adapter = new MoodAdapter(entries);
            recyclerView.setAdapter(adapter);

            adapter.setOnItemClickListener(new MoodAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(MoodEntry entry) {
                    showEntryDetails(entry);
                }

                @Override
                public void onItemLongClick(MoodEntry entry) {
                    showDeleteDialog(entry);
                }
            });
        }
    }

    private void showEntryDetails(MoodEntry entry) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Детали записи");

        String message = "Настроение: " + entry.getMood() + "\n";
        if (entry.getNote() != null && !entry.getNote().isEmpty()) {
            message += "Заметка: " + entry.getNote();
        }

        builder.setMessage(message);
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void showDeleteDialog(MoodEntry entry) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Удалить запись?");
        builder.setMessage("Вы уверены, что хотите удалить эту запись?");

        builder.setPositiveButton("Удалить", (dialog, which) -> {
            database.moodDao().delete(entry);
            Toast.makeText(this, "Запись удалена", Toast.LENGTH_SHORT).show();
            loadMoodEntries();
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}