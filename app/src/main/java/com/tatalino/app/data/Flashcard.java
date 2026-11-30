package com.tatalino.app.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** A single question/answer card that belongs to a {@link Deck}. */
@Entity(tableName = "flashcards",
        foreignKeys = @ForeignKey(entity = Deck.class,
                parentColumns = "id",
                childColumns = "deckId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("deckId")})
public class Flashcard {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int deckId;
    public String question;
    public String answer;
    public long createdAt;

    public Flashcard() { }

    @Ignore
    public Flashcard(int deckId, String question, String answer) {
        this.deckId = deckId;
        this.question = question;
        this.answer = answer;
        this.createdAt = System.currentTimeMillis();
    }
}
