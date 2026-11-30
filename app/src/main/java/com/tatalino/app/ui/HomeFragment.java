package com.tatalino.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tatalino.app.R;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.DeckWithCount;
import com.tatalino.app.util.DbExecutor;
import com.tatalino.app.util.PrefsManager;

import java.util.ArrayList;
import java.util.List;

/** Home / Dashboard: greeting, quick stats from the database, and shortcuts. */
public class HomeFragment extends Fragment {

    private TextView tvWelcome;
    private TextView tvDecks;
    private TextView tvCards;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);
        tvWelcome = root.findViewById(R.id.tv_welcome);
        tvDecks = root.findViewById(R.id.tv_stat_decks);
        tvCards = root.findViewById(R.id.tv_stat_cards);

        root.findViewById(R.id.btn_flashcards).setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(R.id.nav_decks));

        root.findViewById(R.id.btn_quiz).setOnClickListener(v -> pickDeckForQuiz());

        root.findViewById(R.id.card_recent).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), RecentDecksActivity.class)));
        return root;
    }

    /** Lets the user choose which deck to quiz on, then opens Custom Quiz Length. */
    private void pickDeckForQuiz() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        DbExecutor.run(() -> {
            List<DeckWithCount> usable = new ArrayList<>();
            for (DeckWithCount d : db.deckDao().getAllWithCount()) {
                if (d.cardCount > 0) usable.add(d);
            }
            Activity activity = getActivity();
            if (activity == null) return;
            activity.runOnUiThread(() -> {
                if (!isAdded()) return;
                if (usable.isEmpty()) {
                    Toast.makeText(activity, R.string.no_quiz_decks, Toast.LENGTH_LONG).show();
                    return;
                }
                String[] names = new String[usable.size()];
                for (int i = 0; i < names.length; i++) names[i] = usable.get(i).name;
                new MaterialAlertDialogBuilder(activity)
                        .setTitle(R.string.pick_deck_title)
                        .setItems(names, (dialog, which) -> {
                            Intent intent = new Intent(activity, CustomQuizLengthActivity.class);
                            intent.putExtra(CustomQuizLengthActivity.EXTRA_DECK_ID, usable.get(which).id);
                            startActivity(intent);
                        })
                        .show();
            });
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        tvWelcome.setText(getString(R.string.home_welcome, new PrefsManager(requireContext()).getName()));

        AppDatabase db = AppDatabase.getInstance(requireContext());
        DbExecutor.run(() -> {
            int decks = db.deckDao().count();
            int cards = db.flashcardDao().countAll();
            Activity activity = getActivity();
            if (activity == null) return;
            activity.runOnUiThread(() -> {
                tvDecks.setText(String.valueOf(decks));
                tvCards.setText(String.valueOf(cards));
            });
        });
    }
}
