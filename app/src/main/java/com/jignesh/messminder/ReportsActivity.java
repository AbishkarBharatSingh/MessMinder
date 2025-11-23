package com.jignesh.messminder;

import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity {

    private static final String TAG = "ReportsActivity";
    private static final String CHANNEL_ID = "report_export_channel";
    private static final int NOTIFICATION_ID = 2001;

    private DBHelper dbHelper;
    private LinearLayout mainLayout;
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    private String currentReportTitle = "";
    private String currentReportType = "";
    private List<Map<String, String>> currentReportData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DBHelper(this);
        createNotificationChannel();

        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));
        drawerLayout.setBackgroundColor(Color.WHITE);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(Color.WHITE);

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(20, 20, 20, 20);
        mainLayout.setBackgroundColor(Color.WHITE);
        scrollView.addView(mainLayout);

        drawerLayout.addView(scrollView);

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

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Reports");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        setupNavigationDrawer();
        setupReportButtons();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Report Export Channel";
            String description = "Notifications for report exports";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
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
                intent = new Intent(ReportsActivity.this, DashboardActivity.class);
                break;
            case "bookings":
                intent = new Intent(ReportsActivity.this, BookingActivity.class);
                break;
            case "checkin":
                intent = new Intent(ReportsActivity.this, CheckInActivity.class);
                break;
            case "checkout":
                intent = new Intent(ReportsActivity.this, CheckoutsActivity.class);
                break;
            case "availability":
                intent = new Intent(ReportsActivity.this, AvailabilityActivity.class);
                break;
            case "payments":
                intent = new Intent(ReportsActivity.this, PaymentActivity.class);
                break;
            case "PG profile":
                intent = new Intent(ReportsActivity.this, UserProfileActivity.class);
                break;
            case "notices":
                intent = new Intent(ReportsActivity.this, NoticesActivity.class);
                break;
            case "schedule":
                intent = new Intent(ReportsActivity.this, settings.class);
                break;
            case "reports":
                return;
            case "faq":
                intent = new Intent(ReportsActivity.this, FAQActivity.class);
                break;
            case "contact":
                intent = new Intent(ReportsActivity.this, ContactUsActivity.class);
                break;
            case "issues":
                intent = new Intent(ReportsActivity.this, IssuesActivity.class);
                break;
            case "about":
                intent = new Intent(ReportsActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void setupReportButtons() {
        TextView titleView = new TextView(this);
        titleView.setText("REPORTS DASHBOARD");
        titleView.setTextSize(24);
        titleView.setTextColor(Color.parseColor("#333333"));
        titleView.setPadding(0, 0, 0, 30);
        titleView.setGravity(Gravity.CENTER);
        titleView.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(titleView);

        Button availabilityBtn = createButton("Availability Report");
        availabilityBtn.setOnClickListener(v -> showAvailabilityReport());
        mainLayout.addView(availabilityBtn);

        Button paymentBtn = createButton("Payment Report");
        paymentBtn.setOnClickListener(v -> showPaymentReportOptions());
        mainLayout.addView(paymentBtn);

        Button checkinBtn = createButton("Check-in Report");
        checkinBtn.setOnClickListener(v -> showCheckinReport());
        mainLayout.addView(checkinBtn);

        Button checkoutBtn = createButton("Check-out Report");
        checkoutBtn.setOnClickListener(v -> showCheckoutReport());
        mainLayout.addView(checkoutBtn);

        Button bookingBtn = createButton("Booking Report");
        bookingBtn.setOnClickListener(v -> showBookingReport());
        mainLayout.addView(bookingBtn);

        Button userBtn = createButton("User Report");
        userBtn.setOnClickListener(v -> showUserReport());
        mainLayout.addView(userBtn);

        addTopSpacingToFirstButton();
    }

    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(18);
        button.setPadding(20, 20, 20, 20);
        button.setBackgroundColor(Color.parseColor("#C0C0C0"));
        button.setTextColor(Color.BLACK);
        button.setAllCaps(false);

        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(Color.parseColor("#C0C0C0"));
        drawable.setStroke(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                Color.BLACK
        );
        drawable.setCornerRadius(8);
        button.setBackground(drawable);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 15, 0, 15);
        params.height = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 70, getResources().getDisplayMetrics()
        );

        button.setLayoutParams(params);
        return button;
    }

    private void addTopSpacingToFirstButton() {
        if (mainLayout.getChildCount() > 1) {
            View firstButton = mainLayout.getChildAt(1);
            if (firstButton instanceof Button) {
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) firstButton.getLayoutParams();
                int topMargin = (int) (getResources().getDisplayMetrics().heightPixels * 0.15);
                params.setMargins(0, topMargin, 0, 15);
                firstButton.setLayoutParams(params);
            }
        }
    }

    private void showAvailabilityReport() {
        currentReportTitle = "Availability Report";
        currentReportType = "AVAILABILITY";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT floor, sharing_type, available_rooms, total_rooms " +
                "FROM room_availability " +
                "ORDER BY floor, sharing_type";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            Map<String, Map<String, String[]>> floorData = new HashMap<>();

            do {
                String floor = cursor.getString(0);
                String sharingType = cursor.getString(1);
                String available = cursor.getString(2);
                String total = cursor.getString(3);

                if (!floorData.containsKey(floor)) {
                    floorData.put(floor, new HashMap<>());
                }
                floorData.get(floor).put(sharingType, new String[]{available, total});
            } while (cursor.moveToNext());

            cursor.close();
            showProfessionalReportDialog(floorData);
        } else {
            if (cursor != null) cursor.close();
            Toast.makeText(this, "No availability data found", Toast.LENGTH_SHORT).show();
        }

        db.close();
    }

    private void showPaymentReportOptions() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Payment Report Options");

        String[] options = {"Total Members", "Paid Members", "Unpaid Members"};

        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    showYearMonthSelectionForPayment("total");
                    break;
                case 1:
                    showYearMonthSelectionForPayment("paid");
                    break;
                case 2:
                    showYearMonthSelectionForPayment("unpaid");
                    break;
            }
        });

        builder.show();
    }

    private void showYearMonthSelectionForPayment(String reportType) {
        AlertDialog.Builder yearBuilder = new AlertDialog.Builder(this);
        yearBuilder.setTitle("Select Year");

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        String[] years = new String[5];
        for (int i = 0; i < 5; i++) {
            years[i] = String.valueOf(currentYear - i);
        }

        yearBuilder.setItems(years, (dialog, which) -> {
            int selectedYear = Integer.parseInt(years[which]);
            showMonthSelectionForPayment(reportType, selectedYear);
        });

        yearBuilder.show();
    }

    private void showMonthSelectionForPayment(String reportType, int selectedYear) {
        AlertDialog.Builder monthBuilder = new AlertDialog.Builder(this);
        monthBuilder.setTitle("Select Month");

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};

        monthBuilder.setItems(months, (dialog, which) -> {
            int selectedMonth = which + 1;
            switch (reportType) {
                case "total":
                    currentReportTitle = "Payment Report - Total Members";
                    currentReportType = "PAYMENT_TOTAL";
                    showPaymentReportForYearMonth(null, selectedYear, selectedMonth);
                    break;
                case "paid":
                    currentReportTitle = "Payment Report - Paid Members";
                    currentReportType = "PAYMENT_PAID";
                    showPaymentReportForYearMonth("1", selectedYear, selectedMonth);
                    break;
                case "unpaid":
                    currentReportTitle = "Payment Report - Unpaid Members";
                    currentReportType = "PAYMENT_UNPAID";
                    showPaymentReportForYearMonth("0", selectedYear, selectedMonth);
                    break;
            }
        });

        monthBuilder.show();
    }

    private void showPaymentReportForYearMonth(String paymentStatus, int year, int month) {
        String[] monthNames = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        String monthName = monthNames[month - 1];

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query;
        String[] selectionArgs;

        if (paymentStatus != null) {
            query = "SELECT DISTINCT u.id, u.username, u.email, u.gender, u.phone, " +
                    "COALESCE(d.aadhar, 'Not Provided') as aadhar, u.register, " +
                    // UPDATED: Get room allocation from the last booking (including checked-out)
                    "COALESCE(b.allocated_floor, 'Not Assigned') as floor, " +
                    "COALESCE(b.allocated_room, 'Not Assigned') as room_no, " +
                    "COALESCE(b.sharing_type, 'Not Assigned') as sharing, " +
                    "COALESCE(p.amount, '0') as amount, " +
                    "COALESCE(p.payment_date, 'Not Paid') as payment_date " +
                    "FROM users u " +
                    "LEFT JOIN payments p ON u.email = p.email AND p.month = ? AND p.status = ? " +
                    // UPDATED: Join with the latest booking (including checked-out)
                    "LEFT JOIN (SELECT * FROM bookings WHERE booking_id IN " +
                    "(SELECT MAX(booking_id) FROM bookings GROUP BY user_id)) b ON u.id = b.user_id " +
                    "LEFT JOIN user_additional_details d ON u.email = d.user_email " +
                    "WHERE p.status = ? " +
                    "ORDER BY u.username";
            selectionArgs = new String[]{monthName, paymentStatus, paymentStatus};
        } else {
            query = "SELECT DISTINCT u.id, u.username, u.email, u.gender, u.phone, " +
                    "COALESCE(d.aadhar, 'Not Provided') as aadhar, u.register, " +
                    // UPDATED: Get room allocation from the last booking (including checked-out)
                    "COALESCE(b.allocated_floor, 'Not Assigned') as floor, " +
                    "COALESCE(b.allocated_room, 'Not Assigned') as room_no, " +
                    "COALESCE(b.sharing_type, 'Not Assigned') as sharing, " +
                    "COALESCE(p.amount, '0') as amount, " +
                    "COALESCE(p.payment_date, 'Not Paid') as payment_date " +
                    "FROM users u " +
                    "LEFT JOIN payments p ON u.email = p.email AND p.month = ? " +
                    // UPDATED: Join with the latest booking (including checked-out)
                    "LEFT JOIN (SELECT * FROM bookings WHERE booking_id IN " +
                    "(SELECT MAX(booking_id) FROM bookings GROUP BY user_id)) b ON u.id = b.user_id " +
                    "LEFT JOIN user_additional_details d ON u.email = d.user_email " +
                    "ORDER BY u.username";
            selectionArgs = new String[]{monthName};
        }

        Cursor cursor = db.rawQuery(query, selectionArgs);
        showProfessionalUserReportDialog(cursor, year, monthName);
        db.close();
    }

    private void showCheckinReport() {
        currentReportTitle = "Check-in Report";
        currentReportType = "CHECKIN";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT u.id, u.username, u.email, u.gender, u.phone, " +
                "COALESCE(d.aadhar, 'Not Provided') as aadhar, u.register, " +  // CHANGED: Get Aadhar from user_additional_details
                "b.allocated_floor, b.allocated_room, b.sharing_type, b.check_in_time " +
                "FROM users u " +
                "INNER JOIN bookings b ON u.id = b.user_id " +
                "LEFT JOIN user_additional_details d ON u.email = d.user_email " +  // ADDED: Join with user_additional_details
                "WHERE b.booking_status = 'checked_in' " +
                "ORDER BY u.username";

        Cursor cursor = db.rawQuery(query, null);
        showProfessionalUserReportDialog(cursor, 0, "");
        db.close();
    }

    private void showCheckoutReport() {
        currentReportTitle = "Check-out Report";
        currentReportType = "CHECKOUT";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT u.id, u.username, u.email, u.gender, u.phone, " +
                "COALESCE(d.aadhar, 'Not Provided') as aadhar, u.register, " +  // CHANGED: Get Aadhar from user_additional_details
                "b.allocated_floor, b.allocated_room, b.sharing_type, b.check_out_time " +
                "FROM users u " +
                "INNER JOIN bookings b ON u.id = b.user_id " +
                "LEFT JOIN user_additional_details d ON u.email = d.user_email " +  // ADDED: Join with user_additional_details
                "WHERE b.booking_status = 'checked_out' " +
                "ORDER BY u.username";

        Cursor cursor = db.rawQuery(query, null);
        showProfessionalUserReportDialog(cursor, 0, "");
        db.close();
    }

    private void showBookingReport() {
        currentReportTitle = "Booking Report";
        currentReportType = "BOOKING";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT u.id, u.username, u.email, u.gender, u.phone, " +
                "COALESCE(d.aadhar, 'Not Provided') as aadhar, u.register, " +  // CHANGED: Get Aadhar from user_additional_details
                "b.allocated_floor, b.allocated_room, b.sharing_type, " +
                "b.booking_status, b.booking_date " +
                "FROM users u " +
                "INNER JOIN bookings b ON u.id = b.user_id " +
                "LEFT JOIN user_additional_details d ON u.email = d.user_email " +  // ADDED: Join with user_additional_details
                "ORDER BY u.username";

        Cursor cursor = db.rawQuery(query, null);
        showProfessionalUserReportDialog(cursor, 0, "");
        db.close();
    }

    private void showUserReport() {
        currentReportTitle = "User Report with Complete Details";
        currentReportType = "USER";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT DISTINCT u.id, u.username, u.email, u.gender, u.phone, " +
                "COALESCE(d.aadhar, 'Not Provided') as aadhar, u.register, " +
                // UPDATED: Get room allocation from the last booking (including checked-out)
                "COALESCE(b.allocated_floor, 'Not Assigned') as floor, " +
                "COALESCE(b.allocated_room, 'Not Assigned') as room_no, " +
                "COALESCE(b.sharing_type, 'Single') as sharing_type, " +
                "COALESCE(p.amount, '0') as payment, " +
                "COALESCE(p.payment_date, 'Not Paid') as payment_date, " +
                "COALESCE(b.booking_status, 'No Booking') as status, " +
                "COALESCE(d.emergency_contact, 'Not Provided') as emergency_contact, " +
                "COALESCE(d.emergency_name, 'Not Provided') as emergency_name, " +
                "COALESCE(d.address, 'Not Provided') as address, " +
                "COALESCE(d.workplace_name, 'Not Provided') as workplace_name, " +
                "COALESCE(d.workplace_location, 'Not Provided') as workplace_location, " +
                "COALESCE(d.reference_name, 'Not Provided') as reference_name, " +
                "COALESCE(d.reference_number, 'Not Provided') as reference_number " +
                "FROM users u " +
                "LEFT JOIN (SELECT * FROM payments WHERE status = '1' GROUP BY email ORDER BY payment_date DESC) p ON u.email = p.email " +
                "LEFT JOIN user_additional_details d ON u.email = d.user_email " +
                // UPDATED: Join with the latest booking (including checked-out)
                "LEFT JOIN (SELECT * FROM bookings WHERE booking_id IN " +
                "(SELECT MAX(booking_id) FROM bookings GROUP BY user_id)) b ON u.id = b.user_id " +
                "ORDER BY u.username";

        Cursor cursor = db.rawQuery(query, null);
        showProfessionalUserReportDialog(cursor, 0, "");
        db.close();
    }

    private void showProfessionalReportDialog(Map<String, Map<String, String[]>> floorData) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(currentReportTitle);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.WHITE);

        LinearLayout containerLayout = new LinearLayout(this);
        containerLayout.setOrientation(LinearLayout.VERTICAL);
        containerLayout.setPadding(30, 30, 30, 30);
        containerLayout.setBackgroundColor(Color.WHITE);

        TextView titleView = new TextView(this);
        titleView.setText(currentReportTitle.toUpperCase());
        titleView.setTextSize(20);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setTextColor(Color.parseColor("#1976D2"));
        titleView.setGravity(Gravity.CENTER);
        titleView.setPadding(0, 0, 0, 20);
        containerLayout.addView(titleView);

        View separator = new View(this);
        separator.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 3
        ));
        separator.setBackgroundColor(Color.parseColor("#1976D2"));
        containerLayout.addView(separator);

        containerLayout.addView(createSpace(20));

        for (String floor : floorData.keySet()) {
            TextView floorTitle = new TextView(this);
            floorTitle.setText(floor);
            floorTitle.setTextSize(16);
            floorTitle.setTypeface(null, Typeface.BOLD);
            floorTitle.setTextColor(Color.parseColor("#333333"));
            floorTitle.setPadding(0, 10, 0, 10);
            containerLayout.addView(floorTitle);

            Map<String, String[]> sharingData = floorData.get(floor);
            for (String sharingType : sharingData.keySet()) {
                String[] data = sharingData.get(sharingType);
                TextView sharingInfo = new TextView(this);
                sharingInfo.setText("  " + sharingType + ": " + data[0] + "/" + data[1] + " available");
                sharingInfo.setTextSize(14);
                sharingInfo.setTextColor(Color.parseColor("#666666"));
                sharingInfo.setPadding(20, 5, 0, 5);
                containerLayout.addView(sharingInfo);
            }

            containerLayout.addView(createSpace(15));
        }

        scrollView.addView(containerLayout);
        builder.setView(scrollView);

        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.setNeutralButton("Export PDF", (dialog, which) -> exportToPDF());

        AlertDialog dialog = builder.create();
        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.95),
                    (int) (getResources().getDisplayMetrics().heightPixels * 0.85)
            );
        }
    }

    private void showProfessionalUserReportDialog(Cursor cursor, int year, String month) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        String title = year > 0 ? currentReportTitle + " - " + month + " " + year : currentReportTitle;
        builder.setTitle(title);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#F5F5F5"));

        LinearLayout containerLayout = new LinearLayout(this);
        containerLayout.setOrientation(LinearLayout.VERTICAL);
        containerLayout.setPadding(20, 20, 20, 20);
        containerLayout.setBackgroundColor(Color.parseColor("#F5F5F5"));

        // Store cursor data in a list to avoid cursor closed issues
        List<String[]> userDataList = new ArrayList<>();
        int count = 0;

        if (cursor != null && cursor.moveToFirst()) {
            do {
                count++;
                String[] userData = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    userData[i] = cursor.getString(i);
                }
                userDataList.add(userData);
                containerLayout.addView(createMemberCard(userData, count));
                containerLayout.addView(createSpace(15));
            } while (cursor.moveToNext());
        } else {
            TextView noData = new TextView(this);
            noData.setText("No data found");
            noData.setTextSize(16);
            noData.setGravity(Gravity.CENTER);
            noData.setPadding(0, 50, 0, 50);
            containerLayout.addView(noData);
        }

        // Close cursor immediately after reading
        if (cursor != null) {
            cursor.close();
        }

        TextView totalView = new TextView(this);
        totalView.setText("Total Records: " + count);
        totalView.setTextSize(16);
        totalView.setTypeface(null, Typeface.BOLD);
        totalView.setTextColor(Color.parseColor("#1976D2"));
        totalView.setPadding(0, 20, 0, 0);
        totalView.setGravity(Gravity.CENTER);
        containerLayout.addView(totalView);

        scrollView.addView(containerLayout);
        builder.setView(scrollView);

        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());

        int finalCount = count;
        builder.setNeutralButton("Export PDF", (dialog, which) -> {
            // Use stored data list instead of cursor
            exportUserReportToPDF(userDataList, finalCount, year, month);
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.95),
                    (int) (getResources().getDisplayMetrics().heightPixels * 0.85)
            );
        }
    }

    private LinearLayout createMemberCard(String[] userData, int memberNumber) {
        LinearLayout cardLayout = new LinearLayout(this);
        cardLayout.setOrientation(LinearLayout.VERTICAL);
        cardLayout.setBackgroundColor(Color.WHITE);
        cardLayout.setPadding(25, 25, 25, 25);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardLayout.setLayoutParams(cardParams);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            cardLayout.setElevation(4);
        }

        // Header with avatar and basic info in MULTIPLE LINES
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setPadding(0, 0, 0, 20);

        // Avatar
        ImageView avatarView = new ImageView(this);
        int avatarSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 80, getResources().getDisplayMetrics());
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(avatarSize, avatarSize);
        avatarParams.setMargins(0, 0, 20, 0);
        avatarView.setLayoutParams(avatarParams);

        String gender = userData[3];
        if ("Female".equals(gender)) {
            avatarView.setImageResource(R.drawable.avataar_girl);
        } else {
            avatarView.setImageResource(R.drawable.avataar_boy);
        }
        headerLayout.addView(avatarView);

        // Basic info next to avatar - NOW IN MULTIPLE LINES
        LinearLayout basicInfoLayout = new LinearLayout(this);
        basicInfoLayout.setOrientation(LinearLayout.VERTICAL);
        basicInfoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // MULTIPLE LINES for Member #, Name, ID, Gender
        TextView memberNumberView = new TextView(this);
        memberNumberView.setText("Member #" + memberNumber);
        memberNumberView.setTextSize(13);
        memberNumberView.setTypeface(null, Typeface.BOLD);
        memberNumberView.setTextColor(Color.parseColor("#1976D2"));
        basicInfoLayout.addView(memberNumberView);

        TextView nameView = new TextView(this);
        nameView.setText("Name: " + userData[1]);
        nameView.setTextSize(13);
        nameView.setTypeface(null, Typeface.BOLD);
        nameView.setTextColor(Color.parseColor("#1976D2"));
        basicInfoLayout.addView(nameView);

        TextView idView = new TextView(this);
        idView.setText("ID: " + userData[0]);
        idView.setTextSize(13);
        idView.setTypeface(null, Typeface.BOLD);
        idView.setTextColor(Color.parseColor("#1976D2"));
        basicInfoLayout.addView(idView);

        TextView genderView = new TextView(this);
        genderView.setText("Gender: " + gender);
        genderView.setTextSize(13);
        genderView.setTypeface(null, Typeface.BOLD);
        genderView.setTextColor(Color.parseColor("#1976D2"));
        basicInfoLayout.addView(genderView);

        headerLayout.addView(basicInfoLayout);
        cardLayout.addView(headerLayout);

        cardLayout.addView(createDivider());

        // Rest of the method remains the same...
        // Contact Details
        addInfoRow(cardLayout, "Email", userData[2], false);
        addInfoRow(cardLayout, "Mobile No", formatPhoneNumber(userData[4]), false);
        addInfoRow(cardLayout, "Aadhar No", formatAadharNumber(userData[5]), false);
        addInfoRow(cardLayout, "Registration Date", userData[6], false);

        cardLayout.addView(createSpace(15));

        // Report-specific details based on type
        switch (currentReportType) {
            case "USER":
                addUserReportDetails(cardLayout, userData);
                break;
            case "BOOKING":
                addBookingReportDetails(cardLayout, userData);
                break;
            case "CHECKIN":
                addCheckinReportDetails(cardLayout, userData);
                break;
            case "CHECKOUT":
                addCheckoutReportDetails(cardLayout, userData);
                break;
            case "PAYMENT_TOTAL":
            case "PAYMENT_PAID":
            case "PAYMENT_UNPAID":
                addPaymentReportDetails(cardLayout, userData);
                break;
        }

        return cardLayout;
    }

    // Overloaded method to accept Cursor (for backwards compatibility)
    private LinearLayout createMemberCard(Cursor cursor, int memberNumber) {
        String[] userData = new String[cursor.getColumnCount()];
        for (int i = 0; i < cursor.getColumnCount(); i++) {
            userData[i] = cursor.getString(i);
        }
        return createMemberCard(userData, memberNumber);
    }

    private void addUserReportDetails(LinearLayout layout, String[] userData) {
        layout.addView(createSectionHeader("Booking Details"));
        addInfoRow(layout, "Floor No", userData[7], false);
        addInfoRow(layout, "Room No", userData[8], false);
        addInfoRow(layout, "Sharing Type", userData[9], false);
        layout.addView(createSpace(15));

        layout.addView(createSectionHeader("Payment Details"));
        addInfoRow(layout, "Payment Amount", "₹" + userData[10], true);
        addInfoRow(layout, "Payment Date", userData[11], true);
        layout.addView(createSpace(15));

        layout.addView(createSectionHeader("Additional Booking Details"));
        String status = userData[12];

        // UPDATED: Show appropriate status for checked-out users
        if ("checked_out".equals(status)) {
            addInfoRow(layout, "Booking Status", "Booking Completed", true);
            addInfoRow(layout, "Check-in Status", "Check-in Completed", false);
            addInfoRow(layout, "Check-out Status", "Active", false);
        } else if ("checked_in".equals(status)) {
            addInfoRow(layout, "Booking Status", status, true);
            addInfoRow(layout, "Check-in Status", "Checked In", false);
            addInfoRow(layout, "Check-out Status", "Currently Checked In", false);
        } else {
            addInfoRow(layout, "Booking Status", status, true);
            addInfoRow(layout, "Check-in Status", "Not Checked In", false);
            addInfoRow(layout, "Check-out Status", "Not Applicable", false);
        }
        layout.addView(createSpace(15));

        layout.addView(createSectionHeader("Additional Details"));
        addInfoRow(layout, "Emergency Contact", userData[13], false);
        addInfoRow(layout, "Emergency Name", userData[14], false);
        addInfoRow(layout, "Address", userData[15], false);
        addInfoRow(layout, "Working/College Name", userData[16], false);
        addInfoRow(layout, "Working/College Location", userData[17], false);
        addInfoRow(layout, "Reference Name", userData[18], false);
        addInfoRow(layout, "Reference Number", userData[19], false);
    }

    private void addBookingReportDetails(LinearLayout layout, String[] userData) {
        layout.addView(createSectionHeader("Booking Details"));
        addInfoRow(layout, "Booking Status", userData[10], true);
        addInfoRow(layout, "Booking Date", userData[11], true);
        layout.addView(createSpace(15));

        layout.addView(createSectionHeader("Room Allocation Details"));
        addInfoRow(layout, "Floor No", userData[7], false);
        addInfoRow(layout, "Room No", userData[8], false);
        addInfoRow(layout, "Sharing Type", userData[9], false);
    }

    private void addCheckinReportDetails(LinearLayout layout, String[] userData) {
        layout.addView(createSectionHeader("Check-in Details"));
        addInfoRow(layout, "Check-in Status", "Active", true);
        addInfoRow(layout, "Check-in Time", userData[10], true);
        layout.addView(createSpace(15));

        layout.addView(createSectionHeader("Room Allocation Details"));
        addInfoRow(layout, "Floor No", userData[7], false);
        addInfoRow(layout, "Room No", userData[8], false);
        addInfoRow(layout, "Sharing Type", userData[9], false);
    }

    private void addCheckoutReportDetails(LinearLayout layout, String[] userData) {
        layout.addView(createSectionHeader("Check-out Details"));
        addInfoRow(layout, "Check-out Status", "Inactive", true);
        addInfoRow(layout, "Check-out Time", userData[10], true);
        layout.addView(createSpace(15));

        layout.addView(createSectionHeader("Room Allocation Details"));
        addInfoRow(layout, "Floor No", userData[7], false);
        addInfoRow(layout, "Room No", userData[8], false);
        addInfoRow(layout, "Sharing Type", userData[9], false);
    }

    private void addPaymentReportDetails(LinearLayout layout, String[] userData) {
        String sectionTitle = currentReportType.equals("PAYMENT_PAID") ? "Paid Details" :
                currentReportType.equals("PAYMENT_UNPAID") ? "Unpaid Details" : "Payment Details";

        layout.addView(createSectionHeader(sectionTitle));
        addInfoRow(layout, "Payment Amount", "₹" + userData[10], true);
        addInfoRow(layout, "Payment Date", userData[11], true);
        layout.addView(createSpace(15));

        layout.addView(createSectionHeader("Room Allocation Details"));
        addInfoRow(layout, "Floor No", userData[7], false);
        addInfoRow(layout, "Room No", userData[8], false);
        addInfoRow(layout, "Sharing Type", userData[9], false);
    }

    private TextView createSectionHeader(String text) {
        TextView headerView = new TextView(this);
        headerView.setText(text);
        headerView.setTextSize(16);
        headerView.setTypeface(null, Typeface.BOLD);
        headerView.setTextColor(Color.parseColor("#1976D2"));
        headerView.setGravity(Gravity.CENTER);
        headerView.setPadding(0, 10, 0, 10);
        headerView.setBackgroundColor(Color.parseColor("#E3F2FD"));
        return headerView;
    }

    private void addInfoRow(LinearLayout layout, String label, String value, boolean isBold) {
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setPadding(0, 8, 0, 8);

        TextView labelView = new TextView(this);
        labelView.setText(label + ":");
        labelView.setTextSize(14);
        labelView.setTypeface(null, Typeface.BOLD);
        labelView.setTextColor(Color.parseColor("#333333"));
        labelView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f));
        rowLayout.addView(labelView);

        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextSize(14);
        if (isBold) {
            valueView.setTypeface(null, Typeface.BOLD);
        }
        valueView.setTextColor(Color.parseColor("#666666"));
        valueView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.8f));
        rowLayout.addView(valueView);

        layout.addView(rowLayout);
    }

    private View createSpace(int heightDp) {
        View space = new View(this);
        space.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, heightDp, getResources().getDisplayMetrics())
        ));
        return space;
    }

    private View createDivider() {
        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 2
        ));
        divider.setBackgroundColor(Color.parseColor("#E0E0E0"));
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) divider.getLayoutParams();
        params.setMargins(0, 10, 0, 10);
        divider.setLayoutParams(params);
        return divider;
    }

    private String formatPhoneNumber(String phone) {
        if (phone == null || phone.isEmpty()) return "";
        String cleanPhone = phone.replaceAll("\\s", "");
        if (cleanPhone.length() != 10 || !cleanPhone.matches("\\d{10}")) return phone;
        return cleanPhone.substring(0, 5) + " " + cleanPhone.substring(5);
    }

    private String formatAadharNumber(String aadhar) {
        if (aadhar == null || aadhar.isEmpty()) return "";
        String cleanAadhar = aadhar.replaceAll("\\s", "");
        if (cleanAadhar.length() != 12 || !cleanAadhar.matches("\\d{12}")) return aadhar;
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < cleanAadhar.length(); i++) {
            if (i > 0 && i % 4 == 0) formatted.append(" ");
            formatted.append(cleanAadhar.charAt(i));
        }
        return formatted.toString();
    }

    private void exportToPDF() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String timestamp = sdf.format(new Date());
            String fileName = sanitizeFileName(currentReportTitle) + "_" + timestamp + ".pdf";

            Log.d(TAG, "Starting PDF export for: " + fileName);

            PdfDocument document = new PdfDocument();
            int pageWidth = 595;
            int pageHeight = 842;

            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            drawAvailabilityReportPDF(canvas, pageWidth, pageHeight);

            document.finishPage(page);

            Uri pdfUri = savePDFDocument(document, fileName);
            document.close();

            if (pdfUri != null) {
                showPDFNotification(pdfUri, fileName);
                Toast.makeText(this, "Report exported successfully!", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error exporting PDF: " + e.getMessage(), e);
            Toast.makeText(this, "Error exporting report: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void exportUserReportToPDF(List<String[]> userDataList, int totalCount, int year, String month) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String timestamp = sdf.format(new Date());
            String fileName = sanitizeFileName(currentReportTitle) + "_" + timestamp + ".pdf";

            Log.d(TAG, "Starting user report PDF export for: " + fileName);

            PdfDocument document = new PdfDocument();
            int pageWidth = 595;
            int pageHeight = 842;
            int currentPage = 1;

            // Start first page
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            int yPosition = 60;

            // Title
            Paint titlePaint = new Paint();
            titlePaint.setTextSize(18);
            titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            titlePaint.setColor(Color.parseColor("#1976D2"));
            titlePaint.setTextAlign(Paint.Align.CENTER);

            String title = year > 0 ? currentReportTitle + " - " + month + " " + year : currentReportTitle;
            canvas.drawText(title.toUpperCase(), pageWidth / 2, yPosition, titlePaint);
            yPosition += 10;

            // Title underline
            Paint linePaint = new Paint();
            linePaint.setColor(Color.parseColor("#1976D2"));
            linePaint.setStrokeWidth(3);
            canvas.drawLine(50, yPosition, pageWidth - 50, yPosition, linePaint);
            yPosition += 30;

            // Paints for text
            Paint labelPaint = new Paint();
            labelPaint.setTextSize(10);
            labelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            labelPaint.setColor(Color.parseColor("#333333"));

            Paint valuePaint = new Paint();
            valuePaint.setTextSize(10);
            valuePaint.setColor(Color.parseColor("#666666"));

            Paint sectionPaint = new Paint();
            sectionPaint.setTextSize(12);
            sectionPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            sectionPaint.setColor(Color.parseColor("#1976D2"));
            sectionPaint.setTextAlign(Paint.Align.CENTER);

            Paint memberHeaderPaint = new Paint();
            memberHeaderPaint.setTextSize(11);
            memberHeaderPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            memberHeaderPaint.setColor(Color.parseColor("#1976D2"));

            // Draw border paint for separating profiles
            Paint borderPaint = new Paint();
            borderPaint.setColor(Color.parseColor("#E0E0E0"));
            borderPaint.setStrokeWidth(2);
            borderPaint.setStyle(Paint.Style.STROKE);

            // Background paint for highlighted fields
            Paint highlightBgPaint = new Paint();
            highlightBgPaint.setColor(Color.parseColor("#E8F5E8")); // Light green background
            highlightBgPaint.setStyle(Paint.Style.FILL);

            int memberCount = 0;
            for (String[] userData : userDataList) {
                memberCount++;

                // Calculate approximate height needed for this user profile
                int profileHeight = 400; // Base height for user report with all details

                // Check if we need a new page (leave space for profile + footer)
                if (yPosition + profileHeight > pageHeight - 50) {
                    document.finishPage(page);
                    currentPage++;
                    pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create();
                    page = document.startPage(pageInfo);
                    canvas = page.getCanvas();
                    yPosition = 60;
                }

                // Draw profile border to separate users
                int profileStartY = yPosition - 10;
                canvas.drawRect(35, profileStartY, pageWidth - 35, profileStartY + profileHeight, borderPaint);

                // Draw light background for profile
                Paint cardBgPaint = new Paint();
                cardBgPaint.setColor(Color.parseColor("#F8F8F8"));
                cardBgPaint.setStyle(Paint.Style.FILL);
                canvas.drawRect(36, profileStartY + 1, pageWidth - 36, profileStartY + profileHeight - 1, cardBgPaint);

                // Draw member header information in MULTIPLE LINES
                canvas.drawText("Member #" + memberCount, 60, yPosition, memberHeaderPaint);
                yPosition += 15;
                canvas.drawText("Name: " + userData[1], 60, yPosition, memberHeaderPaint);
                yPosition += 15;
                canvas.drawText("ID: " + userData[0], 60, yPosition, memberHeaderPaint);
                yPosition += 15;
                canvas.drawText("Gender: " + userData[3], 60, yPosition, memberHeaderPaint);
                yPosition += 20;

                // Contact details
                drawPDFInfoRow(canvas, "Email:", userData[2], 60, yPosition, labelPaint, valuePaint);
                yPosition += 15;
                drawPDFInfoRow(canvas, "Mobile No:", formatPhoneNumber(userData[4]), 60, yPosition, labelPaint, valuePaint);
                yPosition += 15;
                drawPDFInfoRow(canvas, "Aadhar No:", formatAadharNumber(userData[5]), 60, yPosition, labelPaint, valuePaint);
                yPosition += 15;
                drawPDFInfoRow(canvas, "Registration Date:", userData[6], 60, yPosition, labelPaint, valuePaint);
                yPosition += 20;

                // Report-specific details
                switch (currentReportType) {
                    case "CHECKIN":
                        canvas.drawText("Check-in Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Check-in Status:", "Active", 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Check-in Time:", userData[10], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 20;

                        canvas.drawText("Room Allocation Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Floor No:", userData[7], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Room No:", userData[8], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Sharing Type:", userData[9], 60, yPosition, labelPaint, valuePaint);
                        break;

                    case "CHECKOUT":
                        canvas.drawText("Check-out Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Check-out Status:", "Inactive", 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Check-out Time:", userData[10], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 20;

                        canvas.drawText("Room Allocation Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Floor No:", userData[7], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Room No:", userData[8], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Sharing Type:", userData[9], 60, yPosition, labelPaint, valuePaint);
                        break;

                    case "BOOKING":
                        canvas.drawText("Booking Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Booking Status:", userData[10], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Booking Date:", userData[11], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 20;

                        canvas.drawText("Room Allocation Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Floor No:", userData[7], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Room No:", userData[8], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Sharing Type:", userData[9], 60, yPosition, labelPaint, valuePaint);
                        break;

                    case "PAYMENT_TOTAL":
                    case "PAYMENT_PAID":
                    case "PAYMENT_UNPAID":
                        String sectionTitle = currentReportType.equals("PAYMENT_PAID") ? "Paid Details" :
                                currentReportType.equals("PAYMENT_UNPAID") ? "Unpaid Details" : "Payment Details";
                        canvas.drawText(sectionTitle, pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Payment Amount:", "₹" + userData[10], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Payment Date:", userData[11], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 20;

                        canvas.drawText("Room Allocation Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Floor No:", userData[7], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Room No:", userData[8], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Sharing Type:", userData[9], 60, yPosition, labelPaint, valuePaint);
                        break;

                    case "USER":
                        // Booking Details Section
                        canvas.drawText("Booking Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Floor No:", userData[7], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Room No:", userData[8], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Sharing Type:", userData[9], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 20;

                        // Payment Details Section
                        canvas.drawText("Payment Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Payment Amount:", "₹" + userData[10], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Payment Date:", userData[11], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 20;

                        // Additional Booking Details Section
                        canvas.drawText("Additional Booking Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;

                        String status = userData[12];
                        drawPDFInfoRow(canvas, "Booking Status:", status, 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;

                        if ("checked_in".equals(status)) {
                            drawPDFInfoRow(canvas, "Check-in Status:", "Checked In", 60, yPosition, labelPaint, valuePaint);
                            yPosition += 15;
                            drawPDFInfoRow(canvas, "Check-out Status:", "Currently Checked In", 60, yPosition, labelPaint, valuePaint);
                        } else if ("checked_out".equals(status)) {
                            drawPDFInfoRow(canvas, "Check-in Status:", "Previously Checked In", 60, yPosition, labelPaint, valuePaint);
                            yPosition += 15;
                            drawPDFInfoRow(canvas, "Check-out Status:", "Checked Out", 60, yPosition, labelPaint, valuePaint);
                        } else {
                            drawPDFInfoRow(canvas, "Check-in Status:", "Not Checked In", 60, yPosition, labelPaint, valuePaint);
                            yPosition += 15;
                            drawPDFInfoRow(canvas, "Check-out Status:", "Not Applicable", 60, yPosition, labelPaint, valuePaint);
                        }
                        yPosition += 20;

                        // Additional Details Section
                        canvas.drawText("Additional Details", pageWidth / 2, yPosition, sectionPaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Emergency Contact:", userData[13], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Emergency Name:", userData[14], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;
                        drawPDFInfoRow(canvas, "Address:", userData[15], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;

                        // Working/College Name - NO BACKGROUND (same as other text)
                        drawPDFInfoRow(canvas, "Working/College Name:", userData[16], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;

                        // Working/College Location - NO BACKGROUND (same as other text)
                        drawPDFInfoRow(canvas, "Working/College Location:", userData[17], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;

                        // Reference Name - NO BACKGROUND (same as other text)
                        drawPDFInfoRow(canvas, "Reference Name:", userData[18], 60, yPosition, labelPaint, valuePaint);
                        yPosition += 15;

                        // Reference Number - NO BACKGROUND (same as other text)
                        drawPDFInfoRow(canvas, "Reference Number:", userData[19], 60, yPosition, labelPaint, valuePaint);
                        break;
                }

                yPosition += 30; // Space between members
            }

            // Add total records at the end
            if (yPosition > pageHeight - 50) {
                document.finishPage(page);
                currentPage++;
                pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create();
                page = document.startPage(pageInfo);
                canvas = page.getCanvas();
                yPosition = 60;
            }

            Paint totalPaint = new Paint();
            totalPaint.setTextSize(14);
            totalPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            totalPaint.setColor(Color.parseColor("#1976D2"));
            totalPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Total Records: " + memberCount, pageWidth / 2, yPosition, totalPaint);

            document.finishPage(page);

            Uri pdfUri = savePDFDocument(document, fileName);
            document.close();

            if (pdfUri != null) {
                showPDFNotification(pdfUri, fileName);
                Toast.makeText(this, "Report exported successfully!", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error exporting user report PDF: " + e.getMessage(), e);
            Toast.makeText(this, "Error exporting report: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void drawAvailabilityReportPDF(Canvas canvas, int pageWidth, int pageHeight) {
        int yPosition = 60;

        Paint titlePaint = new Paint();
        titlePaint.setTextSize(18);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setColor(Color.parseColor("#1976D2"));
        titlePaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(currentReportTitle.toUpperCase(), pageWidth / 2, yPosition, titlePaint);
        yPosition += 10;

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#1976D2"));
        linePaint.setStrokeWidth(3);
        canvas.drawLine(50, yPosition, pageWidth - 50, yPosition, linePaint);
        yPosition += 30;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT floor, sharing_type, available_rooms, total_rooms FROM room_availability ORDER BY floor, sharing_type";
        Cursor cursor = db.rawQuery(query, null);

        Paint floorPaint = new Paint();
        floorPaint.setTextSize(14);
        floorPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        floorPaint.setColor(Color.parseColor("#333333"));

        Paint sharingPaint = new Paint();
        sharingPaint.setTextSize(12);
        sharingPaint.setColor(Color.parseColor("#666666"));

        String currentFloor = "";
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String floor = cursor.getString(0);
                if (!floor.equals(currentFloor)) {
                    if (!currentFloor.isEmpty()) {
                        yPosition += 15;
                    }
                    canvas.drawText(floor, 60, yPosition, floorPaint);
                    yPosition += 20;
                    currentFloor = floor;
                }

                String sharingType = cursor.getString(1);
                String available = cursor.getString(2);
                String total = cursor.getString(3);
                String info = "  " + sharingType + ": " + available + "/" + total + " available";
                canvas.drawText(info, 80, yPosition, sharingPaint);
                yPosition += 18;

            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
    }

    private void drawPDFInfoRow(Canvas canvas, String label, String value, int x, int y, Paint labelPaint, Paint valuePaint) {
        canvas.drawText(label, x, y, labelPaint);
        canvas.drawText(value, x + 150, y, valuePaint);
    }

    private Uri savePDFDocument(PdfDocument document, String fileName) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                contentValues.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                contentValues.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                ContentResolver resolver = getContentResolver();
                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);

                if (uri != null) {
                    OutputStream outputStream = resolver.openOutputStream(uri);
                    if (outputStream != null) {
                        document.writeTo(outputStream);
                        outputStream.close();
                        Log.d(TAG, "PDF saved successfully: " + fileName);
                        return uri;
                    }
                }
            } else {
                String downloadPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString();
                File file = new File(downloadPath, fileName);
                FileOutputStream fos = new FileOutputStream(file);
                document.writeTo(fos);
                fos.close();
                Log.d(TAG, "PDF saved successfully: " + file.getAbsolutePath());
                return Uri.fromFile(file);
            }
        } catch (IOException e) {
            Log.e(TAG, "Error saving PDF: " + e.getMessage(), e);
        }
        return null;
    }

    private void showPDFNotification(Uri pdfUri, String fileName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                intent.setDataAndType(pdfUri, "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                intent.setDataAndType(pdfUri, "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }

            PendingIntent pendingIntent;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                pendingIntent = PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
                );
            } else {
                pendingIntent = PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                );
            }

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle("Report Generated Successfully")
                    .setContentText("Tap to open " + fileName)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText("Your report PDF has been generated and saved to Downloads. Tap to view."));

            NotificationManager notificationManager =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

            if (notificationManager != null) {
                notificationManager.notify(NOTIFICATION_ID, builder.build());
                Log.d(TAG, "Notification shown successfully");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error showing notification: " + e.getMessage(), e);
        }
    }

    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}