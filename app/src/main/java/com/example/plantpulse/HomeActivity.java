package com.example.plantpulse;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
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

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.content.SharedPreferences;
import androidx.appcompat.widget.SwitchCompat;

import android.net.Uri;
import android.widget.RadioGroup;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.view.WindowManager;

import android.graphics.drawable.ColorDrawable;
import android.app.Dialog;
import android.widget.Button;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.InputStream;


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
    private View dashboardSettings;

    private SwitchCompat notificationSwitch;

    private TextView settingsUnitsValue;

    private SharedPreferences settingsPreferences;

    private String temperatureUnit = "°C";
    private Uri selectedPlantImageUri;

    private ImageView addPlantImage;

    private View addPlantPhotoPlaceholder;

    private Uri selectedPostImageUri;

    private ImageView postImagePreview;

    private LinearLayout postImagePlaceholder;

    private TextView btnRemovePostImage;
    private ImageView selectedProfileImage;
    private ImageView profileImageView;
    private ImageView dashboardProfileImageView;
    private SharedPreferences profilePrefs;

    private ActivityResultLauncher<String[]> profileImagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.OpenDocument(),
                    uri -> {
                        if (uri == null) return;

                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );

                            profilePrefs.edit()
                                    .putString("profileImageUri", uri.toString())
                                    .apply();

                            if (profileImageView != null) {
                                displayProfileImage(profileImageView, uri);
                            }

                            if (dashboardProfileImageView != null) {
                                displayProfileImage(dashboardProfileImageView, uri);
                            }

                            Toast.makeText(
                                    HomeActivity.this,
                                    "Profile photo updated!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } catch (Exception e) {
                            e.printStackTrace();

                            Toast.makeText(
                                    HomeActivity.this,
                                    "Unable to load profile photo",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );
    private ImageView currentProfileImageView;
    private FirebasePlantRepository plantRepository;
    private String currentUserId;
    private List<Plant> plantList = new ArrayList<>();
    private RecyclerView dashboardPlantsRecyclerView;

    private DashboardPlantAdapter dashboardPlantAdapter;

    private List<Plant> dashboardPlantList = new ArrayList<>();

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

        // Initialize Firebase repository first
        plantRepository = new FirebasePlantRepository();

        // Get logged-in user
        FirebaseUser firebaseUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (firebaseUser != null) {
            currentUserId = firebaseUser.getUid();
        } else {
            currentUserId = null;
        }

        // Update greeting
        updateGreeting();

        dashboardProfileImageView =
                findViewById(R.id.dashboardProfileImage);

        profilePrefs = getSharedPreferences(
                "PlantPulseUser",
                MODE_PRIVATE
        );

        loadProfileImage(dashboardProfileImageView);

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

        dashboardSettings =
                findViewById(R.id.dashboardSettings);

        setupSettings();

        // Dashboard plants RecyclerView
        dashboardPlantsRecyclerView =
                findViewById(R.id.dashboardPlantsRecyclerView);

        if (dashboardPlantsRecyclerView != null) {

            dashboardPlantsRecyclerView.setLayoutManager(
                    new GridLayoutManager(this, 2)
            );

            dashboardPlantAdapter =
                    new DashboardPlantAdapter(dashboardPlantList);

            dashboardPlantsRecyclerView.setAdapter(
                    dashboardPlantAdapter
            );

            dashboardPlantsRecyclerView.setNestedScrollingEnabled(false);

            // Load plants only after adapter initialization
            loadDashboardPlants();
        }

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

    private void displayProfileImage(ImageView imageView, Uri imageUri) {

        if (imageView == null || imageUri == null) {
            return;
        }

        try {
            // First read image dimensions without loading the full bitmap
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;

            try (InputStream inputStream =
                         getContentResolver().openInputStream(imageUri)) {

                BitmapFactory.decodeStream(inputStream, null, options);
            }

            // Resize large images before loading them
            int maxSize = 512;

            int imageWidth = options.outWidth;
            int imageHeight = options.outHeight;

            if (imageWidth <= 0 || imageHeight <= 0) {
                imageView.setImageResource(R.drawable.profile_placeholder);
                return;
            }

            int sampleSize = 1;

            while (imageWidth / sampleSize > maxSize ||
                    imageHeight / sampleSize > maxSize) {

                sampleSize *= 2;
            }

            // Load the smaller bitmap
            options.inJustDecodeBounds = false;
            options.inSampleSize = sampleSize;
            options.inPreferredConfig = Bitmap.Config.RGB_565;

            Bitmap bitmap;

            try (InputStream inputStream =
                         getContentResolver().openInputStream(imageUri)) {

                bitmap = BitmapFactory.decodeStream(
                        inputStream,
                        null,
                        options
                );
            }

            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
            } else {
                imageView.setImageResource(R.drawable.profile_placeholder);
            }

        } catch (Exception e) {
            e.printStackTrace();
            imageView.setImageResource(R.drawable.profile_placeholder);
        }
    }

    private void loadProfileImage(ImageView imageView) {

        if (imageView == null || profilePrefs == null) {
            return;
        }

        String imageUri = profilePrefs.getString(
                "profileImageUri",
                null
        );

        if (imageUri != null && !imageUri.isEmpty()) {

            displayProfileImage(
                    imageView,
                    Uri.parse(imageUri)
            );

        } else {
            imageView.setImageResource(
                    R.drawable.profile_placeholder
            );
        }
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

        // Update bottom navigation colors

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

        dashboardSettings.setVisibility(View.GONE);

        // Show selected page

        switch (index) {

            case 0:
                dashboardScroll.setVisibility(View.VISIBLE);
                break;

            case 1:
                dashboardHistory.setVisibility(View.VISIBLE);
                break;

            case 2:
                dashboardPlants.setVisibility(View.VISIBLE);
                break;

            case 3:
                dashboardCommunity.setVisibility(View.VISIBLE);
                break;

            case 4:
                dashboardSettings.setVisibility(View.VISIBLE);
                break;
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

    private void updateGreeting() {

        // Get logged-in user's name
        SharedPreferences prefs = getSharedPreferences(
                "PlantPulseUser",
                MODE_PRIVATE
        );

        String userName = prefs.getString("name", "User");

        // Get current hour
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        // Set greeting according to time
        String greeting;

        if (hour >= 5 && hour < 12) {
            greeting = "Good Morning";
        }
        else if (hour >= 12 && hour < 17) {
            greeting = "Good Afternoon";
        }
        else if (hour >= 17 && hour < 21) {
            greeting = "Good Evening";
        }
        else {
            greeting = "Good Night";
        }

        // Connect TextViews
        TextView tvGreetingName = findViewById(R.id.tvGreetingName);
        TextView tvPlantMessage = findViewById(R.id.tvPlantMessage);

        // Display greeting and username
        tvGreetingName.setText(greeting + ", " + userName);

        tvPlantMessage.setText("Your plants look good today!");
    }

    private void loadDashboardPlants() {

        if (currentUserId == null || currentUserId.isEmpty()) {

            return;
        }

        if (plantRepository == null ||
                dashboardPlantAdapter == null) {

            return;
        }

        plantRepository.getPlants(
                currentUserId,

                plants -> {

                    dashboardPlantList.clear();

                    dashboardPlantList.addAll(plants);

                    dashboardPlantAdapter.notifyDataSetChanged();

                    // Show empty state or hide it if you have one
                    if (dashboardPlantsRecyclerView != null) {
                        dashboardPlantsRecyclerView.setVisibility(
                                plants.isEmpty() ? View.GONE : View.VISIBLE
                        );
                    }
                },

                error -> {

                    Toast.makeText(
                            HomeActivity.this,
                            "Failed to load dashboard plants: "
                                    + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                }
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

        // Initialize adapter with an empty list
        plantAdapter = new PlantAdapter(
                this,
                allPlants,
                this::filterPlants,
                this::onPlantDeleted
        );

        plantsRecyclerView.setAdapter(plantAdapter);

        // Load plants from Firebase
        loadPlantsFromFirebase();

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

        // Add Plant button
        findViewById(R.id.btnAddPlant)
                .setOnClickListener(v ->
                        showAddPlantDialog());

        // Search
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

        // Filter
        findViewById(R.id.plantFilter)
                .setOnClickListener(v ->
                        showPlantFilterDialog());

        selectPlantCategory("All");
    }

    private void loadPlantsFromFirebase() {

        if (currentUserId == null) {

            Toast.makeText(
                    this,
                    "Please log in to view your plants",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        plantRepository.getPlants(
                currentUserId,

                plants -> {

                    allPlants.clear();

                    allPlants.addAll(plants);

                    filterPlants();
                },

                error -> {

                    Toast.makeText(
                            this,
                            "Failed to load plants: "
                                    + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                }
        );
    }

    private void onPlantDeleted(Plant plant) {

        allPlants.remove(plant);

        filterPlants();

        Toast.makeText(
                this,
                "Plant deleted successfully!",
                Toast.LENGTH_SHORT
        ).show();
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

        // Comments for first community post

        allCommunityPosts.get(0).localComments.add(
                new CommunityComment(
                        "Noah Perera",
                        "NP",
                        "Your Calathea looks amazing! 🌱",
                        "1 hour ago"
                )
        );

        allCommunityPosts.get(0).localComments.add(
                new CommunityComment(
                        "Sarah Silva",
                        "SS",
                        "How often do you water this plant?",
                        "45 minutes ago"
                )
        );

        allCommunityPosts.get(0).localComments.add(
                new CommunityComment(
                        "Maya Fernando",
                        "MF",
                        "I water it when the top layer of soil feels dry.",
                        "20 minutes ago"
                )
        );

        // Comments for second community post

        allCommunityPosts.get(1).localComments.add(
                new CommunityComment(
                        "Maya Fernando",
                        "MF",
                        "Check the soil moisture before watering.",
                        "2 hours ago"
                )
        );

        allCommunityPosts.get(1).localComments.add(
                new CommunityComment(
                        "Sarah Silva",
                        "SS",
                        "Make sure the pot has good drainage.",
                        "1 hour ago"
                )
        );

        // Synchronize comment counts

        for (CommunityPost post : allCommunityPosts) {

            post.comments = post.localComments.size();
        }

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

        selectedPostImageUri = null;

        // Inflate XML layout

        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_create_post,
                null
        );

        // Initialize views

        EditText input = dialogView.findViewById(
                R.id.inputPostDescription
        );

        postImagePreview = dialogView.findViewById(
                R.id.postImagePreview
        );

        postImagePlaceholder = dialogView.findViewById(
                R.id.postImagePlaceholder
        );

        btnRemovePostImage = dialogView.findViewById(
                R.id.btnRemovePostImage
        );

        View imageContainer = dialogView.findViewById(
                R.id.postImageContainer
        );

        View btnPublish = dialogView.findViewById(
                R.id.btnPublishPost
        );

        View btnCancel = dialogView.findViewById(
                R.id.btnCancelPost
        );

        View btnClose = dialogView.findViewById(
                R.id.btnClosePost
        );

        // Create custom dialog

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setView(dialogView)
                        .create();

        // Open image picker

        imageContainer.setOnClickListener(v -> {

            postImagePicker.launch(
                    new String[]{"image/*"}
            );

        });

        // Remove selected photo

        btnRemovePostImage.setOnClickListener(v -> {

            selectedPostImageUri = null;

            postImagePreview.setImageDrawable(null);

            postImagePreview.setVisibility(View.GONE);

            postImagePlaceholder.setVisibility(View.VISIBLE);

            btnRemovePostImage.setVisibility(View.GONE);

        });

        // Close dialog

        btnClose.setOnClickListener(v ->
                dialog.dismiss()
        );

        btnCancel.setOnClickListener(v ->
                dialog.dismiss()
        );

        // Publish post

        btnPublish.setOnClickListener(v -> {

            String description = input.getText()
                    .toString().trim();

            // Validate input

            if (description.isEmpty()
                    && selectedPostImageUri == null) {

                input.setError(
                        "Write something or add a photo"
                );

                return;
            }

            // Create new post using existing constructor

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

            // Attach selected image

            if (selectedPostImageUri != null) {

                newPost.setImageUri(
                        selectedPostImageUri.toString()
                );

            }

            // Add post to community list

            allCommunityPosts.add(0, newPost);

            // Refresh My Posts tab

            selectCommunityTab(true);

            communityRecyclerView.scrollToPosition(0);

            dialog.dismiss();

            Toast.makeText(
                    this,
                    "Post published successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        });

        // Clear references after closing

        dialog.setOnDismissListener(d -> {

            selectedPostImageUri = null;

            postImagePreview = null;

            postImagePlaceholder = null;

            btnRemovePostImage = null;

        });

        // Show dialog

        dialog.show();

        // Customize dialog window

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );

            dialog.getWindow().setLayout(
                    (int) (
                            getResources()
                                    .getDisplayMetrics()
                                    .widthPixels * 0.92
                    ),
                    WindowManager.LayoutParams.WRAP_CONTENT
            );

            dialog.getWindow().setSoftInputMode(
                    WindowManager.LayoutParams
                            .SOFT_INPUT_ADJUST_RESIZE
                            | WindowManager.LayoutParams
                            .SOFT_INPUT_STATE_ALWAYS_HIDDEN
            );
        }
    }

    private int postDp(float value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private void setupSettings() {

        // Local settings storage

        settingsPreferences = getSharedPreferences(
                "PlantPulseSettings",
                MODE_PRIVATE
        );

        notificationSwitch = findViewById(
                R.id.settingsNotificationSwitch
        );

        settingsUnitsValue = findViewById(
                R.id.settingsUnitsValue
        );

        // Load saved notification preference

        boolean notificationsEnabled =
                settingsPreferences.getBoolean(
                        "notifications_enabled",
                        true
                );

        notificationSwitch.setChecked(
                notificationsEnabled
        );

        // Load saved temperature unit

        temperatureUnit =
                settingsPreferences.getString(
                        "temperature_unit",
                        "°C"
                );

        updateSettingsUnits();

        // Notification switch

        notificationSwitch.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settingsPreferences.edit()
                            .putBoolean(
                                    "notifications_enabled",
                                    isChecked
                            )
                            .apply();

                    Toast.makeText(
                            this,
                            isChecked
                                    ? "Notification preference enabled"
                                    : "Notification preference disabled",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );

        // Account

        findViewById(R.id.settingsAccount)
                .setOnClickListener(v ->
                        showProfileDialog());

        // My Devices

        findViewById(R.id.settingsDevices)
                .setOnClickListener(v ->
                        showDevicesDialog());

        // Units

        findViewById(R.id.settingsUnits)
                .setOnClickListener(v ->
                        showUnitsDialog());

        // Data and Sync

        findViewById(R.id.settingsSync)
                .setOnClickListener(v ->
                        showSyncDialog());

        // Help and Feedback

        findViewById(R.id.settingsHelp)
                .setOnClickListener(v ->
                        showHelpDialog());

        // About

        findViewById(R.id.settingsAbout)
                .setOnClickListener(v ->
                        showAboutDialog());

        // Log Out

        findViewById(R.id.settingsLogout)
                .setOnClickListener(v ->
                        showLogoutDialog());
    }

    private void showProfileDialog() {

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_edit_account);
        dialog.setCancelable(true);

        // Firebase
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this,
                    "Please log in first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = currentUser.getUid();

        // SharedPreferences
        SharedPreferences prefs = getSharedPreferences(
                "PlantPulseUser", MODE_PRIVATE);

        // Profile views
        TextView tvName = dialog.findViewById(R.id.tvProfileName);
        TextView tvHeaderEmail = dialog.findViewById(R.id.tvProfileEmail);

        // Profile image
        profileImageView = dialog.findViewById(R.id.imgProfile);

        ImageView btnEditProfilePhoto =
                dialog.findViewById(R.id.btnEditProfilePhoto);

        // Load previously saved image
        loadProfileImage(profileImageView);

        // Open gallery
        if (btnEditProfilePhoto != null) {
            btnEditProfilePhoto.setOnClickListener(v ->
                    profileImagePicker.launch(new String[]{"image/*"})
            );
        }

        TextView tvFullName = dialog.findViewById(R.id.tvFullName);
        TextView tvEmail = dialog.findViewById(R.id.tvEmail);
        TextView tvPhone = dialog.findViewById(R.id.tvPhone);
        TextView tvLocation = dialog.findViewById(R.id.tvLocation);

        // Initial loading values
        tvName.setText("Loading...");
        tvHeaderEmail.setText(currentUser.getEmail());
        tvFullName.setText("Loading...");
        tvEmail.setText(currentUser.getEmail());
        tvPhone.setText("Not added");
        tvLocation.setText("Not added");

        // Load logged-in user's Firestore profile
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        String name = document.getString("fullName");
                        String email = document.getString("email");
                        String phone = document.getString("phone");
                        String location = document.getString("location");

                        if (name == null || name.isEmpty()) {
                            name = "Your Name";
                        }

                        if (email == null || email.isEmpty()) {
                            email = currentUser.getEmail();
                        }

                        if (phone == null || phone.isEmpty()) {
                            phone = "Not added";
                        }

                        if (location == null || location.isEmpty()) {
                            location = "Not added";
                        }

                        // Display details
                        tvName.setText(name);
                        tvHeaderEmail.setText(email);

                        tvFullName.setText(name);
                        tvEmail.setText(email);
                        tvPhone.setText(phone);
                        tvLocation.setText(location);

                        // Synchronize local cache
                        prefs.edit()
                                .putString("name", name)
                                .putString("email", email)
                                .putString("phone", phone)
                                .putString("location", location)
                                .apply();

                    } else {
                        tvName.setText("Your Name");
                        tvFullName.setText("Your Name");

                        Toast.makeText(this,
                                "Profile document not found",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            "Profile loading failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });

        // --------------------------------
        // EDIT FULL NAME
        // --------------------------------

        dialog.findViewById(R.id.btnEditName)
                .setOnClickListener(v -> {

                    showEditValueDialog(
                            "Edit Full Name",
                            tvFullName.getText().toString(),
                            "Enter your full name",
                            "fullName",
                            tvFullName,
                            tvName,
                            prefs,
                            InputType.TYPE_CLASS_TEXT |
                                    InputType.TYPE_TEXT_FLAG_CAP_WORDS
                    );
                });

        // --------------------------------
        // EDIT EMAIL
        // --------------------------------

        dialog.findViewById(R.id.btnEditEmail)
                .setOnClickListener(v -> {

                    showEditValueDialog(
                            "Edit Email Address",
                            tvEmail.getText().toString(),
                            "Enter your email",
                            "email",
                            tvEmail,
                            tvHeaderEmail,
                            prefs,
                            InputType.TYPE_CLASS_TEXT |
                                    InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                    );
                });

        // --------------------------------
        // EDIT PHONE
        // --------------------------------

        dialog.findViewById(R.id.btnEditPhone)
                .setOnClickListener(v -> {

                    showEditValueDialog(
                            "Edit Phone Number",
                            tvPhone.getText().toString(),
                            "Enter your phone number",
                            "phone",
                            tvPhone,
                            null,
                            prefs,
                            InputType.TYPE_CLASS_PHONE
                    );
                });

        // --------------------------------
        // EDIT LOCATION
        // --------------------------------

        dialog.findViewById(R.id.btnEditLocation)
                .setOnClickListener(v -> {

                    showEditValueDialog(
                            "Edit Location",
                            tvLocation.getText().toString(),
                            "Enter your location",
                            "location",
                            tvLocation,
                            null,
                            prefs,
                            InputType.TYPE_CLASS_TEXT |
                                    InputType.TYPE_TEXT_FLAG_CAP_WORDS
                    );
                });

        // --------------------------------
        // CHANGE PASSWORD
        // --------------------------------

        dialog.findViewById(R.id.btnChangePassword)
                .setOnClickListener(v -> {

                    String email = currentUser.getEmail();

                    if (email != null) {
                        showChangePasswordDialog(email);
                    }
                });

        // --------------------------------
        // FORGOT PASSWORD
        // --------------------------------

        dialog.findViewById(R.id.btnForgotPassword)
                .setOnClickListener(v -> {

                    String email = currentUser.getEmail();

                    if (email != null) {
                        sendPasswordReset(email);
                    }
                });

        // --------------------------------
        // CLOSE PROFILE
        // --------------------------------

        dialog.findViewById(R.id.btnCloseProfile)
                .setOnClickListener(v -> {

                    profileImageView = null;

                    dialog.dismiss();
                });



        // Show dialog
        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent);

            dialog.getWindow().setLayout(
                    (int) (getResources()
                            .getDisplayMetrics().widthPixels * 0.92),
                    WindowManager.LayoutParams.WRAP_CONTENT
            );
        }
    }

    private void showEditValueDialog(
            String title,
            String currentValue,
            String hint,
            String fieldKey,
            TextView targetView,
            TextView headerView,
            SharedPreferences prefs,
            int inputType) {

        EditText input = new EditText(this);

        input.setInputType(inputType);
        input.setSingleLine(true);
        input.setHint(hint);
        input.setText(currentValue);

        // Put cursor at the end
        input.setSelection(input.getText().length());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String newValue = input.getText()
                                .toString().trim();

                        // Validate empty input
                        if (newValue.isEmpty()) {
                            input.setError("This field cannot be empty");
                            return;
                        }

                        // Validate email
                        if (fieldKey.equals("email") &&
                                !Patterns.EMAIL_ADDRESS.matcher(newValue).matches()) {

                            input.setError("Enter a valid email address");
                            return;
                        }

                        // Get current Firebase user
                        FirebaseUser user = FirebaseAuth.getInstance()
                                .getCurrentUser();

                        if (user == null) {
                            Toast.makeText(this,
                                    "Please log in again",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String uid = user.getUid();

                        FirebaseFirestore db =
                                FirebaseFirestore.getInstance();

                        // Update Firestore
                        db.collection("users")
                                .document(uid)
                                .update(fieldKey, newValue)
                                .addOnSuccessListener(unused -> {

                                    // Update visible profile details
                                    targetView.setText(newValue);

                                    if (headerView != null) {
                                        headerView.setText(newValue);
                                    }

                                    // Keep local preferences synchronized
                                    prefs.edit()
                                            .putString(fieldKey, newValue)
                                            .apply();

                                    Toast.makeText(this,
                                            "Profile updated successfully",
                                            Toast.LENGTH_SHORT).show();

                                    dialog.dismiss();
                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(this,
                                            "Update failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });
                    });
        });

        dialog.show();
    }

    private void showChangePasswordDialog(String email) {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null || email == null || email.isEmpty()) {
            Toast.makeText(this,
                    "Please log in again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Create input fields
        EditText currentPassword = new EditText(this);
        currentPassword.setHint("Current password");
        currentPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText newPassword = new EditText(this);
        newPassword.setHint("New password");
        newPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText confirmPassword = new EditText(this);
        confirmPassword.setHint("Confirm new password");
        confirmPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD);

        // Layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 * getResources()
                .getDisplayMetrics().density);

        layout.setPadding(padding, padding, padding, 0);

        layout.addView(currentPassword);
        layout.addView(newPassword);

        layout.addView(confirmPassword);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Change Password")
                .setMessage("Enter your current password and choose a new one.")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Update Password", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String oldPass = currentPassword.getText()
                                .toString();

                        String newPass = newPassword.getText()
                                .toString();

                        String confirmPass = confirmPassword.getText()
                                .toString();

                        // Validate current password
                        if (oldPass.isEmpty()) {
                            currentPassword.setError(
                                    "Enter your current password");
                            currentPassword.requestFocus();
                            return;
                        }

                        // Validate new password
                        if (newPass.length() < 6) {
                            newPassword.setError(
                                    "Password must contain at least 6 characters");
                            newPassword.requestFocus();
                            return;
                        }

                        // Validate confirmation
                        if (!newPass.equals(confirmPass)) {
                            confirmPassword.setError(
                                    "Passwords do not match");
                            confirmPassword.requestFocus();
                            return;
                        }

                        if (oldPass.equals(newPass)) {
                            newPassword.setError(
                                    "Choose a different password");
                            newPassword.requestFocus();
                            return;
                        }

                        // Re-authenticate user
                        AuthCredential credential =
                                EmailAuthProvider.getCredential(
                                        email, oldPass);

                        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                .setEnabled(false);

                        user.reauthenticate(credential)
                                .addOnSuccessListener(unused -> {

                                    // Update Firebase password
                                    user.updatePassword(newPass)
                                            .addOnSuccessListener(task -> {

                                                Toast.makeText(this,
                                                        "Password updated successfully",
                                                        Toast.LENGTH_LONG).show();

                                                dialog.dismiss();
                                            })
                                            .addOnFailureListener(e -> {

                                                dialog.getButton(
                                                                AlertDialog.BUTTON_POSITIVE)
                                                        .setEnabled(true);

                                                Toast.makeText(this,
                                                        "Password update failed: "
                                                                + e.getMessage(),
                                                        Toast.LENGTH_LONG).show();
                                            });
                                })
                                .addOnFailureListener(e -> {

                                    dialog.getButton(
                                                    AlertDialog.BUTTON_POSITIVE)
                                            .setEnabled(true);

                                    currentPassword.setError(
                                            "Current password is incorrect");

                                    currentPassword.requestFocus();
                                });
                    });
        });

        dialog.show();
    }

    private void sendPasswordReset(String email) {

        if (email == null || email.isEmpty() ||
                email.equals("your@email.com")) {

            Toast.makeText(
                    this,
                    "Please add a valid email address",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // TODO: Connect Firebase Auth or your backend
        // to send a password reset email.

        Toast.makeText(
                this,
                "Password reset service is not configured yet",
                Toast.LENGTH_LONG
        ).show();
    }

    private void showDevicesDialog() {

        Dialog dialog = new Dialog(this);

        dialog.setContentView(R.layout.dialog_my_devices);
        dialog.setCancelable(true);

        EditText etDeviceId = dialog.findViewById(R.id.etDeviceId);

        Button btnAddDevice = dialog.findViewById(R.id.btnAddDevice);
        Button btnClose = dialog.findViewById(R.id.btnCloseDevices);

        LinearLayout btnBluetooth = dialog.findViewById(R.id.btnBluetoothScan);
        LinearLayout btnWifi = dialog.findViewById(R.id.btnWifiConnect);

        // Bluetooth connection
        btnBluetooth.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "Bluetooth device scanning will start here",
                    Toast.LENGTH_SHORT
            ).show();

            // TODO: Implement ESP32 BLE scanning
        });

        // Wi-Fi connection
        btnWifi.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "Wi-Fi device setup will start here",
                    Toast.LENGTH_SHORT
            ).show();

            // TODO: Implement ESP32 Wi-Fi setup
        });

        // Add using Device ID
        btnAddDevice.setOnClickListener(v -> {

            String deviceId = etDeviceId.getText().toString().trim();

            if (deviceId.isEmpty()) {

                etDeviceId.setError("Enter Device ID");
                return;
            }

            Toast.makeText(
                    this,
                    "Device ID: " + deviceId,
                    Toast.LENGTH_SHORT
            ).show();

            // TODO: Verify Device ID and register device

        });

        // Close
        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.92),
                    WindowManager.LayoutParams.WRAP_CONTENT
            );

        }
    }

    private void showUnitsDialog() {

        String[] units = {
                "Celsius (°C)",
                "Fahrenheit (°F)"
        };

        int selected =
                temperatureUnit.equals("°C") ? 0 : 1;

        new AlertDialog.Builder(this)

                .setTitle("Temperature Unit")

                .setSingleChoiceItems(
                        units,
                        selected,
                        (dialog, which) -> {

                            temperatureUnit =
                                    which == 0 ? "°C" : "°F";

                            settingsPreferences.edit()
                                    .putString(
                                            "temperature_unit",
                                            temperatureUnit
                                    )
                                    .apply();

                            updateSettingsUnits();

                            dialog.dismiss();
                        }
                )

                .setNegativeButton("Cancel", null)

                .show();
    }

    private void updateSettingsUnits() {

        settingsUnitsValue.setText(
                temperatureUnit + ", % (RH)"
        );
    }

    private String formatTemperature(double celsius) {

        String unit = settingsPreferences.getString(
                "temperature_unit",
                "°C"
        );

        double temperature = celsius;

        if (unit.equals("°F")) {

            temperature = (celsius * 9.0 / 5.0) + 32;
        }

        return String.format(
                java.util.Locale.getDefault(),
                "%.1f%s",
                temperature,
                unit
        );
    }

    private void showSyncDialog() {

        AlertDialog syncDialog = new AlertDialog.Builder(this)
                .setTitle("Data & Sync")
                .setMessage(
                        "Synchronize your plant data with Firebase Cloud.\n\n" +
                                "Press Sync Now to retrieve the latest plant data."
                )
                .setPositiveButton("Sync Now", null)
                .setNegativeButton("Close", null)
                .create();

        syncDialog.show();

        syncDialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setTextColor(Color.parseColor("#199600"));

        syncDialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener(v -> {

            if (currentUserId == null || currentUserId.isEmpty()) {

                Toast.makeText(
                        this,
                        "Please log in to synchronize data.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Show loading dialog
            AlertDialog loadingDialog =
                    new AlertDialog.Builder(this)
                            .setTitle("Synchronizing...")
                            .setMessage("Retrieving your plant data from Firebase...")
                            .setCancelable(false)
                            .create();

            loadingDialog.show();

            // Get plants from Firebase
            plantRepository.getPlants(
                    currentUserId,

                    // Success callback
                    plants -> {

                        allPlants.clear();
                        allPlants.addAll(plants);

                        // Refresh Plants page
                        filterPlants();

                        // Refresh Dashboard page
                        dashboardPlantList.clear();
                        dashboardPlantList.addAll(plants);

                        if (dashboardPlantAdapter != null) {
                            dashboardPlantAdapter.notifyDataSetChanged();
                        }

                        loadingDialog.dismiss();
                        syncDialog.dismiss();

                        Toast.makeText(
                                HomeActivity.this,
                                "Synchronization completed successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                    },

                    // Error callback
                    error -> {

                        loadingDialog.dismiss();

                        Toast.makeText(
                                HomeActivity.this,
                                "Sync failed: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
            );
        });
    }

    private void showHelpDialog() {

        String[] options = {
                "How to connect a device",
                "How to monitor plants",
                "Frequently Asked Questions",
                "Send Feedback"
        };

        new AlertDialog.Builder(this)

                .setTitle("Help & Feedback")

                .setItems(options, (dialog, which) -> {

                    String message;

                    switch (which) {

                        case 0:
                            message = "Open My Devices to manage "
                                    + "your PlantPulse sensors.";
                            break;

                        case 1:
                            message = "Open the Home and History tabs "
                                    + "to view plant sensor readings.";
                            break;

                        case 2:
                            message = "PlantPulse helps you monitor "
                                    + "your plant's environmental conditions.";
                            break;

                        default:
                            message = "Feedback submission is "
                                    + "not configured yet.";
                            break;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle(options[which])
                            .setMessage(message)
                            .setPositiveButton("OK", null)
                            .show();
                })

                .setNegativeButton("Close", null)

                .show();
    }

    private void showAboutDialog() {

        new AlertDialog.Builder(this)

                .setTitle("About PlantPulse")

                .setIcon(R.drawable.plantpulse_logo)

                .setMessage(
                        "PlantPulse v1.0.0\n\n"
                                + "Smart IoT Plant Monitoring System\n\n"
                                + "Discover a smarter way to care for "
                                + "your plants using real-time "
                                + "environmental monitoring.\n\n"
                                + "© 2026 PlantPulse"
                )

                .setPositiveButton("Close", null)

                .show();
    }

    private void showLogoutDialog() {

        AlertDialog dialog =
                new AlertDialog.Builder(this)

                        .setTitle("Log Out")

                        .setMessage(
                                "Are you sure you want to log out?"
                        )

                        .setNegativeButton("Cancel", null)

                        .setPositiveButton(
                                "Log Out",
                                (d, which) -> {

                                    FirebaseAuth.getInstance().signOut();

                                    Intent intent = new Intent(
                                            HomeActivity.this,
                                            LoginActivity.class
                                    );

                                    intent.setFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    );

                                    startActivity(intent);

                                    finish();
                                }
                        )

                        .create();

        dialog.show();

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setTextColor(Color.parseColor("#E60000"));
    }

    private final ActivityResultLauncher<String[]>
            plantImagePicker = registerForActivityResult(

            new ActivityResultContracts.OpenDocument(),

            uri -> {

                if (uri != null) {

                    selectedPlantImageUri = uri;

                    try {
                        getContentResolver()
                                .takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }

                    if (addPlantImage != null) {

                        addPlantImage.setImageURI(uri);

                        addPlantImage.setVisibility(
                                View.VISIBLE
                        );
                    }

                    if (addPlantPhotoPlaceholder != null) {

                        addPlantPhotoPlaceholder.setVisibility(
                                View.GONE
                        );
                    }
                }
            }
    );


    private void showAddPlantDialog() {

        selectedPlantImageUri = null;

        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_add_plant,
                null
        );

        EditText plantName = dialogView.findViewById(
                R.id.inputPlantName
        );

        EditText plantLocation = dialogView.findViewById(
                R.id.inputPlantLocation
        );

        Spinner speciesSpinner = dialogView.findViewById(
                R.id.spinnerPlantSpecies
        );

        Spinner deviceSpinner = dialogView.findViewById(
                R.id.spinnerPlantDevice
        );

        RadioGroup plantType = dialogView.findViewById(
                R.id.radioPlantType
        );

        addPlantImage = dialogView.findViewById(
                R.id.addPlantImage
        );

        addPlantPhotoPlaceholder = dialogView.findViewById(
                R.id.addPlantPhotoPlaceholder
        );

        Switch lowCareSwitch = dialogView.findViewById(
                R.id.switchLowCare
        );

        // Plant species options
        String[] species = {
                "Money Plant",
                "Calathea",
                "Aglaonema",
                "Snake Plant",
                "Aloe Vera",
                "Peace Lily",
                "Monstera",
                "Other"
        };

        ArrayAdapter<String> speciesAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        species
                );

        speciesAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        speciesSpinner.setAdapter(speciesAdapter);

        // Monitoring device options
        String[] devices = {
                "No device connected"
        };

        ArrayAdapter<String> deviceAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        devices
                );

        deviceAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        deviceSpinner.setAdapter(deviceAdapter);

        // Select plant photo
        dialogView.findViewById(
                R.id.addPlantPhotoContainer
        ).setOnClickListener(v -> {

            plantImagePicker.launch(
                    new String[]{"image/*"}
            );
        });

        // Create dialog
        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Add New Plant")
                        .setView(dialogView)
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Save Plant", null)
                        .create();

        dialog.setOnDismissListener(d -> {
            addPlantImage = null;
            addPlantPhotoPlaceholder = null;
            selectedPlantImageUri = null;
        });

        dialog.show();

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setTextColor(
                Color.parseColor("#199600")
        );

        // Save plant to Firebase
        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener(v -> {

            String name = plantName.getText()
                    .toString().trim();

            String location = plantLocation.getText()
                    .toString().trim();

            String selectedSpecies =
                    speciesSpinner.getSelectedItem().toString();

            String selectedDevice =
                    deviceSpinner.getSelectedItem().toString();

            int selectedTypeId =
                    plantType.getCheckedRadioButtonId();

            String type = selectedTypeId == R.id.radioIndoor
                    ? "Indoor"
                    : "Outdoor";

            boolean lowCare = lowCareSwitch.isChecked();

            // Validate plant name
            if (name.isEmpty()) {

                plantName.setError("Enter plant name");
                plantName.requestFocus();
                return;
            }

            // Validate location
            if (location.isEmpty()) {

                plantLocation.setError("Enter plant location");
                plantLocation.requestFocus();
                return;
            }

            // Check Firebase user
            if (currentUserId == null || currentUserId.isEmpty()) {

                Toast.makeText(
                        HomeActivity.this,
                        "Please log in before adding a plant",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Default plant image
            int imageResource = R.drawable.money_plant;

            // Create Plant object
            Plant newPlant = new Plant(
                    name,
                    type,
                    imageResource,
                    false
            );

            newPlant.setSpecies(selectedSpecies);
            newPlant.setLocation(location);
            newPlant.setLowCare(lowCare);

            // Save selected monitoring device
            newPlant.setDeviceId(
                    selectedDevice.equals("No device connected")
                            ? ""
                            : selectedDevice
            );

            // Save selected image URI
            if (selectedPlantImageUri != null) {

                newPlant.setImageUri(
                        selectedPlantImageUri.toString()
                );
            } else {
                newPlant.setImageUri("");
            }

            // Set Firebase user ID
            newPlant.setUserId(currentUserId);

            // Prevent multiple submissions
            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setEnabled(false);

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setText("Saving...");

            // Add plant to Firestore
            plantRepository.addPlant(
                    newPlant,

                    documentId -> {

                        // Add newly created plant to existing local list
                        allPlants.add(0, newPlant);

                        // Refresh existing plant screen
                        filterPlants();

                        // Refresh dashboard RecyclerView
                        loadDashboardPlants();

                        // Scroll existing plant list to top
                        plantsRecyclerView.scrollToPosition(0);

                        Toast.makeText(
                                HomeActivity.this,
                                "Plant added successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();
                    },

                    error -> {

                        // Allow retry
                        dialog.getButton(
                                AlertDialog.BUTTON_POSITIVE
                        ).setEnabled(true);

                        dialog.getButton(
                                AlertDialog.BUTTON_POSITIVE
                        ).setText("Save Plant");

                        Toast.makeText(
                                HomeActivity.this,
                                "Failed to add plant: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
            );
        });
    }

    private final ActivityResultLauncher<String[]>
            postImagePicker = registerForActivityResult(

            new ActivityResultContracts.OpenDocument(),

            uri -> {

                if (uri == null || postImagePreview == null) {
                    return;
                }

                selectedPostImageUri = uri;

                try {
                    getContentResolver()
                            .takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                } catch (SecurityException e) {
                    e.printStackTrace();
                }

                postImagePreview.setImageURI(uri);

                postImagePreview.setVisibility(View.VISIBLE);

                postImagePlaceholder.setVisibility(View.GONE);

                btnRemovePostImage.setVisibility(View.VISIBLE);
            }
    );

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putInt("selectedTab", selectedTab);

        super.onSaveInstanceState(outState);
    }
}
