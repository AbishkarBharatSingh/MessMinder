package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class CheckInActivity extends AppCompatActivity {
    private static final String TAG = "CheckInActivity";
    private DBHelper dbHelper;
    private LinearLayout mainContainer;
    private List<String[]> checkedInUsers;
    private List<String[]> pendingCheckInUsers;
    private List<String[]> filteredCheckedInUsers;
    private List<String[]> filteredPendingCheckInUsers;
    private EditText searchEditText;
    private SharedPreferences sharedPreferences;
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;
    private final Object dbLock = new Object();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DBHelper(this);
        sharedPreferences = getSharedPreferences("MessMinderPrefs", MODE_PRIVATE);

        Intent intent = getIntent();
        boolean fromBooking = intent.getBooleanExtra("from_booking", false);
        if (fromBooking) {
            String[] userData = intent.getStringArrayExtra("user_data");
            if (userData != null) {
                // Show allocation dialog for this user
                showAllocationDialog(userData);
            }
        }

        synchronized (dbLock) {
            checkedInUsers = dbHelper.getCheckedInUsers();
            pendingCheckInUsers = dbHelper.getPendingCheckInUsers();
        }
        filteredCheckedInUsers = new ArrayList<>(checkedInUsers);
        filteredPendingCheckInUsers = new ArrayList<>(pendingCheckInUsers);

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
            getSupportActionBar().setTitle("Check-in Management");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        setupSearchBar();
        showAllUsers();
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
                intent = new Intent(CheckInActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(CheckInActivity.this, BookingActivity.class);
                break;

            case "checkin":
                return;

            case "checkout":
                intent = new Intent(CheckInActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(CheckInActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(CheckInActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(CheckInActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(CheckInActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(CheckInActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(CheckInActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(CheckInActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(CheckInActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(CheckInActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(CheckInActivity.this, AboutActivity.class);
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
        searchEditText.setHint("Search member by Name or user ID...");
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
                filterUsers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterUsers(String searchText) {
        filteredCheckedInUsers.clear();
        filteredPendingCheckInUsers.clear();

        if (searchText.isEmpty()) {
            filteredCheckedInUsers.addAll(checkedInUsers);
            filteredPendingCheckInUsers.addAll(pendingCheckInUsers);
        } else {
            for (String[] user : checkedInUsers) {
                String name = user.length > 1 ? user[1].toLowerCase() : "";
                String userId = user.length > 0 ? user[0].toLowerCase() : "";

                if (name.contains(searchText.toLowerCase()) ||
                        userId.contains(searchText.toLowerCase())) {
                    filteredCheckedInUsers.add(user);
                }
            }

            for (String[] user : pendingCheckInUsers) {
                String name = user.length > 1 ? user[1].toLowerCase() : "";
                String userId = user.length > 0 ? user[0].toLowerCase() : "";

                if (name.contains(searchText.toLowerCase()) ||
                        userId.contains(searchText.toLowerCase())) {
                    filteredPendingCheckInUsers.add(user);
                }
            }
        }
        showAllUsers();
    }

    private void showAllUsers() {
        if (mainContainer.getChildCount() > 1) {
            mainContainer.removeViews(1, mainContainer.getChildCount() - 1);
        }

        // Show pending check-in users section
        if (!filteredPendingCheckInUsers.isEmpty()) {
            TextView pendingSectionTitle = new TextView(this);
            pendingSectionTitle.setText("Pending Check-in - Complete Profile Required");
            pendingSectionTitle.setTextSize(18);
            pendingSectionTitle.setTypeface(null, Typeface.BOLD);
            pendingSectionTitle.setTextColor(Color.parseColor("#FF9800"));
            pendingSectionTitle.setPadding(0, 16, 0, 16);
            mainContainer.addView(pendingSectionTitle);

            for (String[] user : filteredPendingCheckInUsers) {
                addPendingCheckInUserCard(user);
            }
        }

        // Show checked-in users section
        if (!filteredCheckedInUsers.isEmpty()) {
            TextView checkedInSectionTitle = new TextView(this);
            checkedInSectionTitle.setText("Checked-in Members");
            checkedInSectionTitle.setTextSize(18);
            checkedInSectionTitle.setTypeface(null, Typeface.BOLD);
            checkedInSectionTitle.setTextColor(Color.parseColor("#27AE60"));
            checkedInSectionTitle.setPadding(0, 32, 0, 16);
            mainContainer.addView(checkedInSectionTitle);

            List<String[]> validCheckedInUsers = new ArrayList<>();
            for (String[] user : filteredCheckedInUsers) {
                String userId = user.length > 0 ? user[0] : "";
                String[] allocationDetails;
                synchronized (dbLock) {
                    allocationDetails = dbHelper.getRoomAllocationDetails(userId);
                }

                if (allocationDetails != null) {
                    validCheckedInUsers.add(user);
                } else {
                    Log.w(TAG, "User " + userId + " is checked-in but has no allocation details");
                }
            }

            for (String[] user : validCheckedInUsers) {
                addCheckedInUserCard(user);
            }
        }

        if (filteredPendingCheckInUsers.isEmpty() && filteredCheckedInUsers.isEmpty()) {
            TextView noResultsTextView = new TextView(this);
            noResultsTextView.setText("No members found.");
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

    private void addPendingCheckInUserCard(String[] userDetails) {
        // Create container with border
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
        cardView.setCardBackgroundColor(Color.parseColor("#757575"));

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

        // CORRECTED: Gender is at index 5
        String gender = userDetails.length > 5 ? userDetails[5] : "Male";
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
        String email = userDetails.length > 2 ? userDetails[2] : "N/A";
        String phone = userDetails.length > 3 ? userDetails[3] : "N/A";
        // NEW: Registration date at index 6
        String registerDate = userDetails.length > 6 ? userDetails[6] : "N/A";

        TextView nameTextView = new TextView(this);
        nameTextView.setText("Name: " + name);
        nameTextView.setTextSize(16);
        nameTextView.setTypeface(null, Typeface.BOLD);
        nameTextView.setTextColor(Color.WHITE);
        detailsLayout.addView(nameTextView);

        TextView userIdTextView = new TextView(this);
        userIdTextView.setText("ID: " + userId);
        userIdTextView.setTextColor(Color.WHITE);
        userIdTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(userIdTextView);

        TextView emailTextView = new TextView(this);
        emailTextView.setText("Email: " + email);
        emailTextView.setTextColor(Color.WHITE);
        emailTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(emailTextView);

        TextView phoneTextView = new TextView(this);
        phoneTextView.setText("Phone: " + phone);
        phoneTextView.setTextColor(Color.WHITE);
        phoneTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(phoneTextView);

        // CORRECTED: Gender field
        TextView genderTextView = new TextView(this);
        genderTextView.setText("Gender: " + gender);
        genderTextView.setTextColor(Color.WHITE);
        genderTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(genderTextView);

        // NEW: Registration Date field
        TextView registerDateTextView = new TextView(this);
        registerDateTextView.setText("Registration Date: " + registerDate);
        registerDateTextView.setTextColor(Color.WHITE);
        registerDateTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(registerDateTextView);

        // Status: Registration Pending/Complete
        boolean hasBooking;
        synchronized (dbLock) {
            hasBooking = dbHelper.hasActiveBooking(userId);
        }
        TextView statusTextView = new TextView(this);
        if (hasBooking) {
            statusTextView.setText("Status: Registration Complete");
            statusTextView.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            statusTextView.setText("Status: Registration Pending");
            statusTextView.setTextColor(Color.parseColor("#FF9800"));
        }
        statusTextView.setTypeface(null, Typeface.BOLD);
        statusTextView.setPadding(0, 8, 0, 0);
        detailsLayout.addView(statusTextView);

        // Profile Status
        boolean isProfileComplete = isUserProfileComplete(userId);
        TextView profileStatusTextView = new TextView(this);
        if (isProfileComplete) {
            profileStatusTextView.setText("Profile: Completed");
            profileStatusTextView.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            profileStatusTextView.setText("Profile: Incomplete");
            profileStatusTextView.setTextColor(Color.parseColor("#F44336"));
        }
        profileStatusTextView.setTypeface(null, Typeface.BOLD);
        profileStatusTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(profileStatusTextView);

        // Check-in Status
        TextView checkInStatusTextView = new TextView(this);
        if (isProfileComplete && hasBooking) {
            checkInStatusTextView.setText("Check-in: Ready for Allocation");
            checkInStatusTextView.setTextColor(Color.parseColor("#2196F3"));
        } else if (isProfileComplete) {
            checkInStatusTextView.setText("Check-in: Pending");
            checkInStatusTextView.setTextColor(Color.parseColor("#FF9800"));
        } else {
            checkInStatusTextView.setText("Check-in: Not Ready");
            checkInStatusTextView.setTextColor(Color.parseColor("#F44336"));
        }
        checkInStatusTextView.setTypeface(null, Typeface.BOLD);
        checkInStatusTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(checkInStatusTextView);

        topLayout.addView(detailsLayout);
        mainLayout.addView(topLayout);

        LinearLayout buttonsLayout = new LinearLayout(this);
        buttonsLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        buttonsLayout.setOrientation(LinearLayout.VERTICAL);
        buttonsLayout.setPadding(0, 16, 0, 0);

        // REMOVED: Complete Profile First button - this feature is only in BookingActivity

        if (isProfileComplete) {
            Button proceedToCheckInButton = new Button(this);
            LinearLayout.LayoutParams checkInParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            checkInParams.setMargins(0, 0, 0, 8);
            proceedToCheckInButton.setLayoutParams(checkInParams);
            proceedToCheckInButton.setText("Proceed to Check-in");
            proceedToCheckInButton.setTextColor(Color.WHITE);

            // Create black border drawable for check-in button
            GradientDrawable checkInDrawable = new GradientDrawable();
            checkInDrawable.setColor(Color.parseColor("#4CAF50"));
            checkInDrawable.setStroke(
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                    Color.BLACK
            );
            checkInDrawable.setCornerRadius(8);
            proceedToCheckInButton.setBackground(checkInDrawable);

            proceedToCheckInButton.setOnClickListener(v -> proceedToCheckIn(userDetails));

            buttonsLayout.addView(proceedToCheckInButton);

            // Only show direct checkout if user has an active booking
            if (hasBooking) {
                Button checkOutButton = new Button(this);
                LinearLayout.LayoutParams checkOutParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                checkOutButton.setLayoutParams(checkOutParams);
                checkOutButton.setText("Direct Check-out");
                checkOutButton.setTextColor(Color.WHITE);

                // Create black border drawable for check-out button
                GradientDrawable checkOutDrawable = new GradientDrawable();
                checkOutDrawable.setColor(Color.parseColor("#F44336"));
                checkOutDrawable.setStroke(
                        (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                        Color.BLACK
                );
                checkOutDrawable.setCornerRadius(8);
                checkOutButton.setBackground(checkOutDrawable);

                checkOutButton.setOnClickListener(v -> handleDirectCheckOut(userDetails));

                buttonsLayout.addView(checkOutButton);
            }
        }

        mainLayout.addView(buttonsLayout);
        cardView.addView(mainLayout);
        borderContainer.addView(cardView);
        mainContainer.addView(borderContainer);
    }

    private void addCheckedInUserCard(String[] userDetails) {
        // Create container with border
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
        cardView.setCardBackgroundColor(Color.parseColor("#E8F5E8"));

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

        // CORRECTED: Gender is at index 8 (for checked-in users)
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
        String email = userDetails.length > 2 ? userDetails[2] : "N/A";
        String phone = userDetails.length > 3 ? userDetails[3] : "N/A";
        String allocatedRoom = userDetails.length > 3 ? userDetails[3] : "N/A";
        String allocatedFloor = userDetails.length > 4 ? userDetails[4] : "N/A";
        String sharingType = userDetails.length > 9 ? userDetails[9] : "1-sharing";
        String checkInTime = userDetails.length > 10 ? userDetails[10] : "N/A";
        // NEW: Registration date for checked-in users
        String registerDate = userDetails.length > 7 ? userDetails[7] : "N/A";

        // Updated: Show all user details in sequence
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

        TextView emailTextView = new TextView(this);
        emailTextView.setText(createBoldLabelText("Email:", email));
        emailTextView.setTextColor(Color.BLACK);
        emailTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(emailTextView);

        TextView phoneTextView = new TextView(this);
        phoneTextView.setText(createBoldLabelText("Phone:", phone));
        phoneTextView.setTextColor(Color.BLACK);
        phoneTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(phoneTextView);

        // CORRECTED: Gender field
        TextView genderTextView = new TextView(this);
        genderTextView.setText(createBoldLabelText("Gender:", gender));
        genderTextView.setTextColor(Color.BLACK);
        genderTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(genderTextView);

        // NEW: Registration Date field
        TextView registerDateTextView = new TextView(this);
        registerDateTextView.setText(createBoldLabelText("Registration Date:", registerDate));
        registerDateTextView.setTextColor(Color.BLACK);
        registerDateTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(registerDateTextView);

        // Status
        TextView statusTextView = new TextView(this);
        statusTextView.setText("Status: Checked-in");
        statusTextView.setTextColor(Color.parseColor("#4CAF50"));
        statusTextView.setTypeface(null, Typeface.BOLD);
        statusTextView.setPadding(0, 8, 0, 0);
        detailsLayout.addView(statusTextView);

        // Profile Status
        boolean isProfileComplete = isUserProfileComplete(userId);
        TextView profileStatusTextView = new TextView(this);
        profileStatusTextView.setText("Profile: " + (isProfileComplete ? "Completed" : "Incomplete"));
        profileStatusTextView.setTextColor(isProfileComplete ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));
        profileStatusTextView.setTypeface(null, Typeface.BOLD);
        profileStatusTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(profileStatusTextView);

        // Check-in Status
        TextView checkInStatusTextView = new TextView(this);
        checkInStatusTextView.setText("Check-in: Completed");
        checkInStatusTextView.setTextColor(Color.parseColor("#2196F3"));
        checkInStatusTextView.setTypeface(null, Typeface.BOLD);
        checkInStatusTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(checkInStatusTextView);

        // Allocation details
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

        TextView checkInTimeTextView = new TextView(this);
        String timeValue = "Unknown";
        if (checkInTime != null && !checkInTime.equals("N/A")) {
            // Format: Extract date (YYYY-MM-DD) and time (HH:MM:SS)
            try {
                if (checkInTime.contains("T")) {
                    // Format: 2024-01-15T14:30:45.123 -> 2024-01-15 14:30:45
                    String[] parts = checkInTime.split("T");
                    String datePart = parts[0];
                    String timePart = parts.length > 1 ? parts[1].split("\\.")[0] : "00:00:00";
                    timeValue = datePart + " " + timePart;
                } else if (checkInTime.length() >= 19) {
                    // Format: 2024-01-15 14:30:45
                    timeValue = checkInTime.substring(0, 19);
                } else {
                    timeValue = checkInTime;
                }
            } catch (Exception e) {
                timeValue = checkInTime;
            }
        }
        checkInTimeTextView.setText(createBoldLabelText("Check-in Time:", timeValue));
        checkInTimeTextView.setTextColor(Color.BLACK);
        checkInTimeTextView.setPadding(0, 4, 0, 0);
        detailsLayout.addView(checkInTimeTextView);

        topLayout.addView(detailsLayout);
        mainLayout.addView(topLayout);

        LinearLayout buttonsLayout = new LinearLayout(this);
        buttonsLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        buttonsLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonsLayout.setPadding(0, 16, 0, 0);

        // NEW: Reallocate Room button
        Button reallocateButton = new Button(this);
        LinearLayout.LayoutParams reallocateParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        reallocateParams.setMargins(0, 0, 8, 0);
        reallocateButton.setLayoutParams(reallocateParams);
        reallocateButton.setText("Reallocate the Room");
        reallocateButton.setTextColor(Color.WHITE);

        // Create black border drawable for reallocate button
        GradientDrawable reallocateDrawable = new GradientDrawable();
        reallocateDrawable.setColor(Color.parseColor("#2196F3"));
        reallocateDrawable.setStroke(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                Color.BLACK
        );
        reallocateDrawable.setCornerRadius(8);
        reallocateButton.setBackground(reallocateDrawable);

        reallocateButton.setOnClickListener(v -> showReallocationDialog(userDetails));

        // UPDATED: Changed button text from "Deallocate & Check-out" to "Deallocate Room & Check-out"
        Button checkOutButton = new Button(this);
        LinearLayout.LayoutParams checkOutParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        checkOutParams.setMargins(8, 0, 0, 0);
        checkOutButton.setLayoutParams(checkOutParams);
        checkOutButton.setText("Deallocate & Check-out");
        checkOutButton.setTextColor(Color.WHITE);

        // Create black border drawable for check-out button
        GradientDrawable checkOutDrawable = new GradientDrawable();
        checkOutDrawable.setColor(Color.parseColor("#F44336"));
        checkOutDrawable.setStroke(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                Color.BLACK
        );
        checkOutDrawable.setCornerRadius(8);
        checkOutButton.setBackground(checkOutDrawable);

        checkOutButton.setOnClickListener(v -> showDeallocationDialog(userDetails));

        buttonsLayout.addView(reallocateButton);
        buttonsLayout.addView(checkOutButton);
        mainLayout.addView(buttonsLayout);

        cardView.addView(mainLayout);
        borderContainer.addView(cardView);
        mainContainer.addView(borderContainer);
    }

    private void showAllocationDialog(String[] userDetails) {
        // Check if floor configuration is complete before showing allocation dialog
        if (!isFloorConfigurationComplete()) {
            showFloorConfigurationErrorDialog();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Room Allocation for " + userDetails[1]);

        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(50, 40, 50, 10);

        TextView floorLabel = new TextView(this);
        floorLabel.setText("Select Floor:");
        floorLabel.setTextSize(16);
        floorLabel.setPadding(0, 0, 0, 8);
        dialogLayout.addView(floorLabel);

        Spinner floorSpinner = new Spinner(this);

        // Get dynamic floors from SharedPreferences
        int totalFloors = sharedPreferences.getInt("total_floors", 0);
        ArrayList<String> floorsList = new ArrayList<>();

        if (totalFloors > 0) {
            for (int i = 0; i < totalFloors; i++) {
                if (i == 0) {
                    floorsList.add("Ground Floor");
                } else {
                    floorsList.add(i + getOrdinalSuffix(i) + " Floor");
                }
            }
        } else {
            // Default floors if not configured
            floorsList.add("Ground Floor");
            floorsList.add("1st Floor");
            floorsList.add("2nd Floor");
            floorsList.add("3rd Floor");
            floorsList.add("4th Floor");
            floorsList.add("5th Floor");
        }

        ArrayAdapter<String> floorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, floorsList);
        floorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        floorSpinner.setAdapter(floorAdapter);
        dialogLayout.addView(floorSpinner);

        TextView roomLabel = new TextView(this);
        roomLabel.setText("Room Number:");
        roomLabel.setTextSize(16);
        roomLabel.setPadding(0, 16, 0, 8);
        dialogLayout.addView(roomLabel);

        Spinner roomSpinner = new Spinner(this);
        final ArrayList<String> roomsList = new ArrayList<>();
        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roomsList);
        roomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roomSpinner.setAdapter(roomAdapter);
        dialogLayout.addView(roomSpinner);

        TextView sharingLabel = new TextView(this);
        sharingLabel.setText("Sharing Type:");
        sharingLabel.setTextSize(16);
        sharingLabel.setPadding(0, 16, 0, 8);
        dialogLayout.addView(sharingLabel);

        Spinner sharingSpinner = new Spinner(this);
        String[] sharingTypes = {"1-sharing", "2-sharing", "3-sharing"};
        ArrayAdapter<String> sharingAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sharingTypes);
        sharingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sharingSpinner.setAdapter(sharingAdapter);
        dialogLayout.addView(sharingSpinner);

        TextView availabilityLabel = new TextView(this);
        availabilityLabel.setText("Room Availability:");
        availabilityLabel.setTextSize(16);
        availabilityLabel.setTypeface(null, Typeface.BOLD);
        availabilityLabel.setPadding(0, 16, 0, 8);
        dialogLayout.addView(availabilityLabel);

        TextView availabilityInfo = new TextView(this);
        availabilityInfo.setTextSize(14);
        availabilityInfo.setTextColor(Color.parseColor("#2196F3"));
        availabilityInfo.setPadding(8, 4, 8, 8);
        dialogLayout.addView(availabilityInfo);

        // Update room numbers based on floor and sharing type selection
        AdapterView.OnItemSelectedListener roomUpdater = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedFloor = floorSpinner.getSelectedItem().toString();
                String selectedSharing = sharingSpinner.getSelectedItem().toString();

                // Get available room numbers for selected floor and sharing type
                roomsList.clear();
                List<String> availableRoomNumbers = getAvailableRoomNumbers(selectedFloor, selectedSharing);
                roomsList.addAll(availableRoomNumbers);
                roomAdapter.notifyDataSetChanged();

                updateAvailabilityInfo(floorSpinner, sharingSpinner, availabilityInfo);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        floorSpinner.setOnItemSelectedListener(roomUpdater);
        sharingSpinner.setOnItemSelectedListener(roomUpdater);

        // Initial update
        roomUpdater.onItemSelected(null, null, 0, 0);

        builder.setView(dialogLayout);

        builder.setPositiveButton("Allocate & Check-in", (dialog, which) -> {
            Log.d(TAG, "========== ALLOCATION CONFIRM CLICKED ==========");
            try {
                String selectedFloor = floorSpinner.getSelectedItem().toString();
                String roomNumber = roomSpinner.getSelectedItem() != null ? roomSpinner.getSelectedItem().toString() : "";
                String selectedSharing = sharingSpinner.getSelectedItem().toString();
                String userId = userDetails[0];
                String userName = userDetails[1];

                Log.d(TAG, "Allocation Details:");
                Log.d(TAG, "  User ID: " + userId);
                Log.d(TAG, "  User Name: " + userName);
                Log.d(TAG, "  Floor: " + selectedFloor);
                Log.d(TAG, "  Room: " + roomNumber);
                Log.d(TAG, "  Sharing: " + selectedSharing);

                if (roomNumber.isEmpty()) {
                    Toast.makeText(this, "Please select a room number", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Room number is empty");
                    return;
                }

                int availableRooms;
                synchronized (dbLock) {
                    availableRooms = dbHelper.getAvailableRooms(selectedFloor, selectedSharing);
                }
                Log.d(TAG, "Available rooms: " + availableRooms);

                if (availableRooms <= 0) {
                    Toast.makeText(this, "No available rooms for " + selectedSharing + " on " + selectedFloor, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "No available rooms");
                    return;
                }

                Log.d(TAG, "STEP 1: Creating booking with allocation...");
                boolean bookingCreated;
                synchronized (dbLock) {
                    bookingCreated = dbHelper.createBookingWithAllocation(userId, selectedFloor, roomNumber, selectedSharing);
                }

                if (!bookingCreated) {
                    Toast.makeText(this, "Failed to create booking", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Booking creation failed");
                    return;
                }

                Log.d(TAG, "✓ Booking created successfully with allocation");

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                Log.d(TAG, "STEP 2: Checking in user...");
                boolean checkedIn;
                synchronized (dbLock) {
                    checkedIn = dbHelper.checkInUser(userId);
                }

                if (!checkedIn) {
                    Toast.makeText(this, "Booking created but check-in failed. Please check logs.", Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Check-in failed");
                    return;
                }

                Log.d(TAG, "✓ Check-in successful");

                Log.d(TAG, "STEP 3: Activating user ID...");
                activateUserId(userId);
                Log.d(TAG, "✓ User ID activated");

                String checkInTime;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    checkInTime = java.time.LocalDateTime.now().toString();
                } else {
                    checkInTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date());
                }
                Log.d(TAG, "Check-in time: " + checkInTime);

                Toast.makeText(this, "SUCCESS!\nUser: " + userName + "\nFloor: " + selectedFloor +
                                "\nRoom: " + roomNumber + "\nSharing: " + selectedSharing + "\nStatus: Checked-in",
                        Toast.LENGTH_LONG).show();

                refreshUsersList();
                Log.d(TAG, "========== ALLOCATION AND CHECK-IN COMPLETED SUCCESSFULLY ==========");

            } catch (Exception e) {
                Log.e(TAG, "========== ALLOCATION ERROR ==========");
                Log.e(TAG, "Error: " + e.getMessage(), e);
                Toast.makeText(this, "Error occurred: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            Log.d(TAG, "Allocation cancelled");
            dialog.dismiss();
        });

        builder.create().show();
    }

    // NEW: Check if floor configuration is complete
    private boolean isFloorConfigurationComplete() {
        boolean isConfigured;
        synchronized (dbLock) {
            isConfigured = dbHelper.isFloorConfigured();
        }
        Log.d(TAG, "Floor configuration status: " + isConfigured);
        return isConfigured;
    }

    // NEW: Show error dialog when floor configuration is not complete
    private void showFloorConfigurationErrorDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Floor Configuration Required");
        builder.setMessage("You need to complete the Generate Floor Configuration in the Availability section before you can allocate rooms to residents.\n\nPlease go to Availability → Generate Floor Configuration and set up your floor and room details first.");
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton("Go to Availability", (dialog, which) -> {
            // Navigate to AvailabilityActivity
            Intent intent = new Intent(CheckInActivity.this, AvailabilityActivity.class);
            startActivity(intent);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    // NEW: Reallocation dialog method with improved error handling
    private void showReallocationDialog(String[] userDetails) {
        // Check if floor configuration is complete before showing reallocation dialog
        if (!isFloorConfigurationComplete()) {
            showFloorConfigurationErrorDialog();
            return;
        }

        String userId = userDetails[0];
        String[] currentAllocation = null;

        try {
            synchronized (dbLock) {
                currentAllocation = dbHelper.getRoomAllocationDetails(userId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting current allocation: " + e.getMessage(), e);
            Toast.makeText(this, "Error getting current allocation details", Toast.LENGTH_LONG).show();
            return;
        }

        if (currentAllocation == null) {
            Toast.makeText(this, "No current allocation found", Toast.LENGTH_LONG).show();
            return;
        }

        String currentFloor = currentAllocation[0];
        String currentRoom = currentAllocation[1];
        String currentSharing = currentAllocation[2];

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reallocate Room for " + userDetails[1]);

        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(50, 40, 50, 10);

        TextView currentInfo = new TextView(this);
        currentInfo.setText("Current Allocation:\nFloor: " + currentFloor + "\nRoom: " + currentRoom + "\nSharing: " + currentSharing);
        currentInfo.setTextSize(14);
        currentInfo.setPadding(0, 0, 0, 16);
        currentInfo.setTextColor(Color.parseColor("#1976D2"));
        dialogLayout.addView(currentInfo);

        TextView floorLabel = new TextView(this);
        floorLabel.setText("Select New Floor:");
        floorLabel.setTextSize(16);
        floorLabel.setPadding(0, 0, 0, 8);
        dialogLayout.addView(floorLabel);

        Spinner floorSpinner = new Spinner(this);

        // Get dynamic floors from SharedPreferences
        int totalFloors = sharedPreferences.getInt("total_floors", 0);
        ArrayList<String> floorsList = new ArrayList<>();

        if (totalFloors > 0) {
            for (int i = 0; i < totalFloors; i++) {
                if (i == 0) {
                    floorsList.add("Ground Floor");
                } else {
                    floorsList.add(i + getOrdinalSuffix(i) + " Floor");
                }
            }
        } else {
            // Default floors if not configured
            floorsList.add("Ground Floor");
            floorsList.add("1st Floor");
            floorsList.add("2nd Floor");
            floorsList.add("3rd Floor");
            floorsList.add("4th Floor");
            floorsList.add("5th Floor");
        }

        // Set current floor as default selection
        int currentFloorPosition = floorsList.indexOf(currentFloor);
        if (currentFloorPosition == -1) currentFloorPosition = 0;

        ArrayAdapter<String> floorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, floorsList);
        floorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        floorSpinner.setAdapter(floorAdapter);
        floorSpinner.setSelection(currentFloorPosition);
        dialogLayout.addView(floorSpinner);

        TextView roomLabel = new TextView(this);
        roomLabel.setText("New Room Number:");
        roomLabel.setTextSize(16);
        roomLabel.setPadding(0, 16, 0, 8);
        dialogLayout.addView(roomLabel);

        Spinner roomSpinner = new Spinner(this);
        final ArrayList<String> roomsList = new ArrayList<>();
        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roomsList);
        roomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roomSpinner.setAdapter(roomAdapter);
        dialogLayout.addView(roomSpinner);

        TextView sharingLabel = new TextView(this);
        sharingLabel.setText("New Sharing Type:");
        sharingLabel.setTextSize(16);
        sharingLabel.setPadding(0, 16, 0, 8);
        dialogLayout.addView(sharingLabel);

        Spinner sharingSpinner = new Spinner(this);
        String[] sharingTypes = {"1-sharing", "2-sharing", "3-sharing"};
        ArrayAdapter<String> sharingAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sharingTypes);
        sharingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sharingSpinner.setAdapter(sharingAdapter);

        // Set current sharing as default selection
        int currentSharingPosition = -1;
        for (int i = 0; i < sharingTypes.length; i++) {
            if (sharingTypes[i].equals(currentSharing)) {
                currentSharingPosition = i;
                break;
            }
        }
        if (currentSharingPosition == -1) currentSharingPosition = 0;
        sharingSpinner.setSelection(currentSharingPosition);

        dialogLayout.addView(sharingSpinner);

        TextView availabilityLabel = new TextView(this);
        availabilityLabel.setText("Room Availability:");
        availabilityLabel.setTextSize(16);
        availabilityLabel.setTypeface(null, Typeface.BOLD);
        availabilityLabel.setPadding(0, 16, 0, 8);
        dialogLayout.addView(availabilityLabel);

        TextView availabilityInfo = new TextView(this);
        availabilityInfo.setTextSize(14);
        availabilityInfo.setTextColor(Color.parseColor("#2196F3"));
        availabilityInfo.setPadding(8, 4, 8, 8);
        dialogLayout.addView(availabilityInfo);

        // Update room numbers based on floor and sharing type selection
        AdapterView.OnItemSelectedListener roomUpdater = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedFloor = floorSpinner.getSelectedItem().toString();
                String selectedSharing = sharingSpinner.getSelectedItem().toString();

                // Get available room numbers for selected floor and sharing type
                roomsList.clear();
                List<String> availableRoomNumbers = getAvailableRoomNumbers(selectedFloor, selectedSharing);
                roomsList.addAll(availableRoomNumbers);
                roomAdapter.notifyDataSetChanged();

                updateAvailabilityInfo(floorSpinner, sharingSpinner, availabilityInfo);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        floorSpinner.setOnItemSelectedListener(roomUpdater);
        sharingSpinner.setOnItemSelectedListener(roomUpdater);

        // Initial update
        roomUpdater.onItemSelected(null, null, 0, 0);

        builder.setView(dialogLayout);

        builder.setPositiveButton("Reallocate Room", (dialog, which) -> {
            SQLiteDatabase db = null;
            try {
                String newFloor = floorSpinner.getSelectedItem().toString();
                String newRoom = roomSpinner.getSelectedItem() != null ? roomSpinner.getSelectedItem().toString() : "";
                String newSharing = sharingSpinner.getSelectedItem().toString();

                if (newRoom.isEmpty()) {
                    Toast.makeText(this, "Please select a room number", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check if the new allocation is same as current
                if (newFloor.equals(currentFloor) && newRoom.equals(currentRoom) && newSharing.equals(currentSharing)) {
                    Toast.makeText(this, "No changes made to allocation", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Perform reallocation WITHOUT synchronization (DBHelper handles its own transactions)
                boolean reallocated = dbHelper.reallocateUserRoom(userId, currentFloor, currentSharing, newFloor, newRoom, newSharing);

                if (reallocated) {
                    Toast.makeText(this, "SUCCESS!\nRoom reallocated for " + userDetails[1] +
                                    "\nNew Floor: " + newFloor + "\nNew Room: " + newRoom + "\nNew Sharing: " + newSharing,
                            Toast.LENGTH_LONG).show();
                    refreshUsersList();
                } else {
                    Toast.makeText(this, "Failed to reallocate room. Please try again.", Toast.LENGTH_LONG).show();
                }

            } catch (Exception e) {
                Log.e(TAG, "Reallocation error: " + e.getMessage(), e);
                Toast.makeText(this, "Error during reallocation: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showDeallocationDialog(String[] userDetails) {
        String userId = userDetails[0];
        String[] allocationDetails = null;

        try {
            synchronized (dbLock) {
                allocationDetails = dbHelper.getRoomAllocationDetails(userId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting allocation details: " + e.getMessage(), e);
            Toast.makeText(this, "Error getting allocation details", Toast.LENGTH_LONG).show();
            return;
        }

        if (allocationDetails == null) {
            Toast.makeText(this, "No allocation details found", Toast.LENGTH_LONG).show();
            return;
        }

        String currentFloor = allocationDetails[0];
        String currentRoom = allocationDetails[1];
        String currentSharing = allocationDetails[2];

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Check-out: " + userDetails[1]);

        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(50, 40, 50, 10);

        TextView infoText = new TextView(this);
        infoText.setText("Current Allocation:\n\n" +
                "Floor: " + currentFloor + "\n" +
                "Room: " + currentRoom + "\n" +
                "Sharing: " + currentSharing + "\n\n" +
                "Confirm to deallocate and check-out this member.");
        infoText.setTextSize(16);
        infoText.setPadding(0, 0, 0, 16);
        infoText.setTextColor(Color.WHITE);
        dialogLayout.addView(infoText);

        TextView availabilityInfo = new TextView(this);
        availabilityInfo.setTextSize(14);
        availabilityInfo.setTextColor(Color.parseColor("#27AE60"));
        availabilityInfo.setPadding(8, 4, 8, 8);

        int currentAvailable;
        synchronized (dbLock) {
            currentAvailable = dbHelper.getAvailableRooms(currentFloor, currentSharing);
        }
        availabilityInfo.setText(currentFloor + " - " + currentSharing + ":\n" +
                "Current Available: " + currentAvailable + "\n" +
                "After Checkout: " + (currentAvailable + 1));
        dialogLayout.addView(availabilityInfo);

        builder.setView(dialogLayout);

        builder.setPositiveButton("Confirm Check-out", (dialog, which) -> {
            try {
                boolean checkedOut;

                synchronized (dbLock) {
                    checkedOut = dbHelper.checkOutUser(userId);
                }

                if (checkedOut) {
                    deactivateUserId(userId);

                    Toast.makeText(this, "SUCCESS!\n" +
                            "User: " + userDetails[1] + "\n" +
                            "Room " + currentRoom + " on " + currentFloor + "\n" +
                            "Deallocated - Status: Checked-out\n" +
                            currentSharing + " availability increased", Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(CheckInActivity.this, CheckoutsActivity.class);
                    intent.putExtra("user_data", userDetails);
                    intent.putExtra("floor", currentFloor);
                    intent.putExtra("room", currentRoom);
                    intent.putExtra("sharing", currentSharing);
                    startActivity(intent);

                    refreshUsersList();
                } else {
                    Toast.makeText(this, "Check-out failed. Please try again.", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error: " + e.getMessage());
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Set button text color to white
        Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (positiveButton != null) {
            positiveButton.setTextColor(Color.WHITE);
        }
        Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (negativeButton != null) {
            negativeButton.setTextColor(Color.WHITE);
        }
    }

    // Helper method to get ordinal suffix
    private String getOrdinalSuffix(int number) {
        if (number % 100 >= 11 && number % 100 <= 13) {
            return "th";
        }
        switch (number % 10) {
            case 1: return "st";
            case 2: return "nd";
            case 3: return "rd";
            default: return "th";
        }
    }

    // Helper method to get available room numbers for a specific floor and sharing type
    private List<String> getAvailableRoomNumbers(String floor, String sharingType) {
        List<String> roomNumbers = new ArrayList<>();

        try {
            // Get total rooms for this floor and sharing type
            List<String[]> availabilityData;
            synchronized (dbLock) {
                availabilityData = dbHelper.getAllRoomAvailability();
            }

            for (String[] data : availabilityData) {
                if (data.length >= 4 && data[0].equals(floor) && data[1].equals(sharingType)) {
                    int totalRooms = Integer.parseInt(data[3]);
                    int floorNumber = getFloorNumberFromName(floor);

                    // Generate room numbers based on floor
                    for (int i = 1; i <= totalRooms; i++) {
                        String roomNum = getRoomNumber(floorNumber, i);
                        roomNumbers.add(roomNum);
                    }
                    break;
                }
            }

            if (roomNumbers.isEmpty()) {
                roomNumbers.add("No rooms configured");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error getting room numbers: " + e.getMessage());
            roomNumbers.add("Error loading rooms");
        }

        return roomNumbers;
    }

    // Helper method to convert floor name to number
    private int getFloorNumberFromName(String floorName) {
        if (floorName.equals("Ground Floor")) return 0;
        if (floorName.startsWith("1st")) return 1;
        if (floorName.startsWith("2nd")) return 2;
        if (floorName.startsWith("3rd")) return 3;
        if (floorName.startsWith("4th")) return 4;
        if (floorName.startsWith("5th")) return 5;
        if (floorName.startsWith("6th")) return 6;
        if (floorName.startsWith("7th")) return 7;
        if (floorName.startsWith("8th")) return 8;
        if (floorName.startsWith("9th")) return 9;
        if (floorName.startsWith("10th")) return 10;
        return 0;
    }

    // Helper method to generate room number
    private String getRoomNumber(int floor, int roomIndex) {
        if (floor == 0) {
            // Ground floor: 001, 002, 003...
            return String.format("%03d", roomIndex);
        } else {
            // Other floors: 101, 102... for 1st floor, 201, 202... for 2nd floor
            return String.format("%d%02d", floor, roomIndex);
        }
    }

    private void updateAvailabilityInfo(Spinner floorSpinner, Spinner sharingSpinner, TextView availabilityInfo) {
        try {
            String selectedFloor = floorSpinner.getSelectedItem().toString();
            String selectedSharing = sharingSpinner.getSelectedItem().toString();

            int availableRooms;
            synchronized (dbLock) {
                availableRooms = dbHelper.getAvailableRooms(selectedFloor, selectedSharing);
            }

            String availabilityText = selectedFloor + " - " + selectedSharing + ":\n" +
                    "Available Rooms: " + availableRooms;

            if (availableRooms > 0) {
                availabilityInfo.setTextColor(Color.parseColor("#4CAF50"));
                availabilityText += " (Available for allocation)";
            } else {
                availabilityInfo.setTextColor(Color.parseColor("#F44336"));
                availabilityText += " (No rooms available)";
            }

            availabilityInfo.setText(availabilityText);
        } catch (Exception e) {
            Log.e(TAG, "Error updating availability info: " + e.getMessage());
            availabilityInfo.setText("Error loading availability information");
            availabilityInfo.setTextColor(Color.parseColor("#F44336"));
        }
    }

    private void refreshUsersList() {
        try {
            synchronized (dbLock) {
                checkedInUsers = dbHelper.getCheckedInUsers();
                pendingCheckInUsers = dbHelper.getPendingCheckInUsers();
            }
            filteredCheckedInUsers.clear();
            filteredCheckedInUsers.addAll(checkedInUsers);
            filteredPendingCheckInUsers.clear();
            filteredPendingCheckInUsers.addAll(pendingCheckInUsers);
            showAllUsers();
        } catch (Exception e) {
            Log.e(TAG, "Error refreshing users list: " + e.getMessage(), e);
            Toast.makeText(this, "Error refreshing data", Toast.LENGTH_SHORT).show();
        }
    }

    private void activateUserId(String userId) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("user_id_active_" + userId, true);
        editor.apply();
    }

    private void deactivateUserId(String userId) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("user_id_active_" + userId, false);
        editor.apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUsersList();
    }

    // Methods moved from BookingActivity
    private void proceedToCheckIn(String[] userDetails) {
        String userId = userDetails[0];
        String userName = userDetails[1];

        if (!isUserProfileComplete(userId)) {
            Toast.makeText(this, "Please complete user profile first", Toast.LENGTH_LONG).show();
            return;
        }

        // Check if floor configuration is complete before proceeding
        if (!isFloorConfigurationComplete()) {
            showFloorConfigurationErrorDialog();
            return;
        }

        // Create a basic booking if not exists
        boolean hasBooking;
        synchronized (dbLock) {
            hasBooking = dbHelper.hasActiveBooking(userId);
        }

        if (!hasBooking) {
            boolean bookingCreated;
            synchronized (dbLock) {
                bookingCreated = dbHelper.createBasicBooking(userId);
            }
            if (!bookingCreated) {
                Toast.makeText(this, "Failed to create booking record", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Show allocation dialog directly
        showAllocationDialog(userDetails);
    }

    private boolean isUserProfileComplete(String userId) {
        UserProfileActivity.UserAdditionalDetails details;
        synchronized (dbLock) {
            details = dbHelper.getUserAdditionalDetails(userId);
        }
        if (details == null) {
            return false;
        }

        return !isEmptyOrNull(details.getEmergencyContact()) &&
                !isEmptyOrNull(details.getEmergencyName()) &&
                !isEmptyOrNull(details.getAddress()) &&
                !isEmptyOrNull(details.getWorkplaceName()) &&
                !isEmptyOrNull(details.getWorkplaceLocation()) &&
                !isEmptyOrNull(details.getReferenceName()) &&
                !isEmptyOrNull(details.getReferenceNumber());
    }

    private boolean isEmptyOrNull(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void handleDirectCheckOut(String[] userDetails) {
        String userId = userDetails[0];
        String userName = userDetails[1];

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm Check-out");
        builder.setMessage("Are you sure you want to check-out " + userName + " (ID: " + userId + ")?\n\nThis action will remove them from active members.");
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton("Confirm Check-out", (dialog, which) -> {
            boolean success;
            synchronized (dbLock) {
                success = dbHelper.directCheckOutUser(userId);
            }
            if (success) {
                deactivateUserId(userId);
                Toast.makeText(this, userName + " checked-out successfully!", Toast.LENGTH_LONG).show();
                refreshUsersList();
            } else {
                Toast.makeText(this, "Failed to check-out user", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void openUserProfile(String[] userDetails) {
        Intent intent = new Intent(CheckInActivity.this, UserProfileActivity.class);
        intent.putExtra("focus_user", true);
        intent.putExtra("user_id", userDetails[0]);
        startActivity(intent);
    }
}