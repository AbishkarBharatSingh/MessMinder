package com.jignesh.messminder;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.ArrayList;
import java.util.List;

public class UserProfileActivity extends AppCompatActivity {

    private EditText searchEditText;
    private RecyclerView usersRecyclerView;
    private View noResultsView;
    private UserSearchAdapter userAdapter;
    private List<User> allUsers;
    private List<User> filteredUsers;
    private DBHelper dbHelper;
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            dbHelper = new DBHelper(this);

            // Set the content view first
            setContentView(R.layout.activity_user_profile);

            // Initialize views from the layout
            initializeViews();

            // Create drawer layout programmatically and wrap the current content
            setupDrawerLayout();

            // Setup ActionBar with hamburger icon
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("PG Profile");
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }

            // Setup ActionBarDrawerToggle
            toggle = new ActionBarDrawerToggle(this, drawerLayout,
                    R.string.drawer_open, R.string.drawer_close);
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();

            // Setup navigation drawer
            setupNavigationDrawer();

            setupDatabase();
            setupRecyclerView();
            setupSearch();
            loadUsers();

            handleFocusUserIntent();

        } catch (Exception e) {
            Log.e("UserProfileActivity", "Crash in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupDrawerLayout() {
        // Get the current content view
        View currentContent = findViewById(android.R.id.content);
        if (currentContent == null) {
            Log.e("UserProfileActivity", "Content view is null");
            return;
        }

        // Create drawer layout
        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));

        // Get the root view that was set by setContentView
        View rootView = getWindow().getDecorView().findViewById(android.R.id.content);
        if (rootView instanceof android.view.ViewGroup) {
            android.view.ViewGroup contentParent = (android.view.ViewGroup) rootView;
            if (contentParent.getChildCount() > 0) {
                View originalView = contentParent.getChildAt(0);
                contentParent.removeView(originalView);

                // Add original view to drawer layout
                drawerLayout.addView(originalView);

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

                // Set drawer layout as content
                contentParent.addView(drawerLayout);
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (toggle != null && toggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private void setupNavigationDrawer() {
        if (navigationDrawer == null) {
            Log.e("UserProfileActivity", "navigationDrawer is null");
            return;
        }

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
        if (navigationDrawer == null) {
            return;
        }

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
        if (navigationDrawer == null) {
            return;
        }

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
            if (drawerLayout != null) {
                drawerLayout.closeDrawer(GravityCompat.START);
            }
        });

        navigationDrawer.addView(menuItem);
    }

    private void handleMenuItemClick(String action, String title) {
        Intent intent = null;

        switch (action) {
            case "dashboard":
                intent = new Intent(UserProfileActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(UserProfileActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(UserProfileActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(UserProfileActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(UserProfileActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(UserProfileActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                Toast.makeText(this, "Already viewing PG Profile", Toast.LENGTH_SHORT).show();
                return;

            case "notices":
                intent = new Intent(UserProfileActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(UserProfileActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(UserProfileActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(UserProfileActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(UserProfileActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(UserProfileActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(UserProfileActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void initializeViews() {
        try {
            searchEditText = findViewById(R.id.searchEditText);
            if (searchEditText == null) {
                Log.e("UserProfileActivity", "searchEditText is null");
            }

            usersRecyclerView = findViewById(R.id.usersRecyclerView);
            if (usersRecyclerView == null) {
                Log.e("UserProfileActivity", "usersRecyclerView is null");
            }

            noResultsView = findViewById(R.id.noResultsTextView);
            if (noResultsView == null) {
                Log.e("UserProfileActivity", "noResultsView is null");
            }

        } catch (Exception e) {
            Log.e("UserProfileActivity", "Error in initializeViews: " + e.getMessage(), e);
            throw e;
        }
    }

    private void setupDatabase() {
        // Already initialized in onCreate
    }

    private void setupRecyclerView() {
        allUsers = new ArrayList<>();
        filteredUsers = new ArrayList<>();

        userAdapter = new UserSearchAdapter(this, filteredUsers);

        if (usersRecyclerView != null) {
            usersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            usersRecyclerView.setAdapter(userAdapter);
        }

        userAdapter.setOnUserClickListener(new UserSearchAdapter.OnUserClickListener() {
            @Override
            public void onUserClick(User user) {
                showUserDetailsDialog(user);
            }
        });
    }

    private void setupSearch() {
        if (searchEditText != null) {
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
    }

    private void loadUsers() {
        if (dbHelper == null) {
            Log.e("UserProfileActivity", "dbHelper is null");
            return;
        }

        List<String[]> usersArray = dbHelper.getAllUsers();
        allUsers.clear();

        for (String[] userDetails : usersArray) {
            if (userDetails.length >= 6) {
                String userId = userDetails[0];
                String name = userDetails[1];
                String gender = userDetails.length > 5 ? userDetails[5] : "Male";

                // Get room allocation details from bookings table - UPDATED to show even for checked-out users
                String[] allocation = dbHelper.getUserRoomAllocation(userId);
                String floor = allocation[0];
                String room = allocation[1];
                String sharing = allocation[2];

                // Check if user is checked out
                boolean isCheckedOut = dbHelper.isUserCheckedOut(userId);

                User user = new User(userId, name, floor, room, sharing, "", gender);
                user.setCheckedOut(isCheckedOut);
                allUsers.add(user);
            }
        }

        filteredUsers.clear();
        filteredUsers.addAll(allUsers);

        if (userAdapter != null) {
            userAdapter.notifyDataSetChanged();
        }
        updateNoResultsVisibility();
    }

    private void filterUsers(String query) {
        filteredUsers.clear();

        if (TextUtils.isEmpty(query)) {
            filteredUsers.addAll(allUsers);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();

            for (User user : allUsers) {
                if (user.getName().toLowerCase().contains(lowerCaseQuery) ||
                        user.getId().toLowerCase().contains(lowerCaseQuery)) {
                    filteredUsers.add(user);
                }
            }
        }

        if (userAdapter != null) {
            userAdapter.notifyDataSetChanged();
        }
        updateNoResultsVisibility();
    }

    private void updateNoResultsVisibility() {
        if (filteredUsers.isEmpty()) {
            if (noResultsView != null) {
                noResultsView.setVisibility(View.VISIBLE);
            }
            if (usersRecyclerView != null) {
                usersRecyclerView.setVisibility(View.GONE);
            }
        } else {
            if (noResultsView != null) {
                noResultsView.setVisibility(View.GONE);
            }
            if (usersRecyclerView != null) {
                usersRecyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    private void handleFocusUserIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.getBooleanExtra("focus_user", false)) {
            String userId = intent.getStringExtra("user_id");
            if (userId != null) {
                focusOnUser(userId);
            }
        }
    }

    private void focusOnUser(String userId) {
        User targetUser = null;
        for (User user : allUsers) {
            if (user.getId().equals(userId)) {
                targetUser = user;
                break;
            }
        }

        if (targetUser != null) {
            Toast.makeText(this, "Please complete profile for: " + targetUser.getName(), Toast.LENGTH_LONG).show();
            showUserDetailsDialog(targetUser);
        } else {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }

        String cleanNumber = phoneNumber.trim();

        if (cleanNumber.length() != 10) {
            return false;
        }

        if (!cleanNumber.matches("\\d{10}")) {
            return false;
        }

        char firstDigit = cleanNumber.charAt(0);
        return firstDigit == '6' || firstDigit == '7' || firstDigit == '8' || firstDigit == '9';
    }

    private void setupAadharFormatting(EditText aadharEditText) {
        aadharEditText.addTextChangedListener(new TextWatcher() {
            private boolean isFormatting = false;
            private int deletingPosition = -1;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Track if user is deleting at a space position
                if (count > 0 && after == 0) {
                    deletingPosition = start;
                } else {
                    deletingPosition = -1;
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Not used
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (isFormatting) return;

                isFormatting = true;
                String input = s.toString().replaceAll("\\s", ""); // Remove all spaces

                // Limit to 12 digits
                if (input.length() > 12) {
                    input = input.substring(0, 12);
                }

                // Format with spaces after every 4 digits
                StringBuilder formatted = new StringBuilder();
                for (int i = 0; i < input.length(); i++) {
                    if (i > 0 && i % 4 == 0) {
                        formatted.append(" ");
                    }
                    formatted.append(input.charAt(i));
                }

                // Handle deletion at space positions
                String formattedString = formatted.toString();
                if (deletingPosition != -1 && deletingPosition < formattedString.length()
                        && formattedString.charAt(deletingPosition) == ' ') {
                    // If deleting at a space, remove the digit before it
                    input = input.substring(0, Math.max(0, input.length() - 1));
                    formatted = new StringBuilder();
                    for (int i = 0; i < input.length(); i++) {
                        if (i > 0 && i % 4 == 0) {
                            formatted.append(" ");
                        }
                        formatted.append(input.charAt(i));
                    }
                    formattedString = formatted.toString();
                }

                s.replace(0, s.length(), formattedString);
                isFormatting = false;
            }
        });

        // Set input filter to allow only digits and spaces
        aadharEditText.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(14), // Max length: 12 digits + 2 spaces
                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence source, int start, int end,
                                               android.text.Spanned dest, int dstart, int dend) {
                        StringBuilder filtered = new StringBuilder();
                        for (int i = start; i < end; i++) {
                            char c = source.charAt(i);
                            if (Character.isDigit(c)) {
                                filtered.append(c);
                            }
                        }
                        return filtered.toString();
                    }
                }
        });
    }

    private ValidationResult validateUserDetails(String emergencyContact, String emergencyName,
                                                 String address, String workplaceName,
                                                 String workplaceLocation, String referenceName,
                                                 String referenceNumber, String aadhar, String userEmail) {

        ValidationResult result = new ValidationResult();
        List<String> missingFields = new ArrayList<>();
        List<String> invalidFields = new ArrayList<>();

        if (TextUtils.isEmpty(emergencyContact)) {
            missingFields.add("Emergency Contact");
        } else if (!isValidPhoneNumber(emergencyContact)) {
            invalidFields.add("Emergency Contact (must be 10 digits starting with 6, 7, 8, or 9)");
        }

        if (TextUtils.isEmpty(emergencyName)) {
            missingFields.add("Emergency Contact Name");
        }

        if (TextUtils.isEmpty(address)) {
            missingFields.add("Address");
        }

        if (TextUtils.isEmpty(workplaceName)) {
            missingFields.add("Workplace/College Name");
        }

        if (TextUtils.isEmpty(workplaceLocation)) {
            missingFields.add("Workplace/College Location");
        }

        if (TextUtils.isEmpty(referenceName)) {
            missingFields.add("Reference Name");
        }

        // Validate Aadhar: must be exactly 12 digits (without spaces)
        String aadharClean = aadhar.replaceAll("\\s", "");
        if (TextUtils.isEmpty(aadharClean)) {
            missingFields.add("Aadhar Number");
        } else if (!aadharClean.matches("\\d{12}")) {
            invalidFields.add("Aadhar must be exactly 12 digits");
        } else {
            // Check if Aadhar already exists for another user
            if (dbHelper.isAadharExistsForOtherUser(aadharClean, userEmail)) {
                invalidFields.add("Aadhar number is already registered for another user");
            }
        }

        // Special handling for "NA" case in Reference Name
        if (!TextUtils.isEmpty(referenceName) && referenceName.trim().equalsIgnoreCase("NA")) {
            // If Reference Name is "NA", automatically set Reference Number to 10 zeros and skip validation
            referenceNumber = "0000000000";
            // No validation needed for reference number in this case
        } else {
            // Normal validation for reference number
            if (TextUtils.isEmpty(referenceNumber)) {
                missingFields.add("Reference Number");
            } else if (!isValidPhoneNumber(referenceNumber)) {
                invalidFields.add("Reference Number (must be 10 digits starting with 6, 7, 8, or 9)");
            }
        }

        result.missingFields = missingFields;
        result.invalidFields = invalidFields;
        result.isValid = missingFields.isEmpty() && invalidFields.isEmpty();
        result.adjustedReferenceNumber = referenceNumber;

        return result;
    }

    private void setupPhoneFormatting(EditText phoneEditText) {
        phoneEditText.addTextChangedListener(new TextWatcher() {
            private boolean isFormatting = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isFormatting) return;

                isFormatting = true;
                String input = s.toString().replaceAll("\\D", "");

                if (input.length() > 10) {
                    input = input.substring(0, 10);
                }

                s.replace(0, s.length(), input);
                isFormatting = false;
            }
        });

        phoneEditText.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(10),
                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence source, int start, int end,
                                               android.text.Spanned dest, int dstart, int dend) {
                        StringBuilder filtered = new StringBuilder();
                        for (int i = start; i < end; i++) {
                            char c = source.charAt(i);
                            if (Character.isDigit(c)) {
                                filtered.append(c);
                            }
                        }
                        return filtered.toString();
                    }
                }
        });
    }

    private void showUserDetailsDialog(User user) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_user_details);
        dialog.getWindow().setLayout(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                (int) (getResources().getDisplayMetrics().heightPixels * 0.8)
        );

        try {
            ImageView userImageView = dialog.findViewById(R.id.userImageView);
            TextView nameTextView = dialog.findViewById(R.id.nameTextView);
            TextView idTextView = dialog.findViewById(R.id.idTextView);
            TextView floorTextView = dialog.findViewById(R.id.floorTextView);
            TextView roomTextView = dialog.findViewById(R.id.roomTextView);
            TextView sharingTextView = dialog.findViewById(R.id.sharingTextView);

            EditText emergencyContactEditText = dialog.findViewById(R.id.emergencyContactEditText);
            EditText emergencyNameEditText = dialog.findViewById(R.id.emergencyNameEditText);
            EditText addressEditText = dialog.findViewById(R.id.addressEditText);
            EditText workplaceNameEditText = dialog.findViewById(R.id.workplaceNameEditText);
            EditText workplaceLocationEditText = dialog.findViewById(R.id.workplaceLocationEditText);
            EditText referenceNameEditText = dialog.findViewById(R.id.referenceNameEditText);
            EditText referenceNumberEditText = dialog.findViewById(R.id.referenceNumberEditText);
            EditText aadharEditText = dialog.findViewById(R.id.aadharEditText);

            Button saveButton = dialog.findViewById(R.id.saveButton);
            Button cancelButton = dialog.findViewById(R.id.cancelButton);

            if ("Female".equals(user.getGender())) {
                userImageView.setImageResource(R.drawable.avataar_girl);
            } else {
                userImageView.setImageResource(R.drawable.avataar_boy);
            }

            nameTextView.setText(user.getName());
            idTextView.setText(user.getId());

            // UPDATED: Show room allocation even for checked-out users
            boolean isUserCheckedOut = dbHelper.isUserCheckedOut(user.getId());
            if (isUserCheckedOut) {
                // For checked-out users, show the last allocated room details
                String[] lastAllocation = dbHelper.getUserRoomAllocationForCheckedOut(user.getId());
                floorTextView.setText(lastAllocation[0]);
                roomTextView.setText(lastAllocation[1]);
                sharingTextView.setText(lastAllocation[2]);

                // Show checked out status by modifying the name text view
                nameTextView.setText(user.getName() + " (Checked Out)");
                nameTextView.setTextColor(Color.RED);
            } else {
                // For active users, show current allocation
                floorTextView.setText(user.getFloor());
                roomTextView.setText(user.getRoom());
                sharingTextView.setText(user.getSharing());
                nameTextView.setTextColor(Color.parseColor("#333333"));
            }

            // NEW: Check if user is checked out and disable editing
            if (isUserCheckedOut) {
                // Disable all input fields
                if (emergencyContactEditText != null) {
                    emergencyContactEditText.setEnabled(false);
                    emergencyContactEditText.setHint("Editing disabled - User checked out");
                    emergencyContactEditText.setBackgroundColor(Color.parseColor("#f0f0f0"));
                }
                if (emergencyNameEditText != null) {
                    emergencyNameEditText.setEnabled(false);
                    emergencyNameEditText.setHint("Editing disabled - User checked out");
                    emergencyNameEditText.setBackgroundColor(Color.parseColor("#f0f0f0"));
                }
                if (addressEditText != null) {
                    addressEditText.setEnabled(false);
                    addressEditText.setHint("Editing disabled - User checked out");
                    addressEditText.setBackgroundColor(Color.parseColor("#f0f0f0"));
                }
                if (workplaceNameEditText != null) {
                    workplaceNameEditText.setEnabled(false);
                    workplaceNameEditText.setHint("Editing disabled - User checked out");
                    workplaceNameEditText.setBackgroundColor(Color.parseColor("#f0f0f0"));
                }
                if (workplaceLocationEditText != null) {
                    workplaceLocationEditText.setEnabled(false);
                    workplaceLocationEditText.setHint("Editing disabled - User checked out");
                    workplaceLocationEditText.setBackgroundColor(Color.parseColor("#f0f0f0"));
                }
                if (referenceNameEditText != null) {
                    referenceNameEditText.setEnabled(false);
                    referenceNameEditText.setHint("Editing disabled - User checked out");
                    referenceNameEditText.setBackgroundColor(Color.parseColor("#f0f0f0"));
                }
                if (referenceNumberEditText != null) {
                    referenceNumberEditText.setEnabled(false);
                    referenceNumberEditText.setHint("Editing disabled - User checked out");
                    referenceNumberEditText.setBackgroundColor(Color.parseColor("#f0f0f0"));
                }
                if (aadharEditText != null) {
                    aadharEditText.setEnabled(false);
                    aadharEditText.setHint("Editing disabled - User checked out");
                    aadharEditText.setBackgroundColor(Color.parseColor("#f0f0f0"));
                }

                // Disable save button
                if (saveButton != null) {
                    saveButton.setEnabled(false);
                    saveButton.setText("Editing Disabled - User Checked Out");
                    saveButton.setBackgroundColor(Color.GRAY);
                    saveButton.setTextColor(Color.WHITE);
                }
            } else {
                // User is not checked out - enable normal editing
                if (emergencyContactEditText != null) {
                    emergencyContactEditText.setHint("10-digit number starting with 6, 7, 8, or 9");
                    setupPhoneFormatting(emergencyContactEditText);
                }
                if (emergencyNameEditText != null) {
                    emergencyNameEditText.setHint("Emergency contact person's name");
                }
                if (addressEditText != null) {
                    addressEditText.setHint("Complete address");
                }
                if (workplaceNameEditText != null) {
                    workplaceNameEditText.setHint("Name of workplace or college");
                }
                if (workplaceLocationEditText != null) {
                    workplaceLocationEditText.setHint("Location of workplace or college");
                }
                if (referenceNameEditText != null) {
                    referenceNameEditText.setHint("Reference person's name (enter 'NA' if no reference)");
                }
                if (referenceNumberEditText != null) {
                    referenceNumberEditText.setHint("10-digit number starting with 6, 7, 8, or 9");
                    setupPhoneFormatting(referenceNumberEditText);
                }
                if (aadharEditText != null) {
                    aadharEditText.setHint("12-digit Aadhar number");
                    setupAadharFormatting(aadharEditText);
                }
            }

            // Add text change listener for reference name to auto-fill reference number when "NA" is entered
            if (referenceNameEditText != null && referenceNumberEditText != null && !isUserCheckedOut) {
                referenceNameEditText.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        String referenceName = s.toString().trim();
                        if (referenceName.equalsIgnoreCase("NA")) {
                            // Auto-fill reference number with 10 zeros
                            referenceNumberEditText.setText("0000000000");
                            referenceNumberEditText.setEnabled(false);
                        } else {
                            referenceNumberEditText.setEnabled(true);
                            // Clear the auto-filled value if user changes reference name from "NA"
                            if (referenceNumberEditText.getText().toString().equals("0000000000")) {
                                referenceNumberEditText.setText("");
                            }
                        }
                    }
                });
            }

            UserAdditionalDetails additionalDetails = dbHelper.getUserAdditionalDetails(user.getId());
            if (additionalDetails != null) {
                if (emergencyContactEditText != null) emergencyContactEditText.setText(additionalDetails.getEmergencyContact());
                if (emergencyNameEditText != null) emergencyNameEditText.setText(additionalDetails.getEmergencyName());
                if (addressEditText != null) addressEditText.setText(additionalDetails.getAddress());
                if (workplaceNameEditText != null) workplaceNameEditText.setText(additionalDetails.getWorkplaceName());
                if (workplaceLocationEditText != null) workplaceLocationEditText.setText(additionalDetails.getWorkplaceLocation());
                if (referenceNameEditText != null) referenceNameEditText.setText(additionalDetails.getReferenceName());
                if (referenceNumberEditText != null) {
                    referenceNumberEditText.setText(additionalDetails.getReferenceNumber());
                    // Disable if reference name is "NA" and user is not checked out
                    if (additionalDetails.getReferenceName() != null &&
                            additionalDetails.getReferenceName().equalsIgnoreCase("NA") && !isUserCheckedOut) {
                        referenceNumberEditText.setEnabled(false);
                    }
                }
                if (aadharEditText != null) aadharEditText.setText(additionalDetails.getAadhar());
            }

            if (saveButton != null && !isUserCheckedOut) {
                saveButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String emergencyContact = emergencyContactEditText != null ? emergencyContactEditText.getText().toString().trim() : "";
                        String emergencyName = emergencyNameEditText != null ? emergencyNameEditText.getText().toString().trim() : "";
                        String address = addressEditText != null ? addressEditText.getText().toString().trim() : "";
                        String workplaceName = workplaceNameEditText != null ? workplaceNameEditText.getText().toString().trim() : "";
                        String workplaceLocation = workplaceLocationEditText != null ? workplaceLocationEditText.getText().toString().trim() : "";
                        String referenceName = referenceNameEditText != null ? referenceNameEditText.getText().toString().trim() : "";
                        String referenceNumber = referenceNumberEditText != null ? referenceNumberEditText.getText().toString().trim() : "";
                        String aadhar = aadharEditText != null ? aadharEditText.getText().toString().trim() : "";

                        // Get user email for Aadhar duplicate check
                        String userEmail = dbHelper.getUserEmailById(user.getId());

                        ValidationResult validation = validateUserDetails(emergencyContact, emergencyName,
                                address, workplaceName,
                                workplaceLocation, referenceName,
                                referenceNumber, aadhar, userEmail);

                        // Use the potentially adjusted reference number from validation
                        if (validation.adjustedReferenceNumber != null) {
                            referenceNumber = validation.adjustedReferenceNumber;
                        }

                        if (!validation.isValid) {
                            StringBuilder errorMessage = new StringBuilder();

                            if (!validation.missingFields.isEmpty()) {
                                errorMessage.append("Missing required fields: ")
                                        .append(String.join(", ", validation.missingFields));
                            }

                            if (!validation.invalidFields.isEmpty()) {
                                if (errorMessage.length() > 0) {
                                    errorMessage.append("\n\n");
                                }
                                errorMessage.append("Invalid fields: ")
                                        .append(String.join(", ", validation.invalidFields));
                            }

                            Toast.makeText(UserProfileActivity.this,
                                    errorMessage.toString(),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        UserAdditionalDetails details = new UserAdditionalDetails();
                        details.setUserId(user.getId());
                        details.setEmergencyContact(emergencyContact);
                        details.setEmergencyName(emergencyName);
                        details.setAddress(address);
                        details.setWorkplaceName(workplaceName);
                        details.setWorkplaceLocation(workplaceLocation);
                        details.setReferenceName(referenceName);
                        details.setReferenceNumber(referenceNumber);
                        details.setAadhar(aadhar.replaceAll("\\s", "")); // Remove spaces before saving

                        boolean success = dbHelper.saveUserAdditionalDetails(details);
                        if (success) {
                            Toast.makeText(UserProfileActivity.this,
                                    "User profile completed successfully! You can now allocate room.",
                                    Toast.LENGTH_LONG).show();
                            dialog.dismiss();

                            setResult(RESULT_OK);

                            Intent intent = getIntent();
                            if (intent != null && intent.getBooleanExtra("focus_user", false)) {
                                finish();
                            }
                        } else {
                            Toast.makeText(UserProfileActivity.this,
                                    "Failed to save user details. Please try again.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }

            if (cancelButton != null) {
                cancelButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
            }

        } catch (Exception e) {
            Log.e("UserProfileActivity", "Error in dialog: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading dialog: " + e.getMessage(), Toast.LENGTH_LONG).show();
            dialog.dismiss();
            return;
        }

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private static class ValidationResult {
        boolean isValid;
        List<String> missingFields;
        List<String> invalidFields;
        String adjustedReferenceNumber;
    }

    public static class User {
        private String id;
        private String name;
        private String floor;
        private String room;
        private String sharing;
        private String imageUrl;
        private String gender;
        private boolean isCheckedOut; // NEW: Added checked out status

        public User() {}

        public User(String id, String name, String floor, String room, String sharing, String imageUrl, String gender) {
            this.id = id;
            this.name = name;
            this.floor = floor;
            this.room = room;
            this.sharing = sharing;
            this.imageUrl = imageUrl;
            this.gender = gender;
            this.isCheckedOut = false;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getFloor() { return floor; }
        public String getRoom() { return room; }
        public String getSharing() { return sharing; }
        public String getImageUrl() { return imageUrl; }
        public String getGender() { return gender; }
        public boolean isCheckedOut() { return isCheckedOut; } // NEW: Getter for checked out status

        public void setId(String id) { this.id = id; }
        public void setName(String name) { this.name = name; }
        public void setFloor(String floor) { this.floor = floor; }
        public void setRoom(String room) { this.room = room; }
        public void setSharing(String sharing) { this.sharing = sharing; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public void setGender(String gender) { this.gender = gender; }
        public void setCheckedOut(boolean checkedOut) { isCheckedOut = checkedOut; } // NEW: Setter for checked out status
    }

    public static class UserAdditionalDetails {
        private String userId;
        private String emergencyContact;
        private String emergencyName;
        private String address;
        private String workplaceName;
        private String workplaceLocation;
        private String referenceName;
        private String referenceNumber;
        private String aadhar;

        public UserAdditionalDetails() {}

        public String getUserId() { return userId; }
        public String getEmergencyContact() { return emergencyContact; }
        public String getEmergencyName() { return emergencyName; }
        public String getAddress() { return address; }
        public String getWorkplaceName() { return workplaceName; }
        public String getWorkplaceLocation() { return workplaceLocation; }
        public String getReferenceName() { return referenceName; }
        public String getReferenceNumber() { return referenceNumber; }
        public String getAadhar() { return aadhar; }

        public void setUserId(String userId) { this.userId = userId; }
        public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
        public void setEmergencyName(String emergencyName) { this.emergencyName = emergencyName; }
        public void setAddress(String address) { this.address = address; }
        public void setWorkplaceName(String workplaceName) { this.workplaceName = workplaceName; }
        public void setWorkplaceLocation(String workplaceLocation) { this.workplaceLocation = workplaceLocation; }
        public void setReferenceName(String referenceName) { this.referenceName = referenceName; }
        public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
        public void setAadhar(String aadhar) { this.aadhar = aadhar; }
    }
}