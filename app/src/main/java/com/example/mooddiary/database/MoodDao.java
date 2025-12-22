package com.example.mooddiary.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MoodDao {

    @Insert
    void insert(MoodEntry moodEntry);

    @Update
    void update(MoodEntry moodEntry);

    @Delete
    void delete(MoodEntry moodEntry);

    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    List<MoodEntry> getAllMoodEntries();

    @Query("SELECT * FROM mood_entries WHERE id = :id")
    MoodEntry getMoodEntryById(int id);

    @Query("DELETE FROM mood_entries")
    void deleteAllEntries();

    @Query("SELECT * FROM mood_entries WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    List<MoodEntry> getEntriesInRange(long startTime, long endTime);

    @Query("SELECT AVG(moodValue) FROM mood_entries WHERE timestamp >= :startTime")
    Double getAverageMoodSince(long startTime);
}