package com.jignesh.messminder;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Color;
import android.graphics.Typeface;

import java.util.ArrayList;
import java.util.List;

public class AvailabilityActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private EditText etTotalFloors;
    private LinearLayout floorConfigLayout;
    private Button btnSaveConfiguration, btnCheckAvailability;
    private Spinner spinnerSharingType;
    private RadioGroup radioGroupStatus;
    private RadioButton radioAvailable, radioOccupied;
    private RecyclerView recyclerViewRooms;
    private RoomAdapter roomAdapter;
    private boolean isConfigurationSaved = false;
    private boolean isFloorConfigurationGenerated = false;
    private List<Room> roomList = new ArrayList<>();
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DBHelper(this);
        sharedPreferences = getSharedPreferences("MessMinderPrefs", MODE_PRIVATE);

        // Create main drawer layout
        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));

        // Inflate the availability layout
        View contentView = getLayoutInflater().inflate(R.layout.activity_availability, null);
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
            getSupportActionBar().setTitle("Room Availability");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        initializeViews();
        checkIfConfigurationExists();
        setupListeners();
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
                intent = new Intent(AvailabilityActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(AvailabilityActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(AvailabilityActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(AvailabilityActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                return;

            case "payments":
                intent = new Intent(AvailabilityActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(AvailabilityActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(AvailabilityActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(AvailabilityActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(AvailabilityActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(AvailabilityActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(AvailabilityActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(AvailabilityActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(AvailabilityActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void initializeViews() {
        etTotalFloors = findViewById(R.id.etTotalFloors);
        floorConfigLayout = findViewById(R.id.floorConfigLayout);
        btnSaveConfiguration = findViewById(R.id.btnSaveConfiguration);
        btnCheckAvailability = findViewById(R.id.btnCheckAvailability);

        spinnerSharingType = findViewById(R.id.spinnerSharingType);
        radioGroupStatus = findViewById(R.id.radioGroupStatus);
        radioAvailable = findViewById(R.id.radioAvailable);
        radioOccupied = findViewById(R.id.radioOccupied);
        recyclerViewRooms = findViewById(R.id.recyclerViewRooms);

        if (spinnerSharingType != null) {
            setupSpinner();
        }
        if (recyclerViewRooms != null) {
            setupRecyclerView();
        }
    }

    private void setupSpinner() {
        String[] sharingTypes = {"1-sharing", "2-sharing", "3-sharing"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, sharingTypes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    TextView textView = (TextView) view;
                    textView.setTextColor(Color.BLACK);
                    textView.setBackgroundColor(Color.WHITE);
                    textView.setPadding(20, 20, 20, 20);
                }
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                if (view instanceof TextView) {
                    TextView textView = (TextView) view;
                    textView.setTextColor(Color.BLACK);
                    textView.setBackgroundColor(Color.WHITE);
                    textView.setPadding(20, 20, 20, 20);
                }
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSharingType.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        roomAdapter = new RoomAdapter(roomList);
        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRooms.setAdapter(roomAdapter);
    }

    private void checkIfConfigurationExists() {
        // Check if floor configuration has been done
        boolean floorConfigured = dbHelper.isFloorConfigured();

        if (floorConfigured) {
            isConfigurationSaved = true;
            isFloorConfigurationGenerated = true;
            showAvailabilitySection();
        } else {
            showConfigurationSection();
        }
    }

    private void setupListeners() {
        Button btnGenerateFloors = findViewById(R.id.btnGenerateFloors);
        if (btnGenerateFloors != null) {
            btnGenerateFloors.setOnClickListener(v -> saveConfiguration());
        }

        if (btnSaveConfiguration != null) {
            btnSaveConfiguration.setOnClickListener(v -> {
                // Save total floors to SharedPreferences
                String floorsStr = etTotalFloors.getText().toString().trim();
                if (!floorsStr.isEmpty()) {
                    int totalFloors = Integer.parseInt(floorsStr);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("total_floors", totalFloors + 1); // +1 for ground floor
                    editor.apply();
                }

                Toast.makeText(this, "Configuration saved successfully!", Toast.LENGTH_SHORT).show();
                isConfigurationSaved = true;
                isFloorConfigurationGenerated = true;
                showAvailabilitySection();
            });
        }

        if (btnCheckAvailability != null) {
            btnCheckAvailability.setOnClickListener(v -> {
                // Validate if floor configuration is generated
                if (!isFloorConfigurationGenerated) {
                    Toast.makeText(this, "Please complete the Generate Floor Configuration first!", Toast.LENGTH_LONG).show();
                    return;
                }
                showAvailabilityPage();
            });
        }

        if (spinnerSharingType != null) {
            spinnerSharingType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (view != null && view instanceof TextView) {
                        TextView textView = (TextView) view;
                        textView.setTextColor(Color.BLACK);
                        textView.setBackgroundColor(Color.WHITE);
                    }
                    if (isConfigurationSaved) {
                        String sharingType = (position + 1) + "-sharing";
                        filterRoomsBySharing(sharingType);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        if (radioGroupStatus != null) {
            radioGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
                if (isConfigurationSaved) {
                    String status = getStatusFromRadioButton(checkedId);
                    filterRoomsByStatus(status);
                }
            });
        }
    }

    private void saveConfiguration() {
        String floorsStr = etTotalFloors.getText().toString().trim();
        if (floorsStr.isEmpty()) {
            Toast.makeText(this, "Please enter total floors", Toast.LENGTH_SHORT).show();
            return;
        }

        int totalFloors = Integer.parseInt(floorsStr);
        if (totalFloors <= 0) {
            Toast.makeText(this, "Please enter valid number of floors", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add 1 for ground floor
        createFloorConfiguration(totalFloors + 1);
        isFloorConfigurationGenerated = true;
    }

    private void createFloorConfiguration(int totalFloors) {
        floorConfigLayout.removeAllViews();

        for (int floor = 0; floor < totalFloors; floor++) {
            View floorView = getLayoutInflater().inflate(R.layout.floor_config_item, null);

            TextView tvFloorTitle = floorView.findViewById(R.id.tvFloorTitle);
            EditText etOneSharing = floorView.findViewById(R.id.etOneSharing);
            EditText etTwoSharing = floorView.findViewById(R.id.etTwoSharing);
            EditText etThreeSharing = floorView.findViewById(R.id.etThreeSharing);
            Button btnSaveFloor = floorView.findViewById(R.id.btnSaveFloor);

            // Set floor title
            if (floor == 0) {
                tvFloorTitle.setText("Ground Floor");
            } else {
                tvFloorTitle.setText(floor + getOrdinalSuffix(floor) + " Floor");
            }

            final int currentFloor = floor;
            btnSaveFloor.setOnClickListener(v -> {
                saveFloorConfiguration(currentFloor, etOneSharing, etTwoSharing, etThreeSharing);
            });

            floorConfigLayout.addView(floorView);
        }
    }

    private String getOrdinalSuffix(int number) {
        if (number % 100 >= 11 && number % 100 <= 13) {
            return "th";
        }
        switch (number % 10) {
            case 1: return "st";
            case 2: return "nd";
            case 3: return "rd";
            default: return "th";
        }
    }

    private void saveFloorConfiguration(int floor, EditText etOne, EditText etTwo, EditText etThree) {
        try {
            String oneStr = etOne.getText().toString().trim();
            String twoStr = etTwo.getText().toString().trim();
            String threeStr = etThree.getText().toString().trim();

            int oneSharing = oneStr.isEmpty() ? 0 : Integer.parseInt(oneStr);
            int twoSharing = twoStr.isEmpty() ? 0 : Integer.parseInt(twoStr);
            int threeSharing = threeStr.isEmpty() ? 0 : Integer.parseInt(threeStr);

            if (oneSharing < 0 || twoSharing < 0 || threeSharing < 0) {
                Toast.makeText(this, "Room counts cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }

            generateRoomsForFloor(floor, oneSharing, twoSharing, threeSharing);

            String floorName = floor == 0 ? "Ground Floor" : floor + getOrdinalSuffix(floor) + " Floor";
            Toast.makeText(this, floorName + " configuration saved!\n" +
                    "1-sharing: " + oneSharing + " rooms\n" +
                    "2-sharing: " + twoSharing + " rooms\n" +
                    "3-sharing: " + threeSharing + " rooms", Toast.LENGTH_LONG).show();

            if (btnSaveConfiguration != null) {
                btnSaveConfiguration.setVisibility(View.VISIBLE);
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for room counts", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("AvailabilityActivity", "Error saving floor configuration: " + e.getMessage());
            Toast.makeText(this, "Error saving configuration. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void generateRoomsForFloor(int floor, int oneSharing, int twoSharing, int threeSharing) {
        try {
            String floorName = floor == 0 ? "Ground Floor" : floor + getOrdinalSuffix(floor) + " Floor";

            if (oneSharing > 0) {
                boolean success1 = dbHelper.setTotalRooms(floorName, "1-sharing", oneSharing);
                if (success1) {
                    Log.d("AvailabilityActivity", "Set " + oneSharing + " rooms for " + floorName + " 1-sharing");
                }
            }
            if (twoSharing > 0) {
                boolean success2 = dbHelper.setTotalRooms(floorName, "2-sharing", twoSharing);
                if (success2) {
                    Log.d("AvailabilityActivity", "Set " + twoSharing + " rooms for " + floorName + " 2-sharing");
                }
            }
            if (threeSharing > 0) {
                boolean success3 = dbHelper.setTotalRooms(floorName, "3-sharing", threeSharing);
                if (success3) {
                    Log.d("AvailabilityActivity", "Set " + threeSharing + " rooms for " + floorName + " 3-sharing");
                }
            }

            Log.d("AvailabilityActivity", "Generated rooms for " + floorName +
                    ": 1-sharing=" + oneSharing + ", 2-sharing=" + twoSharing + ", 3-sharing=" + threeSharing);

        } catch (Exception e) {
            Log.e("AvailabilityActivity", "Error generating rooms for floor: " + e.getMessage());
            throw e;
        }
    }

    private String getBlockLetter(int floor) {
        return String.valueOf((char) ('A' + floor));
    }

    private String getRoomNumber(int floor, int roomIndex) {
        if (floor == 0) {
            // Ground floor: 001, 002, 003...
            return String.format("%03d", roomIndex);
        } else {
            // Other floors: 101, 102... for 1st floor, 201, 202... for 2nd floor
            return String.format("%d%02d", floor, roomIndex);
        }
    }

    private void showAvailabilityPage() {
        Intent intent = new Intent(this, RoomAvailabilityActivity.class);
        startActivity(intent);
    }

    private void showConfigurationSection() {
        View configSection = findViewById(R.id.configurationSection);
        View availabilitySection = findViewById(R.id.availabilitySection);

        if (configSection != null) configSection.setVisibility(View.VISIBLE);
        if (availabilitySection != null) availabilitySection.setVisibility(View.GONE);
    }

    private void showAvailabilitySection() {
        View configSection = findViewById(R.id.configurationSection);
        View availabilitySection = findViewById(R.id.availabilitySection);

        if (configSection != null) configSection.setVisibility(View.GONE);
        if (availabilitySection != null) availabilitySection.setVisibility(View.VISIBLE);

        loadAllRooms();
    }

    private void loadAllRooms() {
        if (roomList == null) return;

        try {
            roomList.clear();
            List<String[]> availabilityData = dbHelper.getAllRoomAvailability();

            Log.d("AvailabilityActivity", "Loading rooms from " + availabilityData.size() + " availability records");

            for (String[] data : availabilityData) {
                if (data.length >= 4) {
                    String floor = data[0];
                    String sharingType = data[1];
                    int availableRooms = Integer.parseInt(data[2]);
                    int totalRooms = Integer.parseInt(data[3]);
                    int occupiedRooms = totalRooms - availableRooms;

                    int floorNumber = getFloorNumber(floor);
                    int sharingNumber = getSharingNumber(sharingType);

                    // Add available rooms with proper numbering
                    for (int i = 1; i <= availableRooms; i++) {
                        Room room = new Room();
                        String roomNum = getRoomNumber(floorNumber, i);
                        room.setRoomNumber(roomNum);
                        room.setBlock(floor);
                        room.setFloor(floorNumber);
                        room.setSharingType(sharingNumber);
                        room.setStatus("Available");
                        room.setTotalBeds(sharingNumber);
                        room.setOccupiedBeds(0);
                        roomList.add(room);
                    }

                    // Add occupied rooms with proper numbering
                    for (int i = availableRooms + 1; i <= totalRooms; i++) {
                        Room room = new Room();
                        String roomNum = getRoomNumber(floorNumber, i);
                        room.setRoomNumber(roomNum);
                        room.setBlock(floor);
                        room.setFloor(floorNumber);
                        room.setSharingType(sharingNumber);
                        room.setStatus("Occupied");
                        room.setTotalBeds(sharingNumber);
                        room.setOccupiedBeds(sharingNumber);
                        roomList.add(room);
                    }

                    Log.d("AvailabilityActivity", floor + " - " + sharingType +
                            ": " + availableRooms + " available, " + occupiedRooms + " occupied");
                }
            }

            if (roomAdapter != null) {
                roomAdapter.notifyDataSetChanged();
                Log.d("AvailabilityActivity", "Room adapter updated with " + roomList.size() + " rooms");
            }
        } catch (Exception e) {
            Log.e("AvailabilityActivity", "Error loading rooms: " + e.getMessage());
            Toast.makeText(this, "Error loading room data", Toast.LENGTH_SHORT).show();
        }
    }

    private int getFloorNumber(String floorName) {
        if (floorName.equals("Ground Floor")) return 0;
        if (floorName.startsWith("1st")) return 1;
        if (floorName.startsWith("2nd")) return 2;
        if (floorName.startsWith("3rd")) return 3;
        if (floorName.startsWith("4th")) return 4;
        if (floorName.startsWith("5th")) return 5;
        if (floorName.startsWith("6th")) return 6;
        if (floorName.startsWith("7th")) return 7;
        if (floorName.startsWith("8th")) return 8;
        if (floorName.startsWith("9th")) return 9;
        if (floorName.startsWith("10th")) return 10;
        return 0;
    }

    private int getSharingNumber(String sharingType) {
        if (sharingType.startsWith("1")) return 1;
        if (sharingType.startsWith("2")) return 2;
        if (sharingType.startsWith("3")) return 3;
        return 1;
    }

    private void filterRoomsBySharing(String sharingType) {
        if (roomList == null) return;

        try {
            roomList.clear();
            List<String[]> availabilityData = dbHelper.getAllRoomAvailability();

            for (String[] data : availabilityData) {
                if (data.length >= 4) {
                    String floor = data[0];
                    String sharing = data[1];
                    int availableRooms = Integer.parseInt(data[2]);
                    int totalRooms = Integer.parseInt(data[3]);
                    int occupiedRooms = totalRooms - availableRooms;

                    if (sharing.equals(sharingType)) {
                        int floorNumber = getFloorNumber(floor);
                        int sharingNumber = getSharingNumber(sharingType);

                        // Add available rooms
                        for (int i = 1; i <= availableRooms; i++) {
                            Room room = new Room();
                            String roomNum = getRoomNumber(floorNumber, i);
                            room.setRoomNumber(roomNum);
                            room.setBlock(floor);
                            room.setFloor(floorNumber);
                            room.setSharingType(sharingNumber);
                            room.setStatus("Available");
                            room.setTotalBeds(sharingNumber);
                            room.setOccupiedBeds(0);
                            roomList.add(room);
                        }

                        // Add occupied rooms
                        for (int i = availableRooms + 1; i <= totalRooms; i++) {
                            Room room = new Room();
                            String roomNum = getRoomNumber(floorNumber, i);
                            room.setRoomNumber(roomNum);
                            room.setBlock(floor);
                            room.setFloor(floorNumber);
                            room.setSharingType(sharingNumber);
                            room.setStatus("Occupied");
                            room.setTotalBeds(sharingNumber);
                            room.setOccupiedBeds(sharingNumber);
                            roomList.add(room);
                        }
                    }
                }
            }

            if (roomAdapter != null) {
                roomAdapter.notifyDataSetChanged();
            }

            Log.d("AvailabilityActivity", "Filtered rooms by " + sharingType + ": " + roomList.size() + " rooms");
        } catch (Exception e) {
            Log.e("AvailabilityActivity", "Error filtering rooms by sharing: " + e.getMessage());
        }
    }

    private void filterRoomsByStatus(String status) {
        if (status.equals("All")) {
            loadAllRooms();
            return;
        }

        if (roomList == null || spinnerSharingType == null) return;

        try {
            List<Room> tempList = new ArrayList<>();
            String selectedSharingType = spinnerSharingType.getSelectedItem().toString();

            List<String[]> availabilityData = dbHelper.getAllRoomAvailability();

            for (String[] data : availabilityData) {
                if (data.length >= 4) {
                    String floor = data[0];
                    String sharingType = data[1];
                    int availableRooms = Integer.parseInt(data[2]);
                    int totalRooms = Integer.parseInt(data[3]);
                    int occupiedRooms = totalRooms - availableRooms;

                    if (sharingType.equals(selectedSharingType)) {
                        int floorNumber = getFloorNumber(floor);
                        int sharingNumber = getSharingNumber(selectedSharingType);

                        if (status.equals("Available")) {
                            for (int i = 1; i <= availableRooms; i++) {
                                Room room = new Room();
                                String roomNum = getRoomNumber(floorNumber, i);
                                room.setRoomNumber(roomNum);
                                room.setBlock(floor);
                                room.setFloor(floorNumber);
                                room.setSharingType(sharingNumber);
                                room.setStatus("Available");
                                room.setTotalBeds(sharingNumber);
                                room.setOccupiedBeds(0);
                                tempList.add(room);
                            }
                        } else if (status.equals("Occupied")) {
                            for (int i = availableRooms + 1; i <= totalRooms; i++) {
                                Room room = new Room();
                                String roomNum = getRoomNumber(floorNumber, i);
                                room.setRoomNumber(roomNum);
                                room.setBlock(floor);
                                room.setFloor(floorNumber);
                                room.setSharingType(sharingNumber);
                                room.setStatus("Occupied");
                                room.setTotalBeds(sharingNumber);
                                room.setOccupiedBeds(sharingNumber);
                                tempList.add(room);
                            }
                        }
                    }
                }
            }

            roomList.clear();
            roomList.addAll(tempList);

            if (roomAdapter != null) {
                roomAdapter.notifyDataSetChanged();
            }

            Log.d("AvailabilityActivity", "Filtered rooms by status " + status + ": " + roomList.size() + " rooms");
        } catch (Exception e) {
            Log.e("AvailabilityActivity", "Error filtering rooms by status: " + e.getMessage());
        }
    }

    private String getStatusFromRadioButton(int checkedId) {
        if (checkedId == R.id.radioAvailable) return "Available";
        else if (checkedId == R.id.radioOccupied) return "Occupied";
        else return "All";
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isConfigurationSaved) {
            refreshRoomAvailability();
        }
    }

    private void refreshRoomAvailability() {
        try {
            Log.d("AvailabilityActivity", "Refreshing room availability data");

            loadAllRooms();

            if (spinnerSharingType != null && spinnerSharingType.getSelectedItemPosition() != -1) {
                String selectedSharing = spinnerSharingType.getSelectedItem().toString();
                filterRoomsBySharing(selectedSharing);
            }

            if (radioGroupStatus != null && radioGroupStatus.getCheckedRadioButtonId() != -1) {
                String status = getStatusFromRadioButton(radioGroupStatus.getCheckedRadioButtonId());
                if (!status.equals("All")) {
                    filterRoomsByStatus(status);
                }
            }

            Toast.makeText(this, "Room availability updated", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("AvailabilityActivity", "Error refreshing room availability: " + e.getMessage());
        }
    }
}

class Room {
    private String roomNumber;
    private String block;
    private int floor;
    private int sharingType;
    private String status;
    private int totalBeds;
    private int occupiedBeds;

    public Room() {
    }

    public Room(String roomNumber, String block, int floor, int sharingType, String status, int totalBeds, int occupiedBeds) {
        this.roomNumber = roomNumber;
        this.block = block;
        this.floor = floor;
        this.sharingType = sharingType;
        this.status = status;
        this.totalBeds = totalBeds;
        this.occupiedBeds = occupiedBeds;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBlock() {
        return block;
    }

    public void setBlock(String block) {
        this.block = block;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public int getSharingType() {
        return sharingType;
    }

    public void setSharingType(int sharingType) {
        this.sharingType = sharingType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalBeds() {
        return totalBeds;
    }

    public void setTotalBeds(int totalBeds) {
        this.totalBeds = totalBeds;
    }

    public int getOccupiedBeds() {
        return occupiedBeds;
    }

    public void setOccupiedBeds(int occupiedBeds) {
        this.occupiedBeds = occupiedBeds;
    }
}