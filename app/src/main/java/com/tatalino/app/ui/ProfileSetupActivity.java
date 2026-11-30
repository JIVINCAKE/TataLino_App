package com.tatalino.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tatalino.app.R;
import com.tatalino.app.util.PrefsManager;

/**
 * First-time profile setup (name required, age optional).
 * Also reused from Settings with {@link #EXTRA_EDIT_MODE} to edit the saved profile.
 */
public class ProfileSetupActivity extends AppCompatActivity {
    public static final String EXTRA_EDIT_MODE = "edit_mode";

    private TextInputLayout tilName;
    private TextInputLayout tilAge;
    private TextInputEditText etName;
    private TextInputEditText etAge;
    private PrefsManager prefs;
    private boolean editMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        prefs = new PrefsManager(this);
        editMode = getIntent().getBooleanExtra(EXTRA_EDIT_MODE, false);

        tilName = findViewById(R.id.til_name);
        tilAge = findViewById(R.id.til_age);
        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        MaterialButton btnContinue = findViewById(R.id.btn_continue);
        TextView tvTitle = findViewById(R.id.tv_title);

        if (editMode) {
            tvTitle.setText(R.string.edit_profile_title);
            btnContinue.setText(R.string.save);
            etName.setText(prefs.getName());
            if (prefs.getAge() > 0) {
                etAge.setText(String.valueOf(prefs.getAge()));
            }
        }

        btnContinue.setOnClickListener(v -> submit());
    }

    private void submit() {
        tilName.setError(null);
        tilAge.setError(null);

        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        if (name.isEmpty()) {
            tilName.setError(getString(R.string.error_name_required));
            return;
        }

        int age = -1; // -1 = not provided (age is optional)
        String ageText = etAge.getText() == null ? "" : etAge.getText().toString().trim();
        if (!ageText.isEmpty()) {
            try {
                age = Integer.parseInt(ageText);
            } catch (NumberFormatException e) {
                age = 0;
            }
            if (age < 1 || age > 120) {
                tilAge.setError(getString(R.string.error_age_invalid));
                return;
            }
        }

        prefs.saveProfile(name, age);
        if (!editMode) {
            startActivity(new Intent(this, MainActivity.class));
        }
        finish();
    }
}
