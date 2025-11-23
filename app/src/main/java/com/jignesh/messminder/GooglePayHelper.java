/**
package com.jignesh.messminder;

import android.app.Activity;
import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.wallet.IsReadyToPayRequest;
import com.google.android.gms.wallet.PaymentData;
import com.google.android.gms.wallet.PaymentDataRequest;
import com.google.android.gms.wallet.PaymentsClient;
import com.google.android.gms.wallet.Wallet;
import com.google.android.gms.wallet.WalletConstants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Google Pay API Helper for UPI Payments in PRODUCTION mode
 */
/**
public class GooglePayHelper {

    private static final String TAG = "GooglePayHelper";

    // IMPORTANT: Replace with your actual UPI ID
    private static final String MERCHANT_UPI_ID = "abishkarsingh@ybl";
    private static final String MERCHANT_NAME = "Mess Minder";

    // UPI Payment Gateway - Use "EXAMPLE" for testing, replace with actual gateway in production
    private static final String GATEWAY = "upi";
    private static final String GATEWAY_MERCHANT_ID = "BCR2DN7TWH6432ZZ";

    private PaymentsClient paymentsClient;
    private Activity activity;

    /**
     * Constructor
     */
/**
    public GooglePayHelper(Activity activity) {
        this.activity = activity;
        initializePaymentsClient();
    }

    /**
     * Initialize PaymentsClient with PRODUCTION environment
     */
/**
    private void initializePaymentsClient() {
        Wallet.WalletOptions walletOptions = new Wallet.WalletOptions.Builder()
                .setEnvironment(WalletConstants.ENVIRONMENT_PRODUCTION)
                .build();

        paymentsClient = Wallet.getPaymentsClient(activity, walletOptions);
        Log.d(TAG, "PaymentsClient initialized in PRODUCTION mode");
    }

    /**
     * Get PaymentsClient instance
     */
/**
    public PaymentsClient getPaymentsClient() {
        return paymentsClient;
    }

    /**
     * Create base configuration JSON for API version and allowed payment methods
     */
/**
    private JSONObject getBaseConfigurationJson() throws JSONException {
        return new JSONObject()
                .put("apiVersion", 2)
                .put("apiVersionMinor", 0)
                .put("allowedPaymentMethods", new JSONArray().put(getUpiPaymentMethod()));
    }

    /**
     * Configure UPI as payment method
     */
/**
    private JSONObject getUpiPaymentMethod() throws JSONException {
        JSONObject upiMethod = new JSONObject();
        upiMethod.put("type", "UPI");

        JSONObject parameters = new JSONObject();
        parameters.put("payeeVpa", MERCHANT_UPI_ID);
        parameters.put("payeeName", MERCHANT_NAME);
        parameters.put("referenceUrl", "https://messminder.example.com");
        parameters.put("mcc", "5812"); // Merchant Category Code for restaurants
        parameters.put("transactionReferenceId", generateTransactionId());

        upiMethod.put("parameters", parameters);
        upiMethod.put("tokenizationSpecification", getTokenizationSpecification());

        return upiMethod;
    }

    /**
     * Configure tokenization for UPI payment
     */
/**
    private JSONObject getTokenizationSpecification() throws JSONException {
        JSONObject tokenization = new JSONObject();
        tokenization.put("type", "DIRECT");

        JSONObject parameters = new JSONObject();
        parameters.put("gateway", GATEWAY);
        parameters.put("gatewayMerchantId", GATEWAY_MERCHANT_ID);

        tokenization.put("parameters", parameters);
        return tokenization;
    }

    /**
     * Check if Google Pay is ready for payment
     */
/**
    public Task<Boolean> isReadyToPay() {
        try {
            IsReadyToPayRequest request = IsReadyToPayRequest.fromJson(
                    getBaseConfigurationJson().toString()
            );
            return paymentsClient.isReadyToPay(request);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating IsReadyToPayRequest", e);
            return null;
        }
    }

    /**
     * Create PaymentDataRequest for the transaction
     */
/**
    public PaymentDataRequest createPaymentDataRequest(String amount, String transactionNote) {
        try {
            JSONObject paymentDataRequest = getBaseConfigurationJson();

            // Transaction info
            JSONObject transactionInfo = new JSONObject();
            transactionInfo.put("totalPrice", amount);
            transactionInfo.put("totalPriceStatus", "FINAL");
            transactionInfo.put("currencyCode", "INR");
            transactionInfo.put("transactionNote", transactionNote);

            paymentDataRequest.put("transactionInfo", transactionInfo);

            // Merchant info
            JSONObject merchantInfo = new JSONObject();
            merchantInfo.put("merchantName", MERCHANT_NAME);

            paymentDataRequest.put("merchantInfo", merchantInfo);

            Log.d(TAG, "PaymentDataRequest created: " + paymentDataRequest.toString());

            return PaymentDataRequest.fromJson(paymentDataRequest.toString());

        } catch (JSONException e) {
            Log.e(TAG, "Error creating PaymentDataRequest", e);
            return null;
        }
    }

    /**
     * Parse payment data response
     */
/**
    public static PaymentResponse parsePaymentData(PaymentData paymentData) {
        try {
            String json = paymentData.toJson();
            JSONObject paymentDataJson = new JSONObject(json);

            PaymentResponse response = new PaymentResponse();

            // Extract payment method data
            if (paymentDataJson.has("paymentMethodData")) {
                JSONObject paymentMethodData = paymentDataJson.getJSONObject("paymentMethodData");
                response.paymentMethodType = paymentMethodData.optString("type", "");

                // Extract tokenization data
                if (paymentMethodData.has("tokenizationData")) {
                    JSONObject tokenizationData = paymentMethodData.getJSONObject("tokenizationData");
                    response.token = tokenizationData.optString("token", "");
                }

                // Extract UPI details
                if (paymentMethodData.has("info")) {
                    JSONObject info = paymentMethodData.getJSONObject("info");
                    response.upiId = info.optString("payeeVpa", "");
                }
            }

            response.rawJson = json;
            return response;

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing payment data", e);
            return null;
        }
    }

    /**
     * Generate unique transaction ID
     */
/**
    private static String generateTransactionId() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        return "MESS" + timestamp.substring(timestamp.length() - 10);
    }

    /**
     * Payment Response Model
     */
/**
    public static class PaymentResponse {
        public String paymentMethodType;
        public String token;
        public String upiId;
        public String rawJson;

        @Override
        public String toString() {
            return "PaymentResponse{" +
                    "paymentMethodType='" + paymentMethodType + '\'' +
                    ", token='" + token + '\'' +
                    ", upiId='" + upiId + '\'' +
                    '}';
        }
    }
} */