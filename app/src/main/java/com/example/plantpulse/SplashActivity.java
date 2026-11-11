package com.example.plantpulse;


import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private ImageView btnGetStarted;
    private FrameLayout bottomNav;

    private float startX;
    private float maxSwipe;
    private float touchDownX;
    private boolean isNavigating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        TextView btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            getOnBackPressedDispatcher().onBackPressed();
        });

        btnGetStarted = findViewById(R.id.btnGetStarted);
        bottomNav = findViewById(R.id.bottomNav);

        bottomNav.post(() -> {

            startX = btnGetStarted.getX();

            maxSwipe = bottomNav.getWidth()
                    - btnGetStarted.getWidth()
                    - startX - dpToPx(6);

            btnGetStarted.setOnTouchListener(
                    new View.OnTouchListener() {

                        @Override
                        public boolean onTouch(View v, MotionEvent event) {

                            if (isNavigating) return true;

                            switch (event.getActionMasked()) {

                                case MotionEvent.ACTION_DOWN:
                                    touchDownX = event.getRawX()
                                            - btnGetStarted.getTranslationX();
                                    return true;

                                case MotionEvent.ACTION_MOVE:

                                    float newX = event.getRawX()
                                            - touchDownX;

                                    newX = Math.max(0,
                                            Math.min(newX, maxSwipe));

                                    btnGetStarted.setTranslationX(newX);

                                    return true;

                                case MotionEvent.ACTION_UP:

                                    float currentX =
                                            btnGetStarted.getTranslationX();

                                    if (currentX >= maxSwipe * 0.85f) {

                                        isNavigating = true;

                                        btnGetStarted.animate()
                                                .translationX(maxSwipe)
                                                .setDuration(150)
                                                .withEndAction(() -> {

                                                    Intent intent = new Intent(
                                                            SplashActivity.this,
                                                            RegisterActivity.class
                                                    );

                                                    startActivity(intent);
                                                })
                                                .start();

                                    } else {
                                        resetButton();
                                    }

                                    return true;

                                case MotionEvent.ACTION_CANCEL:
                                    resetButton();
                                    return true;
                            }

                            return false;
                        }
                    });
        });
    }

    private void resetButton() {
        btnGetStarted.animate()
                .translationX(0)
                .setDuration(250)
                .start();
    }

    private int dpToPx(int dp) {
        return Math.round(
                dp * getResources()
                        .getDisplayMetrics().density
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        isNavigating = false;

        if (btnGetStarted != null) {
            btnGetStarted.setTranslationX(0);
        }
    }
}
