package com.tatalino.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface DeckDao {
    @Insert
    long insert(Deck deck);

    @Query("UPDATE decks SET name = :name, description = :description WHERE id = :id")
    void updateInfo(int id, String name, String description);

    @Query("DELETE FROM decks WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM decks ORDER BY name COLLATE NOCASE")
    List<Deck> getAll();

    @Query("SELECT * FROM decks WHERE id = :id")
    Deck getById(int id);

    @Query("SELECT d.id AS id, d.name AS name, d.description AS description, "
            + "(SELECT COUNT(*) FROM flashcards f WHERE f.deckId = d.id) AS cardCount "
            + "FROM decks d ORDER BY d.createdAt DESC")
    List<DeckWithCount> getAllWithCount();

    @Query("SELECT COUNT(*) FROM decks")
    int count();
}
