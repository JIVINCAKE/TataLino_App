package com.tatalino.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.tatalino.app.R;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.Deck;
import com.tatalino.app.data.Flashcard;
import com.tatalino.app.model.QuizItem;
import com.tatalino.app.util.DbExecutor;
import com.tatalino.app.util.QuizGenerator;

import java.util.ArrayList;
import java.util.List;

/** Loads a deck's cards, generates the questions, and opens the Quiz screen. */
public final class QuizLauncher {
    private QuizLauncher() { }

    /**
     * @param count        number of questions; -1 for all cards
     * @param finishCaller close the calling screen after the quiz opens
     */
    public static void start(Activity activity, int deckId, int count, boolean finishCaller) {
        AppDatabase db = AppDatabase.getInstance(activity);
        DbExecutor.run(() -> {
            Deck deck = db.deckDao().getById(deckId);
            List<Flashcard> cards = db.flashcardDao().getByDeck(deckId);
            activity.runOnUiThread(() -> {
                if (deck == null || cards.isEmpty()) {
                    Toast.makeText(activity, R.string.deck_no_cards, Toast.LENGTH_SHORT).show();
                    return;
                }
                ArrayList<QuizItem> items = new ArrayList<>(QuizGenerator.generate(activity, cards, count));
                Intent i = new Intent(activity, QuizActivity.class);
                i.putExtra(QuizActivity.EXTRA_DECK_ID, deckId);
                i.putExtra(QuizActivity.EXTRA_DECK_NAME, deck.name);
                i.putExtra(QuizActivity.EXTRA_ITEMS, items);
                activity.startActivity(i);
                if (finishCaller) activity.finish();
            });
        });
    }
}
