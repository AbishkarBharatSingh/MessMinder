package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BookingActivity extends AppCompatActivity {
    private static final String TAG = "BookingActivity";
    private static final int USER_PROFILE_REQUEST_CODE = 1001;
    private DBHelper dbHelper;
    private LinearLayout mainContainer;
    private List<String[]> usersList;
    private List<String[]> filteredUsersList;
    private EditText searchEditText;
    private SharedPreferences sharedPreferences;
    private String pendingAction;
    private String[] pendingUserDetails;
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DBHelper(this);
        usersList = dbHelper.getAllUsersWithBookingStatus();
        filteredUsersList = new ArrayList<>(usersList);
        sharedPreferences = getSharedPreferences("MessMinderPrefs", MODE_PRIVATE);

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
            getSupportActionBar().setTitle("Booking Management");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        setupSearchBar();
        showUsers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUsersList();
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
                intent = new Intent(BookingActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                return;

            case "checkin":
                intent = new Intent(BookingActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(BookingActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(BookingActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(BookingActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(BookingActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(BookingActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(BookingActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(BookingActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(BookingActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(BookingActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(BookingActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(BookingActivity.this, AboutActivity.class);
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
        searchEditText.setHint("Search by Name or User ID...");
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
        filteredUsersList.clear();
        if (searchText.isEmpty()) {
            filteredUsersList.addAll(usersList);
        } else {
            for (String[] user : usersList) {
                String name = user.length > 1 ? user[1].toLowerCase() : "";
                String userId = user.length > 0 ? user[0].toLowerCase() : "";

                if (name.contains(searchText.toLowerCase()) ||
                        userId.contains(searchText.toLowerCase())) {
                    filteredUsersList.add(user);
                }
            }
        }
        showUsers();
    }

    private void showUsers() {
        if (mainContainer.getChildCount() > 1) {
            mainContainer.removeViews(1, mainContainer.getChildCount() - 1);
        }

        TextView welcomeTextView = new TextView(this);
        welcomeTextView.setText(" Manage member registrations and profile completion.\n\nNote: Complete user profile before check-in.");
        welcomeTextView.setTextSize(20);
        welcomeTextView.setTypeface(null, Typeface.BOLD);
        welcomeTextView.setTextColor(Color.parseColor("#2C3E50"));
        welcomeTextView.setPadding(0, 16, 0, 24);
        mainContainer.addView(welcomeTextView);

        // Sort users: incomplete profiles first, then complete
        Collections.sort(filteredUsersList, new Comparator<String[]>() {
            @Override
            public int compare(String[] user1, String[] user2) {
                boolean isProfileComplete1 = isUserProfileComplete(user1[0]);
                boolean isProfileComplete2 = isUserProfileComplete(user2[0]);

                if (!isProfileComplete1 && isProfileComplete2) {
                    return -1; // user1 (incomplete) comes before user2 (complete)
                } else if (isProfileComplete1 && !isProfileComplete2) {
                    return 1; // user2 (incomplete) comes before user1 (complete)
                } else {
                    return user1[1].compareTo(user2[1]); // sort by name if same status
                }
            }
        });

        for (String[] user : filteredUsersList) {
            addUserCard(user);
        }

        if (filteredUsersList.isEmpty()) {
            TextView noResultsTextView = new TextView(this);
            noResultsTextView.setText("No members found.");
            noResultsTextView.setTextSize(16);
            noResultsTextView.setTextColor(Color.parseColor("#7F8C8D"));
            noResultsTextView.setPadding(0, 32, 0, 32);
            mainContainer.addView(noResultsTextView);
        }
    }

    private void addUserCard(String[] userDetails) {
        // Create a wrapper layout for the border effect
        LinearLayout borderWrapper = new LinearLayout(this);
        LinearLayout.LayoutParams wrapperParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        wrapperParams.setMargins(0, 0, 0, 16);
        borderWrapper.setLayoutParams(wrapperParams);
        borderWrapper.setOrientation(LinearLayout.VERTICAL);
        // Set dark black border (4dp thick)
        borderWrapper.setBackgroundColor(Color.BLACK);
        int borderPadding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, getResources().getDisplayMetrics());
        borderWrapper.setPadding(borderPadding, borderPadding, borderPadding, borderPadding);

        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardLayoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardView.setLayoutParams(cardLayoutParams);
        cardView.setRadius(8);
        cardView.setCardElevation(4);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics());
        mainLayout.setPadding(padding, padding, padding, padding);
        mainLayout.setBackgroundColor(Color.parseColor("#757575"));

        LinearLayout topLayout = new LinearLayout(this);
        topLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        topLayout.setOrientation(LinearLayout.HORIZONTAL);

        ImageView imageView = new ImageView(this);
        int imageSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 80, getResources().getDisplayMetrics());
        imageView.setLayoutParams(new LinearLayout.LayoutParams(imageSize, imageSize));

        // CORRECTED: Gender is at index 5, not 6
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
        // CORRECTED: Registration date is at index 6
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
        boolean hasBooking = dbHelper.hasActiveBooking(userId);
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

        // Only show "Complete Profile First" button for incomplete profiles
        if (!isProfileComplete) {
            Button completeProfileButton = new Button(this);
            LinearLayout.LayoutParams profileParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            profileParams.setMargins(0, 0, 0, 8);
            completeProfileButton.setLayoutParams(profileParams);
            completeProfileButton.setText("Complete Profile First");
            completeProfileButton.setBackgroundColor(Color.parseColor("#2196F3"));
            completeProfileButton.setTextColor(Color.WHITE);
            completeProfileButton.setOnClickListener(v -> showProfileInformationDialog(userDetails));

            buttonsLayout.addView(completeProfileButton);
        }

        mainLayout.addView(buttonsLayout);
        cardView.addView(mainLayout);
        borderWrapper.addView(cardView);
        mainContainer.addView(borderWrapper);
    }

    private void showProfileInformationDialog(String[] userDetails) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Complete Profile Information");

        String userId = userDetails[0];
        String name = userDetails[1];
        String email = userDetails[2];
        String phone = userDetails[3];
        // CORRECTED: Gender is at index 5
        String gender = userDetails.length > 5 ? userDetails[5] : "N/A";
        // NEW: Registration date at index 6
        String registerDate = userDetails.length > 6 ? userDetails[6] : "N/A";

        String message = "Member Details:\n\n" +
                "Name: " + name + "\n" +
                "ID: " + userId + "\n" +
                "Email: " + email + "\n" +
                "Phone: " + phone + "\n" +
                "Gender: " + gender + "\n" +
                "Registration Date: " + registerDate + "\n\n" +
                "Please complete the user profile before proceeding with check-in process.";

        builder.setMessage(message);
        builder.setPositiveButton("Complete Profile", (dialog, which) -> {
            openUserProfile(userDetails);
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

    private boolean isUserProfileComplete(String userId) {
        UserProfileActivity.UserAdditionalDetails details = dbHelper.getUserAdditionalDetails(userId);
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

    private void openUserProfile(String[] userDetails) {
        Intent intent = new Intent(BookingActivity.this, UserProfileActivity.class);
        intent.putExtra("focus_user", true);
        intent.putExtra("user_id", userDetails[0]);
        startActivityForResult(intent, USER_PROFILE_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == USER_PROFILE_REQUEST_CODE && resultCode == RESULT_OK) {
            Toast.makeText(this, "Profile completed successfully!", Toast.LENGTH_LONG).show();
            refreshUsersList();
        }
    }

    private void refreshUsersList() {
        usersList = dbHelper.getAllUsersWithBookingStatus();
        filteredUsersList.clear();
        filteredUsersList.addAll(usersList);
        Log.d(TAG, "Users list refreshed. Count: " + usersList.size());
        showUsers();
    }

    private void activateUserId(String userId) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("user_id_active_" + userId, true);
        editor.apply();
        Log.d(TAG, "User ID activated in SharedPreferences: " + userId);
    }

    private void deactivateUserId(String userId) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("user_id_active_" + userId, false);
        editor.apply();
        Log.d(TAG, "User ID deactivated in SharedPreferences: " + userId);
    }
}