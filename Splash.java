package com.example.livescoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

public class Splash extends AppCompatActivity {
    private static final long SPLASH_TIME_OUT = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Go to SignInActivity instead of MainActivity
                Intent i = new Intent(Splash.this, SignInActivity.class);
                startActivity(i);
                finish(); // Close Splash
            }
        }, SPLASH_TIME_OUT);
    }
}
