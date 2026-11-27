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

import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.view.Gravity;
import android.util.TypedValue;

public class HomeActivity extends AppCompatActivity {

    private static final int GREEN = 0xFF168E00;
    private static final int INK = 0xFF777777;

    private ScrollView dashboardScroll;
    private LinearLayout dashboardPlaceholder;
    private TextView dashboardPlaceholderTitle;
    private View dashboardHistory;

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

        dashboardHistory =
                findViewById(R.id.dashboardHistory);

        setupHistory();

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

        // Update navigation icon and label colors

        for (int i = 0; i < tabNames.length; i++) {

            boolean isSelected = i == index;

            int color = isSelected ? GREEN : INK;

            tabs[i].setSelected(isSelected);

            tabImages[i].setColorFilter(color);

            tabLabels[i].setTextColor(color);
        }

        // Hide all pages first

        dashboardScroll.setVisibility(View.GONE);

        dashboardHistory.setVisibility(View.GONE);

        dashboardPlaceholder.setVisibility(View.GONE);

        // Show the selected page

        if (index == 0) {

            dashboardScroll.setVisibility(View.VISIBLE);

        } else if (index == 1) {

            dashboardHistory.setVisibility(View.VISIBLE);

        } else {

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

    private void setupHistory() {

        Spinner plantSpinner =
                findViewById(R.id.historyPlantSpinner);

        Spinner periodSpinner =
                findViewById(R.id.historyPeriodSpinner);

        String[] plants = {
                "Money Plant",
                "Calathea",
                "Aglaonema"
        };

        String[] periods = {
                "Last 7 Days",
                "Last 14 Days",
                "Last 30 Days"
        };

        ArrayAdapter<String> plantAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        plants
                );

        plantAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        plantSpinner.setAdapter(plantAdapter);

        ArrayAdapter<String> periodAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        periods
                );

        periodAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        periodSpinner.setAdapter(periodAdapter);

        // History sub tabs

        findViewById(R.id.historyOverviewTab)
                .setOnClickListener(v -> showHistorySection(0));

        findViewById(R.id.historySensorTab)
                .setOnClickListener(v -> showHistorySection(1));

        findViewById(R.id.historyEventsTab)
                .setOnClickListener(v -> showHistorySection(2));

        findViewById(R.id.historySeeAll)
                .setOnClickListener(v -> showHistorySection(1));

        // Add recent records

        LinearLayout records =
                findViewById(R.id.historyRecords);

        records.removeAllViews();

        addHistoryRecord(records,
                "Nov 26, 10:00 AM", "60%", "27°C");

        addHistoryRecord(records,
                "Nov 25, 10:00 AM", "56%", "28°C");

        addHistoryRecord(records,
                "Nov 24, 10:00 AM", "62%", "27°C");

        showHistorySection(0);
    }

    private void showHistorySection(int selected) {

        TextView[] historyTabs = {

                findViewById(R.id.historyOverviewTab),

                findViewById(R.id.historySensorTab),

                findViewById(R.id.historyEventsTab)
        };

        for (int i = 0; i < historyTabs.length; i++) {

            boolean active = i == selected;

            historyTabs[i].setBackgroundResource(
                    active
                            ? R.drawable.history_selected
                            : R.drawable.history_pill
            );

            historyTabs[i].setTextColor(
                    active ? Color.WHITE : INK
            );
        }

        View overview =
                findViewById(R.id.historyOverviewContent);

        View otherContent =
                findViewById(R.id.historyOtherContent);

        TextView title =
                findViewById(R.id.historyOtherTitle);

        LinearLayout records =
                findViewById(R.id.historyOtherRecords);

        records.removeAllViews();

        if (selected == 0) {

            overview.setVisibility(View.VISIBLE);

            otherContent.setVisibility(View.GONE);

        } else {

            overview.setVisibility(View.GONE);

            otherContent.setVisibility(View.VISIBLE);

            if (selected == 1) {

                title.setText("Sensor Data");

                addHistoryRecord(records,
                        "Nov 26, 10:00 AM", "60%", "27°C");

                addHistoryRecord(records,
                        "Nov 25, 10:00 AM", "56%", "28°C");

                addHistoryRecord(records,
                        "Nov 24, 10:00 AM", "62%", "27°C");

                addHistoryRecord(records,
                        "Nov 23, 10:00 AM", "52%", "26°C");

                addHistoryRecord(records,
                        "Nov 22, 10:00 AM", "80%", "28°C");

            } else {

                title.setText("Plant Events");

                addHistoryRecord(records,
                        "Nov 26", "Low moisture", "");

                addHistoryRecord(records,
                        "Nov 22", "Watered", "");

                addHistoryRecord(records,
                        "Nov 20", "Plant added", "");
            }
        }
    }

    private void addHistoryRecord(
            LinearLayout container,
            String date,
            String moisture,
            String temperature) {

        if (container.getChildCount() > 0) {

            View divider = new View(this);

            divider.setBackgroundColor(
                    Color.parseColor("#E5E7E5")
            );

            container.addView(
                    divider,
                    new LinearLayout.LayoutParams(
                            -1, historyDp(1)
                    )
            );
        }

        LinearLayout row = new LinearLayout(this);

        row.setOrientation(LinearLayout.HORIZONTAL);

        row.setGravity(Gravity.CENTER_VERTICAL);

        row.setPadding(
                historyDp(12),
                historyDp(12),
                historyDp(12),
                historyDp(12)
        );

        TextView dateText = new TextView(this);

        dateText.setText("▦ " + date);

        dateText.setTextSize(11);

        dateText.setTextColor(INK);

        row.addView(
                dateText,
                new LinearLayout.LayoutParams(0, -2, 2)
        );

        TextView moistureText = new TextView(this);

        moistureText.setText(moisture);

        moistureText.setTextSize(12);

        moistureText.setTextColor(GREEN);

        moistureText.setTypeface(
                null, android.graphics.Typeface.BOLD
        );

        moistureText.setGravity(Gravity.CENTER);

        row.addView(
                moistureText,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        if (!temperature.isEmpty()) {

            TextView tempText = new TextView(this);

            tempText.setText(temperature);

            tempText.setTextSize(12);

            tempText.setTextColor(
                    Color.parseColor("#FF851B")
            );

            tempText.setTypeface(
                    null, android.graphics.Typeface.BOLD
            );

            tempText.setGravity(Gravity.CENTER);

            row.addView(
                    tempText,
                    new LinearLayout.LayoutParams(0, -2, 1)
            );
        }

        TextView arrow = new TextView(this);

        arrow.setText("›");

        arrow.setTextSize(20);

        arrow.setTextColor(INK);

        row.addView(arrow);

        container.addView(
                row,
                new LinearLayout.LayoutParams(-1, -2)
        );

        row.setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Record Details")
                        .setMessage(
                                date + "\n\n" +
                                        moisture + "\n" +
                                        temperature
                        )
                        .setPositiveButton("Close", null)
                        .show()
        );
    }

    private int historyDp(float value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putInt("selectedTab", selectedTab);

        super.onSaveInstanceState(outState);
    }
}
