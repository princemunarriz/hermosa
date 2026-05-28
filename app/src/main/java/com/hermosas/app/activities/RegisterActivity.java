package com.hermosas.app.activities;

import android.content.ContentValues;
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
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.hermosas.app.R;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.utils.DateUtils;
import com.hermosas.app.utils.HashUtils;
import com.hermosas.app.utils.ValidationUtils;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPhone, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvSignIn;
    private ImageView btnBack;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        tvSignIn = findViewById(R.id.tv_sign_in);
        btnBack = findViewById(R.id.btn_back);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        setupSignInText();

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void setupSignInText() {
        String text = getString(R.string.already_have_account);
        SpannableString ss = new SpannableString(text);
        int startIndex = text.indexOf("Sign In");
        if (startIndex != -1) {
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    finish();
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);
                    ds.setFakeBoldText(true);
                    ds.setColor(getResources().getColor(R.color.brand_primary));
                }
            };
            ss.setSpan(clickableSpan, startIndex, startIndex + "Sign In".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tvSignIn.setText(ss);
            tvSignIn.setMovementMethod(LinkMovementMethod.getInstance());
        }
    }

    private void attemptRegister() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (!ValidationUtils.isNotEmpty(fullName)) {
            etFullName.setError("Full name is required");
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Invalid email address");
            return;
        }

        if (!ValidationUtils.isValidPhone(phone)) {
            etPhone.setError("Phone number must be at least 10 digits");
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        new RegisterTask(fullName, email, phone, password).execute();
    }

    private class RegisterTask extends AsyncTask<Void, Void, String> {
        private String fullName, email, phone, password;

        RegisterTask(String fullName, String email, String phone, String password) {
            this.fullName = fullName;
            this.email = email;
            this.phone = phone;
            this.password = HashUtils.sha256(password);
        }

        @Override
        protected void onPreExecute() {
            btnRegister.setEnabled(false);
            btnRegister.setText("Creating Account...");
        }

        @Override
        protected String doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            
            // Check if email exists
            Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, new String[]{DatabaseHelper.KEY_ID},
                    DatabaseHelper.KEY_EMAIL + "=?", new String[]{email}, null, null, null);
            
            if (cursor != null && cursor.getCount() > 0) {
                cursor.close();
                return "Email is already registered.";
            }
            if (cursor != null) cursor.close();

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_FULL_NAME, fullName);
            values.put(DatabaseHelper.KEY_EMAIL, email);
            values.put(DatabaseHelper.KEY_PHONE, phone);
            values.put(DatabaseHelper.KEY_PASSWORD, password);
            values.put(DatabaseHelper.KEY_ROLE, "customer");
            values.put(DatabaseHelper.KEY_CREATED_AT, DateUtils.getCurrentTimestamp());

            long id = db.insert(DatabaseHelper.TABLE_USERS, null, values);
            if (id != -1) {
                return "success";
            } else {
                return "Error creating account. Please try again.";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            btnRegister.setEnabled(true);
            btnRegister.setText(getString(R.string.create_account_button));

            if ("success".equals(result)) {
                Toast.makeText(RegisterActivity.this, "Account created successfully. Please sign in.", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(RegisterActivity.this, result, Toast.LENGTH_LONG).show();
            }
        }
    }
}