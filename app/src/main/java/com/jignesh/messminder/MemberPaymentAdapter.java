package com.jignesh.messminder;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MemberPaymentAdapter extends RecyclerView.Adapter<MemberPaymentAdapter.MemberViewHolder> {

    private Context context;
    private List<PaymentActivity.Member> memberList;

    public MemberPaymentAdapter(Context context, List<PaymentActivity.Member> memberList) {
        this.context = context;
        this.memberList = memberList;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create border container
        LinearLayout borderContainer = new LinearLayout(context);
        LinearLayout.LayoutParams borderParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        borderParams.setMargins(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, context.getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, context.getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, context.getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, context.getResources().getDisplayMetrics())
        );
        borderContainer.setLayoutParams(borderParams);
        borderContainer.setOrientation(LinearLayout.VERTICAL);
        borderContainer.setBackgroundColor(Color.BLACK);
        int borderWidth = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, context.getResources().getDisplayMetrics());
        borderContainer.setPadding(borderWidth, borderWidth, borderWidth, borderWidth);

        // Create CardView
        CardView cardView = new CardView(context);
        cardView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        cardView.setRadius(12);
        cardView.setCardElevation(6);
        cardView.setCardBackgroundColor(Color.parseColor("#CCCCCC")); // Grey background

        // Main content layout
        LinearLayout mainLayout = new LinearLayout(context);
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.HORIZONTAL);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, context.getResources().getDisplayMetrics());
        mainLayout.setPadding(padding, padding, padding, padding);

        // Member Image
        ImageView memberImageView = new ImageView(context);
        int imageSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 60, context.getResources().getDisplayMetrics());
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(imageSize, imageSize);
        imageParams.setMargins(0, 0, (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, context.getResources().getDisplayMetrics()), 0);
        memberImageView.setLayoutParams(imageParams);
        memberImageView.setId(View.generateViewId());
        mainLayout.addView(memberImageView);

        // Details Layout
        LinearLayout detailsLayout = new LinearLayout(context);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        detailsLayout.setLayoutParams(detailsParams);
        detailsLayout.setOrientation(LinearLayout.VERTICAL);

        TextView nameTextView = new TextView(context);
        nameTextView.setId(View.generateViewId());
        nameTextView.setTextSize(16);
        nameTextView.setTextColor(Color.BLACK);
        detailsLayout.addView(nameTextView);

        TextView idTextView = new TextView(context);
        idTextView.setId(View.generateViewId());
        idTextView.setTextSize(12);
        idTextView.setTextColor(Color.BLACK);
        int marginTop = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2, context.getResources().getDisplayMetrics());
        LinearLayout.LayoutParams idParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        idParams.setMargins(0, marginTop, 0, 0);
        idTextView.setLayoutParams(idParams);
        detailsLayout.addView(idTextView);

        TextView roomTextView = new TextView(context);
        roomTextView.setId(View.generateViewId());
        roomTextView.setTextSize(12);
        roomTextView.setTextColor(Color.BLACK);
        LinearLayout.LayoutParams roomParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        roomParams.setMargins(0, marginTop, 0, 0);
        roomTextView.setLayoutParams(roomParams);
        detailsLayout.addView(roomTextView);

        TextView floorTextView = new TextView(context);
        floorTextView.setId(View.generateViewId());
        floorTextView.setTextSize(12);
        floorTextView.setTextColor(Color.BLACK);
        LinearLayout.LayoutParams floorParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        floorParams.setMargins(0, marginTop, 0, 0);
        floorTextView.setLayoutParams(floorParams);
        detailsLayout.addView(floorTextView);

        mainLayout.addView(detailsLayout);

        // Payment Status
        TextView paymentStatusTextView = new TextView(context);
        paymentStatusTextView.setId(View.generateViewId());
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        paymentStatusTextView.setLayoutParams(statusParams);
        paymentStatusTextView.setTextSize(12);
        paymentStatusTextView.setTextColor(Color.BLACK);
        paymentStatusTextView.setTypeface(null, Typeface.BOLD);
        int statusPadding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 6, context.getResources().getDisplayMetrics());
        int statusPaddingHorizontal = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, context.getResources().getDisplayMetrics());
        paymentStatusTextView.setPadding(statusPaddingHorizontal, statusPadding, statusPaddingHorizontal, statusPadding);

        GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setCornerRadius(8);
        paymentStatusTextView.setBackground(statusBackground);

        mainLayout.addView(paymentStatusTextView);

        cardView.addView(mainLayout);
        borderContainer.addView(cardView);

        return new MemberViewHolder(borderContainer, memberImageView, nameTextView, idTextView, roomTextView, floorTextView, paymentStatusTextView);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        PaymentActivity.Member member = memberList.get(position);

        // Set image based on gender
        if ("avataar_girl".equals(member.getImageUrl())) {
            holder.memberImageView.setImageResource(R.drawable.avataar_girl);
        } else {
            holder.memberImageView.setImageResource(R.drawable.avataar_boy);
        }

        // Set text with bold labels and normal values
        holder.nameTextView.setText(createBoldLabelText("Name:", member.getName()));
        holder.idTextView.setText(createBoldLabelText("ID:", member.getId()));
        holder.roomTextView.setText(createBoldLabelText("Room:", member.getRoom()));
        holder.floorTextView.setText(createBoldLabelText("Floor:", member.getFloor()));

        // Set payment status
        if (member.isPaid()) {
            holder.paymentStatusTextView.setText("PAID");
            GradientDrawable bg = (GradientDrawable) holder.paymentStatusTextView.getBackground();
            bg.setColor(Color.parseColor("#4CAF50")); // Green for paid
        } else {
            holder.paymentStatusTextView.setText("UNPAID");
            GradientDrawable bg = (GradientDrawable) holder.paymentStatusTextView.getBackground();
            bg.setColor(Color.parseColor("#FF9800")); // Orange for unpaid
        }
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    public void updateMembers(List<PaymentActivity.Member> newMembers) {
        this.memberList = newMembers;
        notifyDataSetChanged();
    }

    // Helper method to create text with bold label and regular value
    private SpannableString createBoldLabelText(String label, String value) {
        String fullText = label + " " + value;
        SpannableString spannableString = new SpannableString(fullText);
        spannableString.setSpan(new StyleSpan(Typeface.BOLD), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spannableString;
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        ImageView memberImageView;
        TextView nameTextView;
        TextView idTextView;
        TextView roomTextView;
        TextView floorTextView;
        TextView paymentStatusTextView;

        public MemberViewHolder(@NonNull View itemView, ImageView memberImageView, TextView nameTextView,
                                TextView idTextView, TextView roomTextView, TextView floorTextView,
                                TextView paymentStatusTextView) {
            super(itemView);
            this.memberImageView = memberImageView;
            this.nameTextView = nameTextView;
            this.idTextView = idTextView;
            this.roomTextView = roomTextView;
            this.floorTextView = floorTextView;
            this.paymentStatusTextView = paymentStatusTextView;
        }
    }
}