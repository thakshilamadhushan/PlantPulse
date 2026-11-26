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

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        View scroll = findViewById(R.id.loginScroll);
        WindowInsetsControllerCompat bars =
                new WindowInsetsControllerCompat(getWindow(), scroll);
        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(scroll, (view, insets) -> {
            Insets safe = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(scroll);

        EditText email = findViewById(R.id.loginEmail);
        EditText password = findViewById(R.id.loginPassword);
        View loginButton = findViewById(R.id.loginSubmit);

        loginButton.setOnClickListener(view -> {
            if (!validateEmail(email)) {
                return;
            }

            if (password.length() == 0) {
                password.requestFocus();
                password.setError("Enter your password");
                return;
            }

            // Call your email and password sign-in service here.
            // showMessage("Form validated. Sign-in service is required.");
            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
            finish();
        });

        password.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                loginButton.performClick();
                return true;
            }
            return false;
        });

        findViewById(R.id.loginForgot).setOnClickListener(view -> {
            if (validateEmail(email)) {
                // Call your password reset service here.
                showMessage("Password reset requires an authentication service.");
            }
        });

        findViewById(R.id.loginGoogle).setOnClickListener(view ->
                showMessage("Google sign-in requires provider setup."));

        findViewById(R.id.loginFacebook).setOnClickListener(view ->
                showMessage("Facebook sign-in requires provider setup."));

        findViewById(R.id.loginRegister).setOnClickListener(view -> finish());
    }

    private boolean validateEmail(EditText email) {
        String address = email.getText().toString().trim();

        if (Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
            return true;
        }

        email.requestFocus();
        email.setError("Enter a valid email address");
        return false;
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}