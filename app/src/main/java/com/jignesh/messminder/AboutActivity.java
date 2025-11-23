package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AboutActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create main drawer layout
        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));

        // Create main content
        LinearLayout mainLayout = createMainLayout();
        drawerLayout.addView(mainLayout);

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
            getSupportActionBar().setTitle("About");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();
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

        android.view.View headerView = createProfileHeader();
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

    private android.view.View createProfileHeader() {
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
            android.view.View separator = new android.view.View(this);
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
                intent = new Intent(AboutActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(AboutActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(AboutActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(AboutActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(AboutActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(AboutActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(AboutActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(AboutActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(AboutActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(AboutActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(AboutActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(AboutActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(AboutActivity.this, IssuesActivity.class);
                break;

            case "about":
                return;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private LinearLayout createMainLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.parseColor("#F5F5F5"));
        mainLayout.setGravity(Gravity.CENTER);

        int padding = dpToPx(32);
        mainLayout.setPadding(padding, padding, padding, padding);

        TextView appTitle = createAppTitle();
        mainLayout.addView(appTitle);

        TextView versionText = createVersionText();
        mainLayout.addView(versionText);

        mainLayout.addView(createSpacer(48));

        ImageView appIcon = createAppIcon();
        mainLayout.addView(appIcon);

        mainLayout.addView(createSpacer(64));

        TextView copyrightText = createCopyrightText();
        mainLayout.addView(copyrightText);

        TextView rightsText = createRightsText();
        mainLayout.addView(rightsText);

        return mainLayout;
    }

    private TextView createAppTitle() {
        TextView appTitle = new TextView(this);
        appTitle.setText("Mess Minder");
        appTitle.setTextSize(32);
        appTitle.setTextColor(Color.parseColor("#333333"));
        appTitle.setTypeface(null, Typeface.NORMAL);
        appTitle.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER_HORIZONTAL;
        appTitle.setLayoutParams(params);

        return appTitle;
    }

    private TextView createVersionText() {
        TextView versionText = new TextView(this);
        versionText.setText("Version 8.3.0-release");
        versionText.setTextSize(16);
        versionText.setTextColor(Color.parseColor("#888888"));
        versionText.setTypeface(null, Typeface.NORMAL);
        versionText.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dpToPx(8);
        versionText.setLayoutParams(params);

        return versionText;
    }

    private ImageView createAppIcon() {
        ImageView appIcon = new ImageView(this);
        appIcon.setBackgroundResource(R.drawable.ic_launcher);

        int iconSize = dpToPx(120);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(iconSize, iconSize);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        appIcon.setLayoutParams(params);

        int iconPadding = dpToPx(32);
        appIcon.setPadding(iconPadding, iconPadding, iconPadding, iconPadding);

        return appIcon;
    }

    private TextView createCopyrightText() {
        TextView copyrightText = new TextView(this);
        copyrightText.setText("© 2017-2025 Conceptive Minds");
        copyrightText.setTextSize(14);
        copyrightText.setTextColor(Color.parseColor("#888888"));
        copyrightText.setTypeface(null, Typeface.NORMAL);
        copyrightText.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER_HORIZONTAL;
        copyrightText.setLayoutParams(params);

        return copyrightText;
    }

    private TextView createRightsText() {
        TextView rightsText = new TextView(this);
        rightsText.setText("All rights reserved");
        rightsText.setTextSize(14);
        rightsText.setTextColor(Color.parseColor("#888888"));
        rightsText.setTypeface(null, Typeface.NORMAL);
        rightsText.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dpToPx(4);
        rightsText.setLayoutParams(params);

        return rightsText;
    }

    private TextView createSpacer(int heightDp) {
        TextView spacer = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(heightDp)
        );
        spacer.setLayoutParams(params);
        return spacer;
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density);
    }
}