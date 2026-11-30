package com.tatalino.app.ui;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tatalino.app.R;
import com.tatalino.app.adapter.QuizResultAdapter;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.QuizResult;
import com.tatalino.app.data.StudySession;
import com.tatalino.app.util.DbExecutor;
import com.tatalino.app.util.TimeUtils;
import com.tatalino.app.view.WeeklyBarChartView;

import java.text.DateFormatSymbols;
import java.util.List;

/** Statistics: overview cards, weekly activity chart, quiz history and study-time breakdown. All real data. */
public class StatsFragment extends Fragment {

    private View panelOverview;
    private View panelQuizzes;
    private View panelTime;
    private TextView tvTotalQuizzes;
    private TextView tvAvgScore;
    private TextView tvCards;
    private TextView tvTotalTime;
    private TextView tvToday;
    private TextView tvWeek;
    private TextView tvQuizzesEmpty;
    private LinearLayout daysContainer;
    private WeeklyBarChartView chart;
    private QuizResultAdapter quizAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_stats, container, false);

        panelOverview = root.findViewById(R.id.panel_overview);
        panelQuizzes = root.findViewById(R.id.panel_quizzes);
        panelTime = root.findViewById(R.id.panel_time);
        tvTotalQuizzes = root.findViewById(R.id.tv_total_quizzes);
        tvAvgScore = root.findViewById(R.id.tv_avg_score);
        tvCards = root.findViewById(R.id.tv_cards_reviewed);
        tvTotalTime = root.findViewById(R.id.tv_total_time);
        tvToday = root.findViewById(R.id.tv_today_time);
        tvWeek = root.findViewById(R.id.tv_week_time);
        tvQuizzesEmpty = root.findViewById(R.id.tv_quizzes_empty);
        daysContainer = root.findViewById(R.id.ll_days);
        chart = root.findViewById(R.id.chart_weekly);

        RecyclerView rv = root.findViewById(R.id.rv_quizzes);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setNestedScrollingEnabled(false);
        quizAdapter = new QuizResultAdapter();
        rv.setAdapter(quizAdapter);

        MaterialButtonToggleGroup tabs = root.findViewById(R.id.group_stats_tabs);
        tabs.check(R.id.btn_tab_overview);
        tabs.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) showPanel(checkedId);
        });
        showPanel(R.id.btn_tab_overview);
        return root;
    }

    private void showPanel(int tabId) {
        panelOverview.setVisibility(tabId == R.id.btn_tab_overview ? View.VISIBLE : View.GONE);
        panelQuizzes.setVisibility(tabId == R.id.btn_tab_quizzes ? View.VISIBLE : View.GONE);
        panelTime.setVisibility(tabId == R.id.btn_tab_time ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        DbExecutor.run(() -> {
            int quizCount = db.quizResultDao().count();
            double avg = db.quizResultDao().averageScore();
            long totalSeconds = db.studySessionDao().totalSeconds();
            int cards = db.studySessionDao().totalCardsReviewed();
            List<QuizResult> results = db.quizResultDao().getAll();

            // Bucket this week's recorded sessions by weekday (Mon..Sun).
            long[] bounds = TimeUtils.currentWeekBoundaries();
            long[] secondsPerDay = new long[7];
            for (StudySession s : db.studySessionDao().getBetween(bounds[0], bounds[7])) {
                for (int i = 0; i < 7; i++) {
                    if (s.startedAt >= bounds[i] && s.startedAt < bounds[i + 1]) {
                        secondsPerDay[i] += s.durationSeconds;
                        break;
                    }
                }
            }

            Activity activity = getActivity();
            if (activity == null) return;
            activity.runOnUiThread(() -> {
                if (!isAdded()) return;
                showStats(quizCount, avg, totalSeconds, cards, results, secondsPerDay);
            });
        });
    }

    private void showStats(int quizCount, double avg, long totalSeconds, int cards,
                           List<QuizResult> results, long[] secondsPerDay) {
        tvTotalQuizzes.setText(String.valueOf(quizCount));
        tvAvgScore.setText(getString(R.string.result_percent, (int) Math.round(avg)));
        tvCards.setText(String.valueOf(cards));
        tvTotalTime.setText(TimeUtils.duration(totalSeconds));

        quizAdapter.setItems(results);
        tvQuizzesEmpty.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);

        float[] minutes = new float[7];
        long weekSeconds = 0;
        for (int i = 0; i < 7; i++) {
            minutes[i] = secondsPerDay[i] / 60f;
            weekSeconds += secondsPerDay[i];
        }
        int today = TimeUtils.todayIndexInWeek();
        chart.setData(minutes, today);

        tvToday.setText(TimeUtils.duration(secondsPerDay[today]));
        tvWeek.setText(TimeUtils.duration(weekSeconds));

        // Study Time tab: one row per weekday.
        daysContainer.removeAllViews();
        String[] names = new DateFormatSymbols().getWeekdays();
        int[] order = {2, 3, 4, 5, 6, 7, 1};
        for (int i = 0; i < 7; i++) {
            View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_day_row, daysContainer, false);
            ((TextView) row.findViewById(R.id.tv_day_name)).setText(names[order[i]]);
            ((TextView) row.findViewById(R.id.tv_day_time)).setText(
                    secondsPerDay[i] > 0 ? TimeUtils.duration(secondsPerDay[i]) : getString(R.string.no_study));
            daysContainer.addView(row);
        }
    }
}
