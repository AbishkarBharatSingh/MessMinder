package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {
    private DBHelper dbHelper;
    private LinearLayout mainContainer;
    private List<String[]> usersList;
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    // 24 hours in milliseconds
    private static final long TWENTY_FOUR_HOURS = 24 * 60 * 60 * 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DBHelper(this);
        usersList = dbHelper.getAllUsers();

        // Create main drawer layout programmatically
        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));

        // Create main content with ScrollView
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(Color.parseColor("#F5F5F5"));

        mainContainer = new LinearLayout(this);
        mainContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        mainContainer.setOrientation(LinearLayout.VERTICAL);
        mainContainer.setPadding(12, 12, 12, 12);

        scrollView.addView(mainContainer);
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
            getSupportActionBar().setTitle("Dashboard");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        // Show dashboard content
        showDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboardData();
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

        // Admin Profile Header
        View headerView = createProfileHeader();
        navigationDrawer.addView(headerView);

        // Main Menu Items
        addMenuSection("Main");
        addMenuItem("📊", "Dashboard", "dashboard");
        addMenuItem("📅", "Bookings", "bookings");
        addMenuItem("🏨", "Check-in", "checkin");
        addMenuItem("🏨", "Check-out", "checkout");
        addMenuItem("✅", "Availability", "availability");

        // Payments Section
        addMenuSection("Payments");
        addMenuItem("💰", "Payments", "payments");

        // Management Section
        addMenuSection("Manage");
        addMenuItem("👤", "PG Profile", "PG profile");
        addMenuItem("📢", "Notices", "notices");
        addMenuItem("⏰", "Schedule", "schedule");
        addMenuItem("📈", "Reports", "reports");

        // Support Section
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
                return;

            case "bookings":
                intent = new Intent(DashboardActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(DashboardActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(DashboardActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(DashboardActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(DashboardActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(DashboardActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(DashboardActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(DashboardActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(DashboardActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(DashboardActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(DashboardActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(DashboardActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(DashboardActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void refreshDashboardData() {
        try {
            usersList = dbHelper.getAllUsers();
            showDashboard();
            Log.d("DashboardActivity", "Dashboard data refreshed");
        } catch (Exception e) {
            Log.e("DashboardActivity", "Error refreshing dashboard data: " + e.getMessage());
        }
    }

    private void showDashboard() {
        mainContainer.removeAllViews();

        addSectionBox("Register User", this::showUserRegistrationStats);
        addSectionBox("Payment Status", this::showPaymentStatus);
        addSectionBox("Availability Room", this::showRoomAvailability);
        addSectionBox("Booking Status", this::showBookingStatus);
        addSectionBox("Food Schedule", this::showFoodSchedule);
    }

    private void addSectionBox(String title, Runnable contentBuilder) {
        // Create container with white background and dark black border
        LinearLayout sectionContainer = new LinearLayout(this);
        LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        containerParams.setMargins(8, 20, 8, 32);
        sectionContainer.setLayoutParams(containerParams);
        sectionContainer.setOrientation(LinearLayout.VERTICAL);
        sectionContainer.setBackgroundColor(Color.WHITE);

        // Create darker black border drawable
        GradientDrawable border = new GradientDrawable();
        border.setColor(Color.WHITE);
        border.setStroke(5, Color.parseColor("#000000"));
        border.setCornerRadius(8);
        sectionContainer.setBackground(border);

        sectionContainer.setPadding(16, 20, 16, 20);

        // Add section title
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText(title);
        sectionTitle.setTextSize(20);
        sectionTitle.setTypeface(null, Typeface.BOLD);
        sectionTitle.setTextColor(Color.parseColor("#2C3E50"));
        sectionTitle.setGravity(android.view.Gravity.CENTER);
        sectionTitle.setPadding(0, 0, 0, 16);
        sectionContainer.addView(sectionTitle);

        // Add to main container first
        mainContainer.addView(sectionContainer);

        // Temporarily set mainContainer to sectionContainer for content building
        LinearLayout originalContainer = mainContainer;
        mainContainer = sectionContainer;
        contentBuilder.run();
        mainContainer = originalContainer;
    }

    private void showUserRegistrationStats() {
        int totalMembers = usersList.size();
        int newMembers = getNewMembersCount();
        int oldMembers = totalMembers - newMembers;

        LinearLayout horizontalLayout = new LinearLayout(this);
        horizontalLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        horizontalLayout.setOrientation(LinearLayout.HORIZONTAL);
        horizontalLayout.setWeightSum(3);
        horizontalLayout.setPadding(0, 0, 0, 0);

        addHorizontalCard(horizontalLayout, "New Member", String.valueOf(newMembers), Color.parseColor("#4CAF50"));
        addHorizontalCard(horizontalLayout, "Total Member", String.valueOf(totalMembers), Color.parseColor("#2196F3"));
        addHorizontalCard(horizontalLayout, "Old Member", String.valueOf(oldMembers), Color.parseColor("#FF9800"));

        mainContainer.addView(horizontalLayout);
    }

    private void showPaymentStatus() {
        int totalMembers = usersList.size();
        String currentMonth = getCurrentMonth();
        int paidMembers = getPaidMembersCount(currentMonth);
        int unpaidMembers = totalMembers - paidMembers;

        LinearLayout horizontalLayout = new LinearLayout(this);
        horizontalLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        horizontalLayout.setOrientation(LinearLayout.HORIZONTAL);
        horizontalLayout.setWeightSum(3);
        horizontalLayout.setPadding(0, 0, 0, 0);

        addHorizontalCard(horizontalLayout, "Paid Member", String.valueOf(paidMembers), Color.parseColor("#4CAF50"));
        addHorizontalCard(horizontalLayout, "Total Member", String.valueOf(totalMembers), Color.parseColor("#2196F3"));
        addHorizontalCard(horizontalLayout, "Unpaid Member", String.valueOf(unpaidMembers), Color.parseColor("#F44336"));

        mainContainer.addView(horizontalLayout);
    }

    private void showRoomAvailability() {
        Map<String, Integer> roomStats = getRoomAvailabilityStats();

        LinearLayout availableRow = new LinearLayout(this);
        availableRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        availableRow.setOrientation(LinearLayout.HORIZONTAL);
        availableRow.setWeightSum(3);
        availableRow.setPadding(0, 0, 0, 0);

        addHorizontalCard(availableRow, "Available 1-sharing", String.valueOf(roomStats.get("available_single")), Color.parseColor("#4CAF50"));
        addHorizontalCard(availableRow, "Available 2-sharing", String.valueOf(roomStats.get("available_double")), Color.parseColor("#4CAF50"));
        addHorizontalCard(availableRow, "Available 3-sharing", String.valueOf(roomStats.get("available_triple")), Color.parseColor("#4CAF50"));

        mainContainer.addView(availableRow);

        // Add spacing between rows
        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 14
        ));
        mainContainer.addView(spacer);

        LinearLayout occupiedRow = new LinearLayout(this);
        occupiedRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        occupiedRow.setOrientation(LinearLayout.HORIZONTAL);
        occupiedRow.setWeightSum(3);
        occupiedRow.setPadding(0, 0, 0, 0);

        addHorizontalCard(occupiedRow, "Occupied 1-sharing", String.valueOf(roomStats.get("occupied_single")), Color.parseColor("#F44336"));
        addHorizontalCard(occupiedRow, "Occupied 2-sharing", String.valueOf(roomStats.get("occupied_double")), Color.parseColor("#F44336"));
        addHorizontalCard(occupiedRow, "Occupied 3-sharing", String.valueOf(roomStats.get("occupied_triple")), Color.parseColor("#F44336"));

        mainContainer.addView(occupiedRow);
    }

    private void showBookingStatus() {
        try {
            List<String[]> checkedInUsers = dbHelper.getCheckedInUsers();
            List<String[]> checkedOutUsers = dbHelper.getCheckedOutUsers();
            int totalMembers = usersList != null ? usersList.size() : 0;

            LinearLayout horizontalLayout = new LinearLayout(this);
            horizontalLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            horizontalLayout.setOrientation(LinearLayout.HORIZONTAL);
            horizontalLayout.setWeightSum(3);
            horizontalLayout.setPadding(0, 0, 0, 0);

            int checkedInCount = (checkedInUsers != null) ? checkedInUsers.size() : 0;
            addHorizontalCard(horizontalLayout, "Check-in", String.valueOf(checkedInCount), Color.parseColor("#4CAF50"));

            addHorizontalCard(horizontalLayout, "Total Member", String.valueOf(totalMembers), Color.parseColor("#2196F3"));

            int checkedOutCount = (checkedOutUsers != null) ? checkedOutUsers.size() : 0;
            addHorizontalCard(horizontalLayout, "Check-out", String.valueOf(checkedOutCount), Color.parseColor("#FF9800"));

            mainContainer.addView(horizontalLayout);
        } catch (Exception e) {
            e.printStackTrace();
            LinearLayout horizontalLayout = new LinearLayout(this);
            horizontalLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            horizontalLayout.setOrientation(LinearLayout.HORIZONTAL);
            horizontalLayout.setWeightSum(3);
            horizontalLayout.setPadding(0, 0, 0, 0);

            addHorizontalCard(horizontalLayout, "Check-in", "0", Color.parseColor("#4CAF50"));
            addHorizontalCard(horizontalLayout, "Total Member", "0", Color.parseColor("#2196F3"));
            addHorizontalCard(horizontalLayout, "Check-out", "0", Color.parseColor("#FF9800"));

            mainContainer.addView(horizontalLayout);
        }
    }

    private void showFoodSchedule() {
        String breakfastStatus = getScheduleStatus("breakfast");
        String lunchStatus = getScheduleStatus("lunch");
        String dinnerStatus = getScheduleStatus("dinner");

        LinearLayout horizontalLayout = new LinearLayout(this);
        horizontalLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        horizontalLayout.setOrientation(LinearLayout.HORIZONTAL);
        horizontalLayout.setWeightSum(3);
        horizontalLayout.setPadding(0, 0, 0, 0);

        addHorizontalCard(horizontalLayout, "Breakfast", breakfastStatus,
                breakfastStatus.equals("YES") ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));

        addHorizontalCard(horizontalLayout, "Lunch", lunchStatus,
                lunchStatus.equals("YES") ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));

        addHorizontalCard(horizontalLayout, "Dinner", dinnerStatus,
                dinnerStatus.equals("YES") ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));

        mainContainer.addView(horizontalLayout);
    }

    private void addHorizontalCard(LinearLayout parentLayout, String title, String value, int bgColor) {
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardLayoutParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        cardLayoutParams.setMargins(8, 8, 8, 8);
        cardView.setLayoutParams(cardLayoutParams);
        cardView.setRadius(8);
        cardView.setCardElevation(2);

        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        innerLayout.setOrientation(LinearLayout.VERTICAL);
        innerLayout.setPadding(12, 16, 12, 16);

        // Add black border to inner cards
        GradientDrawable cardBorder = new GradientDrawable();
        cardBorder.setColor(bgColor);
        cardBorder.setStroke(2, Color.parseColor("#000000"));
        cardBorder.setCornerRadius(8);
        innerLayout.setBackground(cardBorder);

        TextView titleTv = new TextView(this);
        titleTv.setText(title);
        titleTv.setTextSize(11);
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTypeface(null, Typeface.BOLD);
        titleTv.setGravity(android.view.Gravity.CENTER);

        TextView valueTv = new TextView(this);
        valueTv.setText(value);
        valueTv.setTextSize(20);
        valueTv.setTextColor(Color.WHITE);
        valueTv.setTypeface(null, Typeface.BOLD);
        valueTv.setPadding(0, 8, 0, 0);
        valueTv.setGravity(android.view.Gravity.CENTER);

        innerLayout.addView(titleTv);
        innerLayout.addView(valueTv);
        cardView.addView(innerLayout);
        parentLayout.addView(cardView);
    }

    private String getCurrentMonth() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM", Locale.getDefault());
        return dateFormat.format(new Date());
    }

    private int getNewMembersCount() {
        try {
            List<String[]> newUsers = dbHelper.getNewRegisteredUsers();
            return newUsers != null ? newUsers.size() : 0;
        } catch (Exception e) {
            e.printStackTrace();
            return (int) Math.ceil(usersList.size() * 0.2);
        }
    }

    private int getPaidMembersCount(String month) {
        int paidCount = 0;
        try {
            for (String[] user : usersList) {
                if (user != null && user.length > 2 && user[2] != null) {
                    String email = user[2];
                    String[] paymentDetails = dbHelper.getPaymentDetails(email, month);
                    if (paymentDetails != null && paymentDetails.length > 2 &&
                            paymentDetails[2] != null && paymentDetails[2].equals("1")) {
                        paidCount++;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return paidCount;
    }

    private Map<String, Integer> getRoomAvailabilityStats() {
        Map<String, Integer> stats = new HashMap<>();

        stats.put("available_single", 0);
        stats.put("available_double", 0);
        stats.put("available_triple", 0);
        stats.put("occupied_single", 0);
        stats.put("occupied_double", 0);
        stats.put("occupied_triple", 0);

        try {
            List<String[]> availabilityData = dbHelper.getAllRoomAvailability();

            for (String[] data : availabilityData) {
                if (data.length >= 4) {
                    String floor = data[0];
                    String sharingType = data[1];
                    int availableRooms = Integer.parseInt(data[2]);
                    int totalRooms = Integer.parseInt(data[3]);
                    int occupiedRooms = totalRooms - availableRooms;

                    if (sharingType.equals("1-sharing")) {
                        stats.put("available_single", stats.get("available_single") + availableRooms);
                        stats.put("occupied_single", stats.get("occupied_single") + occupiedRooms);
                    } else if (sharingType.equals("2-sharing")) {
                        stats.put("available_double", stats.get("available_double") + availableRooms);
                        stats.put("occupied_double", stats.get("occupied_double") + occupiedRooms);
                    } else if (sharingType.equals("3-sharing")) {
                        stats.put("available_triple", stats.get("available_triple") + availableRooms);
                        stats.put("occupied_triple", stats.get("occupied_triple") + occupiedRooms);
                    }
                }
            }

            Log.d("DashboardActivity", "Room stats updated - Available: " +
                    stats.get("available_single") + "/" + stats.get("available_double") + "/" + stats.get("available_triple") +
                    ", Occupied: " + stats.get("occupied_single") + "/" + stats.get("occupied_double") + "/" + stats.get("occupied_triple"));

        } catch (Exception e) {
            Log.e("DashboardActivity", "Error getting room availability stats: " + e.getMessage());
            e.printStackTrace();
        }

        return stats;
    }

    /**
     * Modified method to check if schedule is set AND within 24 hours
     */
    private String getScheduleStatus(String mealType) {
        try {
            Calendar now = Calendar.getInstance();
            int dayOfWeek = now.get(Calendar.DAY_OF_WEEK);

            String dayName = "";
            switch (dayOfWeek) {
                case Calendar.MONDAY:
                    dayName = "monday";
                    break;
                case Calendar.TUESDAY:
                    dayName = "tuesday";
                    break;
                case Calendar.WEDNESDAY:
                    dayName = "wednesday";
                    break;
                case Calendar.THURSDAY:
                    dayName = "thursday";
                    break;
                case Calendar.FRIDAY:
                    dayName = "friday";
                    break;
                case Calendar.SATURDAY:
                    dayName = "saturday";
                    break;
                case Calendar.SUNDAY:
                    dayName = "sunday";
                    break;
            }

            String settingKey = dayName + "_" + mealType.toLowerCase();
            String timestampKey = settingKey + "_timestamp";

            String menuItem = dbHelper.getSetting(settingKey);
            String timestampStr = dbHelper.getSetting(timestampKey);

            Log.d("DashboardActivity", "=== CHECKING SCHEDULE STATUS ===");
            Log.d("DashboardActivity", "Day of Week: " + dayOfWeek);
            Log.d("DashboardActivity", "Day Name: " + dayName);
            Log.d("DashboardActivity", "Meal Type: " + mealType);
            Log.d("DashboardActivity", "Setting Key: " + settingKey);
            Log.d("DashboardActivity", "Menu Item Retrieved: [" + menuItem + "]");
            Log.d("DashboardActivity", "Timestamp Retrieved: [" + timestampStr + "]");

            // Check if menu item exists and is not empty
            if (menuItem == null || menuItem.isEmpty() || menuItem.trim().isEmpty()) {
                Log.d("DashboardActivity", "Status: NO (menu is null or empty)");
                return "NO";
            }

            // Check if timestamp exists
            if (timestampStr == null || timestampStr.isEmpty()) {
                Log.d("DashboardActivity", "Status: NO (no timestamp found)");
                return "NO";
            }

            // Parse the timestamp and check if it's within 24 hours
            try {
                long savedTimestamp = Long.parseLong(timestampStr);
                long currentTimestamp = System.currentTimeMillis();
                long timeDifference = currentTimestamp - savedTimestamp;

                Log.d("DashboardActivity", "Saved Timestamp: " + savedTimestamp);
                Log.d("DashboardActivity", "Current Timestamp: " + currentTimestamp);
                Log.d("DashboardActivity", "Time Difference (ms): " + timeDifference);
                Log.d("DashboardActivity", "Time Difference (hours): " + (timeDifference / (1000 * 60 * 60)));

                // If more than 24 hours have passed, return NO
                if (timeDifference > TWENTY_FOUR_HOURS) {
                    Log.d("DashboardActivity", "Status: NO (more than 24 hours have passed)");
                    return "NO";
                }

                // Within 24 hours and menu is set
                Log.d("DashboardActivity", "Status: YES (menu set and within 24 hours)");
                return "YES";

            } catch (NumberFormatException e) {
                Log.e("DashboardActivity", "Error parsing timestamp: " + e.getMessage());
                return "NO";
            }

        } catch (Exception e) {
            Log.e("DashboardActivity", "Error getting schedule status: " + e.getMessage());
            e.printStackTrace();
            return "NO";
        }
    }
}