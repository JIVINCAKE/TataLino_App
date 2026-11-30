package com.tatalino.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.tatalino.app.R;
import com.tatalino.app.adapter.DeckAdapter;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.Deck;
import com.tatalino.app.data.DeckWithCount;
import com.tatalino.app.util.DbExecutor;

import java.util.List;

/** My Decks: searchable RecyclerView of decks with create / edit / delete and shortcuts. */
public class DecksFragment extends Fragment implements DeckAdapter.Listener {

    private AppDatabase db;
    private DeckAdapter adapter;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_decks, container, false);
        db = AppDatabase.getInstance(requireContext());
        tvEmpty = root.findViewById(R.id.tv_empty);

        RecyclerView rv = root.findViewById(R.id.rv_decks);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DeckAdapter(this);
        rv.setAdapter(adapter);

        EditText etSearch = root.findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
                updateEmptyState();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        root.findViewById(R.id.fab_add).setOnClickListener(this::showAddMenu);
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDecks();
    }

    private void loadDecks() {
        DbExecutor.run(() -> {
            List<DeckWithCount> decks = db.deckDao().getAllWithCount();
            runOnUi(() -> {
                adapter.setItems(decks);
                updateEmptyState();
            });
        });
    }

    private void updateEmptyState() {
        tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void runOnUi(Runnable r) {
        Activity a = getActivity();
        if (a != null) a.runOnUiThread(r);
    }

    // ---- "+" button ----
    private void showAddMenu(View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.inflate(R.menu.menu_fab);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_new_deck) {
                showDeckDialog(null);
            } else if (item.getItemId() == R.id.action_new_card) {
                startActivity(new Intent(requireContext(), CreateFlashcardActivity.class));
            }
            return true;
        });
        popup.show();
    }

    // ---- DeckAdapter.Listener ----
    @Override
    public void onDeckClick(DeckWithCount deck) {
        openStudy(deck);
    }

    @Override
    public void onDeckMenu(View anchor, DeckWithCount deck) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.inflate(R.menu.menu_deck_item);
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_study) {
                openStudy(deck);
            } else if (id == R.id.action_quiz) {
                if (deck.cardCount == 0) {
                    Toast.makeText(requireContext(), R.string.deck_no_cards, Toast.LENGTH_SHORT).show();
                } else {
                    Intent i = new Intent(requireContext(), CustomQuizLengthActivity.class);
                    i.putExtra(CustomQuizLengthActivity.EXTRA_DECK_ID, deck.id);
                    startActivity(i);
                }
            } else if (id == R.id.action_add_card) {
                Intent i = new Intent(requireContext(), CreateFlashcardActivity.class);
                i.putExtra(CreateFlashcardActivity.EXTRA_DECK_ID, deck.id);
                startActivity(i);
            } else if (id == R.id.action_edit_deck) {
                showDeckDialog(deck);
            } else if (id == R.id.action_delete_deck) {
                confirmDelete(deck);
            }
            return true;
        });
        popup.show();
    }

    private void openStudy(DeckWithCount deck) {
        if (deck.cardCount == 0) {
            Toast.makeText(requireContext(), R.string.deck_no_cards, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(requireContext(), FlashcardStudyActivity.class);
        i.putExtra(FlashcardStudyActivity.EXTRA_DECK_ID, deck.id);
        startActivity(i);
    }

    // ---- Create / edit dialog ----
    private void showDeckDialog(@Nullable DeckWithCount existing) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_deck, null);
        TextInputLayout tilName = view.findViewById(R.id.til_deck_name);
        EditText etName = view.findViewById(R.id.et_deck_name);
        EditText etDesc = view.findViewById(R.id.et_deck_desc);
        if (existing != null) {
            etName.setText(existing.name);
            etDesc.setText(existing.description);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existing == null ? R.string.dialog_new_deck : R.string.dialog_edit_deck)
                .setView(view)
                .setPositiveButton(R.string.save, null)   // overridden below so we can validate
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                tilName.setError(getString(R.string.error_deck_name));
                return;
            }
            saveDeck(existing, name, etDesc.getText().toString().trim());
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void saveDeck(@Nullable DeckWithCount existing, String name, String description) {
        DbExecutor.run(() -> {
            if (existing == null) {
                db.deckDao().insert(new Deck(name, description));
            } else {
                db.deckDao().updateInfo(existing.id, name, description);
            }
            loadDecks();
        });
    }

    private void confirmDelete(DeckWithCount deck) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_deck_title)
                .setMessage(getString(R.string.dialog_delete_deck_msg, deck.name))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, which) -> DbExecutor.run(() -> {
                    db.deckDao().deleteById(deck.id);   // cards + recent rows cascade-delete
                    loadDecks();
                }))
                .show();
    }
}
