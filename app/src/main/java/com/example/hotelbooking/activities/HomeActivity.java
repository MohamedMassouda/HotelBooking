package com.example.hotelbooking.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotelbooking.R;
import com.example.hotelbooking.adapters.RoomAdapter;
import com.example.hotelbooking.database.DatabaseHelper;
import com.example.hotelbooking.database.models.Room;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {
    private RecyclerView roomsRecyclerView;
    private RoomAdapter roomAdapter;
    private List<Room> roomList;
    private DatabaseHelper databaseHelper;
    private FloatingActionButton adminDashboardButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Initialize RecyclerView
        roomsRecyclerView = findViewById(R.id.roomsRecyclerView);
        roomsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch rooms from the database
        refreshRoomList();

        // Set Adapter
        roomAdapter = new RoomAdapter(roomList, this);
        roomsRecyclerView.setAdapter(roomAdapter);

        // Search Functionality
        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterRooms(newText);
                return true;
            }
        });

        // Handle View Bookings Button Click
        Button viewBookingsButton = findViewById(R.id.viewBookingsButton);
        viewBookingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BookingHistoryActivity.class);
            startActivity(intent);
        });

        // Handle Admin Dashboard Button
        adminDashboardButton = findViewById(R.id.adminDashboardButton);

        boolean isAdmin = getIntent().getBooleanExtra("isAdmin", false);
        if (isAdmin) {
            adminDashboardButton.setVisibility(View.VISIBLE); // Show the button
            adminDashboardButton.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, AdminDashboardActivity.class);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the room list every time the activity is resumed
        refreshRoomList();
    }

    private void refreshRoomList() {
        // Fetch the latest list of available rooms from the database
        roomList = databaseHelper.getAllAvailableRooms();

        // Update the adapter with the new data
        if (roomAdapter != null) {
            roomAdapter.updateList(roomList);
        }
    }

    private void filterRooms(String query) {
        List<Room> filteredList = new ArrayList<>();
        for (Room room : roomList) {
            if (room.getRoomType().toLowerCase().contains(query.toLowerCase()) ||
                    room.getRoomNumber().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(room);
            }
        }
        roomAdapter.updateList(filteredList);
    }
}