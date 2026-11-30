package com.tatalino.app.ui;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import com.tatalino.app.R;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.StudySession;
import com.tatalino.app.util.DbExecutor;
import com.tatalino.app.util.TimeUtils;

/**
 * Study Timer: countdown with presets (15/25/30/45) and a custom length.
 * Every focused period is saved as a StudySession so Statistics reflects it.
 * The timer pauses automatically when you leave the screen.
 */
public class StudyTimerActivity extends AppCompatActivity {
    public static final String EXTRA_DECK_ID = "deck_id";

    private static final int[] PRESET_IDS = {R.id.btn_t15, R.id.btn_t25, R.id.btn_t30, R.id.btn_t45};
    private static final int[] PRESET_MINUTES = {15, 25, 30, 45};
    private static final int PROGRESS_MAX = 1000;

    private long durationMs = 25 * 60_000L;
    private long remainingMs = durationMs;
    private boolean running = false;
    private CountDownTimer timer;

    private long accumulatedMs = 0;     // focused time not yet saved
    private long segmentStart = 0;
    private long sessionStartedAt = 0;
    private int deckId;

    private TextView tvTime;
    private CircularProgressIndicator ring;
    private View btnStart;
    private View btnPause;
    private MaterialButtonToggleGroup presets;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_timer);
        deckId = getIntent().getIntExtra(EXTRA_DECK_ID, 0);

        tvTime = findViewById(R.id.tv_time);
        ring = findViewById(R.id.ring);
        btnStart = findViewById(R.id.btn_start);
        btnPause = findViewById(R.id.btn_pause);
        presets = findViewById(R.id.group_presets);
        ring.setMax(PROGRESS_MAX);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        btnStart.setOnClickListener(v -> start());
        btnPause.setOnClickListener(v -> pause());
        findViewById(R.id.btn_reset).setOnClickListener(v -> reset());
        findViewById(R.id.btn_custom).setOnClickListener(v -> showCustomDialog());

        presets.check(R.id.btn_t25);
        presets.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            for (int i = 0; i < PRESET_IDS.length; i++) {
                if (PRESET_IDS[i] == checkedId) setDuration(PRESET_MINUTES[i]);
            }
        });
        render();
    }

    @Override
    protected void onStop() {
        super.onStop();
        pause();
        saveSession();
    }

    // ---- Controls ----
    private void start() {
        if (running) return;
        if (remainingMs <= 0) remainingMs = durationMs;
        if (accumulatedMs == 0) sessionStartedAt = System.currentTimeMillis();
        running = true;
        segmentStart = System.currentTimeMillis();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        timer = new CountDownTimer(remainingMs, 250) {
            @Override
            public void onTick(long millisLeft) {
                remainingMs = millisLeft;
                render();
            }

            @Override
            public void onFinish() {
                remainingMs = 0;
                onCompleted();
            }
        }.start();
        render();
    }

    private void pause() {
        if (!running) return;
        if (timer != null) timer.cancel();
        accumulatedMs += System.currentTimeMillis() - segmentStart;
        running = false;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        render();
    }

    private void reset() {
        pause();
        saveSession();
        remainingMs = durationMs;
        render();
    }

    private void setDuration(int minutes) {
        pause();
        saveSession();
        durationMs = minutes * 60_000L;
        remainingMs = durationMs;
        render();
    }

    private void onCompleted() {
        pause();
        saveSession();
        remainingMs = durationMs;
        render();
        if (!isFinishing()) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.timer_done_title)
                    .setMessage(R.string.timer_done_msg)
                    .setPositiveButton(R.string.ok, null)
                    .show();
        }
    }

    private void saveSession() {
        long seconds = accumulatedMs / 1000;
        accumulatedMs = 0;
        if (seconds < 3) return;
        StudySession session = new StudySession(deckId, StudySession.TYPE_TIMER,
                (int) seconds, 0, sessionStartedAt);
        DbExecutor.run(() -> AppDatabase.getInstance(this).studySessionDao().insert(session));
    }

    // ---- Custom length dialog ----
    private void showCustomDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_custom_minutes, null);
        TextInputLayout til = view.findViewById(R.id.til_minutes);
        EditText et = view.findViewById(R.id.et_minutes);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_custom_title)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int minutes;
            try {
                minutes = Integer.parseInt(et.getText().toString().trim());
            } catch (NumberFormatException e) {
                minutes = 0;
            }
            if (minutes < 1 || minutes > 180) {
                til.setError(getString(R.string.error_minutes));
                return;
            }
            presets.clearChecked();      // custom length: no preset highlighted
            setDuration(minutes);
            dialog.dismiss();
        }));
        dialog.show();
    }

    // ---- Display ----
    private void render() {
        long seconds = (remainingMs + 999) / 1000;
        tvTime.setText(TimeUtils.mmss(seconds));
        ring.setProgressCompat((int) (remainingMs * PROGRESS_MAX / durationMs), false);
        btnStart.setEnabled(!running);
        btnStart.setAlpha(running ? 0.4f : 1f);
        btnPause.setEnabled(running);
        btnPause.setAlpha(running ? 1f : 0.4f);
    }
}
