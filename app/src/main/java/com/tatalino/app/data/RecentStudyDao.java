package com.tatalino.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RecentStudyDao {
    /** Inserts or replaces the row for this deck (one row per deck). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(RecentStudy recent);

    @Query("SELECT d.id AS deckId, d.name AS deckName, r.lastStudiedAt AS lastStudiedAt "
            + "FROM recent_study r INNER JOIN decks d ON d.id = r.deckId "
            + "ORDER BY r.lastStudiedAt DESC LIMIT :limit")
    List<RecentDeckItem> getRecent(int limit);
}
