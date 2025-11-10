package com.example.livescoreapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class SignInActivity extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private MaterialButton btnLogin, btnForgotPassword, btnGuestLogin;
    private TextView tvCreateAccount;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        dbHelper = new DatabaseHelper(this);

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        btnLogin = findViewById(R.id.buttonSignIn);
        btnForgotPassword = findViewById(R.id.btnForgotPassword);
        btnGuestLogin = findViewById(R.id.buttonContinueAsGuest);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);

        // CRITICAL FIX: Check and redirect must be the first thing called
        checkAndRedirect();

        btnLogin.setOnClickListener(v -> handleLogin());
        btnGuestLogin.setOnClickListener(v -> handleGuestLogin());
        btnForgotPassword.setOnClickListener(v -> handleForgotPassword());
        tvCreateAccount.setOnClickListener(v ->
                startActivity(new Intent(SignInActivity.this, CreateAccountActivity.class))
        );
    }

    private void checkAndRedirect() {
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);

        String email = prefs.getString("loggedInUserEmail", null);
        int userId = prefs.getInt("loggedInUserId", -1);
        boolean isGuestSession = prefs.getBoolean("IS_GUEST_SESSION", false);

        // Check 1: Valid Registered User Session (Requires ID and Email)
        if (email != null && userId != -1 && !isGuestSession) { // Ensure it's not a zombie guest session
            Intent intent = new Intent(SignInActivity.this, MainActivity.class);
            intent.putExtra("IS_GUEST", false);
            startActivity(intent);
            finish();
            return;
        }

        // Check 2: Valid Guest Session (Only redirects if the IS_GUEST_SESSION flag is explicitly TRUE)
        if (isGuestSession) {
            Intent intent = new Intent(SignInActivity.this, MainActivity.class);
            intent.putExtra("IS_GUEST", true);
            startActivity(intent);
            finish();
            return;
        }

        // If neither session marker is valid, the user stays on SignInActivity.
    }

    private void handleLogin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.checkUserCredentials(email, password)) {
            String username = dbHelper.getUsernameByEmail(email);
            int userId = dbHelper.getUserIdByEmail(email);

            getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                    .edit()
                    .putString("loggedInUserEmail", email)
                    .putString("loggedInUsername", username)
                    .putInt("loggedInUserId", userId)
                    .putBoolean("IS_GUEST_SESSION", false) // Ensure guest flag is false
                    .apply();

            Intent intent = new Intent(SignInActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleGuestLogin() {
        // (Assuming dbHelper.insertGuestLogin() is available)
        // dbHelper.insertGuestLogin();

        getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                .edit()
                .putBoolean("IS_GUEST_SESSION", true) // Set guest flag
                .putInt("loggedInUserId", -1) // Clear User ID
                .putString("loggedInUserEmail", null) // Clear email
                .apply();

        Intent intent = new Intent(SignInActivity.this, MainActivity.class);
        intent.putExtra("IS_GUEST", true); // Pass the guest flag
        startActivity(intent);
        finish();
    }

    private void handleForgotPassword() {
        String email = editTextEmail.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "Enter your email first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.isUserExists(email)) {
            Intent intent = new Intent(SignInActivity.this, ResetPasswordActivity.class);
            intent.putExtra("userEmail", email);
            startActivity(intent);
        } else {
            Toast.makeText(this, "User does not exist. Please create an account.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SignInActivity.this, CreateAccountActivity.class);
            intent.putExtra("userEmail", email);
            startActivity(intent);
        }
    }
}