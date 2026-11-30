package com.tatalino.app.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** A named collection of flashcards. */
@Entity(tableName = "decks")
public class Deck {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String description;
    public long createdAt;

    public Deck() { }

    @Ignore
    public Deck(String name, String description) {
        this.name = name;
        this.description = description;
        this.createdAt = System.currentTimeMillis();
    }

    /** Used by dropdown adapters to display the deck name. */
    @Override
    public String toString() {
        return name;
    }
}
