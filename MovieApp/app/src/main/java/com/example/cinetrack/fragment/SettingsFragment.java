package com.example.cinetrack.fragment;

import android.app.AlertDialog;
import android.content.Intent;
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
import com.example.cinetrack.activity.LoginActivity;
import com.example.cinetrack.utils.AuthPreferences;
import com.example.cinetrack.utils.ThemeUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsFragment extends Fragment {

    private SwitchMaterial switchDarkMode;
    private TextView tvAppVersion;
    private MaterialButton btnLogout;
    private AuthPreferences authPreferences;
    private TextView tvUsername;
    private TextView tvEmail;
    private TextView tvAvatarInitial;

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
        btnLogout = view.findViewById(R.id.btnLogout);
        tvUsername = view.findViewById(R.id.tvUsername);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvAvatarInitial = view.findViewById(R.id.tvAvatarInitial);

        authPreferences = new AuthPreferences(requireContext());

        // Setup profile
        setupProfile();

        // Set initial state berdasarkan current theme
        updateSwitchState();

        // Handle switch change - now saves per user
        switchDarkMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int themeMode = isChecked ? 1 : 0;
                // Simpan theme preference untuk user saat ini
                authPreferences.setUserThemeMode(themeMode);
                // Apply theme
                ThemeUtils.setThemeMode(requireContext(), themeMode);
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

        // Handle logout
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void setupProfile() {
        String username = authPreferences.getCurrentUsername();
        String email = authPreferences.getCurrentUserEmail();

        tvUsername.setText(username);
        tvEmail.setText(email);

        // Set avatar initial
        if (!username.isEmpty()) {
            String initial = String.valueOf(username.charAt(0)).toUpperCase();
            tvAvatarInitial.setText(initial);
        }
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    authPreferences.logoutUser();
                    startActivity(new Intent(requireContext(), LoginActivity.class));
                    requireActivity().finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void updateSwitchState() {
        // Get theme mode for current user (default: 0 = light mode)
        int themeMode = authPreferences.getUserThemeMode();
        switchDarkMode.setChecked(themeMode == 1);
    }
}




