package com.tatalino.app.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tatalino.app.R;
import com.tatalino.app.util.PrefsManager;

/** Hosts the bottom navigation and the main tab fragments. Sends first-time users to Profile Setup. */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // First launch only: collect name/age, then come back here.
        if (!new PrefsManager(this).isSetupDone()) {
            startActivity(new Intent(this, ProfileSetupActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                show(new HomeFragment());
            } else if (id == R.id.nav_decks) {
                show(new DecksFragment());
            } else if (id == R.id.nav_study) {
                // The timer is its own screen, so this tab opens it without becoming "selected".
                startActivity(new Intent(this, StudyTimerActivity.class));
                return false;
            } else if (id == R.id.nav_stats) {
                show(new StatsFragment());
            } else if (id == R.id.nav_profile) {
                show(new SettingsFragment());
            } else {
                return false;
            }
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    /** Lets fragments switch tabs (e.g. Home's "Flashcards" button opens My Decks). */
    public void selectTab(int menuItemId) {
        bottomNav.setSelectedItemId(menuItemId);
    }

    private void show(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
