package com.jignesh.messminder;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class PaymentActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private LinearLayout dashboardLayout;
    private RecyclerView memberRecyclerView;
    private TextView titleTextView;
    private EditText searchEditText;
    private MemberPaymentAdapter memberAdapter;
    private List<Member> allMembers;
    private List<Member> currentFilteredMembers;
    private boolean showingDashboard = true;
    private String currentFilter = "";
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DBHelper(this);

        // Create main drawer layout
        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));

        // Inflate the payment layout
        View contentView = getLayoutInflater().inflate(R.layout.activity_payment, null);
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
            getSupportActionBar().setTitle("Payment Management");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        initializeViews();
        setupSearchFunctionality();
        showDashboard();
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
        } else if (!showingDashboard) {
            showDashboard();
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
                intent = new Intent(PaymentActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(PaymentActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(PaymentActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(PaymentActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(PaymentActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                return;

            case "PG profile":
                intent = new Intent(PaymentActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(PaymentActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(PaymentActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(PaymentActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(PaymentActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(PaymentActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(PaymentActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(PaymentActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void initializeViews() {
        titleTextView = findViewById(R.id.titleTextView);
        dashboardLayout = findViewById(R.id.dashboardLayout);
        memberRecyclerView = findViewById(R.id.memberRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);

        memberRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        memberRecyclerView.setVisibility(View.GONE);

        if (dashboardLayout == null) {
            dashboardLayout = new LinearLayout(this);
            dashboardLayout.setOrientation(LinearLayout.VERTICAL);
            dashboardLayout.setPadding(16, 16, 16, 16);
        }
    }

    private void setupSearchFunctionality() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterMembers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterMembers(String query) {
        if (!showingDashboard && currentFilteredMembers != null) {
            List<Member> filteredList = new ArrayList<>();
            String lowerCaseQuery = query.toLowerCase().trim();

            for (Member member : currentFilteredMembers) {
                if (member.getName().toLowerCase().contains(lowerCaseQuery) ||
                        member.getId().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(member);
                }
            }

            if (memberAdapter != null) {
                memberAdapter.updateMembers(filteredList);
            }
        }
    }

    private void showDashboard() {
        showingDashboard = true;
        titleTextView.setText("Payment Dashboard");
        dashboardLayout.setVisibility(View.VISIBLE);
        memberRecyclerView.setVisibility(View.GONE);
        searchEditText.setVisibility(View.GONE);
        dashboardLayout.removeAllViews();

        Calendar calendar = Calendar.getInstance();
        String[] monthNames = {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        };
        String currentMonth = monthNames[calendar.get(Calendar.MONTH)];
        int currentYear = calendar.get(Calendar.YEAR);

        TextView monthYearText = new TextView(this);
        monthYearText.setText(currentMonth + " " + currentYear + " - Payment Status");
        monthYearText.setTextSize(18);
        monthYearText.setTypeface(null, android.graphics.Typeface.BOLD);
        monthYearText.setPadding(0, 0, 0, 32);
        monthYearText.setGravity(android.view.Gravity.CENTER);
        dashboardLayout.addView(monthYearText);

        // Modified: Removed count parameter, now passing null
        addDashboardCard("Total Members", "#2196F3", "total");
        addDashboardCard("Paid Members", "#4CAF50", "paid");
        addDashboardCard("Unpaid Members", "#F44336", "unpaid");
    }

    /**
     * Modified method: Removed count parameter and count display
     * Cards now only show title without any count
     */
    private void addDashboardCard(String title, String colorHex, final String filterType) {
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 24);
        cardView.setLayoutParams(cardParams);
        cardView.setRadius(12);
        cardView.setCardElevation(6);
        cardView.setClickable(true);
        cardView.setFocusable(true);

        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setOrientation(LinearLayout.VERTICAL);
        cardContent.setPadding(32, 40, 32, 40); // Increased padding for better visual balance
        cardContent.setBackgroundColor(android.graphics.Color.parseColor(colorHex));

        TextView titleText = new TextView(this);
        titleText.setText(title);
        titleText.setTextSize(22);
        titleText.setTextColor(android.graphics.Color.WHITE);
        titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        titleText.setGravity(android.view.Gravity.CENTER);
        cardContent.addView(titleText);

        // Added subtitle to indicate action needed
        TextView subtitleText = new TextView(this);
        subtitleText.setText("Tap to select Year & Month");
        subtitleText.setTextSize(14);
        subtitleText.setTextColor(android.graphics.Color.parseColor("#E0E0E0"));
        subtitleText.setGravity(android.view.Gravity.CENTER);
        subtitleText.setPadding(0, 12, 0, 0);
        cardContent.addView(subtitleText);

        cardView.addView(cardContent);
        dashboardLayout.addView(cardView);

        cardView.setOnClickListener(v -> showYearMonthSelection(filterType));
    }

    // ========== Year and Month Selection ==========
    private void showYearMonthSelection(String filterType) {
        AlertDialog.Builder yearBuilder = new AlertDialog.Builder(this);
        yearBuilder.setTitle("Select Year");

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        String[] years = new String[5];
        for (int i = 0; i < 5; i++) {
            years[i] = String.valueOf(currentYear - i);
        }

        yearBuilder.setItems(years, (dialog, which) -> {
            int selectedYear = Integer.parseInt(years[which]);
            showMonthSelection(filterType, selectedYear);
        });

        yearBuilder.show();
    }

    private void showMonthSelection(String filterType, int selectedYear) {
        AlertDialog.Builder monthBuilder = new AlertDialog.Builder(this);
        monthBuilder.setTitle("Select Month");

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};

        monthBuilder.setItems(months, (dialog, which) -> {
            int selectedMonth = which + 1;
            loadMembersDataForYearMonth(selectedYear, selectedMonth);
            showMemberList(filterType, selectedYear, selectedMonth);
        });

        monthBuilder.show();
    }

    private void loadMembersDataForYearMonth(int year, int month) {
        allMembers = new ArrayList<>();

        List<String[]> allUsers = dbHelper.getAllUsers();

        for (String[] userDetails : allUsers) {
            if (userDetails.length >= 7) {
                String userId = userDetails[0];
                String name = userDetails[1];
                String email = userDetails[2];
                String phone = userDetails[4];
                String gender = userDetails[6];

                String[] roomAllocation = dbHelper.getUserRoomAllocation(userId);
                String allocatedFloor = roomAllocation[0];
                String allocatedRoom = roomAllocation[1];

                String imageUrl = "Female".equals(gender) ? "avataar_girl" : "avataar_boy";

                boolean isPaid = dbHelper.getMemberPaymentStatusForYearMonth(userId, month, year);

                allMembers.add(new Member(userId, name, allocatedRoom, allocatedFloor, imageUrl, isPaid));
            }
        }

        Log.d("PaymentActivity", "Loaded " + allMembers.size() + " members for " + year + "-" + month);
    }

    private void showMemberList(String filterType, int year, int month) {
        showingDashboard = false;
        currentFilter = filterType;

        dashboardLayout.setVisibility(View.GONE);
        memberRecyclerView.setVisibility(View.VISIBLE);
        searchEditText.setVisibility(View.VISIBLE);
        searchEditText.setText("");

        String[] monthNames = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        String monthName = monthNames[month - 1];

        String title = "";
        List<Member> filteredMembers = new ArrayList<>();

        switch (filterType) {
            case "total":
                title = "All Members";
                filteredMembers.addAll(allMembers);
                break;
            case "paid":
                title = "Paid Members";
                for (Member member : allMembers) {
                    if (member.isPaid()) {
                        filteredMembers.add(member);
                    }
                }
                break;
            case "unpaid":
                title = "Unpaid Members";
                for (Member member : allMembers) {
                    if (!member.isPaid()) {
                        filteredMembers.add(member);
                    }
                }
                break;
        }

        title += " - " + monthName + " " + year + " (" + filteredMembers.size() + ")";
        titleTextView.setText(title);
        currentFilteredMembers = new ArrayList<>(filteredMembers);

        if (memberAdapter == null) {
            memberAdapter = new MemberPaymentAdapter(this, filteredMembers);
            memberRecyclerView.setAdapter(memberAdapter);
        } else {
            memberAdapter.updateMembers(filteredMembers);
        }
    }

    public static class Member {
        private String id;
        private String name;
        private String room;
        private String floor;
        private String imageUrl;
        private boolean paid;

        public Member(String id, String name, String room, String floor, String imageUrl, boolean paid) {
            this.id = id;
            this.name = name;
            this.room = room;
            this.floor = floor;
            this.imageUrl = imageUrl;
            this.paid = paid;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getRoom() { return room; }
        public String getFloor() { return floor; }
        public String getImageUrl() { return imageUrl; }
        public boolean isPaid() { return paid; }

        public void setId(String id) { this.id = id; }
        public void setName(String name) { this.name = name; }
        public void setRoom(String room) { this.room = room; }
        public void setFloor(String floor) { this.floor = floor; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public void setPaid(boolean paid) { this.paid = paid; }
    }
}