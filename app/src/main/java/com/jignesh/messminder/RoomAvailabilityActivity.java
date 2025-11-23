package com.jignesh.messminder;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoomAvailabilityActivity extends AppCompatActivity {
    private static final String TAG = "RoomAvailActivity";

    private DBHelper dbHelper;
    private Spinner spinnerSharingType;
    private RadioGroup radioGroupStatus;
    private LinearLayout roomsContainer;
    private String selectedSharingType = "1-sharing";
    private String selectedStatus = "Available";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_availability);

        dbHelper = new DBHelper(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Room Availability");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initializeViews();
        setupSpinner();
        setupRadioGroup();
        loadRoomAvailability();
    }

    private void initializeViews() {
        spinnerSharingType = findViewById(R.id.spinnerSharingType);
        radioGroupStatus = findViewById(R.id.radioGroupStatus);

        // Create rooms container programmatically if RecyclerView is used in XML
        // Otherwise use the existing container
        ScrollView scrollView = (ScrollView) findViewById(R.id.recyclerViewRooms).getParent();
        if (scrollView != null) {
            roomsContainer = new LinearLayout(this);
            roomsContainer.setOrientation(LinearLayout.VERTICAL);
            roomsContainer.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            roomsContainer.setPadding(16, 16, 16, 16);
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

        spinnerSharingType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (view != null && view instanceof TextView) {
                    TextView textView = (TextView) view;
                    textView.setTextColor(Color.BLACK);
                    textView.setBackgroundColor(Color.WHITE);
                }
                selectedSharingType = (position + 1) + "-sharing";
                loadRoomAvailability();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupRadioGroup() {
        radioGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioAvailable) {
                selectedStatus = "Available";
            } else if (checkedId == R.id.radioOccupied) {
                selectedStatus = "Occupied";
            }
            loadRoomAvailability();
        });
    }

    private void loadRoomAvailability() {
        if (roomsContainer != null) {
            roomsContainer.removeAllViews();
        } else {
            // If using the layout's container directly
            View recyclerView = findViewById(R.id.recyclerViewRooms);
            if (recyclerView != null && recyclerView.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) recyclerView.getParent();
                int index = parent.indexOfChild(recyclerView);
                parent.removeView(recyclerView);

                roomsContainer = new LinearLayout(this);
                roomsContainer.setOrientation(LinearLayout.VERTICAL);
                roomsContainer.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                roomsContainer.setPadding(16, 16, 16, 16);
                parent.addView(roomsContainer, index);
            }
        }

        try {
            Log.d(TAG, "Loading rooms for sharing: " + selectedSharingType + ", status: " + selectedStatus);

            List<String[]> availabilityData = dbHelper.getAllRoomAvailability();
            Map<String, FloorRoomData> floorDataMap = new HashMap<>();

            // Group rooms by floor
            for (String[] data : availabilityData) {
                if (data.length >= 4 && data[1].equals(selectedSharingType)) {
                    String floor = data[0];
                    int availableRooms = Integer.parseInt(data[2]);
                    int totalRooms = Integer.parseInt(data[3]);

                    FloorRoomData floorData = new FloorRoomData();
                    floorData.floorName = floor;
                    floorData.availableRooms = availableRooms;
                    floorData.totalRooms = totalRooms;
                    floorData.occupiedRooms = totalRooms - availableRooms;

                    floorDataMap.put(floor, floorData);
                }
            }

            // Display floor-wise room information
            if (floorDataMap.isEmpty()) {
                TextView noDataText = new TextView(this);
                noDataText.setText("No rooms configured for " + selectedSharingType);
                noDataText.setTextSize(16);
                noDataText.setTextColor(Color.GRAY);
                noDataText.setPadding(16, 32, 16, 32);
                noDataText.setGravity(android.view.Gravity.CENTER);
                roomsContainer.addView(noDataText);
            } else {
                // Sort and display floors in order
                List<String> sortedFloors = new ArrayList<>(floorDataMap.keySet());
                sortedFloors.sort((f1, f2) -> {
                    int num1 = getFloorNumber(f1);
                    int num2 = getFloorNumber(f2);
                    return Integer.compare(num1, num2);
                });

                for (String floor : sortedFloors) {
                    FloorRoomData floorData = floorDataMap.get(floor);
                    addFloorCard(floorData);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading room availability: " + e.getMessage(), e);
        }
    }

    private void addFloorCard(FloorRoomData floorData) {
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 16);
        cardView.setLayoutParams(cardParams);
        cardView.setRadius(8);
        cardView.setCardElevation(4);
        cardView.setCardBackgroundColor(Color.WHITE);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(16, 16, 16, 16);

        // Floor title
        TextView floorTitle = new TextView(this);
        floorTitle.setText(floorData.floorName);
        floorTitle.setTextSize(20);
        floorTitle.setTypeface(null, Typeface.BOLD);
        floorTitle.setTextColor(Color.parseColor("#2C3E50"));
        floorTitle.setPadding(0, 0, 0, 12);
        mainLayout.addView(floorTitle);

        // Sharing type info
        TextView sharingInfo = new TextView(this);
        sharingInfo.setText("Sharing Type: " + selectedSharingType);
        sharingInfo.setTextSize(14);
        sharingInfo.setTextColor(Color.parseColor("#7F8C8D"));
        sharingInfo.setPadding(0, 0, 0, 8);
        mainLayout.addView(sharingInfo);

        // Total rooms info
        TextView totalInfo = new TextView(this);
        totalInfo.setText("Total Rooms: " + floorData.totalRooms);
        totalInfo.setTextSize(16);
        totalInfo.setTextColor(Color.parseColor("#2196F3"));
        totalInfo.setTypeface(null, Typeface.BOLD);
        totalInfo.setPadding(0, 4, 0, 4);
        mainLayout.addView(totalInfo);

        // Available rooms info
        TextView availableInfo = new TextView(this);
        availableInfo.setText("Available Rooms: " + floorData.availableRooms);
        availableInfo.setTextSize(16);
        availableInfo.setTextColor(Color.parseColor("#4CAF50"));
        availableInfo.setTypeface(null, Typeface.BOLD);
        availableInfo.setPadding(0, 4, 0, 4);
        mainLayout.addView(availableInfo);

        // Occupied rooms info
        TextView occupiedInfo = new TextView(this);
        occupiedInfo.setText("Occupied Rooms: " + floorData.occupiedRooms);
        occupiedInfo.setTextSize(16);
        occupiedInfo.setTextColor(Color.parseColor("#F44336"));
        occupiedInfo.setTypeface(null, Typeface.BOLD);
        occupiedInfo.setPadding(0, 4, 0, 12);
        mainLayout.addView(occupiedInfo);

        // Room numbers section
        TextView roomNumbersLabel = new TextView(this);
        roomNumbersLabel.setText("Room Numbers:");
        roomNumbersLabel.setTextSize(14);
        roomNumbersLabel.setTypeface(null, Typeface.BOLD);
        roomNumbersLabel.setTextColor(Color.parseColor("#34495E"));
        roomNumbersLabel.setPadding(0, 8, 0, 8);
        mainLayout.addView(roomNumbersLabel);

        // Display room numbers based on selected status
        LinearLayout roomNumbersLayout = new LinearLayout(this);
        roomNumbersLayout.setOrientation(LinearLayout.HORIZONTAL);
        roomNumbersLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // Wrap content for better display
        android.widget.GridLayout gridLayout = new android.widget.GridLayout(this);
        gridLayout.setColumnCount(4);
        gridLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        int floorNumber = getFloorNumber(floorData.floorName);

        if (selectedStatus.equals("Available")) {
            // Show available room numbers
            for (int i = 1; i <= floorData.availableRooms; i++) {
                String roomNum = getRoomNumber(floorNumber, i);
                TextView roomNumText = createRoomNumberTextView(roomNum, true);
                gridLayout.addView(roomNumText);
            }
        } else {
            // Show occupied room numbers
            for (int i = floorData.availableRooms + 1; i <= floorData.totalRooms; i++) {
                String roomNum = getRoomNumber(floorNumber, i);
                TextView roomNumText = createRoomNumberTextView(roomNum, false);
                gridLayout.addView(roomNumText);
            }
        }

        mainLayout.addView(gridLayout);

        cardView.addView(mainLayout);
        roomsContainer.addView(cardView);
    }

    private TextView createRoomNumberTextView(String roomNumber, boolean isAvailable) {
        TextView textView = new TextView(this);
        android.widget.GridLayout.LayoutParams params = new android.widget.GridLayout.LayoutParams();
        params.width = 0;
        params.height = android.widget.GridLayout.LayoutParams.WRAP_CONTENT;
        params.columnSpec = android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f);
        params.setMargins(4, 4, 4, 4);
        textView.setLayoutParams(params);

        textView.setText(roomNumber);
        textView.setTextSize(14);
        textView.setPadding(12, 8, 12, 8);
        textView.setGravity(android.view.Gravity.CENTER);

        if (isAvailable) {
            textView.setBackgroundColor(Color.parseColor("#E8F5E9"));
            textView.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            textView.setBackgroundColor(Color.parseColor("#FFEBEE"));
            textView.setTextColor(Color.parseColor("#C62828"));
        }

        return textView;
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

    private String getRoomNumber(int floor, int roomIndex) {
        if (floor == 0) {
            // Ground floor: 001, 002, 003...
            return String.format("%03d", roomIndex);
        } else {
            // Other floors: 101, 102... for 1st floor, 201, 202... for 2nd floor
            return String.format("%d%02d", floor, roomIndex);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Inner class to hold floor room data
    private static class FloorRoomData {
        String floorName;
        int availableRooms;
        int occupiedRooms;
        int totalRooms;
    }
}