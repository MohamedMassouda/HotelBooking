package com.example.hotelbooking.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hotelbooking.R;
import com.example.hotelbooking.database.DatabaseHelper;
import com.example.hotelbooking.database.models.User;

public class LoginActivity extends AppCompatActivity {
    private EditText editTextUsername, editTextPassword;
    private Button loginButton, registerButton;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);
        databaseHelper.printAllUsers();
        editTextUsername = findViewById(R.id.username);
        editTextPassword = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);

        loginButton.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = databaseHelper.loginUser(username, password);

            if (user != null) {
                // Save login status and username
                SharedPreferences prefs = getSharedPreferences("HotelApp", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("isLoggedIn", true);
                editor.putString("username", username);
                editor.putBoolean("isAdmin", databaseHelper.isAdmin(username));
                editor.apply();

                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                intent.putExtra("isAdmin", databaseHelper.isAdmin(username)); // Pass isAdmin as an extra
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        });

        registerButton.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (databaseHelper.getUserByUsername(username) != null) {
                Toast.makeText(LoginActivity.this, "User already exists", Toast.LENGTH_SHORT).show();
                return;
            }

            databaseHelper.addUser(username, password);
            Toast.makeText(LoginActivity.this, "User registered successfully", Toast.LENGTH_SHORT).show();
        });
    }
}