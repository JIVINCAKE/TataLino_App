package com.tatalino.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface StudySessionDao {
    @Insert
    long insert(StudySession session);

    @Query("SELECT IFNULL(SUM(durationSeconds), 0) FROM study_sessions")
    long totalSeconds();

    @Query("SELECT IFNULL(SUM(cardsReviewed), 0) FROM study_sessions")
    int totalCardsReviewed();

    @Query("SELECT * FROM study_sessions WHERE startedAt >= :rangeStart AND startedAt < :rangeEnd")
    List<StudySession> getBetween(long rangeStart, long rangeEnd);
}
