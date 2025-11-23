package com.jignesh.messminder;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import android.graphics.Color;
import android.graphics.Typeface;

public class FAQActivity extends AppCompatActivity {

    private ScrollView scrollView;
    private LinearLayout mainLayout;
    private LinearLayout faqContainer;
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
        setupUI();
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
            getSupportActionBar().setTitle("FAQ");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        loadFAQData();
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
                intent = new Intent(FAQActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(FAQActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(FAQActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(FAQActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(FAQActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(FAQActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(FAQActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(FAQActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(FAQActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(FAQActivity.this, ReportsActivity.class);
                break;

            case "faq":
                return;

            case "contact":
                intent = new Intent(FAQActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(FAQActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(FAQActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void setupUI() {
        scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(ContextCompat.getColor(this, android.R.color.white));

        mainLayout = new LinearLayout(this);
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(0, 0, 0, 100);

        createLogoHeader();
        createFAQTitle();

        faqContainer = new LinearLayout(this);
        faqContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        faqContainer.setOrientation(LinearLayout.VERTICAL);
        int containerPadding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics());
        faqContainer.setPadding(containerPadding, 0, containerPadding, 0);
        mainLayout.addView(faqContainer);

        scrollView.addView(mainLayout);
    }

    private void createLogoHeader() {
        // Create header section similar to ContactUsActivity
        LinearLayout headerLayout = new LinearLayout(this);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        headerLayout.setLayoutParams(headerParams);
        headerLayout.setOrientation(LinearLayout.VERTICAL);
        headerLayout.setGravity(android.view.Gravity.CENTER);
        headerLayout.setBackgroundColor(Color.parseColor("#E91E63"));
        headerLayout.setPadding(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics())
        );

        // Logo ImageView
        ImageView logoIcon = new ImageView(this);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 60, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 60, getResources().getDisplayMetrics())
        );
        logoIcon.setLayoutParams(iconParams);
        logoIcon.setImageResource(R.drawable.img);
        logoIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);

        // App Name TextView
        TextView appName = new TextView(this);
        appName.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        appName.setText("Mess Minder");
        appName.setTextSize(18);
        appName.setTextColor(Color.WHITE);
        appName.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams appNameParams = (LinearLayout.LayoutParams) appName.getLayoutParams();
        appNameParams.setMargins(
                0,
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, getResources().getDisplayMetrics()),
                0,
                0
        );
        appName.setLayoutParams(appNameParams);

        // Header Subtitle TextView
        TextView headerSubtitle = new TextView(this);
        headerSubtitle.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        headerSubtitle.setText("FAQ");
        headerSubtitle.setTextSize(14);
        headerSubtitle.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams subtitleParams = (LinearLayout.LayoutParams) headerSubtitle.getLayoutParams();
        subtitleParams.setMargins(
                0,
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2, getResources().getDisplayMetrics()),
                0,
                0
        );
        headerSubtitle.setLayoutParams(subtitleParams);

        headerLayout.addView(logoIcon);
        headerLayout.addView(appName);
        headerLayout.addView(headerSubtitle);
        mainLayout.addView(headerLayout);
    }

    private void createFAQTitle() {
        TextView faqTitle = new TextView(this);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        int horizontalMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics());
        titleParams.setMargins(horizontalMargin, 0, horizontalMargin, 0);
        faqTitle.setLayoutParams(titleParams);
        faqTitle.setText("\n\nFrequently Asked Questions");
        faqTitle.setTextSize(28);
        faqTitle.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light));
        faqTitle.setGravity(android.view.Gravity.CENTER);
        faqTitle.setTypeface(null, android.graphics.Typeface.NORMAL);
        faqTitle.setPadding(0, 0, 0, 30);

        mainLayout.addView(faqTitle);
    }

    private void loadFAQData() {
        String[][] faqData = {
                {
                        "What is the Mess Minder application?",
                        "Messminder™ is an application that allows you to manage your mess digitally! It allows you to create and manage mess menu. You can check-in, collect payments, check bed availability, handle issues and even checkout inmates with a finger tip \n\nAll you have to do is sit back and enjoy its features!"
                },
                {
                        "What is the first thing I need to do after logging in as an admin?",
                        "Once you log in to the Mess Minder application, you need to select the Availability section and set up your PG's structure:" +
                                "\n1. How many floors does your PG have?" +
                                "\n2. How many rooms does your PG have?" +
                                "\n3. What types of room sharing (Single, Double, Triple) does your PG have?" +
                                "\n\nOnce the floors, rooms, and sharing types are set, you can easily check if a room is Available or Occupied."
                },
                {
                        "What is the Booking Activity used for?",
                        "The Booking Activity is where you can view and manage all room booking requests. It allows you to see which inmates have requested a room, approve their bookings, and assign them a specific room and bed."
                },
                {
                        "How do I check a new inmate into their room?",
                        "Use the Check-In Activity to officially register a new inmate into their assigned room. This process confirms their arrival, updates the room's status to \"Occupied,\" and officially starts their stay."
                },
                {
                        "What is the process when an inmate wants to leave?",
                        "When an inmate is ready to leave, you use the Checkout Activity. This process helps you manage their departure, free up their bed, update room availability, and ensure any final payments are settled."
                },
                {
                        "How can I see which rooms and beds are free?",
                        "The Availability Activity provides a complete, real-time overview of your PG's occupancy. You can filter by sharing type to quickly see all available rooms and beds, making it easy to assign new inmates."
                },
                {
                        "Where can I manage inmate payments and fees?",
                        "The Payment Activity is your central hub for all financial transactions. You can view payment history, see pending dues, and record new payments made by inmates for their mess and accommodation fees."
                },
                {
                        "Can I update an inmate's personal information?",
                        "Yes, the User Profile Activity allows you to view and edit an inmate's personal details, such as their contact number, email address, and other relevant information."
                },
                {
                        "How do I send announcements to all inmates?",
                        "You can broadcast important messages and alerts to all users through the Notice Activity. This is the perfect tool for sharing news about menu changes, event schedules, or policy updates."
                },
                {
                        "Where can I set the weekly meal schedule?",
                        "The Settings Activity is designed for this! As an admin, you can set and update the weekly menu for Breakfast, Lunch, and Dinner for every day of the week in one place."
                },
                {
                        "Can I get insights into my PG's performance and finances?",
                        "Absolutely. The Report Activity generates detailed reports on occupancy rates, revenue collection, and other key metrics. These visual reports help you make informed decisions for your business."
                },
        };

        for (String[] faq : faqData) {
            createFAQItem(faq[0], faq[1]);
        }
    }

    private void createFAQItem(String question, String answer) {
        LinearLayout faqItem = new LinearLayout(this);
        LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        itemParams.setMargins(0, 0, 0, 24);
        faqItem.setLayoutParams(itemParams);
        faqItem.setOrientation(LinearLayout.VERTICAL);
        faqItem.setPadding(0, 0, 0, 16);

        TextView questionView = new TextView(this);
        questionView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        questionView.setText(question);
        questionView.setTextSize(18);
        questionView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light));
        questionView.setTypeface(null, android.graphics.Typeface.BOLD);
        questionView.setPadding(0, 0, 0, 12);

        TextView answerView = new TextView(this);
        answerView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        answerView.setText(answer);
        answerView.setTextSize(16);
        answerView.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        answerView.setLineSpacing(4, 1.2f);

        faqItem.addView(questionView);
        faqItem.addView(answerView);
        faqContainer.addView(faqItem);

        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1
        ));
        divider.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        LinearLayout.LayoutParams dividerParams = (LinearLayout.LayoutParams) divider.getLayoutParams();
        dividerParams.setMargins(0, 16, 0, 0);

        faqContainer.addView(divider);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}