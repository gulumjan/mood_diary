package com.example.mooddiary;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.example.mooddiary.database.MoodDatabase;
import com.example.mooddiary.database.MoodEntry;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsActivity extends AppCompatActivity {

    private PieChart pieChart;
    private LineChart lineChart;
    private BarChart barChart;
    private TextView tvStats, tvEmptyState;
    private MoodDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Статистика");
        }

        initViews();
        database = MoodDatabase.getInstance(this);
        loadStatistics();
    }

    private void initViews() {
        pieChart = findViewById(R.id.pieChart);
        lineChart = findViewById(R.id.lineChart);
        barChart = findViewById(R.id.barChart);
        tvStats = findViewById(R.id.tvStats);
        tvEmptyState = findViewById(R.id.tvEmptyState);
    }

    private void loadStatistics() {
        List<MoodEntry> entries = database.moodDao().getAllMoodEntries();

        if (entries.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            pieChart.setVisibility(View.GONE);
            lineChart.setVisibility(View.GONE);
            barChart.setVisibility(View.GONE);
            tvStats.setVisibility(View.GONE);
            return;
        }

        tvEmptyState.setVisibility(View.GONE);

        // Calculate statistics
        calculateAndDisplayStats(entries);

        // Setup charts
        setupPieChart(entries);
        setupLineChart(entries);
        setupBarChart(entries);
    }

    private void calculateAndDisplayStats(List<MoodEntry> entries) {
        double sum = 0;
        for (MoodEntry entry : entries) {
            sum += entry.getMoodValue();
        }
        double average = sum / entries.size();

        String stats = "Всего записей: " + entries.size() + "\n";
        stats += String.format("Среднее настроение: %.2f из 5", average);

        tvStats.setText(stats);
    }

    private void setupPieChart(List<MoodEntry> entries) {
        Map<String, Integer> moodCounts = new HashMap<>();

        for (MoodEntry entry : entries) {
            String mood = entry.getMood();
            moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
        }

        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : moodCounts.entrySet()) {
            pieEntries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(pieEntries, "Настроения");
        dataSet.setColors(new int[]{
                Color.rgb(76, 175, 80),   // Green
                Color.rgb(139, 195, 74),  // Light Green
                Color.rgb(255, 193, 7),   // Amber
                Color.rgb(255, 152, 0),   // Orange
                Color.rgb(244, 67, 54)    // Red
        });
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setEntryLabelTextSize(12f);
        pieChart.setCenterText("Распределение\nнастроений");
        pieChart.setCenterTextSize(14f);
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void setupLineChart(List<MoodEntry> entries) {
        ArrayList<Entry> lineEntries = new ArrayList<>();

        // Get last 10 entries or all if less than 10
        int limit = Math.min(entries.size(), 10);
        for (int i = limit - 1; i >= 0; i--) {
            lineEntries.add(new Entry(limit - 1 - i, entries.get(i).getMoodValue()));
        }

        LineDataSet dataSet = new LineDataSet(lineEntries, "Динамика настроения");
        dataSet.setColor(Color.rgb(33, 150, 243));
        dataSet.setCircleColor(Color.rgb(33, 150, 243));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setValueTextSize(10f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData data = new LineData(dataSet);
        lineChart.setData(data);
        lineChart.getDescription().setEnabled(false);
        lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        lineChart.getAxisRight().setEnabled(false);
        lineChart.getAxisLeft().setAxisMinimum(0f);
        lineChart.getAxisLeft().setAxisMaximum(6f);
        lineChart.animateX(1000);
        lineChart.invalidate();
    }

    private void setupBarChart(List<MoodEntry> entries) {
        ArrayList<BarEntry> barEntries = new ArrayList<>();

        // Count moods by value
        int[] counts = new int[6]; // 0-5
        for (MoodEntry entry : entries) {
            counts[entry.getMoodValue()]++;
        }

        for (int i = 1; i <= 5; i++) {
            barEntries.add(new BarEntry(i, counts[i]));
        }

        BarDataSet dataSet = new BarDataSet(barEntries, "Частота настроений");
        dataSet.setColors(new int[]{
                Color.rgb(244, 67, 54),   // Red
                Color.rgb(255, 152, 0),   // Orange
                Color.rgb(255, 193, 7),   // Amber
                Color.rgb(139, 195, 74),  // Light Green
                Color.rgb(76, 175, 80)    // Green
        });
        dataSet.setValueTextSize(12f);

        BarData data = new BarData(dataSet);
        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getAxisRight().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}