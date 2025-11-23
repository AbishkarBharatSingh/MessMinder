package com.jignesh.messminder;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

public class NavigationDrawerHelper {

    private Activity activity;
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    public NavigationDrawerHelper(AppCompatActivity activity, DrawerLayout drawerLayout, LinearLayout navigationDrawer) {
        this.activity = activity;
        this.drawerLayout = drawerLayout;
        this.navigationDrawer = navigationDrawer;
        setupDrawer();
    }

    private void setupDrawer() {
        // Setup ActionBar and Drawer Toggle
        ((AppCompatActivity) activity).getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        toggle = new ActionBarDrawerToggle(activity, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer content
        setupNavigationDrawer();
    }

    public ActionBarDrawerToggle getToggle() {
        return toggle;
    }

    public void closeDrawer() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }

    public boolean isDrawerOpen() {
        return drawerLayout.isDrawerOpen(GravityCompat.START);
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
        LinearLayout headerLayout = new LinearLayout(activity);
        headerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        headerLayout.setOrientation(LinearLayout.VERTICAL);
        headerLayout.setBackgroundColor(Color.parseColor("#D32F2F")); // Red background
        headerLayout.setPadding(32, 64, 32, 32);

        // Profile Image
        ImageView profileImage = new ImageView(activity);
        int imageSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 60, activity.getResources().getDisplayMetrics());
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(imageSize, imageSize);
        profileImage.setLayoutParams(imageParams);
        profileImage.setImageResource(R.drawable.avataar_boy);
        headerLayout.addView(profileImage);

        // Admin Name
        TextView adminName = new TextView(activity);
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
            // Add separator line
            View separator = new View(activity);
            separator.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1
            ));
            separator.setBackgroundColor(Color.parseColor("#E0E0E0"));
            LinearLayout.LayoutParams separatorParams = (LinearLayout.LayoutParams) separator.getLayoutParams();
            separatorParams.setMargins(0, 16, 0, 16);
            separator.setLayoutParams(separatorParams);
            navigationDrawer.addView(separator);

            // Add section title
            TextView sectionTitle = new TextView(activity);
            sectionTitle.setText(sectionName);
            sectionTitle.setTextSize(12);
            sectionTitle.setTextColor(Color.parseColor("#666666"));
            sectionTitle.setTypeface(null, Typeface.BOLD);
            sectionTitle.setPadding(32, 8, 32, 8);
            navigationDrawer.addView(sectionTitle);
        }
    }

    private void addMenuItem(String icon, String title, String action) {
        LinearLayout menuItem = new LinearLayout(activity);
        menuItem.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        menuItem.setOrientation(LinearLayout.HORIZONTAL);
        menuItem.setPadding(32, 24, 32, 24);

        // Set clickable background
        TypedValue outValue = new TypedValue();
        activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
        menuItem.setBackgroundResource(outValue.resourceId);

        // Icon
        TextView iconView = new TextView(activity);
        iconView.setText(icon);
        iconView.setTextSize(18);
        iconView.setLayoutParams(new LinearLayout.LayoutParams(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40, activity.getResources().getDisplayMetrics()),
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        menuItem.addView(iconView);

        // Title
        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTextColor(Color.parseColor("#333333"));
        titleView.setPadding(24, 0, 0, 0);
        menuItem.addView(titleView);

        // Click listener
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
                intent = new Intent(activity, DashboardActivity.class);
                activity.startActivity(intent);
                break;

            case "bookings":
                intent = new Intent(activity, BookingActivity.class);
                activity.startActivity(intent);
                break;

            case "checkin":
                intent = new Intent(activity, CheckInActivity.class);
                activity.startActivity(intent);
                break;

            case "checkout":
                intent = new Intent(activity, CheckoutsActivity.class);
                activity.startActivity(intent);
                break;

            case "availability":
                intent = new Intent(activity, AvailabilityActivity.class);
                activity.startActivity(intent);
                break;

            case "payments":
                intent = new Intent(activity, PaymentActivity.class);
                activity.startActivity(intent);
                break;

            case "PG profile":
                intent = new Intent(activity, UserProfileActivity.class);
                activity.startActivity(intent);
                break;

            case "notices":
                intent = new Intent(activity, NoticesActivity.class);
                activity.startActivity(intent);
                break;

            case "schedule":
                activity.startActivity(new Intent(activity, settings.class));
                break;

            case "reports":
                intent = new Intent(activity, ReportsActivity.class);
                activity.startActivity(intent);
                break;

            case "faq":
                intent = new Intent(activity, FAQActivity.class);
                activity.startActivity(intent);
                break;

            case "contact":
                intent = new Intent(activity, ContactUsActivity.class);
                activity.startActivity(intent);
                break;

            case "issues":
                Log.d("NavigationDrawer", "Issues menu clicked");
                intent = new Intent(activity, IssuesActivity.class);
                Log.d("NavigationDrawer", "Starting IssuesActivity");
                activity.startActivity(intent);
                break;

            case "about":
                intent = new Intent(activity, AboutActivity.class);
                activity.startActivity(intent);
                break;

            default:
                Toast.makeText(activity, title + " clicked", Toast.LENGTH_SHORT).show();
                break;
        }
    }
}