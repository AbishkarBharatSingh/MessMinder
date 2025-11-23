package com.jignesh.messminder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserSearchAdapter extends RecyclerView.Adapter<UserSearchAdapter.UserViewHolder> {

    private Context context;
    private List<UserProfileActivity.User> usersList;
    private OnUserClickListener onUserClickListener;

    public UserSearchAdapter(Context context, List<UserProfileActivity.User> usersList) {
        this.context = context;
        this.usersList = usersList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_card, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserProfileActivity.User user = usersList.get(position);

        // Set user data
        holder.nameTextView.setText(user.getName());
        holder.idTextView.setText(user.getId());
        holder.roomTextView.setText(user.getRoom());
        holder.floorTextView.setText(user.getFloor());

        // Set image based on gender
        if ("Female".equals(user.getGender())) {
            holder.userImageView.setImageResource(R.drawable.avataar_girl);
        } else {
            holder.userImageView.setImageResource(R.drawable.avataar_boy);
        }

        // Set click listener
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onUserClickListener != null) {
                    onUserClickListener.onUserClick(user);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    public void setOnUserClickListener(OnUserClickListener listener) {
        this.onUserClickListener = listener;
    }

    public interface OnUserClickListener {
        void onUserClick(UserProfileActivity.User user);
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        ImageView userImageView;
        TextView nameTextView;
        TextView idTextView;
        TextView floorTextView;
        TextView roomTextView;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userImageView = itemView.findViewById(R.id.userImageView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            idTextView = itemView.findViewById(R.id.idTextView);
            floorTextView = itemView.findViewById(R.id.floorTextView);
            roomTextView = itemView.findViewById(R.id.roomTextView);
        }
    }
}