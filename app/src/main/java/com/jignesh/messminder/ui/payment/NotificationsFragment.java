package com.jignesh.messminder.ui.payment;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jignesh.messminder.DBHelper;
import com.jignesh.messminder.R;
import com.jignesh.messminder.Utilities;
import com.razorpay.Checkout;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationsFragment extends Fragment {

    private static final String TAG = "NotificationsFragment";

    private RecyclerView recyclerView;
    private PaymentAdapter adapter;
    private List<PaymentModel> paymentList;
    private DBHelper dbHelper;
    private String selectedMonth;
    private String selectedAmount;
    private String registrationDate;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d(TAG, "Fragment onCreateView");
        View root = inflater.inflate(R.layout.fragment_notifications, container, false);

        recyclerView = root.findViewById(R.id.recyclerViewPayments);

        // FIX: Add padding to RecyclerView to show last item properly
        recyclerView.setClipToPadding(false);
        recyclerView.setPadding(0, 0, 0, 200);

        dbHelper = new DBHelper(requireContext());

        // Get user registration date
        String userEmail = Utilities.getEmail(requireContext());
        String[] userDetails = dbHelper.getUserByEmail(userEmail);
        if (userDetails != null && userDetails.length >= 8) {
            registrationDate = userDetails[7]; // Registration date
            Log.d(TAG, "User registration date: " + registrationDate);
        } else {
            Log.e(TAG, "User details not found or incomplete");
            // Set default to current date if registration date not found
            registrationDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        }

        loadPaymentsAndRefresh();

        return root;
    }

    private void loadPaymentsAndRefresh() {
        paymentList = loadPaymentsFromDB();
        adapter = new PaymentAdapter(paymentList, paymentModel -> {
            if (!paymentModel.isPaid() && paymentModel.isValid()) {
                selectedMonth = paymentModel.getMonth();
                selectedAmount = paymentModel.getAmount();
                showPaymentDialog(requireContext(), selectedMonth, selectedAmount);
            } else if (!paymentModel.isValid()) {
                Toast.makeText(requireContext(), "Payment not available for this month (before registration)", Toast.LENGTH_SHORT).show();
            } else {
                showPaymentDetailsDialog(paymentModel);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private List<PaymentModel> loadPaymentsFromDB() {
        List<PaymentModel> list = new ArrayList<>();
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        String userEmail = Utilities.getEmail(requireContext());

        // Get current month and registration month
        int currentMonthIndex = Calendar.getInstance().get(Calendar.MONTH);
        int registrationMonthIndex = getRegistrationMonthIndex();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int registrationYear = getRegistrationYear();

        Log.d(TAG, "Registration Date: " + registrationDate);
        Log.d(TAG, "Registration Month Index: " + registrationMonthIndex);
        Log.d(TAG, "Registration Year: " + registrationYear);
        Log.d(TAG, "Current Month Index: " + currentMonthIndex);
        Log.d(TAG, "Current Year: " + currentYear);

        for (int i = 0; i < months.length; i++) {
            String month = months[i];
            DBHelper freshDbHelper = new DBHelper(requireContext());
            String[] details = freshDbHelper.getPaymentDetails(userEmail, month);
            freshDbHelper.close();

            // NEW LOGIC: Only allow registration month and upcoming month
            boolean isValid = isMonthValidForPayment(i, registrationMonthIndex, currentMonthIndex,
                    registrationYear, currentYear);

            if (details != null && details.length >= 3 && "1".equals(details[2])) {
                list.add(new PaymentModel(month, details[0], details[1], true, isValid));
                Log.d(TAG, month + ": PAID, Valid: " + isValid);
            } else {
                String amount = "10";
                if (details != null && details.length >= 1 && details[0] != null
                        && !details[0].isEmpty() && !details[0].equals("0")) {
                    amount = details[0];
                }
                list.add(new PaymentModel(month, amount, "", false, isValid));
                Log.d(TAG, month + ": UNPAID, Valid: " + isValid);
            }
        }
        return list;
    }

    private int getRegistrationMonthIndex() {
        if (registrationDate != null && !registrationDate.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = sdf.parse(registrationDate);
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                return cal.get(Calendar.MONTH);
            } catch (ParseException e) {
                Log.e(TAG, "Error parsing registration date", e);
            }
        }
        return Calendar.getInstance().get(Calendar.MONTH);
    }

    private int getRegistrationYear() {
        if (registrationDate != null && !registrationDate.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = sdf.parse(registrationDate);
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                return cal.get(Calendar.YEAR);
            } catch (ParseException e) {
                Log.e(TAG, "Error parsing registration date", e);
            }
        }
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    /**
     * NEW LOGIC: Only allow payment for registration month and upcoming month
     * Disable all months before registration date
     */
    private boolean isMonthValidForPayment(int monthIndex, int registrationMonthIndex,
                                           int currentMonthIndex, int registrationYear, int currentYear) {
        Log.d(TAG, "Checking validity for month " + monthIndex +
                " - RegMonth: " + registrationMonthIndex +
                " - CurrMonth: " + currentMonthIndex +
                " - RegYear: " + registrationYear +
                " - CurrYear: " + currentYear);

        // If registration year is same as current year
        if (registrationYear == currentYear) {
            // Allow only registration month and current month (if different from registration month)
            // Also allow next month if user wants to pay in advance
            boolean isValid = (monthIndex >= registrationMonthIndex && monthIndex <= currentMonthIndex + 1);
            Log.d(TAG, "Same year - Month " + monthIndex + " valid: " + isValid);
            return isValid;
        }
        // If registration was in previous year
        else if (registrationYear < currentYear) {
            // Allow current month and next month only (since registration was in previous year)
            boolean isValid = (monthIndex >= currentMonthIndex && monthIndex <= currentMonthIndex + 1);
            Log.d(TAG, "Previous year registration - Month " + monthIndex + " valid: " + isValid);
            return isValid;
        }
        // If registration is in future (shouldn't happen normally)
        else {
            Log.d(TAG, "Future registration - Month " + monthIndex + " valid: false");
            return false;
        }
    }

    private void showPaymentDialog(Context ctx, String month, String amount) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_payment_methods, null);

        TextView tvAmount = view.findViewById(R.id.tvAmount);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        Button btnPayNow = view.findViewById(R.id.btnPayNow);

        tvAmount.setText("₹" + amount);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnPayNow.setOnClickListener(v -> {
            dialog.dismiss();
            startRazorpayPayment(amount, month);
        });

        dialog.show();
    }

    private void showPaymentDetailsDialog(PaymentModel paymentModel) {
        String message = "✓ Payment Already Completed\n\n" +
                "Month: " + paymentModel.getMonth() + "\n" +
                "Amount: ₹" + paymentModel.getAmount() + "\n" +
                "Date: " + paymentModel.getDate();

        new AlertDialog.Builder(requireContext())
                .setTitle("Payment Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void startRazorpayPayment(String amount, String month) {
        Log.d(TAG, "=== Starting Razorpay Payment ===");
        Log.d(TAG, "Month: " + month + ", Amount: " + amount);

        if (!isAdded()) {
            Log.e(TAG, "Fragment not attached");
            return;
        }

        String cleanAmount = amount.trim().replaceAll("[^0-9.]", "");
        double amountValue;
        try {
            amountValue = Double.parseDouble(cleanAmount);
            if (amountValue <= 0 || amountValue > 100000) {
                Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Invalid amount format", Toast.LENGTH_SHORT).show();
            return;
        }

        int amountInPaise = (int) (amountValue * 100);

        try {
            Checkout checkout = new Checkout();
            checkout.setKeyID("rzp_test_1DP5mmOlF5G5ag");

            JSONObject options = new JSONObject();
            options.put("name", "Mess Minder");
            options.put("description", "Mess Fees - " + month);
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.jpg");
            options.put("currency", "INR");
            options.put("amount", amountInPaise);

            JSONObject prefill = new JSONObject();
            prefill.put("email", Utilities.getEmail(requireContext()));
            prefill.put("contact", "9999999999");
            options.put("prefill", prefill);

            options.put("theme.color", "#3399cc");

            checkout.open(requireActivity(), options);

        } catch (Exception e) {
            Log.e(TAG, "Error in starting Razorpay Checkout", e);
            Toast.makeText(requireContext(), "Error in payment: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void handlePaymentSuccess(String razorpayPaymentID) {
        Log.d(TAG, "=== HANDLE PAYMENT SUCCESS CALLED ===");
        Log.d(TAG, "Selected Month: " + selectedMonth);
        Log.d(TAG, "Selected Amount: " + selectedAmount);
        Log.d(TAG, "Payment ID: " + razorpayPaymentID);

        if (!isAdded()) {
            Log.e(TAG, "Fragment not attached to activity");
            return;
        }

        Toast.makeText(requireContext(), "Handle Payment Success Called!", Toast.LENGTH_LONG).show();

        String userEmail = Utilities.getEmail(requireContext());
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Log.d(TAG, "Before update - User: " + userEmail + ", Date: " + todayDate);

        try {
            Log.d(TAG, "=== DATABASE STATE BEFORE UPDATE ===");
            debugCurrentDatabaseState();

            DBHelper freshDbHelper = new DBHelper(requireContext());

            Log.d(TAG, "Calling updatePaymentDetails...");
            freshDbHelper.updatePaymentDetails(userEmail, selectedMonth, selectedAmount, todayDate, "1");
            Log.d(TAG, "updatePaymentDetails completed");

            // Also update the main users table payment_date
            freshDbHelper.updatePaymentStatus(userEmail, todayDate, "1");

            Log.d(TAG, "=== DATABASE STATE AFTER UPDATE ===");
            debugCurrentDatabaseState();

            String[] updatedDetails = freshDbHelper.getPaymentDetails(userEmail, selectedMonth);
            if (updatedDetails != null && updatedDetails.length >= 3) {
                Log.d(TAG, "VERIFICATION SUCCESS - Status: " + updatedDetails[2]);
                Log.d(TAG, "VERIFICATION SUCCESS - Amount: " + updatedDetails[0]);
                Log.d(TAG, "VERIFICATION SUCCESS - Date: " + updatedDetails[1]);
            } else {
                Log.e(TAG, "VERIFICATION FAILED - No details found for " + selectedMonth);
            }

            freshDbHelper.close();

            String message = "✓ Payment Successful!\n\n" +
                    "Month: " + selectedMonth + "\n" +
                    "Amount: ₹" + selectedAmount + "\n" +
                    "Date: " + todayDate +
                    "\nPayment ID: " + razorpayPaymentID;

            new AlertDialog.Builder(requireContext())
                    .setTitle("Payment Successful")
                    .setMessage(message)
                    .setPositiveButton("OK", (d, w) -> {
                        Log.d(TAG, "User clicked OK in success dialog");
                        forceRefreshPaymentList();
                    })
                    .setCancelable(false)
                    .show();

        } catch (Exception e) {
            Log.e(TAG, "Error in payment success handling", e);
            Toast.makeText(requireContext(), "Error recording payment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void debugCurrentDatabaseState() {
        Log.d(TAG, "=== DEBUG DATABASE STATE ===");
        DBHelper debugDb = new DBHelper(requireContext());
        String userEmail = Utilities.getEmail(requireContext());

        String[] months = {"January", "February", "March", "April", "May", "June"};
        for (String month : months) {
            String[] details = debugDb.getPaymentDetails(userEmail, month);
            if (details != null && details.length >= 3) {
                Log.d(TAG, month + " - Amount: " + details[0] + ", Date: " + details[1] + ", Status: " + details[2]);
            } else {
                Log.d(TAG, month + " - NO RECORD FOUND");
            }
        }
        debugDb.close();
        Log.d(TAG, "=== END DEBUG ===");
    }

    public void handlePaymentFailure(int errorCode, String errorDescription) {
        Log.e(TAG, "=== Handling Payment Failure ===");
        Log.e(TAG, "Error Code: " + errorCode);
        Log.e(TAG, "Error Description: " + errorDescription);

        if (!isAdded()) return;

        String failureReason = getFailureReason(errorCode, errorDescription);

        new AlertDialog.Builder(requireContext())
                .setTitle("Payment Failed")
                .setMessage(failureReason + "\n\nError: " + errorDescription)
                .setPositiveButton("Try Again", (d, w) -> {
                    startRazorpayPayment(selectedAmount, selectedMonth);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String getFailureReason(int errorCode, String errorDescription) {
        switch (errorCode) {
            case 1:
                return "Network error - Please check your internet connection";
            case 2:
                return "Invalid payment options";
            case 3:
                return "Payment cancelled by user";
            case 4:
                return "Security error occurred";
            case 5:
                return "Payment failed - Insufficient funds or bank decline";
            default:
                if (errorDescription.toLowerCase().contains("card")) {
                    return "Card payment failed - Please check card details";
                } else if (errorDescription.toLowerCase().contains("upi")) {
                    return "UPI payment failed - Please try another UPI ID";
                } else if (errorDescription.toLowerCase().contains("bank")) {
                    return "Bank transaction failed";
                } else {
                    return "Payment failed - Please try again";
                }
        }
    }

    private void forceRefreshPaymentList() {
        Log.d(TAG, "=== Force Refreshing Payment List ===");

        DBHelper freshDbHelper = new DBHelper(requireContext());

        List<PaymentModel> updatedList = new ArrayList<>();
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        String userEmail = Utilities.getEmail(requireContext());

        int currentMonthIndex = Calendar.getInstance().get(Calendar.MONTH);
        int registrationMonthIndex = getRegistrationMonthIndex();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int registrationYear = getRegistrationYear();

        for (int i = 0; i < months.length; i++) {
            String month = months[i];
            String[] details = freshDbHelper.getPaymentDetails(userEmail, month);

            boolean isValid = isMonthValidForPayment(i, registrationMonthIndex, currentMonthIndex,
                    registrationYear, currentYear);

            if (details != null && details.length >= 3 && "1".equals(details[2])) {
                updatedList.add(new PaymentModel(month, details[0], details[1], true, isValid));
                Log.d(TAG, "Refreshed PAID: " + month);
            } else {
                String amount = "10";
                if (details != null && details.length >= 1 && details[0] != null
                        && !details[0].isEmpty() && !details[0].equals("0")) {
                    amount = details[0];
                }
                updatedList.add(new PaymentModel(month, amount, "", false, isValid));
                Log.d(TAG, "Refreshed UNPAID: " + month);
            }
        }

        freshDbHelper.close();

        if (paymentList != null && adapter != null) {
            paymentList.clear();
            paymentList.addAll(updatedList);
            adapter.notifyDataSetChanged();
            Log.d(TAG, "List refreshed. Total items: " + paymentList.size());

            for (PaymentModel model : paymentList) {
                if (model.getMonth().equals(selectedMonth)) {
                    Log.d(TAG, "Final Status - " + model.getMonth() + ": Paid=" + model.isPaid());
                    break;
                }
            }
        } else {
            Log.e(TAG, "Cannot refresh - paymentList or adapter is null");
            loadPaymentsAndRefresh();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "Fragment onResume - Refreshing data");
        if (paymentList != null) {
            forceRefreshPaymentList();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    public static class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {

        private List<PaymentModel> paymentList;
        private OnPaymentClickListener onPaymentClickListener;

        public interface OnPaymentClickListener {
            void onPaymentClick(PaymentModel paymentModel);
        }

        public PaymentAdapter(List<PaymentModel> paymentList, OnPaymentClickListener onPaymentClickListener) {
            this.paymentList = paymentList;
            this.onPaymentClickListener = onPaymentClickListener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            PaymentModel payment = paymentList.get(position);

            holder.textMonth.setText(payment.getMonth());
            holder.textAmount.setText("₹" + payment.getAmount());

            if (payment.isPaid()) {
                holder.textStatus.setText("Paid");
                holder.textStatus.setTextColor(Color.parseColor("#27AE60"));
                holder.btnPay.setText("View Details");
                holder.btnPay.setBackgroundColor(Color.parseColor("#95A5A6"));
                holder.btnPay.setEnabled(true);
            } else if (!payment.isValid()) {
                holder.textStatus.setText("Not Valid");
                holder.textStatus.setTextColor(Color.parseColor("#9E9E9E"));
                holder.btnPay.setText("Not Available");
                holder.btnPay.setBackgroundColor(Color.parseColor("#BDBDBD"));
                holder.btnPay.setEnabled(false);
            } else {
                holder.textStatus.setText("Pending");
                holder.textStatus.setTextColor(Color.parseColor("#E74C3C"));
                holder.btnPay.setText("Pay Now");
                holder.btnPay.setBackgroundColor(Color.parseColor("#3498DB"));
                holder.btnPay.setEnabled(true);
            }

            holder.btnPay.setOnClickListener(v -> {
                onPaymentClickListener.onPaymentClick(payment);
            });

            holder.itemView.setOnClickListener(v -> {
                onPaymentClickListener.onPaymentClick(payment);
            });
        }

        @Override
        public int getItemCount() {
            return paymentList.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView textMonth, textAmount, textStatus;
            Button btnPay;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                textMonth = itemView.findViewById(R.id.textMonth);
                textAmount = itemView.findViewById(R.id.textAmount);
                textStatus = itemView.findViewById(R.id.textStatus);
                btnPay = itemView.findViewById(R.id.btnPay);
            }
        }
    }
}