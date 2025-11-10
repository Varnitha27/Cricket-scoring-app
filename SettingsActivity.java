package com.example.livescoreapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class SettingsActivity extends AppCompatActivity {

    private ImageButton backButton;
    private ImageView profileImageView;
    private MaterialButton uploadBtn, updateProfileBtn, changePasswordBtn, logoutBtn;
    private EditText fullNameEditText, emailEditText, currentPasswordEditText, newPasswordEditText, confirmPasswordEditText;
    // Removed: private SwitchMaterial notificationsSwitch;

    private Uri profileImageUri;
    private String loggedInEmail;
    private int currentUserId;

    private SharedPreferences sharedPreferences;
    private DatabaseHelper dbHelper;

    private final ActivityResultLauncher<String[]> pickImageLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.OpenDocument(),
                    uri -> {
                        if (uri != null) {
                            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            profileImageUri = uri;
                            profileImageView.setImageURI(uri);
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting); // Assumes R.layout.activity_setting is the XML above

        sharedPreferences = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);

        loggedInEmail = sharedPreferences.getString("loggedInUserEmail", null);
        currentUserId = sharedPreferences.getInt("loggedInUserId", -1);

        backButton = findViewById(R.id.back_button);

        if (loggedInEmail == null || currentUserId == -1) {
            Toast.makeText(this, "Session expired or invalid. Please re-login.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize views
        profileImageView = findViewById(R.id.profile_image_view);
        uploadBtn = findViewById(R.id.upload_btn);
        updateProfileBtn = findViewById(R.id.update_profile_btn);
        fullNameEditText = findViewById(R.id.full_name_edittext);
        emailEditText = findViewById(R.id.email_edittext);
        currentPasswordEditText = findViewById(R.id.current_password_edittext);
        newPasswordEditText = findViewById(R.id.new_password_edittext);
        confirmPasswordEditText = findViewById(R.id.confirm_password_edittext);
        changePasswordBtn = findViewById(R.id.change_password_btn);
        logoutBtn = findViewById(R.id.logout_btn);
        // Removed: notificationsSwitch = findViewById(R.id.notifications_switch);

        loadUserDataFromDB();

        // Click listeners
        backButton.setOnClickListener(v -> finish());
        profileImageView.setOnClickListener(v -> openImagePicker());
        uploadBtn.setOnClickListener(v -> openImagePicker());
        updateProfileBtn.setOnClickListener(v -> updateProfile());
        changePasswordBtn.setOnClickListener(v -> changePassword());
        logoutBtn.setOnClickListener(v -> confirmLogout());
        // Removed: notificationsSwitch.setOnCheckedChangeListener(this::saveNotificationPref);

        // Disable email editing
        emailEditText.setEnabled(false);
    }

    private void openImagePicker() {
        pickImageLauncher.launch(new String[]{"image/*"});
    }

    private void loadUserDataFromDB() {
        Cursor cursor = null;
        try {
            // NOTE: Assuming dbHelper methods are implemented and correct
            String fullName = dbHelper.getUsernameByEmail(loggedInEmail);
            String profileUriString = dbHelper.getUserProfileUri(loggedInEmail);

            // Removed: boolean notificationsEnabled = sharedPreferences.getBoolean("notifications_enabled", false);

            if (TextUtils.isEmpty(fullName)) {
                fullName = "User";
            }

            fullNameEditText.setText(fullName);
            emailEditText.setText(loggedInEmail);
            // Removed: notificationsSwitch.setChecked(notificationsEnabled);

            if (!TextUtils.isEmpty(profileUriString)) {
                try {
                    profileImageUri = Uri.parse(profileUriString);
                    profileImageView.setImageURI(profileImageUri);
                } catch (Exception e) {
                    // Ignore parsing errors
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading user data: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void updateProfile() {
        String fullName = fullNameEditText.getText().toString().trim();
        String email = loggedInEmail;

        if (TextUtils.isEmpty(fullName)) {
            Toast.makeText(this, "Please fill all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean updated = dbHelper.updateUserProfile(currentUserId, fullName, email, profileImageUri);

        if (updated) {
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("loggedInUsername", fullName);
            editor.putString("loggedInProfileImageUri", profileImageUri != null ? profileImageUri.toString() : null);
            editor.apply();

            // Signal MainActivity to reload
            setResult(AppCompatActivity.RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to update profile. Try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void changePassword() {
        String current = currentPasswordEditText.getText().toString().trim();
        String newPass = newPasswordEditText.getText().toString().trim();
        String confirm = confirmPasswordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(current) || TextUtils.isEmpty(newPass) || TextUtils.isEmpty(confirm)) {
            Toast.makeText(this, "Please fill all password fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirm)) {
            Toast.makeText(this, "New password and confirm password do not match.", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = dbHelper.getUserIdByEmail(loggedInEmail);

        boolean success = dbHelper.changeUserPassword(userId, current, newPass);

        if (success) {
            Toast.makeText(this, "Password changed successfully!", Toast.LENGTH_SHORT).show();
            currentPasswordEditText.setText("");
            newPasswordEditText.setText("");
            confirmPasswordEditText.setText("");
        } else {
            Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Yes", (dialog, which) -> logout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        // CRITICAL FIX: Clear all session markers, including the guest flag
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("loggedInUserId");
        editor.remove("loggedInUserEmail");
        editor.remove("loggedInUsername");
        editor.remove("loggedInProfileImageUri");
        editor.putBoolean("IS_GUEST_SESSION", false); // Ensures guest redirection is blocked
        editor.apply();

        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, SignInActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}