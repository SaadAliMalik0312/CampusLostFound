
package com.example.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class SignupActivity extends AppCompatActivity {

    EditText nameInput, emailInput, passwordInput, confirmPasswordInput;
    Button signupButton;
    TextView loginText;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();

        nameInput = findViewById(R.id.signupName);
        emailInput = findViewById(R.id.signupEmail);
        passwordInput = findViewById(R.id.signupPassword);
        confirmPasswordInput = findViewById(R.id.signupConfirmPassword);
        signupButton = findViewById(R.id.signupSubmitButton);
        loginText = findViewById(R.id.goToLogin);

        signupButton.setOnClickListener(v -> {

            String name = nameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();
            String confirmPassword = confirmPasswordInput.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()
                    || confirmPassword.isEmpty()) {

                Toast.makeText(this, "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();

            } else if (!password.equals(confirmPassword)) {

                Toast.makeText(this, "Passwords do not match",
                        Toast.LENGTH_SHORT).show();

            } else if (password.length() < 6) {

                Toast.makeText(this, "Password must be at least 6 characters",
                        Toast.LENGTH_SHORT).show();

            } else {

                signupButton.setEnabled(false);

                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {

                            if (task.isSuccessful()) {

                                FirebaseUser user = mAuth.getCurrentUser();

                                if (user != null) {

                                    UserProfileChangeRequest profileUpdates =
                                            new UserProfileChangeRequest.Builder()
                                                    .setDisplayName(name)
                                                    .build();

                                    user.updateProfile(profileUpdates)
                                            .addOnCompleteListener(profileTask -> {

                                                signupButton.setEnabled(true);

                                                Toast.makeText(
                                                        SignupActivity.this,
                                                        "Account created successfully!",
                                                        Toast.LENGTH_LONG
                                                ).show();

                                                Intent intent = new Intent(
                                                        SignupActivity.this,
                                                        LoginActivity.class
                                                );

                                                startActivity(intent);
                                                finish();
                                            });

                                }

                            } else {

                                signupButton.setEnabled(true);

                                String errorMessage = task.getException() != null
                                        ? task.getException().getMessage()
                                        : "Account creation failed";

                                Toast.makeText(
                                        SignupActivity.this,
                                        errorMessage,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        });
            }
        });

        loginText.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SignupActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
        });
    }
}
