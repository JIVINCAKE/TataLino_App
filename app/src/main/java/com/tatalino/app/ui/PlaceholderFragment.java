package com.tatalino.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.tatalino.app.R;

/** Temporary screen for tabs that arrive in later batches. Will be replaced. */
public class PlaceholderFragment extends Fragment {
    private static final String ARG_TITLE = "title_res";

    public static PlaceholderFragment newInstance(@StringRes int titleRes) {
        PlaceholderFragment f = new PlaceholderFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TITLE, titleRes);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_placeholder, container, false);
        Bundle args = getArguments();
        if (args != null) {
            ((TextView) root.findViewById(R.id.tv_placeholder_title)).setText(args.getInt(ARG_TITLE));
        }
        return root;
    }
}
