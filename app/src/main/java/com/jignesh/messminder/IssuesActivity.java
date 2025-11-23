package com.jignesh.messminder;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class IssuesActivity extends AppCompatActivity {

    private EditText subjectEditText;
    private EditText queryEditText;
    private Button submitButton;
    private static final String CHANNEL_ID = "issues_channel";
    private static final String ADMIN_EMAIL = "desk.messminder@gmail.com";
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createNotificationChannel();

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
            getSupportActionBar().setTitle("Report Issues");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();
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
                intent = new Intent(IssuesActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(IssuesActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(IssuesActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(IssuesActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(IssuesActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(IssuesActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(IssuesActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                intent = new Intent(IssuesActivity.this, NoticesActivity.class);
                break;

            case "schedule":
                intent = new Intent(IssuesActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(IssuesActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(IssuesActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(IssuesActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                return;

            case "about":
                intent = new Intent(IssuesActivity.this, AboutActivity.class);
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

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(0, 0, 0, dpToPx(24));

        // Create header with logo (similar to ContactUsActivity)
        LinearLayout headerSection = createLogoHeader();
        mainLayout.addView(headerSection);

        mainLayout.addView(createSpacer(24));

        // Add content padding wrapper
        LinearLayout contentWrapper = new LinearLayout(this);
        contentWrapper.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        contentWrapper.setOrientation(LinearLayout.VERTICAL);
        contentWrapper.setPadding(dpToPx(16), 0, dpToPx(16), 0);

        CardView formCard = createFormCard();
        contentWrapper.addView(formCard);

        mainLayout.addView(contentWrapper);

        scrollView.addView(mainLayout);
        return scrollView;
    }

    private LinearLayout createLogoHeader() {
        // Create header section similar to ContactUsActivity
        LinearLayout headerLayout = new LinearLayout(this);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        headerLayout.setLayoutParams(headerParams);
        headerLayout.setOrientation(LinearLayout.VERTICAL);
        headerLayout.setGravity(Gravity.CENTER);
        headerLayout.setBackgroundColor(Color.parseColor("#E91E63"));
        headerLayout.setPadding(
                dpToPx(12),
                dpToPx(12),
                dpToPx(12),
                dpToPx(12)
        );

        // Logo ImageView
        ImageView logoIcon = new ImageView(this);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                dpToPx(60),
                dpToPx(60)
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
        appNameParams.setMargins(0, dpToPx(4), 0, 0);
        appName.setLayoutParams(appNameParams);

        // Header Subtitle TextView
        TextView headerSubtitle = new TextView(this);
        headerSubtitle.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        headerSubtitle.setText("Report Issues");
        headerSubtitle.setTextSize(14);
        headerSubtitle.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams subtitleParams = (LinearLayout.LayoutParams) headerSubtitle.getLayoutParams();
        subtitleParams.setMargins(0, dpToPx(2), 0, 0);
        headerSubtitle.setLayoutParams(subtitleParams);

        headerLayout.addView(logoIcon);
        headerLayout.addView(appName);
        headerLayout.addView(headerSubtitle);

        return headerLayout;
    }

    private ImageView createLogo() {
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_launcher);

        int logoSize = dpToPx(100);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(logoSize, logoSize);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.bottomMargin = dpToPx(16);
        logo.setLayoutParams(params);

        return logo;
    }

    private TextView createAppTitle() {
        TextView appTitle = new TextView(this);
        appTitle.setText("Mess Minder");
        appTitle.setTextSize(26);
        appTitle.setTextColor(Color.parseColor("#2C3E50"));
        appTitle.setTypeface(null, Typeface.BOLD);
        appTitle.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER_HORIZONTAL;
        appTitle.setLayoutParams(params);

        return appTitle;
    }

    private TextView createSubtitle() {
        TextView subtitle = new TextView(this);
        subtitle.setText("Report Issues & Get Help");
        subtitle.setTextSize(16);
        subtitle.setTextColor(Color.parseColor("#7F8C8D"));
        subtitle.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dpToPx(8);
        subtitle.setLayoutParams(params);

        return subtitle;
    }

    private CardView createFormCard() {
        CardView formCard = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        formCard.setLayoutParams(cardParams);
        formCard.setRadius(12);
        formCard.setCardElevation(4);
        formCard.setUseCompatPadding(true);

        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        cardContent.setOrientation(LinearLayout.VERTICAL);
        cardContent.setPadding(dpToPx(24), dpToPx(24), dpToPx(24), dpToPx(24));
        cardContent.setBackgroundColor(Color.WHITE);

        TextView formTitle = new TextView(this);
        formTitle.setText("📝 Report an Issue");
        formTitle.setTextSize(20);
        formTitle.setTextColor(Color.parseColor("#E91E63"));
        formTitle.setTypeface(null, Typeface.BOLD);
        formTitle.setPadding(0, 0, 0, dpToPx(20));
        cardContent.addView(formTitle);

        TextView subjectLabel = createFieldLabel("Subject *");
        cardContent.addView(subjectLabel);

        subjectEditText = createSubjectField();
        cardContent.addView(subjectEditText);

        cardContent.addView(createSpacer(16));

        TextView queryLabel = createFieldLabel("Describe your issue *");
        cardContent.addView(queryLabel);

        queryEditText = createQueryField();
        cardContent.addView(queryEditText);

        cardContent.addView(createSpacer(24));

        submitButton = createSubmitButton();
        cardContent.addView(submitButton);

        TextView infoText = createInfoText();
        cardContent.addView(infoText);

        formCard.addView(cardContent);
        return formCard;
    }

    private TextView createFieldLabel(String labelText) {
        TextView label = new TextView(this);
        label.setText(labelText);
        label.setTextSize(14);
        label.setTextColor(Color.parseColor("#2C3E50"));
        label.setTypeface(null, Typeface.BOLD);
        label.setPadding(0, 0, 0, dpToPx(8));
        return label;
    }

    private EditText createSubjectField() {
        EditText subjectField = new EditText(this );
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subjectField.setLayoutParams(params);

        subjectField.setHint("Enter the subject of your issue");
        subjectField.setTextSize(16);
        subjectField.setTextColor(Color.parseColor("#2C3E50"));
        subjectField.setHintTextColor(Color.parseColor("#95A5A6"));
        subjectField.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        subjectField.setBackgroundResource(R.drawable.edit_text_background);
        subjectField.setMaxLines(1);
        subjectField.setSingleLine(true);

        return subjectField;
    }

    private EditText createQueryField() {
        EditText queryField = new EditText(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(120)
        );
        queryField.setLayoutParams(params);

        queryField.setHint("Describe your issue in detail...");
        queryField.setTextSize(16);
        queryField.setTextColor(Color.parseColor("#2C3E50"));
        queryField.setHintTextColor(Color.parseColor("#95A5A6"));
        queryField.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        queryField.setBackgroundResource(R.drawable.edit_text_background);
        queryField.setMaxLines(6);
        queryField.setMinLines(4);
        queryField.setVerticalScrollBarEnabled(true);
        queryField.setGravity(Gravity.TOP | Gravity.START);

        return queryField;
    }

    private Button createSubmitButton() {
        Button submitBtn = new Button(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(50)
        );
        submitBtn.setLayoutParams(params);

        submitBtn.setText("Submit Issue");
        submitBtn.setTextSize(16);
        submitBtn.setTextColor(Color.WHITE);
        submitBtn.setTypeface(null, Typeface.BOLD);
        submitBtn.setBackgroundResource(R.drawable.submit_button_background);
        submitBtn.setAllCaps(false);

        submitBtn.setOnClickListener(v -> handleSubmitIssue());

        return submitBtn;
    }

    private TextView createInfoText() {
        TextView infoText = new TextView(this);
        infoText.setText("📧 We'll respond to your issue within 24 hours via email.");
        infoText.setTextSize(12);
        infoText.setTextColor(Color.parseColor("#7F8C8D"));
        infoText.setGravity(Gravity.CENTER);
        infoText.setPadding(0, dpToPx(16), 0, 0);
        return infoText;
    }

    private void handleSubmitIssue() {
        String subject = subjectEditText.getText().toString().trim();
        String query = queryEditText.getText().toString().trim();

        if (TextUtils.isEmpty(subject)) {
            subjectEditText.setError("Subject is required");
            subjectEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(query)) {
            queryEditText.setError("Please describe your issue");
            queryEditText.requestFocus();
            return;
        }

        if (subject.length() < 5) {
            subjectEditText.setError("Subject must be at least 5 characters");
            subjectEditText.requestFocus();
            return;
        }

        if (query.length() < 10) {
            queryEditText.setError("Please provide more details (minimum 10 characters)");
            queryEditText.requestFocus();
            return;
        }

        submitButton.setEnabled(false);
        submitButton.setText("Submitting...");

        sendNotification(subject, query);
        sendEmail(subject, query);

        Toast.makeText(this, "✅ Issue submitted successfully!", Toast.LENGTH_LONG).show();

        clearForm();

        submitButton.postDelayed(() -> {
            submitButton.setEnabled(true);
            submitButton.setText("Submit Issue");
        }, 3000);
    }

    private void sendNotification(String subject, String query) {
        String notificationTitle = "New Issue Reported";
        String notificationText = "Subject: " + subject;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(notificationTitle)
                .setContentText(notificationText)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Subject: " + subject + "\n\nQuery: " + query))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        notificationManager.notify(1001, builder.build());
    }

    private void sendEmail(String subject, String query) {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.setType("text/plain");
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{ADMIN_EMAIL});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Mess Minder Issue: " + subject);

            String emailBody = "Issue Report from Mess Minder App\n\n" +
                    "Subject: " + subject + "\n\n" +
                    "Description:\n" + query + "\n\n" +
                    "---\n" +
                    "Sent from Mess Minder Mobile App\n" +
                    "Timestamp: " + new java.util.Date().toString();

            emailIntent.putExtra(Intent.EXTRA_TEXT, emailBody);

            startActivity(Intent.createChooser(emailIntent, "Send Issue Report"));
        } catch (Exception e) {
            Toast.makeText(this, "Unable to send email. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        subjectEditText.setText("");
        queryEditText.setText("");
        subjectEditText.clearFocus();
        queryEditText.clearFocus();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Issues Channel";
            String description = "Channel for issue notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private TextView createSpacer(int heightDp) {
        TextView spacer = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(heightDp)
        );
        spacer.setLayoutParams(params);
        return spacer;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()
        );
    }
}