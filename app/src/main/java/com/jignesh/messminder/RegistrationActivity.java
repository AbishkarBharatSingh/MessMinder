package com.jignesh.messminder;

import androidx.appcompat.app.AppCompatActivity;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Spinner;

public class RegistrationActivity extends AppCompatActivity {
    DBHelper dbHelper;
    Button btnRegister;
    TextView tvLoginHere;
    EditText usernameEditText, emailEditText, passwordEditText, confirmPasswordEditText, phonenoEditText;
    Spinner genderSpinner;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        dbHelper = new DBHelper(this);
        btnRegister = findViewById(R.id.btn_register);
        tvLoginHere = findViewById(R.id.tv_login_here);

        usernameEditText = findViewById(R.id.et_name);
        emailEditText = findViewById(R.id.et_email);
        passwordEditText = findViewById(R.id.et_password);
        confirmPasswordEditText = findViewById(R.id.et_confirm_password);
        phonenoEditText = findViewById(R.id.phone_num);
        genderSpinner = findViewById(R.id.spinner_gender);

        // Setup gender dropdown with custom layout for black text
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                new String[]{" Select Gender", "Male", "Female"}
        );
        genderAdapter.setDropDownViewResource(R.layout.spinner_item);
        genderSpinner.setAdapter(genderAdapter);

        usernameEditText.setFilters(new InputFilter[]{new TextOnlyInputFilter()});

        // Setup Phone number formatting
        setupPhoneFormatting();

        btnRegister.setOnClickListener(view -> {
            String username = usernameEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            String confirmPassword = confirmPasswordEditText.getText().toString().trim();
            String phoneNumber = phonenoEditText.getText().toString().trim();

            String gender = genderSpinner.getSelectedItem().toString();
            if (gender.equals("Select Gender")) {
                Toast.makeText(RegistrationActivity.this, "Please select gender", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate username (letters only)
            if (!username.matches("[a-zA-Z]+")) {
                usernameEditText.setError("Username must contain only letters");
                usernameEditText.requestFocus();
                return;
            }

            // Validate email format
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEditText.setError("Enter a valid email address");
                emailEditText.requestFocus();
                return;
            }

            // Check if email already exists
            if (dbHelper.isEmailExists(email)) {
                emailEditText.setError("This email is already registered. Please use a different email.");
                emailEditText.requestFocus();
                return;
            }

            // Validate phone number format
            if (!phoneNumber.matches("^[789]\\d{9}$")) {
                phonenoEditText.setError("Phone must be 10 digits starting with 7/8/9");
                phonenoEditText.requestFocus();
                return;
            }

            // Check if phone number already exists
            if (dbHelper.isPhoneExists(phoneNumber)) {
                phonenoEditText.setError("This phone number is already registered. Please use a different number.");
                phonenoEditText.requestFocus();
                return;
            }

            // Check if password already exists
            if (dbHelper.isPasswordExists(password)) {
                passwordEditText.setError("This password is already used by another user. Please choose a different password.");
                passwordEditText.requestFocus();
                return;
            }

            // Validate password confirmation
            if (!password.equals(confirmPassword)) {
                Toast.makeText(RegistrationActivity.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // All validations passed, proceed with registration
            try {
                dbHelper.insertUser(username, email, password, phoneNumber, gender);
                Toast.makeText(RegistrationActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();

                // Navigate to LoginActivity
                Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            } catch (Exception e) {
                Toast.makeText(RegistrationActivity.this, "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("RegistrationActivity", "Registration error: " + e.getMessage());
            }
        });

        tvLoginHere.setOnClickListener(view -> {
            startActivity(new Intent(RegistrationActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void setupPhoneFormatting() {
        phonenoEditText.addTextChangedListener(new TextWatcher() {
            private boolean isFormatting = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not used for phone formatting
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Not used
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (isFormatting) return;

                isFormatting = true;
                String input = s.toString().replaceAll("\\D", ""); // Remove all non-digits

                // Limit to 10 digits
                if (input.length() > 10) {
                    input = input.substring(0, 10);
                }

                s.replace(0, s.length(), input);
                isFormatting = false;
            }
        });

        // Set input filter to allow only digits
        phonenoEditText.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(10), // Max length: 10 digits
                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence source, int start, int end,
                                               android.text.Spanned dest, int dstart, int dend) {
                        StringBuilder filtered = new StringBuilder();
                        for (int i = start; i < end; i++) {
                            char c = source.charAt(i);
                            if (Character.isDigit(c)) {
                                filtered.append(c);
                            }
                        }
                        return filtered.toString();
                    }
                }
        });
    }
}