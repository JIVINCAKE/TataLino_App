package com.tatalino.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

/** Single Room database for the whole app (SQLite file: tatalino.db). */
@Database(entities = {Deck.class, Flashcard.class, QuizResult.class,
        StudySession.class, RecentStudy.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract DeckDao deckDao();
    public abstract FlashcardDao flashcardDao();
    public abstract QuizResultDao quizResultDao();
    public abstract StudySessionDao studySessionDao();
    public abstract RecentStudyDao recentStudyDao();

    private static volatile AppDatabase instance;

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "tatalino.db")
                            .addCallback(SEED_CALLBACK)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }

    /** Inserts one sample deck the first time the database file is created (real rows, user can delete). */
    private static final RoomDatabase.Callback SEED_CALLBACK = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            long now = System.currentTimeMillis();
            ContentValues deck = new ContentValues();
            deck.put("name", "Computer Science");
            deck.put("description", "Sample deck - edit or delete it anytime");
            deck.put("createdAt", now);
            long deckId = db.insert("decks", SQLiteDatabase.CONFLICT_NONE, deck);

            String[][] cards = {
                    {"What is OOP?", "Object-Oriented Programming: organizing software around objects that combine data and behavior."},
                    {"Which language is commonly used for Android development?", "Java (and Kotlin)."},
                    {"What does SQL stand for?", "Structured Query Language."},
                    {"What is a RecyclerView?", "An Android view that efficiently displays long lists by recycling item views."},
                    {"What is Room?", "A Jetpack library that provides an abstraction layer over SQLite."},
                    {"What does XML stand for?", "eXtensible Markup Language."},
                    {"What is an Activity in Android?", "A single screen with a user interface."},
                    {"What is encapsulation?", "Bundling data and methods in a class while restricting direct access to internal state."}
            };
            for (String[] c : cards) {
                ContentValues cv = new ContentValues();
                cv.put("deckId", deckId);
                cv.put("question", c[0]);
                cv.put("answer", c[1]);
                cv.put("createdAt", now);
                db.insert("flashcards", SQLiteDatabase.CONFLICT_NONE, cv);
            }
        }
    };
}
