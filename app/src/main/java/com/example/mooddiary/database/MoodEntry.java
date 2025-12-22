package com.example.mooddiary.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mood_entries")
public class MoodEntry {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String mood; // Excellent, Good, Okay, Bad, Terrible
    private String note;
    private long timestamp;
    private int moodValue; // 5=Excellent, 4=Good, 3=Okay, 2=Bad, 1=Terrible

    public MoodEntry(String mood, String note, long timestamp, int moodValue) {
        this.mood = mood;
        this.note = note;
        this.timestamp = timestamp;
        this.moodValue = moodValue;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public int getMoodValue() {
        return moodValue;
    }

    public void setMoodValue(int moodValue) {
        this.moodValue = moodValue;
    }
}