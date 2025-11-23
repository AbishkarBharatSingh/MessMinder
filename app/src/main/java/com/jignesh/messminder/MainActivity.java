package com.jignesh.messminder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.jignesh.messminder.databinding.ActivityMainBinding;
import com.jignesh.messminder.ui.payment.NotificationsFragment;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import java.util.List;

public class MainActivity extends AppCompatActivity implements PaymentResultListener {

    private ActivityMainBinding binding;
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Razorpay
        Checkout.preload(getApplicationContext());

        BottomNavigationView navView = findViewById(R.id.nav_view);

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_notifications)
                .build();

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentID) {
        Log.d(TAG, "=== RAZORPAY PAYMENT SUCCESS CALLBACK RECEIVED ===");
        Log.d(TAG, "Payment ID: " + razorpayPaymentID);

        // Show immediate toast to confirm callback is working
        Toast.makeText(this, "Payment Successful! ID: " + razorpayPaymentID, Toast.LENGTH_LONG).show();

        // Simple and reliable way to find the fragment
        findAndNotifyFragment(razorpayPaymentID, true);
    }

    @Override
    public void onPaymentError(int errorCode, String errorDescription) {
        Log.e(TAG, "=== RAZORPAY PAYMENT ERROR CALLBACK RECEIVED ===");
        Log.e(TAG, "Error Code: " + errorCode + ", Description: " + errorDescription);

        // Show immediate toast to confirm callback is working
        Toast.makeText(this, "Payment Failed: " + errorDescription, Toast.LENGTH_LONG).show();

        // Simple and reliable way to find the fragment
        findAndNotifyFragment(errorCode + ":" + errorDescription, false);
    }

    private void findAndNotifyFragment(String data, boolean isSuccess) {
        try {
            Log.d(TAG, "Looking for NotificationsFragment...");

            // Method 1: Check all fragments in the nav host
            Fragment navHostFragment = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_activity_main);
            if (navHostFragment != null) {
                List<Fragment> fragments = navHostFragment.getChildFragmentManager().getFragments();
                Log.d(TAG, "Found " + fragments.size() + " fragments in nav host");

                for (Fragment fragment : fragments) {
                    if (fragment instanceof NotificationsFragment) {
                        Log.d(TAG, "Found NotificationsFragment!");
                        if (isSuccess) {
                            ((NotificationsFragment) fragment).handlePaymentSuccess(data);
                        } else {
                            String[] errorParts = data.split(":", 2);
                            int errorCode = Integer.parseInt(errorParts[0]);
                            String errorDesc = errorParts.length > 1 ? errorParts[1] : "Unknown error";
                            ((NotificationsFragment) fragment).handlePaymentFailure(errorCode, errorDesc);
                        }
                        return;
                    }
                }
            }

            // Method 2: Check all fragments directly
            List<Fragment> allFragments = getSupportFragmentManager().getFragments();
            Log.d(TAG, "Found " + allFragments.size() + " fragments in support manager");

            for (Fragment fragment : allFragments) {
                if (fragment instanceof NotificationsFragment) {
                    Log.d(TAG, "Found NotificationsFragment in support manager!");
                    if (isSuccess) {
                        ((NotificationsFragment) fragment).handlePaymentSuccess(data);
                    } else {
                        String[] errorParts = data.split(":", 2);
                        int errorCode = Integer.parseInt(errorParts[0]);
                        String errorDesc = errorParts.length > 1 ? errorParts[1] : "Unknown error";
                        ((NotificationsFragment) fragment).handlePaymentFailure(errorCode, errorDesc);
                    }
                    return;
                }
            }

            Log.e(TAG, "NotificationsFragment not found!");
            Toast.makeText(this, "Fragment not found to process payment", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Log.e(TAG, "Error in findAndNotifyFragment", e);
            Toast.makeText(this, "Error processing payment result", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Fragment navHostFragment = getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_activity_main);

        if (navHostFragment != null) {
            List<Fragment> childFragments = navHostFragment.getChildFragmentManager().getFragments();
            if (childFragments != null && !childFragments.isEmpty()) {
                for (Fragment fragment : childFragments) {
                    if (fragment != null) {
                        fragment.onActivityResult(requestCode, resultCode, data);
                    }
                }
            }
        }
    }
}