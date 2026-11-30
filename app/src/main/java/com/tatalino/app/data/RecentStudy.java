package com.tatalino.app.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** One row per deck: when it was last studied. Powers "Recently Studied Decks". */
@Entity(tableName = "recent_study",
        foreignKeys = @ForeignKey(entity = Deck.class,
                parentColumns = "id",
                childColumns = "deckId",
                onDelete = ForeignKey.CASCADE))
public class RecentStudy {
    @PrimaryKey
    public int deckId;
    public long lastStudiedAt;

    public RecentStudy() { }

    @Ignore
    public RecentStudy(int deckId, long lastStudiedAt) {
        this.deckId = deckId;
        this.lastStudiedAt = lastStudiedAt;
    }
}
