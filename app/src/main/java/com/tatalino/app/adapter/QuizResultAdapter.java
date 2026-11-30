package com.tatalino.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tatalino.app.R;
import com.tatalino.app.data.QuizResult;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** History list of saved quiz results (Statistics > Quizzes tab). */
public class QuizResultAdapter extends RecyclerView.Adapter<QuizResultAdapter.VH> {
    private final List<QuizResult> items = new ArrayList<>();
    private final SimpleDateFormat format = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault());

    public void setItems(List<QuizResult> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quiz_result, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        QuizResult r = items.get(position);
        h.deck.setText(r.deckName);
        h.detail.setText(h.itemView.getContext().getString(R.string.quiz_row_detail,
                r.correctAnswers, r.totalQuestions, format.format(new Date(r.takenAt))));
        h.score.setText(h.itemView.getContext().getString(R.string.result_percent, r.scorePercent));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView deck;
        final TextView detail;
        final TextView score;

        VH(@NonNull View v) {
            super(v);
            deck = v.findViewById(R.id.tv_qr_deck);
            detail = v.findViewById(R.id.tv_qr_detail);
            score = v.findViewById(R.id.tv_qr_score);
        }
    }
}
