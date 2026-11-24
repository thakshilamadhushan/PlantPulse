package com.example.plantpulse;

import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        View root = findViewById(R.id.registerRoot);
        View scroll = findViewById(R.id.registerScroll);

        WindowInsetsControllerCompat bars =
                new WindowInsetsControllerCompat(getWindow(), root);
        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(scroll, (view, insets) -> {
            Insets safeArea = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime());
            view.setPadding(safeArea.left, safeArea.top,
                    safeArea.right, safeArea.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(scroll);

        TextView brand = findViewById(R.id.brand);
        SpannableString wordmark = new SpannableString("PlantPulse");
        wordmark.setSpan(new ForegroundColorSpan(Color.parseColor("#102B1D")),
                0, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        wordmark.setSpan(new ForegroundColorSpan(Color.parseColor("#398509")),
                5, wordmark.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        brand.setText(wordmark);

        EditText fullName = findViewById(R.id.fullName);
        EditText email = findViewById(R.id.email);
        EditText password = findViewById(R.id.password);
        EditText confirmPassword = findViewById(R.id.confirmPassword);
        CheckBox terms = findViewById(R.id.terms);

        findViewById(R.id.createAccount).setOnClickListener(view -> {
            String name = fullName.getText().toString().trim();
            String address = email.getText().toString().trim();
            String secret = password.getText().toString();
            String confirmation = confirmPassword.getText().toString();

            if (name.isEmpty()) {
                showFieldError(fullName, "Enter your full name");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
                showFieldError(email, "Enter a valid email address");
                return;
            }
            if (secret.isEmpty()) {
                showFieldError(password, "Enter a password");
                return;
            }
            if (!secret.equals(confirmation)) {
                showFieldError(confirmPassword, "Passwords must match");
                return;
            }
            if (!terms.isChecked()) {
                Toast.makeText(this, "Accept the terms to continue",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Call your registration service here with name, address, and secret.
            Toast.makeText(this, "Form validated", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.login).setOnClickListener(view -> {
            // Once LoginActivity exists, replace this Toast with:
            // startActivity(new Intent(this, LoginActivity.class));
            Toast.makeText(this, "Login screen is not connected yet",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void showFieldError(EditText field, String message) {
        field.requestFocus();
        field.setError(message);
    }
}