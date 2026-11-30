package com.tatalino.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tatalino.app.R;
import com.tatalino.app.adapter.RecentDeckAdapter;
import com.tatalino.app.data.AppDatabase;
import com.tatalino.app.data.RecentDeckItem;
import com.tatalino.app.util.DbExecutor;

import java.util.List;

/** Recently Studied Decks screen (data comes from the recent_study table). */
public class RecentDecksActivity extends AppCompatActivity {

    private AppDatabase db;
    private RecentDeckAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recent_decks);
        db = AppDatabase.getInstance(this);

        tvEmpty = findViewById(R.id.tv_empty);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rv_recent);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecentDeckAdapter(item -> {
            Intent i = new Intent(this, FlashcardStudyActivity.class);
            i.putExtra(FlashcardStudyActivity.EXTRA_DECK_ID, item.deckId);
            startActivity(i);
        });
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        DbExecutor.run(() -> {
            List<RecentDeckItem> items = db.recentStudyDao().getRecent(50);
            runOnUiThread(() -> {
                adapter.setItems(items);
                tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }
}
