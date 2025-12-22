package com.example.mooddiary;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.example.mooddiary.database.MoodDatabase;
import com.example.mooddiary.database.MoodEntry;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvWelcome, tvTodayDate, tvTotalEntries, tvLastMood;
    private MaterialButton btnAddMood, btnHistory, btnStatistics;
    private MaterialCardView cardLastEntry;
    private MoodDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        database = MoodDatabase.getInstance(this);
        updateUI();
        setupClickListeners();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvTodayDate = findViewById(R.id.tvTodayDate);
        tvTotalEntries = findViewById(R.id.tvTotalEntries);
        tvLastMood = findViewById(R.id.tvLastMood);
        btnAddMood = findViewById(R.id.btnAddMood);
        btnHistory = findViewById(R.id.btnHistory);
        btnStatistics = findViewById(R.id.btnStatistics);
        cardLastEntry = findViewById(R.id.cardLastEntry);
    }

    private void updateUI() {
        // Set date
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault());
        tvTodayDate.setText(dateFormat.format(new Date()));

        // Get statistics
        List<MoodEntry> entries = database.moodDao().getAllMoodEntries();
        tvTotalEntries.setText("Всего записей: " + entries.size());

        if (!entries.isEmpty()) {
            MoodEntry lastEntry = entries.get(0);
            tvLastMood.setText("Последнее настроение: " + lastEntry.getMood());
            cardLastEntry.setVisibility(View.VISIBLE);
        } else {
            cardLastEntry.setVisibility(View.GONE);
        }
    }

    private void setupClickListeners() {
        btnAddMood.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddMoodActivity.class);
            startActivity(intent);
        });

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        btnStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}