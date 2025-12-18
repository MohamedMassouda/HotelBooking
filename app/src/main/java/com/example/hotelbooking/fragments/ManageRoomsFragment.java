package com.example.hotelbooking.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotelbooking.R;
import com.example.hotelbooking.adapters.RoomAdapter;
import com.example.hotelbooking.database.DatabaseHelper;
import com.example.hotelbooking.database.models.Room;
import com.example.hotelbooking.dialogs.AddRoomDialog;

import java.util.List;

public class ManageRoomsFragment extends Fragment {

    private RecyclerView roomsRecyclerView;
    private RoomAdapter roomAdapter;
    private DatabaseHelper databaseHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_manage_rooms, container, false);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(getContext());

        // Initialize RecyclerView
        roomsRecyclerView = view.findViewById(R.id.roomsRecyclerView);
        roomsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Fetch rooms from the database
        refreshRoomList();

        // Handle Add Room Button Click
        Button addRoomButton = view.findViewById(R.id.addRoomButton);
        addRoomButton.setOnClickListener(v -> showAddRoomDialog());

        return view;
    }

    private void showAddRoomDialog() {
        AddRoomDialog dialog = new AddRoomDialog();
        dialog.setOnRoomAddedListener(this::refreshRoomList); // Refresh the list after adding a room
        dialog.show(getParentFragmentManager(), "AddRoomDialog");
    }

    private void refreshRoomList() {
        // Fetch rooms from the database
        List<Room> roomList = databaseHelper.getAllRooms();

        // Update the adapter
        if (roomAdapter == null) {
            roomAdapter = new RoomAdapter(roomList, getContext());
            roomsRecyclerView.setAdapter(roomAdapter);
        } else {
            roomAdapter.updateList(roomList);
        }
    }
}