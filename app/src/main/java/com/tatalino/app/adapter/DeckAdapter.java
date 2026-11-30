package com.tatalino.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tatalino.app.R;
import com.tatalino.app.data.DeckWithCount;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** RecyclerView adapter for the My Decks list, with built-in search filtering. */
public class DeckAdapter extends RecyclerView.Adapter<DeckAdapter.VH> {

    public interface Listener {
        void onDeckClick(DeckWithCount deck);
        void onDeckMenu(View anchor, DeckWithCount deck);
    }

    private final List<DeckWithCount> all = new ArrayList<>();
    private final List<DeckWithCount> shown = new ArrayList<>();
    private final Listener listener;
    private String query = "";

    public DeckAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<DeckWithCount> items) {
        all.clear();
        all.addAll(items);
        applyFilter();
    }

    public void filter(String text) {
        query = text == null ? "" : text.trim().toLowerCase(Locale.getDefault());
        applyFilter();
    }

    private void applyFilter() {
        shown.clear();
        for (DeckWithCount d : all) {
            if (query.isEmpty() || d.name.toLowerCase(Locale.getDefault()).contains(query)) {
                shown.add(d);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_deck, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        DeckWithCount d = shown.get(position);
        h.name.setText(d.name);
        h.count.setText(h.itemView.getResources().getQuantityString(R.plurals.card_count, d.cardCount, d.cardCount));
        h.itemView.setOnClickListener(v -> listener.onDeckClick(d));
        h.menu.setOnClickListener(v -> listener.onDeckMenu(v, d));
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView count;
        final ImageButton menu;

        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_deck_name);
            count = itemView.findViewById(R.id.tv_deck_count);
            menu = itemView.findViewById(R.id.btn_deck_menu);
        }
    }
}
