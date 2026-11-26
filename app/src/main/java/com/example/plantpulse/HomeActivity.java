package com.example.plantpulse;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class HomeActivity extends AppCompatActivity {

    private static final int GREEN = 0xFF279900;
    private static final int INK = 0xFF111111;

    private ScrollView dashboardScroll;
    private LinearLayout dashboardPlaceholder;
    private TextView dashboardPlaceholderTitle;

    private int selectedTab = 0;

    private final String[] tabNames = {
            "Home",
            "History",
            "Plants",
            "Community",
            "Settings"
    };

    private final int[] tabIds = {
            R.id.dashboardTab0,
            R.id.dashboardTab1,
            R.id.dashboardTab2,
            R.id.dashboardTab3,
            R.id.dashboardTab4
    };

    private final int[] iconIds = {
            R.id.dashboardTabIcon0,
            R.id.dashboardTabIcon1,
            R.id.dashboardTabIcon2,
            R.id.dashboardTabIcon3,
            R.id.dashboardTabIcon4
    };

    private final int[] labelIds = {
            R.id.dashboardTabLabel0,
            R.id.dashboardTabLabel1,
            R.id.dashboardTabLabel2,
            R.id.dashboardTabLabel3,
            R.id.dashboardTabLabel4
    };

    private final View[] tabs = new View[5];
    private final ImageView[] tabImages = new ImageView[5];
    private final TextView[] tabLabels = new TextView[5];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        // Load the actual XML layout
        setContentView(R.layout.activity_home);

        View root = findViewById(R.id.dashboardRoot);

        // Handle status bar and navigation bar spacing
        ViewCompat.setOnApplyWindowInsetsListener(
                root, (view, insets) -> {

                    Insets safe = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    view.setPadding(
                            safe.left,
                            safe.top,
                            safe.right,
                            safe.bottom
                    );

                    return insets;
                }
        );

        WindowInsetsControllerCompat bars =
                new WindowInsetsControllerCompat(
                        getWindow(), root
                );

        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);

        ViewCompat.requestApplyInsets(root);

        // Connect XML elements
        dashboardScroll =
                findViewById(R.id.dashboardScroll);

        dashboardPlaceholder =
                findViewById(R.id.dashboardPlaceholder);

        dashboardPlaceholderTitle =
                findViewById(R.id.dashboardPlaceholderTitle);

        // Restore selected tab
        if (savedInstanceState != null) {
            selectedTab =
                    savedInstanceState.getInt("selectedTab", 0);
        }

        setupNavigation();
        setupDashboardActions();

        showTab(selectedTab);
    }

    private void setupNavigation() {

        for (int i = 0; i < tabNames.length; i++) {

            final int index = i;

            tabs[i] = findViewById(tabIds[i]);

            tabImages[i] = findViewById(iconIds[i]);

            tabLabels[i] = findViewById(labelIds[i]);

            tabs[i].setOnClickListener(
                    view -> showTab(index)
            );
        }
    }

    private void showTab(int index) {

        selectedTab = index;

        // Update navigation colors
        for (int i = 0; i < tabNames.length; i++) {

            boolean isSelected = i == index;

            int color = isSelected ? GREEN : INK;

            tabs[i].setSelected(isSelected);

            tabImages[i].setColorFilter(color);

            tabLabels[i].setTextColor(color);
        }

        // Display selected page
        if (index == 0) {

            dashboardScroll.setVisibility(View.VISIBLE);

            dashboardPlaceholder.setVisibility(View.GONE);

            dashboardScroll.scrollTo(0, 0);

        } else {

            dashboardScroll.setVisibility(View.GONE);

            dashboardPlaceholder.setVisibility(View.VISIBLE);

            dashboardPlaceholderTitle.setText(
                    tabNames[index]
            );
        }
    }

    private void setupDashboardActions() {

        View notification =
                findViewById(R.id.dashboardBell);

        View analytics =
                findViewById(R.id.dashboardAnalytics);

        View reminder =
                findViewById(R.id.dashboardReminder);

        notification.setOnClickListener(view ->
                Toast.makeText(
                        this,
                        "Notifications",
                        Toast.LENGTH_SHORT
                ).show()
        );

        analytics.setOnClickListener(view ->
                Toast.makeText(
                        this,
                        "Plant analytics",
                        Toast.LENGTH_SHORT
                ).show()
        );

        reminder.setOnClickListener(view ->
                Toast.makeText(
                        this,
                        "Watering reminder",
                        Toast.LENGTH_SHORT
                ).show()
        );
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putInt("selectedTab", selectedTab);

        super.onSaveInstanceState(outState);
    }
}
