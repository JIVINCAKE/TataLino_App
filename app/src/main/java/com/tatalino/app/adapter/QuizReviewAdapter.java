package com.tatalino.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.tatalino.app.R;
import com.tatalino.app.model.QuizItem;

import java.util.List;

/** Shows every quiz question with the user's answer and the correct answer. */
public class QuizReviewAdapter extends RecyclerView.Adapter<QuizReviewAdapter.VH> {
    private final List<QuizItem> items;

    public QuizReviewAdapter(List<QuizItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Context c = h.itemView.getContext();
        QuizItem item = items.get(position);

        h.question.setText((position + 1) + ". " + item.question);
        String yours = item.selectedIndex >= 0 ? item.options[item.selectedIndex] : c.getString(R.string.no_answer);
        h.yours.setText(c.getString(R.string.review_your, yours));
        h.yours.setTextColor(ContextCompat.getColor(c, item.isCorrect() ? R.color.tl_correct : R.color.tl_incorrect));

        if (item.isCorrect()) {
            h.correct.setVisibility(View.GONE);
        } else {
            h.correct.setVisibility(View.VISIBLE);
            h.correct.setText(c.getString(R.string.review_correct, item.options[item.correctIndex]));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView question;
        final TextView yours;
        final TextView correct;

        VH(@NonNull View v) {
            super(v);
            question = v.findViewById(R.id.tv_review_q);
            yours = v.findViewById(R.id.tv_review_yours);
            correct = v.findViewById(R.id.tv_review_correct);
        }
    }
}
