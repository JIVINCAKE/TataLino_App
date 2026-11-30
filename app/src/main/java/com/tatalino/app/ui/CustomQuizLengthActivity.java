package com.tatalino.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tatalino.app.R;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.Deck;
import com.tatalino.app.util.DbExecutor;

/** Custom Quiz Length: choose 5 / 10 / 15 / 20 / ALL questions for a deck, then start. */
public class CustomQuizLengthActivity extends AppCompatActivity {
    public static final String EXTRA_DECK_ID = "deck_id";

    private static final int[] BUTTON_IDS = {R.id.btn_len_5, R.id.btn_len_10, R.id.btn_len_15,
            R.id.btn_len_20, R.id.btn_len_all};
    private static final int[] VALUES = {5, 10, 15, 20, -1};   // -1 = all cards

    private int deckId;
    private MaterialButtonToggleGroup group;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_quiz_length);

        deckId = getIntent().getIntExtra(EXTRA_DECK_ID, 0);
        group = findViewById(R.id.group_length);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_start_quiz).setOnClickListener(v -> startQuiz());

        AppDatabase db = AppDatabase.getInstance(this);
        DbExecutor.run(() -> {
            Deck deck = db.deckDao().getById(deckId);
            int cardCount = deck == null ? 0 : db.flashcardDao().getByDeck(deckId).size();
            runOnUiThread(() -> bind(deck, cardCount));
        });
    }

    private void bind(Deck deck, int cardCount) {
        if (deck == null || cardCount == 0) {
            Toast.makeText(this, R.string.deck_no_cards, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tv_len_deck_name)).setText(deck.name);
        ((TextView) findViewById(R.id.tv_len_deck_count)).setText(
                getResources().getQuantityString(R.plurals.card_count, cardCount, cardCount));

        // Disable lengths larger than the deck; ALL is always available.
        for (int i = 0; i < BUTTON_IDS.length; i++) {
            Button b = findViewById(BUTTON_IDS[i]);
            b.setEnabled(VALUES[i] == -1 || VALUES[i] <= cardCount);
        }
        group.check(cardCount >= 10 ? R.id.btn_len_10 : R.id.btn_len_all);
    }

    private void startQuiz() {
        int checked = group.getCheckedButtonId();
        if (checked == View.NO_ID) return;
        for (int i = 0; i < BUTTON_IDS.length; i++) {
            if (BUTTON_IDS[i] == checked) {
                QuizLauncher.start(this, deckId, VALUES[i], true);
                return;
            }
        }
    }
}
