package com.tatalino.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tatalino.app.R;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.Flashcard;
import com.tatalino.app.data.RecentStudy;
import com.tatalino.app.data.StudySession;
import com.tatalino.app.util.DbExecutor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Flashcard Study: flip, previous/next, shuffle, edit/delete the current card.
 * Records a StudySession and a RecentStudy row so Statistics and Recent Decks use real data.
 */
public class FlashcardStudyActivity extends AppCompatActivity {
    public static final String EXTRA_DECK_ID = "deck_id";

    private final List<Flashcard> cards = new ArrayList<>();
    private final Set<Integer> reviewedIds = new HashSet<>();
    private AppDatabase db;
    private int deckId;
    private int index = 0;
    private boolean showingAnswer = false;
    private boolean flipping = false;
    private boolean recentLogged = false;
    private long sessionStart;

    private MaterialCardView cardFlash;
    private TextView tvCounter;
    private TextView tvSide;
    private TextView tvCardText;

    private final ActivityResultLauncher<Intent> editLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> loadCards());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcard_study);
        db = AppDatabase.getInstance(this);

        deckId = getIntent().getIntExtra(EXTRA_DECK_ID, 0);
        if (deckId == 0) {
            finish();
            return;
        }

        cardFlash = findViewById(R.id.card_flash);
        tvCounter = findViewById(R.id.tv_counter);
        tvSide = findViewById(R.id.tv_side);
        tvCardText = findViewById(R.id.tv_card_text);
        cardFlash.setCameraDistance(8000f * getResources().getDisplayMetrics().density);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_menu).setOnClickListener(this::showCardMenu);
        findViewById(R.id.btn_prev).setOnClickListener(v -> go(-1));
        findViewById(R.id.btn_next).setOnClickListener(v -> go(1));
        findViewById(R.id.btn_shuffle).setOnClickListener(v -> shuffle());
        findViewById(R.id.btn_timer).setOnClickListener(v -> {
            Intent i = new Intent(this, StudyTimerActivity.class);
            i.putExtra(StudyTimerActivity.EXTRA_DECK_ID, deckId);
            startActivity(i);
        });
        cardFlash.setOnClickListener(v -> flip());

        loadCards();
    }

    @Override
    protected void onStart() {
        super.onStart();
        sessionStart = System.currentTimeMillis();
    }

    @Override
    protected void onStop() {
        super.onStop();
        saveSession();
    }

    // ---- Data ----
    private void loadCards() {
        DbExecutor.run(() -> {
            List<Flashcard> loaded = db.flashcardDao().getByDeck(deckId);
            if (!recentLogged && !loaded.isEmpty()) {
                db.recentStudyDao().upsert(new RecentStudy(deckId, System.currentTimeMillis()));
                recentLogged = true;
            }
            runOnUiThread(() -> {
                if (loaded.isEmpty()) {
                    Toast.makeText(this, R.string.deck_no_cards, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                cards.clear();
                cards.addAll(loaded);
                if (index >= cards.size()) index = cards.size() - 1;
                showingAnswer = false;
                render();
            });
        });
    }

    /** Stores the time spent + cards revealed as a StudySession (ignored if under 3 seconds). */
    private void saveSession() {
        long seconds = (System.currentTimeMillis() - sessionStart) / 1000;
        if (seconds < 3 || deckId == 0) return;
        StudySession session = new StudySession(deckId, StudySession.TYPE_FLASHCARDS,
                (int) seconds, reviewedIds.size(), sessionStart);
        reviewedIds.clear();
        DbExecutor.run(() -> db.studySessionDao().insert(session));
    }

    // ---- UI ----
    private void render() {
        Flashcard c = cards.get(index);
        tvCounter.setText(String.format(Locale.getDefault(), "%d/%d", index + 1, cards.size()));
        tvSide.setText(showingAnswer ? R.string.side_answer : R.string.side_question);
        tvCardText.setText(showingAnswer ? c.answer : c.question);
        cardFlash.setCardBackgroundColor(ContextCompat.getColor(this,
                showingAnswer ? R.color.tl_card_answer : R.color.tl_surface));
    }

    private void flip() {
        if (flipping || cards.isEmpty()) return;
        flipping = true;
        cardFlash.animate().rotationY(90f).setDuration(130).withEndAction(() -> {
            showingAnswer = !showingAnswer;
            if (showingAnswer) reviewedIds.add(cards.get(index).id);
            render();
            cardFlash.setRotationY(-90f);
            cardFlash.animate().rotationY(0f).setDuration(130).withEndAction(() -> flipping = false).start();
        }).start();
    }

    private void go(int delta) {
        if (cards.isEmpty()) return;
        index = (index + delta + cards.size()) % cards.size();   // wraps around
        showingAnswer = false;
        cardFlash.setRotationY(0f);
        render();
    }

    private void shuffle() {
        if (cards.size() < 2) return;
        Collections.shuffle(cards);
        index = 0;
        showingAnswer = false;
        render();
        Toast.makeText(this, R.string.shuffled, Toast.LENGTH_SHORT).show();
    }

    private void showCardMenu(View anchor) {
        if (cards.isEmpty()) return;
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.inflate(R.menu.menu_card_item);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit_card) {
                Intent i = new Intent(this, CreateFlashcardActivity.class);
                i.putExtra(CreateFlashcardActivity.EXTRA_CARD_ID, cards.get(index).id);
                editLauncher.launch(i);
            } else if (item.getItemId() == R.id.action_delete_card) {
                confirmDeleteCard();
            }
            return true;
        });
        popup.show();
    }

    private void confirmDeleteCard() {
        final Flashcard card = cards.get(index);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_card_title)
                .setMessage(R.string.dialog_delete_card_msg)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, which) -> DbExecutor.run(() -> {
                    db.flashcardDao().deleteById(card.id);
                    loadCards();   // reloads; finishes automatically if the deck is now empty
                }))
                .show();
    }
}
