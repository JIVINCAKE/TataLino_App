package com.tatalino.app.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** The saved outcome of one completed quiz. Kept even if the deck is later deleted. */
@Entity(tableName = "quiz_results")
public class QuizResult {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int deckId;
    public String deckName;
    public int totalQuestions;
    public int correctAnswers;
    public int scorePercent;
    public int durationSeconds;
    public long takenAt;

    public QuizResult() { }

    @Ignore
    public QuizResult(int deckId, String deckName, int totalQuestions, int correctAnswers, int durationSeconds) {
        this.deckId = deckId;
        this.deckName = deckName;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.scorePercent = totalQuestions == 0 ? 0 : Math.round(correctAnswers * 100f / totalQuestions);
        this.durationSeconds = durationSeconds;
        this.takenAt = System.currentTimeMillis();
    }
}
