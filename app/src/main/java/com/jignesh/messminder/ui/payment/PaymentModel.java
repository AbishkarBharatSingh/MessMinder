package com.jignesh.messminder.ui.payment;

public class PaymentModel {
    private String month;
    private String amount;
    private String date;
    private boolean paid;
    private boolean valid; // NEW: indicates if month is valid for payment

    public PaymentModel(String month, String amount, String date, boolean paid, boolean valid) {
        this.month = month;
        this.amount = amount;
        this.date = date;
        this.paid = paid;
        this.valid = valid;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }
}