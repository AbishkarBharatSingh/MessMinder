package com.jignesh.messminder;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private List<Room> roomList;
    private OnRoomClickListener listener;

    public interface OnRoomClickListener {
        void onRoomClick(Room room);
    }

    public RoomAdapter(List<Room> roomList) {
        this.roomList = roomList;
    }

    public void setOnRoomClickListener(OnRoomClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        holder.tvRoomNumber.setText(room.getRoomNumber());
        holder.tvRoomDetails.setText(room.getBlock() + ", Floor " + room.getFloor());

        // Set bed icons based on sharing type
        setupBedIcons(holder, room);

        // Set status color
        //setStatusColor(holder, room.getStatus());

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRoomClick(room);
            }
        });
    }

    private void setupBedIcons(RoomViewHolder holder, Room room) {
        // Hide all beds first
        holder.bed1.setVisibility(View.GONE);
        holder.bed2.setVisibility(View.GONE);
        holder.bed3.setVisibility(View.GONE);

        // Show beds based on sharing type
        if (room.getSharingType() >= 1) {
            holder.bed1.setVisibility(View.VISIBLE);
            setBedColor(holder.bed1, room.getOccupiedBeds() >= 1, room.getStatus());
        }
        if (room.getSharingType() >= 2) {
            holder.bed2.setVisibility(View.VISIBLE);
            setBedColor(holder.bed2, room.getOccupiedBeds() >= 2, room.getStatus());
        }
        if (room.getSharingType() >= 3) {
            holder.bed3.setVisibility(View.VISIBLE);
            setBedColor(holder.bed3, room.getOccupiedBeds() >= 3, room.getStatus());
        }
    }

    private void setBedColor(ImageView bedIcon, boolean isOccupied, String roomStatus) {
        int color;
        switch (roomStatus) {
            case "Available":
                color = isOccupied ? Color.parseColor("#FF6B6B") : Color.parseColor("#4ECDC4");
                break;
            case "Occupied":
                color = Color.parseColor("#FF6B6B");
                break;
            default:
                color = Color.parseColor("#4ECDC4");
        }
        bedIcon.setColorFilter(color);
    }

    private void setStatusColor(RoomViewHolder holder, String status) {
        int backgroundColor;
        switch (status) {
            case "Available":
                backgroundColor = Color.parseColor("#E8F5E8");
                break;
            case "Occupied":
                backgroundColor = Color.parseColor("#FFEBEE");
                break;
            default:
                backgroundColor = Color.parseColor("#F5F5F5");
        }
        holder.itemView.setBackgroundColor(backgroundColor);
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public void updateRooms(List<Room> newRooms) {
        this.roomList = newRooms;
        notifyDataSetChanged();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomNumber, tvRoomDetails;
        ImageView bed1, bed2, bed3;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomNumber = itemView.findViewById(R.id.tvRoomNumber);
            tvRoomDetails = itemView.findViewById(R.id.tvRoomDetails);
            bed1 = itemView.findViewById(R.id.bed1);
            bed2 = itemView.findViewById(R.id.bed2);
            bed3 = itemView.findViewById(R.id.bed3);
        }
    }
}