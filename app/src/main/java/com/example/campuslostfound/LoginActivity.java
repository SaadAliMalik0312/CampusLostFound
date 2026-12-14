
package com.example.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    EditText emailInput, passwordInput;
    Button loginButton;
    TextView signupText;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        emailInput = findViewById(R.id.loginEmail);
        passwordInput = findViewById(R.id.loginPassword);
        loginButton = findViewById(R.id.loginSubmitButton);
        signupText = findViewById(R.id.goToSignup);

        loginButton.setOnClickListener(v -> {

            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {

                Toast.makeText(this, "Please enter email and password",
                        Toast.LENGTH_SHORT).show();

            } else {

                loginButton.setEnabled(false);

                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {

                            loginButton.setEnabled(true);

                            if (task.isSuccessful()) {

                                Toast.makeText(this, "Login successful!",
                                        Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(
                                        LoginActivity.this,
                                        MainActivity.class
                                );

                                startActivity(intent);
                                finish();

                            } else {

                                String errorMessage = task.getException() != null
                                        ? task.getException().getMessage()
                                        : "Login failed";

                                Toast.makeText(this, errorMessage,
                                        Toast.LENGTH_LONG).show();
                            }
                        });
            }
        });

        signupText.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    SignupActivity.class
            );
            startActivity(intent);
        });
    }
}
