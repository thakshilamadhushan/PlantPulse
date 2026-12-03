
package com.example.plantpulse;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.EditorInfo;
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
import com.google.firebase.firestore.DocumentSnapshot;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText email;
    private EditText password;
    private View loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Check existing login session
        if (mAuth.getCurrentUser() != null) {
            openHome();
            return;
        }

        // System bar configuration
        View scroll = findViewById(R.id.loginScroll);

        WindowInsetsControllerCompat bars =
                new WindowInsetsControllerCompat(getWindow(), scroll);

        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(scroll,
                (view, insets) -> {

                    Insets safe = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                                    | WindowInsetsCompat.Type.ime()
                    );

                    view.setPadding(
                            safe.left,
                            safe.top,
                            safe.right,
                            safe.bottom
                    );

                    return insets;
                });

        ViewCompat.requestApplyInsets(scroll);

        // Connect XML views
        email = findViewById(R.id.loginEmail);
        password = findViewById(R.id.loginPassword);

        loginButton = findViewById(R.id.loginSubmit);

        // Login button
        loginButton.setOnClickListener(view -> {

            if (!validateEmail(email)) {
                return;
            }

            if (password.length() == 0) {
                password.requestFocus();
                password.setError("Enter your password");
                return;
            }

            String address = email.getText().toString().trim();
            String secret = password.getText().toString();

            loginUser(address, secret);
        });

        // Keyboard login action
        password.setOnEditorActionListener((view, actionId, event) -> {

            if (actionId == EditorInfo.IME_ACTION_DONE) {
                loginButton.performClick();
                return true;
            }

            return false;
        });

        // Forgot password
        findViewById(R.id.loginForgot).setOnClickListener(view -> {

            if (validateEmail(email)) {

                String address = email.getText().toString().trim();

                resetPassword(address);
            }
        });

        // Google sign-in
        findViewById(R.id.loginGoogle).setOnClickListener(view ->
                showMessage("Google sign-in requires provider setup."));

        // Facebook sign-in
        findViewById(R.id.loginFacebook).setOnClickListener(view ->
                showMessage("Facebook sign-in requires provider setup."));

        // Register navigation
        findViewById(R.id.loginRegister).setOnClickListener(view -> {

            startActivity(new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            ));
        });
    }

    // Firebase email/password login
    private void loginUser(String address, String secret) {

        loginButton.setEnabled(false);

        mAuth.signInWithEmailAndPassword(address, secret)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser = mAuth.getCurrentUser();

                        if (firebaseUser != null) {

                            Toast.makeText(this,
                                    "Login successful!",
                                    Toast.LENGTH_SHORT).show();

                            // Retrieve user profile from Firestore
                            getUserProfile(firebaseUser);

                        } else {

                            loginButton.setEnabled(true);

                            showMessage("Unable to get user information.");
                        }

                    } else {

                        loginButton.setEnabled(true);

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed";

                        Toast.makeText(this,
                                error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Retrieve registered user information from Firestore
    private void getUserProfile(FirebaseUser firebaseUser) {

        String userId = firebaseUser.getUid();

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        String fullName =
                                document.getString("fullName");

                        String userEmail =
                                document.getString("email");

                        // Pass profile details to HomeActivity
                        Intent intent = new Intent(
                                LoginActivity.this,
                                HomeActivity.class
                        );

                        intent.putExtra("userId", userId);
                        intent.putExtra("fullName", fullName);
                        intent.putExtra("email", userEmail);

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);
                        finish();

                    } else {

                        // Authentication succeeded but profile is missing
                        loginButton.setEnabled(true);

                        showMessage(
                                "Login successful, but your Firestore profile is missing."
                        );
                    }
                })
                .addOnFailureListener(e -> {

                    loginButton.setEnabled(true);

                    Toast.makeText(this,
                            "Unable to load profile: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // Firebase password reset
    private void resetPassword(String address) {

        mAuth.sendPasswordResetEmail(address)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        showMessage(
                                "Password reset email sent. Check your inbox."
                        );

                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Unable to send reset email";

                        Toast.makeText(this,
                                error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Email validation
    private boolean validateEmail(EditText emailField) {

        String address =
                emailField.getText().toString().trim();

        if (Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
            return true;
        }

        emailField.requestFocus();
        emailField.setError("Enter a valid email address");

        return false;
    }

    // Toast message
    private void showMessage(String message) {

        Toast.makeText(this,
                message,
                Toast.LENGTH_SHORT).show();
    }

    // Navigate to HomeActivity
    private void openHome() {

        Intent intent = new Intent(
                LoginActivity.this,
                HomeActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
