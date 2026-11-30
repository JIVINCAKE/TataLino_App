package com.tatalino.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface FlashcardDao {
    @Insert
    long insert(Flashcard card);

    @Update
    void update(Flashcard card);

    @Query("DELETE FROM flashcards WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM flashcards WHERE deckId = :deckId ORDER BY id")
    List<Flashcard> getByDeck(int deckId);

    @Query("SELECT * FROM flashcards WHERE id = :id")
    Flashcard getById(int id);

    @Query("SELECT COUNT(*) FROM flashcards")
    int countAll();
}
