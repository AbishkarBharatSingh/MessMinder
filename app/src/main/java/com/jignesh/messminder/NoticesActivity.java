package com.jignesh.messminder;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Color;
import android.graphics.Typeface;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoticesActivity extends AppCompatActivity {

    private EditText etNoticeName, etNoticeComment;
    private Button btnSubmitNotice;
    private RecyclerView recyclerViewNotices;
    private NoticeAdapter noticeAdapter;
    private List<Notice> noticeList;
    private SharedPreferences sharedPreferences;
    private DrawerLayout drawerLayout;
    private LinearLayout navigationDrawer;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("MessMinderPrefs", Context.MODE_PRIVATE);

        // Create main drawer layout
        drawerLayout = new DrawerLayout(this);
        drawerLayout.setLayoutParams(new DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
        ));

        // Inflate the notices layout
        View contentView = getLayoutInflater().inflate(R.layout.activity_notices, null);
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
            getSupportActionBar().setTitle("Notices");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup navigation drawer
        setupNavigationDrawer();

        initViews();
        loadNotices();
        setupRecyclerView();

        btnSubmitNotice.setOnClickListener(v -> submitNotice());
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
                intent = new Intent(NoticesActivity.this, DashboardActivity.class);
                break;

            case "bookings":
                intent = new Intent(NoticesActivity.this, BookingActivity.class);
                break;

            case "checkin":
                intent = new Intent(NoticesActivity.this, CheckInActivity.class);
                break;

            case "checkout":
                intent = new Intent(NoticesActivity.this, CheckoutsActivity.class);
                break;

            case "availability":
                intent = new Intent(NoticesActivity.this, AvailabilityActivity.class);
                break;

            case "payments":
                intent = new Intent(NoticesActivity.this, PaymentActivity.class);
                break;

            case "PG profile":
                intent = new Intent(NoticesActivity.this, UserProfileActivity.class);
                break;

            case "notices":
                return;

            case "schedule":
                intent = new Intent(NoticesActivity.this, settings.class);
                break;

            case "reports":
                intent = new Intent(NoticesActivity.this, ReportsActivity.class);
                break;

            case "faq":
                intent = new Intent(NoticesActivity.this, FAQActivity.class);
                break;

            case "contact":
                intent = new Intent(NoticesActivity.this, ContactUsActivity.class);
                break;

            case "issues":
                intent = new Intent(NoticesActivity.this, IssuesActivity.class);
                break;

            case "about":
                intent = new Intent(NoticesActivity.this, AboutActivity.class);
                break;
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    private void initViews() {
        etNoticeName = findViewById(R.id.et_notice_name);
        etNoticeComment = findViewById(R.id.et_notice_comment);
        btnSubmitNotice = findViewById(R.id.btn_submit_notice);
        recyclerViewNotices = findViewById(R.id.recycler_view_notices);
    }

    private void setupRecyclerView() {
        noticeAdapter = new NoticeAdapter(noticeList);
        recyclerViewNotices.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewNotices.setAdapter(noticeAdapter);
    }

    private void submitNotice() {
        String noticeName = etNoticeName.getText().toString().trim();
        String noticeComment = etNoticeComment.getText().toString().trim();

        if (noticeName.isEmpty()) {
            Toast.makeText(this, "Please enter notice name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (noticeComment.isEmpty()) {
            Toast.makeText(this, "Please enter notice comment", Toast.LENGTH_SHORT).show();
            return;
        }

        Notice notice = new Notice();
        notice.setName(noticeName);
        notice.setComment(noticeComment);
        notice.setTimestamp(System.currentTimeMillis());
        notice.setDate(getCurrentDateTime());

        noticeList.add(0, notice);

        saveNotices();

        triggerNotificationToUsers(notice);

        noticeAdapter.notifyItemInserted(0);
        recyclerViewNotices.scrollToPosition(0);

        etNoticeName.setText("");
        etNoticeComment.setText("");

        Toast.makeText(this, "Notice sent successfully!", Toast.LENGTH_SHORT).show();
    }

    private void triggerNotificationToUsers(Notice notice) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("latest_notice_name", notice.getName());
        editor.putString("latest_notice_comment", notice.getComment());
        editor.putString("latest_notice_date", notice.getDate());
        editor.putLong("latest_notice_timestamp", notice.getTimestamp());
        editor.putBoolean("has_new_notification", true);
        editor.apply();
    }

    private void loadNotices() {
        noticeList = new ArrayList<>();
        String noticesJson = sharedPreferences.getString("admin_notices", "");

        if (!noticesJson.isEmpty()) {
            try {
                JSONArray jsonArray = new JSONArray(noticesJson);
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    Notice notice = new Notice();
                    notice.setName(jsonObject.getString("name"));
                    notice.setComment(jsonObject.getString("comment"));
                    notice.setDate(jsonObject.getString("date"));
                    notice.setTimestamp(jsonObject.getLong("timestamp"));
                    noticeList.add(notice);
                }
            } catch (JSONException e) {
                e.printStackTrace();
                noticeList = new ArrayList<>();
            }
        }
    }

    private void saveNotices() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (Notice notice : noticeList) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("name", notice.getName());
                jsonObject.put("comment", notice.getComment());
                jsonObject.put("date", notice.getDate());
                jsonObject.put("timestamp", notice.getTimestamp());
                jsonArray.put(jsonObject);
            }

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("admin_notices", jsonArray.toString());
            editor.apply();
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving notice", Toast.LENGTH_SHORT).show();
        }
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    public static class Notice {
        private String name;
        private String comment;
        private String date;
        private long timestamp;

        public Notice() {}

        public String getName() {
            return name != null ? name : "";
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getComment() {
            return comment != null ? comment : "";
        }

        public void setComment(String comment) {
            this.comment = comment;
        }

        public String getDate() {
            return date != null ? date : "";
        }

        public void setDate(String date) {
            this.date = date;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }
    }

    private class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {
        private final List<Notice> notices;

        public NoticeAdapter(List<Notice> notices) {
            this.notices = notices;
        }

        @NonNull
        @Override
        public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_notice, parent, false);
            return new NoticeViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
            Notice notice = notices.get(position);
            holder.bind(notice);
        }

        @Override
        public int getItemCount() {
            return notices.size();
        }

        class NoticeViewHolder extends RecyclerView.ViewHolder {
            private final TextView tvNoticeName, tvNoticeComment, tvNoticeDate;
            private final Button btnDelete;

            public NoticeViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNoticeName = itemView.findViewById(R.id.tv_notice_name);
                tvNoticeComment = itemView.findViewById(R.id.tv_notice_comment);
                tvNoticeDate = itemView.findViewById(R.id.tv_notice_date);
                btnDelete = itemView.findViewById(R.id.btn_delete_notice);
            }

            public void bind(Notice notice) {
                tvNoticeName.setText(notice.getName());
                tvNoticeComment.setText(notice.getComment());
                tvNoticeDate.setText(notice.getDate());

                btnDelete.setOnClickListener(v -> {
                    new AlertDialog.Builder(NoticesActivity.this)
                            .setTitle("Delete Notice")
                            .setMessage("Are you sure you want to delete this notice?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                int position = getAdapterPosition();
                                if (position != RecyclerView.NO_POSITION) {
                                    noticeList.remove(position);
                                    notifyItemRemoved(position);
                                    saveNotices();
                                    Toast.makeText(NoticesActivity.this, "Notice deleted", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });
            }
        }
    }
}