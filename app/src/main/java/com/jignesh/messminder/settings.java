package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

public class settings extends AppCompatActivity {
    private static final String TAG = "SettingsActivity";

    private EditText monMenu, tueMenu, wedMenu, thuMenu, friMenu, satMenu, sunMenu;
    private Spinner mealTypeSpinner;
    private Button saveButton;
    private String[] mealTypes = {"Breakfast", "Lunch", "Dinner"};
    private String currentMealType = "Breakfast";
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

        // Inflate the settings layout
        View contentView = getLayoutInflater().inflate(R.layout.activity_settings, null);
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
            getSupportActionBar().setTitle("Food Schedule");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        mealTypeSpinner = findViewById(R.id.meal_type_spinner);

        monMenu = findViewById(R.id.monmenu);
        tueMenu = findViewById(R.id.tuemenu);
        wedMenu = findViewById(R.id.wedmenu);
        thuMenu = findViewById(R.id.thumenu);
        friMenu = findViewById(R.id.frimenu);
        satMenu = findViewById(R.id.satmenu);
        sunMenu = findViewById(R.id.sunmenu);

        setupMealTypeSpinner();

        loadMenuData();

        saveButton = findViewById(R.id.saveButton);

        // Style all components with borders
        styleSaveButton();
        styleFrameLayouts();
        styleEditTexts();

        saveButton.setOnClickListener(v -> {
            String monday = monMenu.getText().toString().trim();
            String tuesday = tueMenu.getText().toString().trim();
            String wednesday = wedMenu.getText().toString().trim();
            String thursday = thuMenu.getText().toString().trim();
            String friday = friMenu.getText().toString().trim();
            String saturday = satMenu.getText().toString().trim();
            String sunday = sunMenu.getText().toString().trim();

            DBHelper db = new DBHelper(this);

            String mealTypeKey = currentMealType.toLowerCase();

            // Get current timestamp in milliseconds
            String timestamp = String.valueOf(System.currentTimeMillis());

            Log.d(TAG, "=== SAVING MENU ===");
            Log.d(TAG, "Meal Type: " + currentMealType);
            Log.d(TAG, "Timestamp: " + timestamp);

            db.updateSetting("monday_" + mealTypeKey, monday);
            db.updateSetting("monday_" + mealTypeKey + "_timestamp", timestamp);
            Log.d(TAG, "Saved monday_" + mealTypeKey + " = [" + monday + "] with timestamp");

            db.updateSetting("tuesday_" + mealTypeKey, tuesday);
            db.updateSetting("tuesday_" + mealTypeKey + "_timestamp", timestamp);
            Log.d(TAG, "Saved tuesday_" + mealTypeKey + " = [" + tuesday + "] with timestamp");

            db.updateSetting("wednesday_" + mealTypeKey, wednesday);
            db.updateSetting("wednesday_" + mealTypeKey + "_timestamp", timestamp);
            Log.d(TAG, "Saved wednesday_" + mealTypeKey + " = [" + wednesday + "] with timestamp");

            db.updateSetting("thursday_" + mealTypeKey, thursday);
            db.updateSetting("thursday_" + mealTypeKey + "_timestamp", timestamp);
            Log.d(TAG, "Saved thursday_" + mealTypeKey + " = [" + thursday + "] with timestamp");

            db.updateSetting("friday_" + mealTypeKey, friday);
            db.updateSetting("friday_" + mealTypeKey + "_timestamp", timestamp);
            Log.d(TAG, "Saved friday_" + mealTypeKey + " = [" + friday + "] with timestamp");

            db.updateSetting("saturday_" + mealTypeKey, saturday);
            db.updateSetting("saturday_" + mealTypeKey + "_timestamp", timestamp);
            Log.d(TAG, "Saved saturday_" + mealTypeKey + " = [" + saturday + "] with timestamp");

            db.updateSetting("sunday_" + mealTypeKey, sunday);
            db.updateSetting("sunday_" + mealTypeKey + "_timestamp", timestamp);
            Log.d(TAG, "Saved sunday_" + mealTypeKey + " = [" + sunday + "] with timestamp");

            Toast.makeText(this, currentMealType + " schedule saved successfully", Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Style the Save button with black border and #C0C0C0 background
     */
    private void styleSaveButton() {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(Color.parseColor("#C0C0C0")); // Background color
        drawable.setStroke(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                Color.BLACK
        ); // 3dp black border (same as BookingActivity)
        drawable.setCornerRadius(8); // Rounded corners
        saveButton.setBackground(drawable);
        saveButton.setTextColor(Color.BLACK); // Black text
    }

    /**
     * Style all FrameLayouts with #C0C0C0 background and 3dp black border
     * (same as BookingActivity buttons)
     */
    private void styleFrameLayouts() {
        int[] frameLayoutIds = {
                R.id.frame_monday,
                R.id.frame_tuesday,
                R.id.frame_wednesday,
                R.id.frame_thursday,
                R.id.frame_friday,
                R.id.frame_saturday,
                R.id.frame_sunday
        };

        for (int id : frameLayoutIds) {
            FrameLayout frameLayout = findViewById(id);
            if (frameLayout != null) {
                android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
                drawable.setColor(Color.parseColor("#C0C0C0"));
                drawable.setStroke(
                        (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                        Color.BLACK
                ); // 3dp black border
                drawable.setCornerRadius(4);
                frameLayout.setBackground(drawable);
            }
        }
    }


    private void styleEditTexts() {
        EditText[] editTexts = {monMenu, tueMenu, wedMenu, thuMenu, friMenu, satMenu, sunMenu};

        for (EditText editText : editTexts) {
            if (editText != null) {
                android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
                drawable.setColor(Color.WHITE); // White background
                drawable.setStroke(
                        (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                        Color.BLACK
                ); // 3dp black border
                drawable.setCornerRadius(4); // Slightly rounded corners
                editText.setBackground(drawable);
            }
        }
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
                intent = new Intent(settings.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(settings.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(settings.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(settings.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(settings.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(settings.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(settings.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(settings.this, NoticesActivity.class);
                break;

            case "schedule":
                return;

            case "reports":
                intent = new Intent(settings.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(settings.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(settings.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(settings.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(settings.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void setupMealTypeSpinner() {
        // Create custom adapter with white background and black text in dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, mealTypes) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(Color.BLACK);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(Color.BLACK);
                textView.setBackgroundColor(Color.WHITE); // White background for dropdown
                textView.setPadding(30, 20, 30, 20);
                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mealTypeSpinner.setAdapter(adapter);

        mealTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Set text color to black for selected item
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(Color.BLACK);
                }
                currentMealType = mealTypes[position];
                Log.d(TAG, "Meal type changed to: " + currentMealType);
                loadMenuData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadMenuData() {
        DBHelper db = new DBHelper(this);

        String mealTypeKey = currentMealType.toLowerCase();

        Log.d(TAG, "=== LOADING MENU DATA ===");
        Log.d(TAG, "Loading for meal type: " + currentMealType);

        String mondayMenu = db.getSetting("monday_" + mealTypeKey);
        String tuesdayMenu = db.getSetting("tuesday_" + mealTypeKey);
        String wednesdayMenu = db.getSetting("wednesday_" + mealTypeKey);
        String thursdayMenu = db.getSetting("thursday_" + mealTypeKey);
        String fridayMenu = db.getSetting("friday_" + mealTypeKey);
        String saturdayMenu = db.getSetting("saturday_" + mealTypeKey);
        String sundayMenu = db.getSetting("sunday_" + mealTypeKey);

        Log.d(TAG, "Loaded monday_" + mealTypeKey + " = [" + mondayMenu + "]");
        Log.d(TAG, "Loaded tuesday_" + mealTypeKey + " = [" + tuesdayMenu + "]");
        Log.d(TAG, "Loaded wednesday_" + mealTypeKey + " = [" + wednesdayMenu + "]");
        Log.d(TAG, "Loaded thursday_" + mealTypeKey + " = [" + thursdayMenu + "]");
        Log.d(TAG, "Loaded friday_" + mealTypeKey + " = [" + fridayMenu + "]");
        Log.d(TAG, "Loaded saturday_" + mealTypeKey + " = [" + saturdayMenu + "]");
        Log.d(TAG, "Loaded sunday_" + mealTypeKey + " = [" + sundayMenu + "]");

        monMenu.setText(mondayMenu != null ? mondayMenu : "");
        tueMenu.setText(tuesdayMenu != null ? tuesdayMenu : "");
        wedMenu.setText(wednesdayMenu != null ? wednesdayMenu : "");
        thuMenu.setText(thursdayMenu != null ? thursdayMenu : "");
        friMenu.setText(fridayMenu != null ? fridayMenu : "");
        satMenu.setText(saturdayMenu != null ? saturdayMenu : "");
        sunMenu.setText(sundayMenu != null ? sundayMenu : "");
    }
}