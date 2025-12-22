package com.example.mooddiary;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import com.example.mooddiary.database.MoodDatabase;
import com.example.mooddiary.database.MoodEntry;
import com.google.android.material.button.MaterialButton;

public class AddMoodActivity extends AppCompatActivity {

    private RadioGroup radioGroupMood;
    private RadioButton rbExcellent, rbGood, rbOkay, rbBad, rbTerrible;
    private EditText etNote;
    private MaterialButton btnSave;
    private MoodDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_mood);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Добавить запись");
        }

        initViews();
        database = MoodDatabase.getInstance(this);
        setupClickListeners();
    }

    private void initViews() {
        radioGroupMood = findViewById(R.id.radioGroupMood);
        rbExcellent = findViewById(R.id.rbExcellent);
        rbGood = findViewById(R.id.rbGood);
        rbOkay = findViewById(R.id.rbOkay);
        rbBad = findViewById(R.id.rbBad);
        rbTerrible = findViewById(R.id.rbTerrible);
        etNote = findViewById(R.id.etNote);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveMoodEntry());
    }

    private void saveMoodEntry() {
        int selectedId = radioGroupMood.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this, "Пожалуйста, выберите настроение", Toast.LENGTH_SHORT).show();
            return;
        }

        String mood = "";
        int moodValue = 0;

        if (selectedId == R.id.rbExcellent) {
            mood = "Отлично";
            moodValue = 5;
        } else if (selectedId == R.id.rbGood) {
            mood = "Хорошо";
            moodValue = 4;
        } else if (selectedId == R.id.rbOkay) {
            mood = "Нормально";
            moodValue = 3;
        } else if (selectedId == R.id.rbBad) {
            mood = "Плохо";
            moodValue = 2;
        } else if (selectedId == R.id.rbTerrible) {
            mood = "Ужасно";
            moodValue = 1;
        }

        String note = etNote.getText().toString().trim();
        long timestamp = System.currentTimeMillis();

        MoodEntry entry = new MoodEntry(mood, note, timestamp, moodValue);
        database.moodDao().insert(entry);

        Toast.makeText(this, "Запись сохранена!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}