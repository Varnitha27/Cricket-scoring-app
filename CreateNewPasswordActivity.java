package com.example.livescoreapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.regex.Pattern;

public class CreateNewPasswordActivity extends AppCompatActivity {

    private TextInputEditText editTextNewPassword, editTextConfirmPassword;
    private MaterialButton buttonResetPassword;
    private DatabaseHelper dbHelper;
    private String userEmail;

    // Regex for strong password (min 8 chars, at least one uppercase, one lowercase, one digit, one special char)
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^" +
                    "(?=.*[0-9])" +         // at least 1 digit
                    "(?=.*[a-z])" +         // at least 1 lowercase letter
                    "(?=.*[A-Z])" +         // at least 1 uppercase letter
                    "(?=.*[@#$%^&+=!])" +   // at least 1 special character
                    "(?=\\S+$)" +           // no white spaces
                    ".{8,}" +               // at least 8 characters
                    "$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_new_password);

        dbHelper = new DatabaseHelper(this);

        editTextNewPassword = findViewById(R.id.etNewPassword);
        editTextConfirmPassword = findViewById(R.id.etConfirmPassword);
        buttonResetPassword = findViewById(R.id.buttonResetPassword);

        userEmail = getIntent().getStringExtra("user_email");

        buttonResetPassword.setOnClickListener(v -> {
            String newPassword = editTextNewPassword.getText().toString().trim();
            String confirmPassword = editTextConfirmPassword.getText().toString().trim();

            if(TextUtils.isEmpty(newPassword) || TextUtils.isEmpty(confirmPassword)){
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if(!PASSWORD_PATTERN.matcher(newPassword).matches()){
                Toast.makeText(this, "Password must contain:\n• At least 8 characters\n• 1 uppercase\n• 1 lowercase\n• 1 digit\n• 1 special character", Toast.LENGTH_LONG).show();
                return;
            }

            if(!newPassword.equals(confirmPassword)){
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update password in database
            boolean updated = dbHelper.changePasswordByEmail(userEmail, newPassword);
            if(updated){
                Toast.makeText(this, "Password reset successful", Toast.LENGTH_SHORT).show();
                finish(); // Go back to login
            } else {
                Toast.makeText(this, "Error updating password", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
