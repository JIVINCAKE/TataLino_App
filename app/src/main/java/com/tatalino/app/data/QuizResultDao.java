package com.tatalino.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface QuizResultDao {
    @Insert
    long insert(QuizResult result);

    @Query("SELECT * FROM quiz_results ORDER BY takenAt DESC")
    List<QuizResult> getAll();

    @Query("SELECT COUNT(*) FROM quiz_results")
    int count();

    @Query("SELECT IFNULL(AVG(scorePercent), 0) FROM quiz_results")
    double averageScore();
}
