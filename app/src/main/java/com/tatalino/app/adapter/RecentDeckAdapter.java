package com.tatalino.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tatalino.app.R;
import com.tatalino.app.data.RecentDeckItem;
import com.tatalino.app.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the Recently Studied Decks screen. */
public class RecentDeckAdapter extends RecyclerView.Adapter<RecentDeckAdapter.VH> {

    public interface Listener {
        void onRecentClick(RecentDeckItem item);
    }

    private final List<RecentDeckItem> items = new ArrayList<>();
    private final Listener listener;

    public RecentDeckAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<RecentDeckItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_deck, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        RecentDeckItem item = items.get(position);
        h.name.setText(item.deckName);
        String when = TimeUtils.studiedLabel(h.itemView.getContext(), item.lastStudiedAt)
                + "  \u2022  " + TimeUtils.clock(item.lastStudiedAt);
        h.when.setText(when);
        h.itemView.setOnClickListener(v -> listener.onRecentClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView when;

        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_recent_name);
            when = itemView.findViewById(R.id.tv_recent_when);
        }
    }
}
