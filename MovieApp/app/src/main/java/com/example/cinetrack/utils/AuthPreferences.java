package com.example.cinetrack.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

public class AuthPreferences {
    private static final String PREF_NAME = "cinetrack_auth";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_USERNAME = "user_username";
    private static final String KEY_USER_PASSWORD = "user_password";
    private static final String KEY_USERS_DATABASE = "users_database";
    private static final String KEY_USER_THEME_PREFIX = "user_theme_";

    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    public AuthPreferences(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    // Login user
    public void loginUser(String email, String username) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_USERNAME, username);
        editor.apply();
    }

    // Register user
    public boolean registerUser(String email, String username, String password) {
        // Check if user already exists
        if (userExists(email)) {
            return false;
        }

        // Get existing users or create new database
        String usersJson = sharedPreferences.getString(KEY_USERS_DATABASE, "{}");
        UserDatabase userDb = gson.fromJson(usersJson, UserDatabase.class);

        // Add new user
        userDb.addUser(email, username, password);

        // Save updated database
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USERS_DATABASE, gson.toJson(userDb));
        // Default theme untuk user baru adalah light mode (0)
        editor.putInt(KEY_USER_THEME_PREFIX + email, 0);
        editor.apply();

        return true;
    }

    // Check if user exists
    public boolean userExists(String email) {
        String usersJson = sharedPreferences.getString(KEY_USERS_DATABASE, "{}");
        UserDatabase userDb = gson.fromJson(usersJson, UserDatabase.class);
        return userDb.userExists(email);
    }

    // Authenticate user
    public boolean authenticateUser(String email, String password) {
        String usersJson = sharedPreferences.getString(KEY_USERS_DATABASE, "{}");
        UserDatabase userDb = gson.fromJson(usersJson, UserDatabase.class);
        return userDb.authenticate(email, password);
    }

    // Get username by email
    public String getUsernameByEmail(String email) {
        String usersJson = sharedPreferences.getString(KEY_USERS_DATABASE, "{}");
        UserDatabase userDb = gson.fromJson(usersJson, UserDatabase.class);
        return userDb.getUsernameByEmail(email);
    }

    // Logout user
    public void logoutUser() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.remove(KEY_USER_EMAIL);
        editor.remove(KEY_USER_USERNAME);
        editor.remove(KEY_USER_PASSWORD);
        editor.apply();
    }

    // Check if user is logged in
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Get current logged in user email
    public String getCurrentUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, "");
    }

    // Get current logged in user username
    public String getCurrentUsername() {
        return sharedPreferences.getString(KEY_USER_USERNAME, "");
    }

    // Set theme mode for current user
    public void setUserThemeMode(int mode) {
        String email = getCurrentUserEmail();
        if (!email.isEmpty()) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt(KEY_USER_THEME_PREFIX + email, mode);
            editor.apply();
        }
    }

    // Get theme mode for current user (default: 0 = light mode)
    public int getUserThemeMode() {
        String email = getCurrentUserEmail();
        if (email.isEmpty()) {
            return 0; // Light mode default
        }
        return sharedPreferences.getInt(KEY_USER_THEME_PREFIX + email, 0);
    }

    // Clear all data
    public void clearAll() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }

    // Inner class to manage user database
    public static class UserDatabase {
        private java.util.HashMap<String, UserEntry> users;

        public UserDatabase() {
            this.users = new java.util.HashMap<>();
        }

        public void addUser(String email, String username, String password) {
            users.put(email, new UserEntry(email, username, password));
        }

        public boolean userExists(String email) {
            return users.containsKey(email);
        }

        public boolean authenticate(String email, String password) {
            UserEntry entry = users.get(email);
            return entry != null && entry.password.equals(password);
        }

        public String getUsernameByEmail(String email) {
            UserEntry entry = users.get(email);
            return entry != null ? entry.username : null;
        }

        public static class UserEntry {
            public String email;
            public String username;
            public String password;

            public UserEntry(String email, String username, String password) {
                this.email = email;
                this.username = username;
                this.password = password;
            }
        }
    }
}

