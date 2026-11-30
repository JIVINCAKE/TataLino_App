package com.tatalino.app.ui;

import android.content.Context;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Filter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tatalino.app.R;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.Deck;
import com.tatalino.app.data.Flashcard;
import com.tatalino.app.util.DbExecutor;

import java.util.List;

/**
 * Create Flashcards screen. Also used to edit an existing card when
 * {@link #EXTRA_CARD_ID} is supplied.
 */
public class CreateFlashcardActivity extends AppCompatActivity {
    public static final String EXTRA_DECK_ID = "deck_id";
    public static final String EXTRA_CARD_ID = "card_id";

    private AppDatabase db;
    private List<Deck> decks;
    private Deck selectedDeck;
    private Flashcard editingCard;   // null when creating

    private AutoCompleteTextView dropdown;
    private TextInputLayout tilQuestion;
    private TextInputLayout tilAnswer;
    private TextInputEditText etQuestion;
    private TextInputEditText etAnswer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_flashcard);
        db = AppDatabase.getInstance(this);

        dropdown = findViewById(R.id.dropdown_deck);
        tilQuestion = findViewById(R.id.til_question);
        tilAnswer = findViewById(R.id.til_answer);
        etQuestion = findViewById(R.id.et_question);
        etAnswer = findViewById(R.id.et_answer);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save_card).setOnClickListener(v -> save());

        final int presetDeckId = getIntent().getIntExtra(EXTRA_DECK_ID, 0);
        final int cardId = getIntent().getIntExtra(EXTRA_CARD_ID, 0);

        DbExecutor.run(() -> {
            List<Deck> loaded = db.deckDao().getAll();
            Flashcard card = cardId != 0 ? db.flashcardDao().getById(cardId) : null;
            runOnUiThread(() -> bind(loaded, card, presetDeckId));
        });
    }

    private void bind(List<Deck> loaded, Flashcard card, int presetDeckId) {
        if (loaded.isEmpty()) {
            Toast.makeText(this, R.string.need_deck_first, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        decks = loaded;
        editingCard = card;

        int wantedDeckId = card != null ? card.deckId : presetDeckId;
        selectedDeck = decks.get(0);
        for (Deck d : decks) {
            if (d.id == wantedDeckId) {
                selectedDeck = d;
                break;
            }
        }

        dropdown.setAdapter(new DeckDropdownAdapter(this, decks));
        dropdown.setText(selectedDeck.name, false);
        dropdown.setOnItemClickListener((parent, view, position, id) ->
                selectedDeck = (Deck) parent.getItemAtPosition(position));

        if (card != null) {
            ((TextView) findViewById(R.id.tv_create_title)).setText(R.string.edit_card_title);
            etQuestion.setText(card.question);
            etAnswer.setText(card.answer);
        }
    }

    private void save() {
        tilQuestion.setError(null);
        tilAnswer.setError(null);
        if (selectedDeck == null) return;

        String q = etQuestion.getText() == null ? "" : etQuestion.getText().toString().trim();
        String a = etAnswer.getText() == null ? "" : etAnswer.getText().toString().trim();
        if (q.isEmpty()) {
            tilQuestion.setError(getString(R.string.error_question_required));
            return;
        }
        if (a.isEmpty()) {
            tilAnswer.setError(getString(R.string.error_answer_required));
            return;
        }

        final int deckId = selectedDeck.id;
        DbExecutor.run(() -> {
            if (editingCard != null) {
                editingCard.deckId = deckId;
                editingCard.question = q;
                editingCard.answer = a;
                db.flashcardDao().update(editingCard);
            } else {
                db.flashcardDao().insert(new Flashcard(deckId, q, a));
            }
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.card_saved, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                if (editingCard != null) {
                    finish();
                } else {               // stay on screen to add the next card quickly
                    etQuestion.setText("");
                    etAnswer.setText("");
                    etQuestion.requestFocus();
                }
            });
        });
    }

    /** Dropdown adapter that never filters, so every deck stays selectable after a pick. */
    private static class DeckDropdownAdapter extends ArrayAdapter<Deck> {
        private final List<Deck> items;

        DeckDropdownAdapter(Context context, List<Deck> items) {
            super(context, android.R.layout.simple_dropdown_item_1line, items);
            this.items = items;
        }

        @Override
        public Filter getFilter() {
            return new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    FilterResults r = new FilterResults();
                    r.values = items;
                    r.count = items.size();
                    return r;
                }

                @Override
                protected void publishResults(CharSequence constraint, FilterResults results) {
                    notifyDataSetChanged();
                }
            };
        }
    }
}
