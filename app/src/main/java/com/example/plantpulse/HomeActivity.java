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

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private static final int GREEN = 0xFF168E00;
    private static final int INK = 0xFF777777;

    private ScrollView dashboardScroll;
    private LinearLayout dashboardPlaceholder;
    private TextView dashboardPlaceholderTitle;
    private View dashboardHistory;
    private View dashboardPlants;

    private RecyclerView plantsRecyclerView;

    private PlantAdapter plantAdapter;

    private final List<Plant> allPlants =
            new ArrayList<>();

    private String selectedCategory = "All";

    private String plantSearchQuery = "";

    private boolean favoritesOnly = false;

    private int selectedTab = 0;

    private View dashboardCommunity;

    private RecyclerView communityRecyclerView;

    private CommunityAdapter communityAdapter;

    private final List<CommunityPost> allCommunityPosts =
            new ArrayList<>();

    private boolean showingMyPosts = false;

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

        dashboardPlants =
                findViewById(R.id.dashboardPlants);

        setupPlants();

        dashboardCommunity =
                findViewById(R.id.dashboardCommunity);

        setupCommunity();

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

        // Hide all pages

        dashboardScroll.setVisibility(View.GONE);

        dashboardHistory.setVisibility(View.GONE);

        dashboardPlants.setVisibility(View.GONE);

        dashboardCommunity.setVisibility(View.GONE);

        dashboardPlaceholder.setVisibility(View.GONE);

        // Show selected page

        if (index == 0) {

            dashboardScroll.setVisibility(View.VISIBLE);

        } else if (index == 1) {

            dashboardHistory.setVisibility(View.VISIBLE);

        } else if (index == 2) {

            dashboardPlants.setVisibility(View.VISIBLE);

        } else if (index == 3) {

            dashboardCommunity.setVisibility(View.VISIBLE);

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

    private void setupPlants() {

        plantsRecyclerView =
                findViewById(R.id.plantsRecyclerView);

        plantsRecyclerView.setLayoutManager(
                new GridLayoutManager(this, 2)
        );

        plantsRecyclerView.setHasFixedSize(true);
        allPlants.clear();

        // Sample plant data

        allPlants.add(new Plant(
                "Money Plant",
                "Indoor",
                R.drawable.money_plant,
                true
        ));

        allPlants.add(new Plant(
                "Calathea",
                "Indoor",
                R.drawable.calathea_plant,
                false
        ));

        allPlants.add(new Plant(
                "Aglaonema",
                "Indoor",
                R.drawable.aglaonema_plant,
                true
        ));

        allPlants.add(new Plant(
                "Snake Plant",
                "Indoor",
                R.drawable.snake_plant,
                true
        ));

        allPlants.add(new Plant(
                "Aloe Vera",
                "Outdoor",
                R.drawable.aloe_vera,
                true
        ));

        allPlants.add(new Plant(
                "Hibiscus",
                "Outdoor",
                R.drawable.hibiscus_plant,
                false
        ));

        // Set adapter

        plantAdapter = new PlantAdapter(
                this,
                allPlants,
                this::filterPlants
        );

        plantsRecyclerView.setAdapter(plantAdapter);

        // Category buttons

        findViewById(R.id.categoryAll)
                .setOnClickListener(v ->
                        selectPlantCategory("All"));

        findViewById(R.id.categoryIndoor)
                .setOnClickListener(v ->
                        selectPlantCategory("Indoor"));

        findViewById(R.id.categoryOutdoor)
                .setOnClickListener(v ->
                        selectPlantCategory("Outdoor"));

        findViewById(R.id.categoryLowCare)
                .setOnClickListener(v ->
                        selectPlantCategory("Low Care"));

        // Search functionality

        EditText search =
                findViewById(R.id.plantSearch);

        search.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                plantSearchQuery = s.toString();

                filterPlants();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Filter button

        findViewById(R.id.plantFilter)
                .setOnClickListener(v ->
                        showPlantFilterDialog());

        selectPlantCategory("All");
    }

    private void selectPlantCategory(String category) {

        selectedCategory = category;

        int[] categoryIds = {
                R.id.categoryAll,
                R.id.categoryIndoor,
                R.id.categoryOutdoor,
                R.id.categoryLowCare
        };

        String[] categories = {
                "All",
                "Indoor",
                "Outdoor",
                "Low Care"
        };

        for (int i = 0; i < categoryIds.length; i++) {

            TextView button =
                    findViewById(categoryIds[i]);

            boolean active =
                    categories[i].equals(category);

            button.setBackgroundResource(
                    active
                            ? R.drawable.history_selected
                            : R.drawable.history_pill
            );

            button.setTextColor(
                    active ? Color.WHITE : INK
            );
        }

        filterPlants();
    }

    private void filterPlants() {

        List<Plant> filteredPlants =
                new ArrayList<>();

        String query = plantSearchQuery
                .trim()
                .toLowerCase(Locale.ROOT);

        for (Plant plant : allPlants) {

            boolean matchesSearch =
                    plant.getName()
                            .toLowerCase(Locale.ROOT)
                            .contains(query);

            boolean matchesCategory =
                    selectedCategory.equals("All")
                            || plant.getCategory()
                            .equals(selectedCategory)
                            || (
                            selectedCategory.equals("Low Care")
                                    && plant.isLowCare()
                    );

            boolean matchesFavorite =
                    !favoritesOnly || plant.isFavorite();

            if (matchesSearch
                    && matchesCategory
                    && matchesFavorite) {

                filteredPlants.add(plant);
            }
        }

        plantAdapter.updateList(filteredPlants);

        TextView emptyText =
                findViewById(R.id.plantsEmptyText);

        boolean empty = filteredPlants.isEmpty();

        emptyText.setVisibility(
                empty ? View.VISIBLE : View.GONE
        );

        plantsRecyclerView.setVisibility(
                empty ? View.GONE : View.VISIBLE
        );
    }

    private void showPlantFilterDialog() {

        String[] options = {
                "All Plants",
                "Favorite Plants"
        };

        int selected = favoritesOnly ? 1 : 0;

        new AlertDialog.Builder(this)

                .setTitle("Filter Plants")

                .setSingleChoiceItems(
                        options,
                        selected,
                        (dialog, which) -> {

                            favoritesOnly = which == 1;

                            filterPlants();

                            dialog.dismiss();
                        }
                )

                .setNegativeButton("Cancel", null)

                .show();
    }

    private void setupCommunity() {

        communityRecyclerView =
                findViewById(R.id.communityRecyclerView);

        communityRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        allCommunityPosts.clear();

        // Sample community posts

        allCommunityPosts.add(
                new CommunityPost(
                        "Maya Fernando",
                        "MF",
                        "2 hours ago",
                        "My Calathea is growing so well! 🌱\n"
                                + "Here are some tips that helped me...",
                        R.drawable.community_calathea,
                        128,
                        14,
                        false
                )
        );

        allCommunityPosts.add(
                new CommunityPost(
                        "Noah Perera",
                        "NP",
                        "5 hours ago",
                        "How often do you water Aglaonema?\n"
                                + "Any suggestions? 🤔",
                        R.drawable.community_aglaonema,
                        86,
                        7,
                        false
                )
        );

        // Initialize adapter

        communityAdapter = new CommunityAdapter(
                this,
                post -> {

                    allCommunityPosts.remove(post);

                    filterCommunityPosts();
                }
        );

        communityRecyclerView.setAdapter(
                communityAdapter
        );

        // Explore tab

        findViewById(R.id.communityExplore)
                .setOnClickListener(v ->
                        selectCommunityTab(false));

        // My Posts tab

        findViewById(R.id.communityMyPosts)
                .setOnClickListener(v ->
                        selectCommunityTab(true));

        // Create post button

        findViewById(R.id.communityAddPost)
                .setOnClickListener(v ->
                        showCreatePostDialog());

        selectCommunityTab(false);
    }

    private void selectCommunityTab(
            boolean myPosts) {

        showingMyPosts = myPosts;

        TextView explore =
                findViewById(R.id.communityExplore);

        TextView myPostsTab =
                findViewById(R.id.communityMyPosts);

        explore.setBackgroundResource(
                myPosts
                        ? R.drawable.community_unselected
                        : R.drawable.community_selected
        );

        explore.setTextColor(
                myPosts
                        ? Color.parseColor("#65766B")
                        : Color.WHITE
        );

        myPostsTab.setBackgroundResource(
                myPosts
                        ? R.drawable.community_selected
                        : R.drawable.community_unselected
        );

        myPostsTab.setTextColor(
                myPosts
                        ? Color.WHITE
                        : Color.parseColor("#65766B")
        );

        filterCommunityPosts();
    }

    private void filterCommunityPosts() {

        List<CommunityPost> filtered =
                new ArrayList<>();

        for (CommunityPost post : allCommunityPosts) {

            if (!showingMyPosts || post.myPost) {

                filtered.add(post);
            }
        }

        communityAdapter.updateList(filtered);

        View emptyText =
                findViewById(R.id.communityEmptyText);

        boolean empty = filtered.isEmpty();

        emptyText.setVisibility(
                empty ? View.VISIBLE : View.GONE
        );

        communityRecyclerView.setVisibility(
                empty ? View.GONE : View.VISIBLE
        );
    }

    private void showCreatePostDialog() {

        EditText input = new EditText(this);

        input.setHint(
                "Share something about your plants..."
        );

        input.setMinLines(4);

        input.setGravity(
                android.view.Gravity.TOP
        );

        input.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        AlertDialog dialog =
                new AlertDialog.Builder(this)

                        .setTitle("Create Post")

                        .setView(input)

                        .setPositiveButton("Publish", null)

                        .setNegativeButton("Cancel", null)

                        .create();

        dialog.show();

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener(v -> {

            String description = input.getText()
                    .toString().trim();

            if (description.isEmpty()) {

                input.setError("Write something first");

                return;
            }

            CommunityPost newPost =
                    new CommunityPost(
                            "You",
                            "Y",
                            "Just now",
                            description,
                            0,
                            0,
                            0,
                            true
                    );

            allCommunityPosts.add(0, newPost);

            selectCommunityTab(true);

            communityRecyclerView.scrollToPosition(0);

            dialog.dismiss();

            Toast.makeText(
                    this,
                    "Post published",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putInt("selectedTab", selectedTab);

        super.onSaveInstanceState(outState);
    }
}
