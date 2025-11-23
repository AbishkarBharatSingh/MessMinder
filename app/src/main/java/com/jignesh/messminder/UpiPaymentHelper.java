package com.jignesh.messminder;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper class for UPI payment utilities
 */
public class UpiPaymentHelper {

    private static final String TAG = "UpiPaymentHelper";

    /**
     * UPI App Package Names
     */
    public static class UpiApp {
        public static final String GOOGLE_PAY = "com.google.android.apps.nbu.paisa.user";
        public static final String PHONEPE = "com.phonepe.app";
        public static final String PAYTM = "net.one97.paytm";
        public static final String BHIM = "in.org.npci.upiapp";
        public static final String AMAZON_PAY = "in.amazon.mShop.android.shopping";
    }

    /**
     * Check if a specific UPI app is installed
     */
    public static boolean isAppInstalled(Context context, String packageName) {
        try {
            context.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /**
     * Get list of installed UPI apps
     */
    public static List<String> getInstalledUpiApps(Context context) {
        List<String> installedApps = new ArrayList<>();

        if (isAppInstalled(context, UpiApp.GOOGLE_PAY)) {
            installedApps.add("Google Pay");
        }
        if (isAppInstalled(context, UpiApp.PHONEPE)) {
            installedApps.add("PhonePe");
        }
        if (isAppInstalled(context, UpiApp.PAYTM)) {
            installedApps.add("Paytm");
        }
        if (isAppInstalled(context, UpiApp.BHIM)) {
            installedApps.add("BHIM UPI");
        }
        if (isAppInstalled(context, UpiApp.AMAZON_PAY)) {
            installedApps.add("Amazon Pay");
        }

        return installedApps;
    }

    /**
     * Check if any UPI app is installed
     */
    public static boolean isAnyUpiAppInstalled(Context context) {
        Intent upiIntent = new Intent(Intent.ACTION_VIEW);
        upiIntent.setData(Uri.parse("upi://pay"));

        PackageManager packageManager = context.getPackageManager();
        return upiIntent.resolveActivity(packageManager) != null;
    }

    /**
     * Validate UPI ID format
     */
    public static boolean isValidUpiId(String upiId) {
        if (upiId == null || upiId.isEmpty()) {
            return false;
        }

        // Basic UPI ID format: username@bankname
        String upiPattern = "^[a-zA-Z0-9.\\-_]{2,256}@[a-zA-Z]{2,64}$";
        return upiId.matches(upiPattern);
    }

    /**
     * Validate amount
     */
    public static boolean isValidAmount(double amount) {
        return amount > 0 && amount <= 100000; // UPI limit
    }

    /**
     * Format amount for UPI (2 decimal places)
     */
    public static String formatAmount(double amount) {
        return String.format("%.2f", amount);
    }

    /**
     * Generate unique transaction ID
     */
    public static String generateTransactionId(String prefix) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        return prefix + timestamp.substring(timestamp.length() - 10);
    }

    /**
     * Validate transaction ID format
     */
    public static boolean isValidTransactionId(String txnId) {
        if (txnId == null || txnId.isEmpty()) {
            return false;
        }

        // Transaction ID: 4-35 alphanumeric characters
        return txnId.length() >= 4 && txnId.length() <= 35 && txnId.matches("^[a-zA-Z0-9]+$");
    }

    /**
     * Get UPI app install link
     */
    public static String getUpiAppInstallLink(String appName) {
        switch (appName.toLowerCase()) {
            case "google pay":
                return "https://play.google.com/store/apps/details?id=" + UpiApp.GOOGLE_PAY;
            case "phonepe":
                return "https://play.google.com/store/apps/details?id=" + UpiApp.PHONEPE;
            case "paytm":
                return "https://play.google.com/store/apps/details?id=" + UpiApp.PAYTM;
            case "bhim":
                return "https://play.google.com/store/apps/details?id=" + UpiApp.BHIM;
            default:
                return "https://play.google.com/store/search?q=upi%20payment";
        }
    }

    /**
     * Log UPI environment details
     */
    public static void logUpiEnvironment(Context context) {
        Log.d(TAG, "=== UPI Environment Check ===");
        Log.d(TAG, "Any UPI app installed: " + isAnyUpiAppInstalled(context));

        List<String> apps = getInstalledUpiApps(context);
        Log.d(TAG, "Installed UPI apps: " + apps.size());
        for (String app : apps) {
            Log.d(TAG, "  - " + app);
        }

        Log.d(TAG, "============================");
    }

    /**
     * Get user-friendly error message based on response code
     */
    public static String getErrorMessage(String responseCode) {
        if (responseCode == null || responseCode.isEmpty()) {
            return "Transaction failed. Please try again.";
        }

        switch (responseCode.toUpperCase()) {
            case "ZA":
                return "Transaction declined by bank. Please try another payment method.";
            case "ZM":
                return "Invalid UPI PIN. Please try again.";
            case "U66":
                return "Device fingerprint mismatch. Please try from your registered device.";
            case "U69":
                return "Collect request expired. Please initiate payment again.";
            case "91":
                return "Bank server is down. Please try after some time.";
            case "U30":
                return "Transaction not permitted. Please contact your bank.";
            default:
                return "Transaction failed (Code: " + responseCode + "). Please try again.";
        }
    }

    /**
     * Sanitize amount string
     */
    public static String sanitizeAmount(String amount) {
        if (amount == null || amount.isEmpty()) {
            return "0";
        }

        // Remove all non-numeric characters except decimal point
        return amount.trim().replaceAll("[^0-9.]", "");
    }

    /**
     * Check if merchant VPA is configured
     */
    public static boolean isMerchantConfigured(String merchantUpiId) {
        return merchantUpiId != null
                && !merchantUpiId.isEmpty()
                && !merchantUpiId.equals("pragatibsingh289@oksbi")
                && isValidUpiId(merchantUpiId);
    }
}