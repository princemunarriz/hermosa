package com.hermosas.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.hermosas.app.R;
import com.hermosas.app.activities.admin.AdminDashboardActivity;
import com.hermosas.app.activities.customer.CustomerDashboardActivity;
import com.hermosas.app.utils.SessionManager;
import java.util.HashMap;

public class SplashActivity extends AppCompatActivity {

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        session = new SessionManager(getApplicationContext());

        View btnContinue = findViewById(R.id.btn_continue);
        ImageView logo = findViewById(R.id.splash_logo);

        // Fade in logo
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(1000);
        logo.startAnimation(fadeIn);

        if (session.isLoggedIn()) {
            // Auto-navigate after delay if already logged in
            new Handler().postDelayed(() -> {
                navigateToDashboard();
            }, 1500);
        } else {
            // If not logged in, wait for user to click "Continue" as per the new design
            btnContinue.setOnClickListener(v -> {
                Intent i = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(i);
                finish();
            });
        }
    }

    private void navigateToDashboard() {
        HashMap<String, String> user = session.getUserDetails();
        String role = user.get(SessionManager.KEY_ROLE);

        Intent i;
        if ("admin".equals(role)) {
            i = new Intent(SplashActivity.this, AdminDashboardActivity.class);
        } else {
            i = new Intent(SplashActivity.this, CustomerDashboardActivity.class);
        }
        startActivity(i);
        finish();
    }
}