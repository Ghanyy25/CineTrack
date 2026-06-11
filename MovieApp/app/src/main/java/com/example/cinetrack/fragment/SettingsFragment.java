package com.example.cinetrack.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.cinetrack.R;
import com.example.cinetrack.utils.ThemeUtils;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsFragment extends Fragment {

    private SwitchMaterial switchDarkMode;
    private TextView tvAppVersion;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        tvAppVersion = view.findViewById(R.id.tvAppVersion);

        // Set initial state berdasarkan current theme
        updateSwitchState();

        // Handle switch change
        switchDarkMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // Dark mode
                    ThemeUtils.setThemeMode(requireContext(), 1);
                } else {
                    // Light mode
                    ThemeUtils.setThemeMode(requireContext(), 0);
                }
            }
        });

        // Set app version
        try {
            String versionName = requireActivity().getPackageManager()
                    .getPackageInfo(requireActivity().getPackageName(), 0).versionName;
            tvAppVersion.setText(versionName);
        } catch (Exception e) {
            tvAppVersion.setText("1.0.0");
        }
    }

    private void updateSwitchState() {
        boolean isDark = ThemeUtils.isDarkMode(requireContext());
        switchDarkMode.setChecked(isDark);
    }
}

