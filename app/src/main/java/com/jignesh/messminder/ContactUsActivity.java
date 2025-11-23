package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;

public class ContactUsActivity extends AppCompatActivity {

    private static final String TAG = "ContactUsActivity";
    private static final String PHONE_NUMBER = "+91 8600658569";
    private static final String EMAIL_ADDRESS = "desk.messminder@gmail.com";
    private static final String PHYSICAL_ADDRESS = "Altamount Road, Cumballa Hill, Mumbai-400026";
    private static final String FACEBOOK_URL = "https://facebook.com/messminder";
    private static final String INSTAGRAM_URL = "https://instagram.com/messminder";
    private static final String X_URL = "https://x.com/MessM68330";
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "ContactUsActivity onCreate() started");

        // Create main drawer layout
        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));

        // Inflate the contact us layout
        android.view.View contentView = getLayoutInflater().inflate(R.layout.activity_contact_us, null);
        drawerLayout.addView(contentView);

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
            getSupportActionBar().setTitle("Contact Us");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        setupContactCards();
        setupSocialMediaButtons();

        Log.d(TAG, "ContactUsActivity setup complete");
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
                intent = new Intent(ContactUsActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(ContactUsActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(ContactUsActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(ContactUsActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(ContactUsActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(ContactUsActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(ContactUsActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(ContactUsActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(ContactUsActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(ContactUsActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(ContactUsActivity.this, FAQActivity.class);
                break;

            case "contact":
                return;

            case "issues":
                intent = new Intent(ContactUsActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(ContactUsActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void setupContactCards() {
        CardView phoneCard = findViewById(R.id.card_phone);
        if (phoneCard != null) {
            phoneCard.setOnClickListener(v -> {
                Log.d(TAG, "Phone card clicked");
                openDialer(PHONE_NUMBER);
            });
        } else {
            Log.e(TAG, "Phone card not found in layout");
        }

        CardView emailCard = findViewById(R.id.card_email);
        if (emailCard != null) {
            emailCard.setOnClickListener(v -> {
                Log.d(TAG, "Email card clicked");
                openEmail(EMAIL_ADDRESS);
            });
        } else {
            Log.e(TAG, "Email card not found in layout");
        }

        CardView addressCard = findViewById(R.id.card_address);
        if (addressCard != null) {
            addressCard.setOnClickListener(v -> {
                Log.d(TAG, "Address card clicked");
                openMap(PHYSICAL_ADDRESS);
            });
        } else {
            Log.e(TAG, "Address card not found in layout");
        }
    }

    private void setupSocialMediaButtons() {
        // Facebook Button
        LinearLayout facebookButton = findViewById(R.id.btn_facebook);
        if (facebookButton != null) {
            facebookButton.setOnClickListener(v -> {
                Log.d(TAG, "Facebook button clicked");
                openUrl(FACEBOOK_URL, "Facebook");
            });
        } else {
            Log.e(TAG, "Facebook button not found - check XML for android:id=\"@+id/btn_facebook\"");
        }

        // Instagram Button
        LinearLayout instagramButton = findViewById(R.id.btn_instagram);
        if (instagramButton != null) {
            instagramButton.setOnClickListener(v -> {
                Log.d(TAG, "Instagram button clicked");
                openUrl(INSTAGRAM_URL, "Instagram");
            });
        } else {
            Log.e(TAG, "Instagram button not found - check XML for android:id=\"@+id/btn_instagram\"");
        }

        // Twitter/X Button
        LinearLayout twitterButton = findViewById(R.id.btn_twitter);
        if (twitterButton != null) {
            twitterButton.setOnClickListener(v -> {
                Log.d(TAG, "Twitter button clicked");
                openUrl(X_URL, "Twitter");
            });
        } else {
            Log.e(TAG, "Twitter button not found - check XML for android:id=\"@+id/btn_twitter\"");
        }

        Log.d(TAG, "All social media buttons setup complete");
    }

    private void openDialer(String phoneNumber) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phoneNumber.replaceAll("[^0-9+]", "")));
            startActivity(intent);
            Log.d(TAG, "Dialer opened successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error opening dialer: " + e.getMessage());
            Toast.makeText(this, "Unable to open phone dialer", Toast.LENGTH_SHORT).show();
        }
    }

    private void openEmail(String email) {
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:" + email));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Inquiry from Mess Minder App");
            startActivity(intent);
            Log.d(TAG, "Email app opened successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error opening email: " + e.getMessage());
            Toast.makeText(this, "Unable to open email app", Toast.LENGTH_SHORT).show();
        }
    }

    private void openMap(String address) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("geo:0,0?q=" + Uri.encode(address)));
            startActivity(intent);
            Log.d(TAG, "Map opened successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error opening map: " + e.getMessage());
            Toast.makeText(this, "Unable to open map", Toast.LENGTH_SHORT).show();
        }
    }

    private void openUrl(String url, String platformName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
            Log.d(TAG, platformName + " opened successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error opening " + platformName + ": " + e.getMessage());
            Toast.makeText(this, "Unable to open " + platformName, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ContactUsActivity destroyed");
    }
}