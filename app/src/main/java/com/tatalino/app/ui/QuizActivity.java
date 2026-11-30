package com.tatalino.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tatalino.app.R;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.QuizResult;
import com.tatalino.app.data.RecentStudy;
import com.tatalino.app.data.StudySession;
import com.tatalino.app.model.QuizItem;
import com.tatalino.app.util.DbExecutor;
import com.tatalino.app.util.TimeUtils;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Quiz screen: one question at a time, countdown timer for the whole quiz,
 * saves the result (QuizResult + StudySession + RecentStudy) when finished.
 */
public class QuizActivity extends AppCompatActivity {
    public static final String EXTRA_DECK_ID = "deck_id";
    public static final String EXTRA_DECK_NAME = "deck_name";
    public static final String EXTRA_ITEMS = "items";

    private static final int SECONDS_PER_QUESTION = 30;
    private static final int[] OPTION_CARD_IDS = {R.id.opt_0, R.id.opt_1, R.id.opt_2, R.id.opt_3};
    private static final int[] OPTION_TEXT_IDS = {R.id.opt_text_0, R.id.opt_text_1, R.id.opt_text_2, R.id.opt_text_3};

    private ArrayList<QuizItem> items;
    private int deckId;
    private String deckName;
    private int index = 0;
    private long startTime;
    private boolean finished = false;
    private CountDownTimer timer;

    private TextView tvCounter;
    private TextView tvTimer;
    private TextView tvQuestion;
    private MaterialButton btnNext;
    private final MaterialCardView[] optionCards = new MaterialCardView[4];
    private final TextView[] optionTexts = new TextView[4];

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        items = (ArrayList<QuizItem>) getIntent().getSerializableExtra(EXTRA_ITEMS);
        deckId = getIntent().getIntExtra(EXTRA_DECK_ID, 0);
        deckName = getIntent().getStringExtra(EXTRA_DECK_NAME);
        if (items == null || items.isEmpty()) {
            finish();
            return;
        }

        tvCounter = findViewById(R.id.tv_counter);
        tvTimer = findViewById(R.id.tv_timer);
        tvQuestion = findViewById(R.id.tv_question);
        btnNext = findViewById(R.id.btn_next);
        for (int i = 0; i < 4; i++) {
            optionCards[i] = findViewById(OPTION_CARD_IDS[i]);
            optionTexts[i] = findViewById(OPTION_TEXT_IDS[i]);
            final int choice = i;
            optionCards[i].setOnClickListener(v -> select(choice));
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> confirmExit());
        btnNext.setOnClickListener(v -> next());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmExit();
            }
        });

        startTime = System.currentTimeMillis();
        startTimer();
        showQuestion();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }

    // ---- Timer: SECONDS_PER_QUESTION x number of questions for the whole quiz ----
    private void startTimer() {
        long totalMillis = items.size() * SECONDS_PER_QUESTION * 1000L;
        timer = new CountDownTimer(totalMillis, 1000) {
            @Override
            public void onTick(long millisLeft) {
                long seconds = millisLeft / 1000;
                tvTimer.setText(TimeUtils.mmss(seconds));
                tvTimer.setTextColor(ContextCompat.getColor(QuizActivity.this,
                        seconds <= 10 ? R.color.tl_incorrect : R.color.tl_accent_text));
            }

            @Override
            public void onFinish() {
                finishQuiz(true);
            }
        }.start();
    }

    // ---- Question display ----
    private void showQuestion() {
        QuizItem item = items.get(index);
        tvCounter.setText(String.format(Locale.getDefault(), "%d/%d", index + 1, items.size()));
        tvQuestion.setText(item.question);

        for (int i = 0; i < 4; i++) {
            if (i < item.options.length) {
                optionCards[i].setVisibility(android.view.View.VISIBLE);
                optionTexts[i].setText(item.options[i]);
            } else {
                optionCards[i].setVisibility(android.view.View.GONE);
            }
        }
        refreshSelection();
        btnNext.setText(index == items.size() - 1 ? R.string.finish : R.string.next);
    }

    private void select(int choice) {
        items.get(index).selectedIndex = choice;
        refreshSelection();
    }

    private void refreshSelection() {
        int selected = items.get(index).selectedIndex;
        for (int i = 0; i < 4; i++) {
            boolean on = i == selected;
            optionCards[i].setStrokeColor(ContextCompat.getColor(this,
                    on ? R.color.tl_primary : R.color.tl_dusty_pink));
            optionCards[i].setCardBackgroundColor(ContextCompat.getColor(this,
                    on ? R.color.tl_card_answer : R.color.tl_surface));
        }
        btnNext.setEnabled(selected >= 0);
    }

    private void next() {
        if (index < items.size() - 1) {
            index++;
            showQuestion();
        } else {
            finishQuiz(false);
        }
    }

    // ---- Finish and save ----
    private void finishQuiz(boolean timeUp) {
        if (finished) return;
        finished = true;
        if (timer != null) timer.cancel();

        int correct = 0;
        for (QuizItem item : items) {
            if (item.isCorrect()) correct++;
        }
        final int correctCount = correct;
        final int total = items.size();
        final int duration = (int) Math.max(1, (System.currentTimeMillis() - startTime) / 1000);

        QuizResult result = new QuizResult(deckId, deckName, total, correctCount, duration);
        StudySession session = new StudySession(deckId, StudySession.TYPE_QUIZ, duration, 0, startTime);

        AppDatabase db = AppDatabase.getInstance(this);
        DbExecutor.run(() -> {
            db.quizResultDao().insert(result);
            db.studySessionDao().insert(session);
            db.recentStudyDao().upsert(new RecentStudy(deckId, System.currentTimeMillis()));
            runOnUiThread(() -> {
                Intent i = new Intent(this, QuizResultActivity.class);
                i.putExtra(QuizResultActivity.EXTRA_ITEMS, items);
                i.putExtra(QuizResultActivity.EXTRA_DECK_ID, deckId);
                i.putExtra(QuizResultActivity.EXTRA_CORRECT, correctCount);
                i.putExtra(QuizResultActivity.EXTRA_DURATION, duration);
                i.putExtra(QuizResultActivity.EXTRA_TIME_UP, timeUp);
                startActivity(i);
                finish();
            });
        });
    }

    private void confirmExit() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.quit_title)
                .setMessage(R.string.quit_msg)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.quit, (d, w) -> {
                    finished = true;
                    finish();
                })
                .show();
    }
}
