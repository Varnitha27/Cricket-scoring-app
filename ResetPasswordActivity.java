package com.example.livescoreapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputEditText editTextEmail;
    private MaterialButton buttonSendResetLink, btnBackToLogin;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        dbHelper = new DatabaseHelper(this);
        editTextEmail = findViewById(R.id.editTextEmail);
        buttonSendResetLink = findViewById(R.id.buttonSendResetLink);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        buttonSendResetLink.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();

            if(email.isEmpty()){
                Toast.makeText(ResetPasswordActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if email exists in database
            Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT id FROM Users WHERE email=?",
                    new String[]{email}
            );

            if(cursor.moveToFirst()){
                // Email exists, go to CreateNewPasswordActivity
                Intent intent = new Intent(ResetPasswordActivity.this, CreateNewPasswordActivity.class);
                intent.putExtra("user_email", email);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(ResetPasswordActivity.this, "Email not found", Toast.LENGTH_SHORT).show();
            }
            cursor.close();
        });

        btnBackToLogin.setOnClickListener(v -> finish());
    }
}
