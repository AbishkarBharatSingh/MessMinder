package com.jignesh.messminder.ui.payment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jignesh.messminder.R;
import java.util.List;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    private List<PaymentModel> paymentList;
    private OnPayClickListener onPayClickListener;

    // Interface for handling Pay button click
    public interface OnPayClickListener {
        void onPayClicked(PaymentModel paymentModel);
    }

    public PaymentAdapter(List<PaymentModel> paymentList, OnPayClickListener listener) {
        this.paymentList = paymentList;
        this.onPayClickListener = listener;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_payment, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentModel model = paymentList.get(position);

        holder.monthText.setText(model.getMonth());
        holder.amountText.setText("₹" + model.getAmount());

        if (model.isPaid()) {
            holder.statusText.setText("Paid on " + model.getDate());
            holder.payButton.setVisibility(View.GONE);
        } else {
            holder.statusText.setText("Pending");
            holder.payButton.setVisibility(View.VISIBLE);
            holder.payButton.setOnClickListener(v -> onPayClickListener.onPayClicked(model));
        }
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView monthText, amountText, statusText;
        Button payButton;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            monthText = itemView.findViewById(R.id.textMonth);
            amountText = itemView.findViewById(R.id.textAmount);
            statusText = itemView.findViewById(R.id.textStatus);
            payButton = itemView.findViewById(R.id.btnPay);
        }
    }
}