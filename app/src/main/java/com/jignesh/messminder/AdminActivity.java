package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

public class AdminActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;

    // Menu item references
    private LinearLayout menuDashboard, menuBookings, menuCheckin, menuCheckout,
            menuAvailability, menuPayments, menuPgProfile, menuNotices,
            menuSchedule, menuReports, menuFaq, menuContact, menuIssues, menuAbout;

    private LinearLayout currentSelectedMenu = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_drawer);

        drawerLayout = findViewById(R.id.drawer_layout);

        // Setup ActionBar and Drawer Toggle
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Initialize menu items
        initializeMenuItems();

        // Load dashboard as default
        loadDashboard();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (toggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void initializeMenuItems() {
        // Find all menu items
        menuDashboard = findViewById(R.id.menu_dashboard);
        menuBookings = findViewById(R.id.menu_bookings);
        menuCheckin = findViewById(R.id.menu_checkin);
        menuCheckout = findViewById(R.id.menu_checkout);
        menuAvailability = findViewById(R.id.menu_availability);
        menuPayments = findViewById(R.id.menu_payments);
        menuPgProfile = findViewById(R.id.menu_pg_profile);
        menuNotices = findViewById(R.id.menu_notices);
        menuSchedule = findViewById(R.id.menu_schedule);
        menuReports = findViewById(R.id.menu_reports);
        menuFaq = findViewById(R.id.menu_faq);
        menuContact = findViewById(R.id.menu_contact);
        menuIssues = findViewById(R.id.menu_issues);
        menuAbout = findViewById(R.id.menu_about);

        // Set click listeners
        menuDashboard.setOnClickListener(v -> {
            highlightMenuItem(menuDashboard);
            handleMenuItemClick("dashboard", "Dashboard");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuBookings.setOnClickListener(v -> {
            highlightMenuItem(menuBookings);
            handleMenuItemClick("bookings", "Bookings");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuCheckin.setOnClickListener(v -> {
            highlightMenuItem(menuCheckin);
            handleMenuItemClick("checkin", "Check-in");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuCheckout.setOnClickListener(v -> {
            highlightMenuItem(menuCheckout);
            handleMenuItemClick("checkout", "Check-out");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuAvailability.setOnClickListener(v -> {
            highlightMenuItem(menuAvailability);
            handleMenuItemClick("availability", "Availability");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuPayments.setOnClickListener(v -> {
            highlightMenuItem(menuPayments);
            handleMenuItemClick("payments", "Payments");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuPgProfile.setOnClickListener(v -> {
            highlightMenuItem(menuPgProfile);
            handleMenuItemClick("PG profile", "PG Profile");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuNotices.setOnClickListener(v -> {
            highlightMenuItem(menuNotices);
            handleMenuItemClick("notices", "Notices");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuSchedule.setOnClickListener(v -> {
            highlightMenuItem(menuSchedule);
            handleMenuItemClick("schedule", "Schedule");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuReports.setOnClickListener(v -> {
            highlightMenuItem(menuReports);
            handleMenuItemClick("reports", "Reports");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuFaq.setOnClickListener(v -> {
            highlightMenuItem(menuFaq);
            handleMenuItemClick("faq", "FAQ");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuContact.setOnClickListener(v -> {
            highlightMenuItem(menuContact);
            handleMenuItemClick("contact", "Contact Us");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuIssues.setOnClickListener(v -> {
            highlightMenuItem(menuIssues);
            handleMenuItemClick("issues", "Issues");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        menuAbout.setOnClickListener(v -> {
            highlightMenuItem(menuAbout);
            handleMenuItemClick("about", "About");
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        // Highlight dashboard by default
        highlightMenuItem(menuDashboard);
    }

    private void highlightMenuItem(LinearLayout menuItem) {
        if (currentSelectedMenu != null) {
            currentSelectedMenu.setBackgroundColor(Color.TRANSPARENT);
        }

        menuItem.setBackgroundColor(Color.parseColor("#E3F2FD"));
        currentSelectedMenu = menuItem;
    }

    private void handleMenuItemClick(String action, String title) {
        Intent intent = null;

        switch (action) {
            case "dashboard":
                intent = new Intent(AdminActivity.this, DashboardActivity.class);
                startActivity(intent);
                break;

            case "bookings":
                intent = new Intent(AdminActivity.this, BookingActivity.class);
                startActivity(intent);
                break;

            case "checkin":
                intent = new Intent(AdminActivity.this, CheckInActivity.class);
                startActivity(intent);
                break;

            case "checkout":
                intent = new Intent(AdminActivity.this, CheckoutsActivity.class);
                startActivity(intent);
                break;

            case "availability":
                intent = new Intent(AdminActivity.this, AvailabilityActivity.class);
                startActivity(intent);
                break;

            case "payments":
                intent = new Intent(AdminActivity.this, PaymentActivity.class);
                startActivity(intent);
                break;

            case "PG profile":
                intent = new Intent(AdminActivity.this, UserProfileActivity.class);
                startActivity(intent);
                break;

            case "notices":
                intent = new Intent(AdminActivity.this, NoticesActivity.class);
                startActivity(intent);
                break;

            case "schedule":
                startActivity(new Intent(AdminActivity.this, settings.class));
                break;

            case "reports":
                intent = new Intent(AdminActivity.this, ReportsActivity.class);
                startActivity(intent);
                break;

            case "faq":
                intent = new Intent(AdminActivity.this, FAQActivity.class);
                startActivity(intent);
                break;

            case "contact":
                intent = new Intent(AdminActivity.this, ContactUsActivity.class);
                startActivity(intent);
                break;

            case "issues":
                Log.d("AdminActivity", "Issues menu clicked");
                intent = new Intent(AdminActivity.this, IssuesActivity.class);
                Log.d("AdminActivity", "Starting IssuesActivity");
                startActivity(intent);
                break;

            case "about":
                intent = new Intent(AdminActivity.this, AboutActivity.class);
                startActivity(intent);
                break;

            default:
                Toast.makeText(this, title + " clicked", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void loadDashboard() {
        Intent intent = new Intent(AdminActivity.this, DashboardActivity.class);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
