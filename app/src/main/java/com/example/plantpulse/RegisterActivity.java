package com.example.plantpulse;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText fullName;
    private EditText email;
    private EditText password;
    private EditText confirmPassword;

    private CheckBox terms;
    private View createAccountButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // System bar configuration
        View root = findViewById(R.id.registerRoot);
        View scroll = findViewById(R.id.registerScroll);

        WindowInsetsControllerCompat bars =
                new WindowInsetsControllerCompat(getWindow(), root);

        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(scroll,
                (view, insets) -> {

                    Insets safeArea = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                                    | WindowInsetsCompat.Type.ime()
                    );

                    view.setPadding(
                            safeArea.left,
                            safeArea.top,
                            safeArea.right,
                            safeArea.bottom
                    );

                    return insets;
                });

        ViewCompat.requestApplyInsets(scroll);

        // Connect XML views
        fullName = findViewById(R.id.fullName);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmPassword = findViewById(R.id.confirmPassword);

        terms = findViewById(R.id.terms);

        createAccountButton = findViewById(R.id.createAccount);

        // Register button
        createAccountButton.setOnClickListener(view -> {

            String name = fullName.getText().toString().trim();
            String address = email.getText().toString().trim();
            String secret = password.getText().toString();
            String confirmation =
                    confirmPassword.getText().toString();

            // Validate full name
            if (name.isEmpty()) {
                showFieldError(fullName, "Enter your full name");
                return;
            }

            // Validate email
            if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
                showFieldError(email, "Enter a valid email address");
                return;
            }

            // Validate password
            if (secret.length() < 6) {
                showFieldError(password,
                        "Password must contain at least 6 characters");
                return;
            }

            // Validate confirmation
            if (!secret.equals(confirmation)) {
                showFieldError(confirmPassword,
                        "Passwords must match");
                return;
            }

            // Validate terms
            if (!terms.isChecked()) {
                Toast.makeText(this,
                        "Accept the terms to continue",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Create Firebase account
            registerUser(name, address, secret);
        });

        // Login navigation
        findViewById(R.id.login).setOnClickListener(view -> {

            startActivity(new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            ));

        });
    }

    // Register user using Firebase Authentication
    private void registerUser(String name,
                              String emailAddress,
                              String userPassword) {

        createAccountButton.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(
                emailAddress,
                userPassword
        ).addOnCompleteListener(this, task -> {

            if (task.isSuccessful()) {

                FirebaseUser firebaseUser = mAuth.getCurrentUser();

                if (firebaseUser != null) {

                    saveUserToFirestore(
                            firebaseUser,
                            name,
                            emailAddress
                    );

                } else {

                    createAccountButton.setEnabled(true);

                    Toast.makeText(this,
                            "Account created, but user data could not be loaded.",
                            Toast.LENGTH_LONG).show();
                }

            } else {

                createAccountButton.setEnabled(true);

                String error = task.getException() != null
                        ? task.getException().getMessage()
                        : "Registration failed";

                Toast.makeText(this,
                        error,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    // Save user information in Firestore
    private void saveUserToFirestore(FirebaseUser firebaseUser,
                                     String name,
                                     String emailAddress) {

        String userId = firebaseUser.getUid();

        Map<String, Object> user = new HashMap<>();

        user.put("userId", userId);
        user.put("fullName", name);
        user.put("email", emailAddress);
        user.put("profileImage", "");
        user.put("location", "Sri Lanka");
        user.put("createdAt", FieldValue.serverTimestamp());

        db.collection("users")
                .document(userId)
                .set(user)
                .addOnSuccessListener(unused -> {

                    createAccountButton.setEnabled(true);

                    Toast.makeText(this,
                            "Welcome to PlantPulse! Account created successfully.",
                            Toast.LENGTH_LONG).show();

                    // Navigate after successful registration
                    Intent intent = new Intent(
                            RegisterActivity.this,
                            LoginActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();

                })
                .addOnFailureListener(e -> {

                    createAccountButton.setEnabled(true);

                    Toast.makeText(this,
                            "Account created, but profile saving failed: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // Display validation errors
    private void showFieldError(EditText field, String message) {

        field.requestFocus();
        field.setError(message);
    }
}
