package com.jignesh.messminder.ui.idcard;

import static android.Manifest.permission.MANAGE_EXTERNAL_STORAGE;
import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.jignesh.messminder.DBHelper;
import com.jignesh.messminder.R;
import com.jignesh.messminder.Utilities;
import com.jignesh.messminder.databinding.FragmentHomeBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private static final String TAG = "HomeFragment";
    private static final String CHANNEL_ID = "pdf_download_channel";
    private static final int NOTIFICATION_ID = 1001;

    private FragmentHomeBinding binding;
    private TextView genderTextview, nameTextView, resisterTextView, uidTextview,
            numberTextView, emailTextView, paymentTextView, paymentDateTextView,
            idActiveStatusTextView;
    private TextView floorTextView, roomTextView, sharingTypeTextView;
    private Button btnDownloadPDF;
    private ImageView avataar, bellIcon;
    private DBHelper dbHelper;
    private SharedPreferences sharedPreferences;

    int pageHeight = 1120;
    int pagewidth = 792;

    Bitmap bmp, scaledbmp;
    String userEmail;
    String currentUserId;

    private static final int PERMISSION_REQUEST_CODE = 200;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        HomeViewModel homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        sharedPreferences = requireContext().getSharedPreferences("MessMinderPrefs", Context.MODE_PRIVATE);

        // Create notification channel
        createNotificationChannel();

        btnDownloadPDF = root.findViewById(R.id.btn_download_pdf);
        avataar = binding.avataar;
        bellIcon = root.findViewById(R.id.bell_icon);

        nameTextView = binding.name;
        uidTextview = binding.uid;
        resisterTextView = binding.etRegister;
        genderTextview = binding.etGender;
        paymentTextView = binding.payment;
        emailTextView = binding.email;
        numberTextView = binding.number;
        paymentDateTextView = binding.paymentdate;

        floorTextView = root.findViewById(R.id.floor_textview);
        roomTextView = root.findViewById(R.id.room_textview);
        sharingTypeTextView = root.findViewById(R.id.sharing_type_textview);

        idActiveStatusTextView = root.findViewById(R.id.id_active_status);

        setupBellIcon();

        if (!checkPermission()) {
            requestPermission();
        }

        try {
            userEmail = Utilities.getEmail(requireContext());
            dbHelper = new DBHelper(getActivity());
            String[] userDetailsArray = dbHelper.getUserByEmail(userEmail);

            if (userDetailsArray != null && userDetailsArray.length >= 7) {
                Log.d(TAG, "========== HOME FRAGMENT USER DATA ==========");
                Log.d(TAG, "User details array length: " + userDetailsArray.length);

                // CORRECTED DATA MAPPING - Aadhar removed from users table
                currentUserId = userDetailsArray[0];      // ID
                String name = userDetailsArray[1];        // USERNAME
                String email = userDetailsArray[2];       // EMAIL
                String phone = userDetailsArray[3];       // PHONE (previously was Aadhar)
                String paymentDate = userDetailsArray[4]; // PAYMENT_DATE (previously was phone)
                String gender = userDetailsArray[5];      // GENDER (previously was payment date)
                String register = userDetailsArray[6];    // REGISTER (previously was gender)

                Log.d(TAG, "Current User ID: " + currentUserId);
                Log.d(TAG, "Name: " + name);
                Log.d(TAG, "Email: " + email);
                Log.d(TAG, "Phone: " + phone);
                Log.d(TAG, "Payment Date: " + paymentDate);
                Log.d(TAG, "Gender: " + gender);
                Log.d(TAG, "Register: " + register);

                // Get latest payment date from payments table
                String latestPaymentDate = dbHelper.getLatestPaymentDate(userEmail);

                String paymentStatus = "Pending";
                int daysRemaining = 0;

                if (latestPaymentDate != null && !latestPaymentDate.equals("1111-11-11") && !latestPaymentDate.isEmpty()) {
                    daysRemaining = calculateDaysRemaining(latestPaymentDate);

                    if (daysRemaining > 0) {
                        paymentStatus = "Complete";
                    } else {
                        paymentStatus = "Expired";
                    }

                    paymentDateTextView.setText(latestPaymentDate);
                } else {
                    paymentDateTextView.setText("Not Paid");
                }

                paymentTextView.setText(paymentStatus);
                uidTextview.setText(currentUserId);
                nameTextView.setText(name);
                emailTextView.setText(email);
                numberTextView.setText(formatPhoneNumber(phone)); // Now using correct phone number
                genderTextview.setText(gender); // Now using correct gender
                resisterTextView.setText(register); // Now using correct registration date

                if ("Female".equals(gender)) {
                    avataar.setImageResource(R.drawable.avataar_girl);
                } else {
                    avataar.setImageResource(R.drawable.avataar_boy);
                }

                loadRoomAllocationDetails();

                updateIdActiveStatus(daysRemaining);
                Log.d(TAG, "==========================================");
            } else {
                Log.e(TAG, "User details array is null or too small");
                Toast.makeText(getActivity(), "User data incomplete. Please contact support.", Toast.LENGTH_LONG).show();
                updateIdActiveStatus(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading user data: " + e.getMessage(), e);
            Toast.makeText(getActivity(), "Error loading user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            updateIdActiveStatus(0);
        }

        btnDownloadPDF.setOnClickListener(view -> {
            if (isPaymentValid()) {
                generatePDF();
            } else {
                Toast.makeText(requireContext(), "Please complete your payment to download PDF", Toast.LENGTH_LONG).show();
            }
        });

        return root;
    }

    /**
     * Create notification channel for Android O and above
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "PDF Download Channel";
            String description = "Notifications for PDF downloads";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = requireContext().getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Show notification with clickable action to open PDF
     */
    private void showPDFNotification(Uri pdfUri, String fileName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                // Use FileProvider for Android N and above
                intent.setDataAndType(pdfUri, "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                intent.setDataAndType(pdfUri, "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }

            PendingIntent pendingIntent;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                pendingIntent = PendingIntent.getActivity(
                        requireContext(),
                        0,
                        intent,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
                );
            } else {
                pendingIntent = PendingIntent.getActivity(
                        requireContext(),
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                );
            }

            NotificationCompat.Builder builder = new NotificationCompat.Builder(requireContext(), CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle("PDF Generated Successfully")
                    .setContentText("Tap to open " + fileName)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText("Your ID card PDF has been generated and saved to Downloads. Tap to view."));

            NotificationManager notificationManager =
                    (NotificationManager) requireContext().getSystemService(Context.NOTIFICATION_SERVICE);

            if (notificationManager != null) {
                notificationManager.notify(NOTIFICATION_ID, builder.build());
                Log.d(TAG, "Notification shown successfully");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error showing notification: " + e.getMessage(), e);
        }
    }

    private int calculateDaysRemaining(String paymentDateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date paymentDate = sdf.parse(paymentDateStr);

            Calendar paymentCal = Calendar.getInstance();
            paymentCal.setTime(paymentDate);

            // Add 30 days from payment date
            paymentCal.add(Calendar.DAY_OF_MONTH, 30);

            Date expiryDate = paymentCal.getTime();
            Date today = new Date();

            long diffInMillis = expiryDate.getTime() - today.getTime();
            int daysRemaining = (int) (diffInMillis / (1000 * 60 * 60 * 24));

            return Math.max(0, daysRemaining);
        } catch (Exception e) {
            Log.e(TAG, "Error calculating days remaining: " + e.getMessage());
            return 0;
        }
    }

    private void loadRoomAllocationDetails() {
        Log.d(TAG, "========== LOADING ROOM ALLOCATION ==========");

        if (currentUserId == null || currentUserId.trim().isEmpty()) {
            Log.e(TAG, "Current User ID is null or empty");
            setDefaultRoomAllocationViews();
            return;
        }

        try {
            String[] allocation = dbHelper.getUserRoomAllocation(currentUserId);

            if (allocation != null && allocation.length >= 3) {
                String floor = allocation[0];
                String room = allocation[1];
                String sharingType = allocation[2];

                Log.d(TAG, "Allocation retrieved:");
                Log.d(TAG, "  Floor: " + floor);
                Log.d(TAG, "  Room: " + room);
                Log.d(TAG, "  Sharing: " + sharingType);

                if (floorTextView != null) {
                    floorTextView.setText(floor);
                }

                if (roomTextView != null) {
                    roomTextView.setText(room);
                }

                if (sharingTypeTextView != null) {
                    sharingTypeTextView.setText(sharingType);
                }

                Log.d(TAG, "✓ Room allocation displayed successfully");
            } else {
                Log.w(TAG, "No room allocation found for user: " + currentUserId);
                setDefaultRoomAllocationViews();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading room allocation: " + e.getMessage(), e);
            setDefaultRoomAllocationViews();
        }

        Log.d(TAG, "==========================================");
    }

    private void setDefaultRoomAllocationViews() {
        if (floorTextView != null) {
            floorTextView.setText("Not Allocated");
            floorTextView.setTextColor(Color.parseColor("#F44336"));
        }
        if (roomTextView != null) {
            roomTextView.setText("Not Allocated");
            roomTextView.setTextColor(Color.parseColor("#F44336"));
        }
        if (sharingTypeTextView != null) {
            sharingTypeTextView.setText("Not Allocated");
            sharingTypeTextView.setTextColor(Color.parseColor("#F44336"));
        }
        Log.d(TAG, "Default 'Not Allocated' values set");
    }

    private String formatPhoneNumber(String phone) {
        if (phone == null || phone.isEmpty()) {
            return "";
        }

        String cleanPhone = phone.replaceAll("\\s", "");

        if (cleanPhone.length() != 10 || !cleanPhone.matches("\\d{10}")) {
            return phone;
        }

        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < cleanPhone.length(); i++) {
            if (i == 5) {
                formatted.append(" ");
            }
            formatted.append(cleanPhone.charAt(i));
        }

        return formatted.toString();
    }

    private void setupBellIcon() {
        updateBellIconStatus();
        bellIcon.setOnClickListener(v -> showNotificationDialog());
    }

    private void updateBellIconStatus() {
        boolean hasNewNotification = sharedPreferences.getBoolean("has_new_notification", false);

        if (hasNewNotification) {
            bellIcon.setImageResource(android.R.drawable.ic_popup_reminder);
            bellIcon.setColorFilter(Color.RED);
        } else {
            bellIcon.setImageResource(android.R.drawable.ic_popup_reminder);
            bellIcon.setColorFilter(Color.GRAY);
        }
    }

    private void showNotificationDialog() {
        String noticeName = sharedPreferences.getString("latest_notice_name", "");
        String noticeComment = sharedPreferences.getString("latest_notice_comment", "");
        String noticeDate = sharedPreferences.getString("latest_notice_date", "");

        if (noticeName.isEmpty() && noticeComment.isEmpty()) {
            Toast.makeText(requireContext(), "No notifications available", Toast.LENGTH_SHORT).show();
            return;
        }

        String message = "Notice: " + noticeName + "\n\n" + noticeComment + "\n\nSent on: " + noticeDate;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("📢 Latest Notice");
        builder.setMessage(message);
        builder.setPositiveButton("OK", (dialog, which) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("has_new_notification", false);
            editor.apply();
            updateBellIconStatus();
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Updated to display ID Active status in single line
     */
    private void updateIdActiveStatus(int daysRemaining) {
        Log.d(TAG, "Updating ID Active Status - Days Remaining: " + daysRemaining);

        if (idActiveStatusTextView != null) {
            if (daysRemaining > 0) {
                // Single line text with non-breaking formatting
                String statusText = "ID Active: Yes (" + daysRemaining + " days remaining)";
                idActiveStatusTextView.setText(statusText);
                idActiveStatusTextView.setSingleLine(false);
                idActiveStatusTextView.setMaxLines(2);
                idActiveStatusTextView.setTextColor(Color.parseColor("#4CAF50"));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    idActiveStatusTextView.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E8F5E8")));
                } else {
                    idActiveStatusTextView.setBackgroundColor(Color.parseColor("#E8F5E8"));
                }
            } else {
                idActiveStatusTextView.setText("ID Active: No - Payment Required");
                idActiveStatusTextView.setSingleLine(false);
                idActiveStatusTextView.setMaxLines(2);
                idActiveStatusTextView.setTextColor(Color.parseColor("#F44336"));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    idActiveStatusTextView.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
                } else {
                    idActiveStatusTextView.setBackgroundColor(Color.parseColor("#FFEBEE"));
                }
            }

            idActiveStatusTextView.setVisibility(View.VISIBLE);
        }

        if (daysRemaining > 0) {
            btnDownloadPDF.setEnabled(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                btnDownloadPDF.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            } else {
                btnDownloadPDF.setBackgroundColor(Color.parseColor("#4CAF50"));
            }
            btnDownloadPDF.setTextColor(Color.WHITE);
            btnDownloadPDF.setText("Download PDF");
        } else {
            btnDownloadPDF.setEnabled(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                btnDownloadPDF.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#CCCCCC")));
            } else {
                btnDownloadPDF.setBackgroundColor(Color.parseColor("#CCCCCC"));
            }
            btnDownloadPDF.setTextColor(Color.parseColor("#666666"));
            btnDownloadPDF.setText("Payment Required");
        }
    }

    private boolean isPaymentValid() {
        if (currentUserId == null || currentUserId.trim().isEmpty()) {
            Log.d(TAG, "User ID is null or empty");
            return false;
        }

        String latestPaymentDate = dbHelper.getLatestPaymentDate(userEmail);
        if (latestPaymentDate != null && !latestPaymentDate.isEmpty()) {
            int daysRemaining = calculateDaysRemaining(latestPaymentDate);
            return daysRemaining > 0;
        }

        return false;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called - refreshing data");

        // Reload user data to refresh payment status
        try {
            userEmail = Utilities.getEmail(requireContext());
            String latestPaymentDate = dbHelper.getLatestPaymentDate(userEmail);

            if (latestPaymentDate != null && !latestPaymentDate.isEmpty()) {
                int daysRemaining = calculateDaysRemaining(latestPaymentDate);

                if (daysRemaining > 0) {
                    paymentTextView.setText("Complete");
                } else {
                    paymentTextView.setText("Expired");
                }

                paymentDateTextView.setText(latestPaymentDate);
                updateIdActiveStatus(daysRemaining);
            } else {
                paymentTextView.setText("Pending");
                paymentDateTextView.setText("Not Paid");
                updateIdActiveStatus(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onResume: " + e.getMessage());
        }

        loadRoomAllocationDetails();
        updateBellIconStatus();
    }

    private Bitmap getBitmapFromView(View view) {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);
        return bitmap;
    }

    /**
     * Modified generatePDF method with notification support
     */
    private void generatePDF() {
        if (!isPaymentValid()) {
            Toast.makeText(requireContext(), "Access Denied: Please complete your payment first", Toast.LENGTH_LONG).show();
            Log.w(TAG, "Attempted PDF generation without valid payment for user: " + currentUserId);
            return;
        }

        Log.d(TAG, "Generating PDF for user with valid payment: " + currentUserId);

        View content = binding.cardview;
        Bitmap bitmap = getBitmapFromView(content);
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(bitmap.getWidth(), bitmap.getHeight(), 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        canvas.drawBitmap(bitmap, 0, 0, null);
        document.finishPage(page);

        String fileName = "MessMinder_ID_" + currentUserId + "_generated.pdf";
        Uri pdfUri = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            contentValues.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

            ContentResolver resolver = requireContext().getContentResolver();
            pdfUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);

            try {
                OutputStream outputStream = resolver.openOutputStream(pdfUri);
                document.writeTo(outputStream);
                outputStream.close();

                Toast.makeText(getContext(), "PDF saved to Downloads successfully!", Toast.LENGTH_LONG).show();
                Log.d(TAG, "PDF generated successfully for user: " + currentUserId);

                // Show notification with clickable action
                showPDFNotification(pdfUri, fileName);

            } catch (IOException e) {
                Log.e("PDF Creation", "Error: " + e.getMessage());
                Toast.makeText(getContext(), "Error creating PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }

        } else {
            String pdfPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString();
            File file = new File(pdfPath, fileName);
            try {
                FileOutputStream fos = new FileOutputStream(file);
                document.writeTo(fos);
                fos.close();

                Toast.makeText(getContext(), "PDF saved: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
                Log.d(TAG, "PDF generated successfully for user: " + currentUserId);

                // Create Uri for older Android versions
                pdfUri = Uri.fromFile(file);

                // Show notification with clickable action
                showPDFNotification(pdfUri, fileName);

            } catch (IOException e) {
                Log.e("PDF Creation", "Error writing PDF: " + e.getMessage());
                Toast.makeText(getContext(), "Error creating PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }

        document.close();
    }

    private boolean checkPermission() {
        int permission1 = ContextCompat.checkSelfPermission(requireContext(), WRITE_EXTERNAL_STORAGE);
        int permission2 = ContextCompat.checkSelfPermission(requireContext(), READ_EXTERNAL_STORAGE);
        return permission1 == PackageManager.PERMISSION_GRANTED && permission2 == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(requireActivity(), new String[]{WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE, MANAGE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0) {
                boolean writeStorage = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                boolean readStorage = grantResults[1] == PackageManager.PERMISSION_GRANTED;

                if (writeStorage && readStorage) {
                    Toast.makeText(requireContext(), "Permission Granted..", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Permission Denied.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}