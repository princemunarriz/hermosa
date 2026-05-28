package com.hermosas.app.activities;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import com.hermosas.app.R;
import com.hermosas.app.activities.admin.AdminDashboardActivity;
import com.hermosas.app.activities.customer.CustomerDashboardActivity;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.utils.HashUtils;
import com.hermosas.app.utils.SessionManager;
import com.hermosas.app.utils.ValidationUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnSignIn;
    private TextView tvRegister, tvForgotPassword;
    private DatabaseHelper dbHelper;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnSignIn = findViewById(R.id.btn_sign_in);
        tvRegister = findViewById(R.id.tv_register);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);

        setupRegisterText();

        btnSignIn.setOnClickListener(v -> attemptLogin());

        tvForgotPassword.setOnClickListener(v -> 
            Toast.makeText(LoginActivity.this, "Please contact the administrator.", Toast.LENGTH_SHORT).show()
        );
    }

    private void setupRegisterText() {
        String text = getString(R.string.dont_have_account);
        SpannableString ss = new SpannableString(text);
        int startIndex = text.indexOf("Register");
        if (startIndex != -1) {
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);
                    ds.setFakeBoldText(true);
                    ds.setColor(getResources().getColor(R.color.brand_primary));
                }
            };
            ss.setSpan(clickableSpan, startIndex, startIndex + "Register".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tvRegister.setText(ss);
            tvRegister.setMovementMethod(LinkMovementMethod.getInstance());
        }
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Invalid email address");
            return;
        }

        if (!ValidationUtils.isNotEmpty(password)) {
            etPassword.setError("Password cannot be empty");
            return;
        }

        new LoginTask(email, password).execute();
    }

    private class LoginTask extends AsyncTask<Void, Void, UserData> {
        private String email, password;

        LoginTask(String email, String password) {
            this.email = email;
            this.password = HashUtils.sha256(password);
        }

        @Override
        protected void onPreExecute() {
            btnSignIn.setEnabled(false);
            btnSignIn.setText("Signing in...");
        }

        @Override
        protected UserData doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String[] columns = {
                    DatabaseHelper.KEY_ID,
                    DatabaseHelper.KEY_FULL_NAME,
                    DatabaseHelper.KEY_EMAIL,
                    DatabaseHelper.KEY_ROLE
            };
            String selection = DatabaseHelper.KEY_EMAIL + " = ?" + " AND " + DatabaseHelper.KEY_PASSWORD + " = ?";
            String[] selectionArgs = {email, password};

            Cursor cursor = null;
            UserData userData = null;
            try {
                cursor = db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    userData = new UserData(
                            cursor.getInt(0),
                            cursor.getString(1),
                            cursor.getString(2),
                            cursor.getString(3)
                    );
                }
            } finally {
                if (cursor != null) cursor.close();
            }
            return userData;
        }

        @Override
        protected void onPostExecute(UserData userData) {
            btnSignIn.setEnabled(true);
            btnSignIn.setText("Login");

            if (userData != null) {
                session.createLoginSession(userData.id, userData.fullName, userData.email, userData.role);
                Intent i;
                if ("admin".equals(userData.role)) {
                    i = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                } else {
                    i = new Intent(LoginActivity.this, CustomerDashboardActivity.class);
                }
                startActivity(i);
                finish();
            } else {
                Snackbar.make(btnSignIn, "Invalid email or password.", Snackbar.LENGTH_LONG).show();
            }
        }
    }

    private static class UserData {
        int id;
        String fullName, email, role;

        UserData(int id, String fullName, String email, String role) {
            this.id = id;
            this.fullName = fullName;
            this.email = email;
            this.role = role;
        }
    }
}