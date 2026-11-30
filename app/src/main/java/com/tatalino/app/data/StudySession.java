package com.tatalino.app.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** One recorded study period (flashcards, quiz or timer). Feeds the Statistics screen. */
@Entity(tableName = "study_sessions")
public class StudySession {
    public static final String TYPE_FLASHCARDS = "FLASHCARDS";
    public static final String TYPE_QUIZ = "QUIZ";
    public static final String TYPE_TIMER = "TIMER";

    @PrimaryKey(autoGenerate = true)
    public int id;
    public int deckId;          // 0 when not tied to a deck (e.g. plain timer)
    public String type;
    public int durationSeconds;
    public int cardsReviewed;
    public long startedAt;

    public StudySession() { }

    @Ignore
    public StudySession(int deckId, String type, int durationSeconds, int cardsReviewed, long startedAt) {
        this.deckId = deckId;
        this.type = type;
        this.durationSeconds = durationSeconds;
        this.cardsReviewed = cardsReviewed;
        this.startedAt = startedAt;
    }
}
