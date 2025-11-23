package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class CheckoutsActivity extends AppCompatActivity {
    private DBHelper dbHelper;
    private LinearLayout mainContainer;
    private List<String[]> checkedOutUsers;
    private List<String[]> filteredCheckedOutUsers;
    private EditText searchEditText;
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DBHelper(this);
        checkedOutUsers = dbHelper.getCheckedOutUsers();
        filteredCheckedOutUsers = new ArrayList<>(checkedOutUsers);

        // Create main drawer layout
        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));

        // Create main content
        ScrollView scrollView = createMainLayout();
        drawerLayout.addView(scrollView);

        // Create navigation drawer
        navigationDrawer = new LinearLayout(this);
        DrawerLayout.LayoutParams drawerParams = new DrawerLayout.LayoutParams(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 280, getResources().getDisplayMetrics()),
                DrawerLayout.LayoutParams.MATCH_PARENT
        );
        drawerParams.gravity = GravityCompat.START;
        navigationDrawer.setLayoutParams(drawerParams);
        navigationDrawer.setOrientation(LinearLayout.VERTICAL);
        navigationDrawer.setBackgroundColor(Color.WHITE);
        drawerLayout.addView(navigationDrawer);

        setContentView(drawerLayout);

        // Setup ActionBar with hamburger icon
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Check-out Management");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        setupSearchBar();
        showCheckedOutUsers();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (toggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private void setupNavigationDrawer() {
        navigationDrawer.removeAllViews();

        View headerView = createProfileHeader();
        navigationDrawer.addView(headerView);

        addMenuSection("Main");
        addMenuItem("📊", "Dashboard", "dashboard");
        addMenuItem("📅", "Bookings", "bookings");
        addMenuItem("🏨", "Check-in", "checkin");
        addMenuItem("🏨", "Check-out", "checkout");
        addMenuItem("✅", "Availability", "availability");

        addMenuSection("Payments");
        addMenuItem("💰", "Payments", "payments");

        addMenuSection("Manage");
        addMenuItem("👤", "PG Profile", "PG profile");
        addMenuItem("📢", "Notices", "notices");
        addMenuItem("⏰", "Schedule", "schedule");
        addMenuItem("📈", "Reports", "reports");

        addMenuSection("Support");
        addMenuItem("❓", "FAQ", "faq");
        addMenuItem("📞", "Contact Us", "contact");
        addMenuItem("❗", "Issues", "issues");
        addMenuItem("ℹ️", "About", "about");
    }

    private View createProfileHeader() {
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        headerLayout.setOrientation(LinearLayout.VERTICAL);
        headerLayout.setBackgroundColor(Color.parseColor("#D32F2F"));
        headerLayout.setPadding(32, 64, 32, 32);

        ImageView profileImage = new ImageView(this);
        int imageSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 60, getResources().getDisplayMetrics());
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(imageSize, imageSize);
        profileImage.setLayoutParams(imageParams);
        profileImage.setImageResource(R.drawable.avataar_boy);
        headerLayout.addView(profileImage);

        TextView adminName = new TextView(this);
        adminName.setText("Admin");
        adminName.setTextColor(Color.WHITE);
        adminName.setTextSize(18);
        adminName.setTypeface(null, Typeface.BOLD);
        adminName.setPadding(0, 16, 0, 8);
        headerLayout.addView(adminName);

        return headerLayout;
    }

    private void addMenuSection(String sectionName) {
        if (!sectionName.equals("Main")) {
            View separator = new View(this);
            separator.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1
            ));
            separator.setBackgroundColor(Color.parseColor("#E0E0E0"));
            LinearLayout.LayoutParams separatorParams = (LinearLayout.LayoutParams) separator.getLayoutParams();
            separatorParams.setMargins(0, 16, 0, 16);
            separator.setLayoutParams(separatorParams);
            navigationDrawer.addView(separator);

            TextView sectionTitle = new TextView(this);
            sectionTitle.setText(sectionName);
            sectionTitle.setTextSize(12);
            sectionTitle.setTextColor(Color.parseColor("#666666"));
            sectionTitle.setTypeface(null, Typeface.BOLD);
            sectionTitle.setPadding(32, 8, 32, 8);
            navigationDrawer.addView(sectionTitle);
        }
    }

    private void addMenuItem(String icon, String title, String action) {
        LinearLayout menuItem = new LinearLayout(this);
        menuItem.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        menuItem.setOrientation(LinearLayout.HORIZONTAL);
        menuItem.setPadding(32, 24, 32, 24);

        TypedValue outValue = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
        menuItem.setBackgroundResource(outValue.resourceId);

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(18);
        iconView.setLayoutParams(new LinearLayout.LayoutParams(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40, getResources().getDisplayMetrics()),
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        menuItem.addView(iconView);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTextColor(Color.parseColor("#333333"));
        titleView.setPadding(24, 0, 0, 0);
        menuItem.addView(titleView);

        menuItem.setOnClickListener(v -> {
            handleMenuItemClick(action, title);
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        navigationDrawer.addView(menuItem);
    }

    private void handleMenuItemClick(String action, String title) {
        Intent intent = null;

        switch (action) {
            case "dashboard":
                intent = new Intent(CheckoutsActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(CheckoutsActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(CheckoutsActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                return;

            case "availability":
                intent = new Intent(CheckoutsActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(CheckoutsActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(CheckoutsActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(CheckoutsActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(CheckoutsActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(CheckoutsActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(CheckoutsActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(CheckoutsActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(CheckoutsActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(CheckoutsActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private ScrollView createMainLayout() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(Color.parseColor("#F8F9FA"));

        mainContainer = new LinearLayout(this);
        mainContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        mainContainer.setOrientation(LinearLayout.VERTICAL);
        mainContainer.setPadding(16, 24, 16, 24);

        scrollView.addView(mainContainer);
        return scrollView;
    }

    private void setupSearchBar() {
        LinearLayout searchContainer = new LinearLayout(this);
        searchContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        searchContainer.setOrientation(LinearLayout.HORIZONTAL);
        searchContainer.setPadding(0, 0, 0, 16);
        searchContainer.setBackgroundColor(Color.WHITE);

        searchEditText = new EditText(this);
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        searchParams.setMargins(8, 8, 8, 8);
        searchEditText.setLayoutParams(searchParams);
        // CHANGE 3: Updated search hint text
        searchEditText.setHint("Search check-out member by Name or user ID...");
        searchEditText.setPadding(16, 16, 16, 16);
        searchEditText.setBackgroundResource(android.R.drawable.edit_text);
        searchEditText.setTextColor(Color.BLACK);
        searchEditText.setHintTextColor(Color.GRAY);

        searchContainer.addView(searchEditText);
        mainContainer.addView(searchContainer);

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCheckedOutUsers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterCheckedOutUsers(String searchText) {
        filteredCheckedOutUsers.clear();
        if (searchText.isEmpty()) {
            filteredCheckedOutUsers.addAll(checkedOutUsers);
        } else {
            for (String[] user : checkedOutUsers) {
                String name = user.length > 1 ? user[1].toLowerCase() : "";
                String userId = user.length > 0 ? user[0].toLowerCase() : "";

                if (name.contains(searchText.toLowerCase()) ||
                        userId.contains(searchText.toLowerCase())) {
                    filteredCheckedOutUsers.add(user);
                }
            }
        }
        showCheckedOutUsers();
    }

    private void showCheckedOutUsers() {
        if (mainContainer.getChildCount() > 1) {
            mainContainer.removeViews(1, mainContainer.getChildCount() - 1);
        }

        TextView welcomeTextView = new TextView(this);
        welcomeTextView.setText("Checked-out Members List \n\nAll members who have been deallocated rooms and checked out. \n\n");
        welcomeTextView.setTextSize(20);
        welcomeTextView.setTypeface(null, Typeface.BOLD);
        welcomeTextView.setTextColor(Color.parseColor("#F44336"));
        welcomeTextView.setPadding(0, 16, 0, 24);
        mainContainer.addView(welcomeTextView);

        for (String[] user : filteredCheckedOutUsers) {
            addCheckedOutUserCard(user);
        }

        if (filteredCheckedOutUsers.isEmpty()) {
            TextView noResultsTextView = new TextView(this);
            noResultsTextView.setText("No checked-out members found.");
            noResultsTextView.setTextSize(16);
            noResultsTextView.setTextColor(Color.parseColor("#7F8C8D"));
            noResultsTextView.setPadding(0, 32, 0, 32);
            mainContainer.addView(noResultsTextView);
        }
    }

    // Helper method to create text with bold label and regular value
    private SpannableString createBoldLabelText(String label, String value) {
        String fullText = label + " " + value;
        SpannableString spannableString = new SpannableString(fullText);
        spannableString.setSpan(new StyleSpan(Typeface.BOLD), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spannableString;
    }

    private void addCheckedOutUserCard(String[] userDetails) {
        // CHANGE 2: Create container with black border
        LinearLayout borderContainer = new LinearLayout(this);
        LinearLayout.LayoutParams borderParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        borderParams.setMargins(0, 0, 0, 16);
        borderContainer.setLayoutParams(borderParams);
        borderContainer.setOrientation(LinearLayout.VERTICAL);
        // Add dark black border with padding to create border effect
        borderContainer.setBackgroundColor(Color.BLACK);
        int borderWidth = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics());
        borderContainer.setPadding(borderWidth, borderWidth, borderWidth, borderWidth);

        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardLayoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardView.setLayoutParams(cardLayoutParams);
        cardView.setRadius(8);
        cardView.setCardElevation(4);
        cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"));

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics());
        mainLayout.setPadding(padding, padding, padding, padding);

        LinearLayout topLayout = new LinearLayout(this);
        topLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        topLayout.setOrientation(LinearLayout.HORIZONTAL);

        ImageView imageView = new ImageView(this);
        int imageSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 80, getResources().getDisplayMetrics());
        imageView.setLayoutParams(new LinearLayout.LayoutParams(imageSize, imageSize));

        String gender = userDetails.length > 8 ? userDetails[8] : "Male";
        if ("Female".equals(gender)) {
            imageView.setImageResource(R.drawable.avataar_girl);
        } else {
            imageView.setImageResource(R.drawable.avataar_boy);
        }
        topLayout.addView(imageView);

        LinearLayout detailsLayout = new LinearLayout(this);
        detailsLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        detailsLayout.setOrientation(LinearLayout.VERTICAL);
        detailsLayout.setPadding(16, 0, 0, 0);

        String userId = userDetails.length > 0 ? userDetails[0] : "N/A";
        String name = userDetails.length > 1 ? userDetails[1] : "N/A";
        String allocatedRoom = userDetails.length > 3 ? userDetails[3] : "N/A";
        String allocatedFloor = userDetails.length > 4 ? userDetails[4] : "N/A";
        String sharingType = userDetails.length > 9 ? userDetails[9] : "1-sharing";
        String checkOutTime = userDetails.length > 10 ? userDetails[10] : "N/A";

        // CHANGE 1: Labels are BOLD BLACK, values are regular BLACK
        TextView nameTextView = new TextView(this);
        nameTextView.setText(createBoldLabelText("Name:", name));
        nameTextView.setTextSize(16);
        nameTextView.setTextColor(Color.BLACK);
        detailsLayout.addView(nameTextView);

        TextView userIdTextView = new TextView(this);
        userIdTextView.setText(createBoldLabelText("ID:", userId));
        userIdTextView.setTextColor(Color.BLACK);
        userIdTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(userIdTextView);

        TextView floorTextView = new TextView(this);
        floorTextView.setText(createBoldLabelText("Allocated Floor:", allocatedFloor));
        floorTextView.setTextColor(Color.BLACK);
        floorTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(floorTextView);

        TextView roomTextView = new TextView(this);
        roomTextView.setText(createBoldLabelText("Allocated Room:", allocatedRoom));
        roomTextView.setTextColor(Color.BLACK);
        roomTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(roomTextView);

        TextView sharingTextView = new TextView(this);
        sharingTextView.setText(createBoldLabelText("Sharing Type:", sharingType));
        sharingTextView.setTextColor(Color.BLACK);
        sharingTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(sharingTextView);

        TextView checkOutStatusTextView = new TextView(this);
        checkOutStatusTextView.setText("Status: Checked-out");
        checkOutStatusTextView.setTextColor(Color.parseColor("#F44336"));
        checkOutStatusTextView.setTypeface(null, Typeface.BOLD);
        checkOutStatusTextView.setPadding(0, 8, 0, 0);
        detailsLayout.addView(checkOutStatusTextView);

        // CHANGE 4: Format check-out time to show date (YYYY-MM-DD) and time (HH:MM:SS)
        TextView checkOutTimeTextView = new TextView(this);
        String timeValue = "Unknown";
        if (checkOutTime != null && !checkOutTime.equals("N/A")) {
            // Format: Extract date (YYYY-MM-DD) and time (HH:MM:SS)
            try {
                if (checkOutTime.contains("T")) {
                    // Format: 2024-01-15T14:30:45.123 -> 2024-01-15 14:30:45
                    String[] parts = checkOutTime.split("T");
                    String datePart = parts[0];
                    String timePart = parts.length > 1 ? parts[1].split("\\.")[0] : "00:00:00";
                    timeValue = datePart + " " + timePart;
                } else if (checkOutTime.length() >= 19) {
                    // Format: 2024-01-15 14:30:45
                    timeValue = checkOutTime.substring(0, 19);
                } else {
                    timeValue = checkOutTime;
                }
            } catch (Exception e) {
                timeValue = checkOutTime;
            }
        }
        checkOutTimeTextView.setText(createBoldLabelText("Check-out Time:", timeValue));
        checkOutTimeTextView.setTextColor(Color.BLACK);
        checkOutTimeTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(checkOutTimeTextView);

        topLayout.addView(detailsLayout);
        mainLayout.addView(topLayout);

        cardView.addView(mainLayout);
        borderContainer.addView(cardView);
        mainContainer.addView(borderContainer);
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkedOutUsers = dbHelper.getCheckedOutUsers();
        filteredCheckedOutUsers.clear();
        filteredCheckedOutUsers.addAll(checkedOutUsers);
        showCheckedOutUsers();
    }
}