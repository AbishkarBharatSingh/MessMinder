package com.jignesh.messminder;

public class PaymentModel {
    private String month;
    private String amount;
    private String date;
    private boolean isPaid;

    public PaymentModel(String month, String amount, String date, boolean isPaid) {
        this.month = month;
        this.amount = amount;
        this.date = date;
        this.isPaid = isPaid;
    }

    public String getMonth() {
        return month;
    }

    public String getAmount() {
        return amount;
    }

    public String getDate() {
        return date;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setPaid(boolean paid) {
        isPaid = paid;
    }
}