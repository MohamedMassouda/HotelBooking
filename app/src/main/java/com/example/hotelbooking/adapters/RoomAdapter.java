package com.example.hotelbooking.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hotelbooking.R;
import com.example.hotelbooking.activities.BookingActivity;
import com.example.hotelbooking.database.models.Room;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {
    private List<Room> roomList;
    private Context context;

    public RoomAdapter(List<Room> roomList, Context context) {
        this.roomList = roomList;
        this.context = context;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);
        holder.roomType.setText(room.getRoomType());
        holder.roomNumber.setText(String.format("Room #%s", room.getRoomNumber()));
        holder.pricePerNight.setText(String.format("$%s/night", room.getPricePerNight()));
        holder.maxGuests.setText(String.format("Max Guests: %d", room.getMaxGuests()));

        // Handle Book Now button click
        holder.bookNowButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookingActivity.class);
            intent.putExtra("roomId", room.getId()); // Pass room ID to BookingActivity
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView roomType, roomNumber, pricePerNight, maxGuests;
        Button bookNowButton;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            roomType = itemView.findViewById(R.id.roomType);
            roomNumber = itemView.findViewById(R.id.roomNumber);
            pricePerNight = itemView.findViewById(R.id.pricePerNight);
            maxGuests = itemView.findViewById(R.id.maxGuests);
            bookNowButton = itemView.findViewById(R.id.bookNowButton);
        }
    }

    // Method to update the list when searching
    public void updateList(List<Room> filteredList) {
        roomList = filteredList;
        notifyDataSetChanged();
    }
}