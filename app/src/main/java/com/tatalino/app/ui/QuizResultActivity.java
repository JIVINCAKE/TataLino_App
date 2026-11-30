package com.tatalino.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tatalino.app.R;
import com.tatalino.app.adapter.QuizReviewAdapter;
import com.tatalino.app.model.QuizItem;
import com.tatalino.app.util.TimeUtils;

import java.util.ArrayList;

/** Quiz Results: score, time, retake/home buttons and a correct/incorrect review list. */
public class QuizResultActivity extends AppCompatActivity {
    public static final String EXTRA_ITEMS = "items";
    public static final String EXTRA_DECK_ID = "deck_id";
    public static final String EXTRA_CORRECT = "correct";
    public static final String EXTRA_DURATION = "duration";
    public static final String EXTRA_TIME_UP = "time_up";

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        ArrayList<QuizItem> items = (ArrayList<QuizItem>) getIntent().getSerializableExtra(EXTRA_ITEMS);
        if (items == null) {
            finish();
            return;
        }
        int deckId = getIntent().getIntExtra(EXTRA_DECK_ID, 0);
        int correct = getIntent().getIntExtra(EXTRA_CORRECT, 0);
        int duration = getIntent().getIntExtra(EXTRA_DURATION, 0);
        boolean timeUp = getIntent().getBooleanExtra(EXTRA_TIME_UP, false);
        int total = items.size();
        int percent = total == 0 ? 0 : Math.round(correct * 100f / total);

        int titleRes = percent >= 80 ? R.string.result_great : (percent >= 50 ? R.string.result_good : R.string.result_keep);
        ((TextView) findViewById(R.id.tv_result_title)).setText(titleRes);
        ((TextView) findViewById(R.id.tv_score)).setText(getString(R.string.result_percent, percent));
        ((TextView) findViewById(R.id.tv_correct)).setText(getString(R.string.result_correct, correct, total));
        ((TextView) findViewById(R.id.tv_time)).setText(getString(R.string.result_time, TimeUtils.mmss(duration)));
        findViewById(R.id.tv_time_up).setVisibility(timeUp ? View.VISIBLE : View.GONE);

        RecyclerView rv = findViewById(R.id.rv_review);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setNestedScrollingEnabled(false);
        rv.setAdapter(new QuizReviewAdapter(items));

        findViewById(R.id.btn_retake).setOnClickListener(v -> QuizLauncher.start(this, deckId, total, true));
        findViewById(R.id.btn_home).setOnClickListener(v -> goHome());
        findViewById(R.id.btn_back).setOnClickListener(v -> goHome());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goHome();
            }
        });
    }

    private void goHome() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        finish();
    }
}
