package com.example.hotelbooking.dialogs;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.hotelbooking.R;
import com.example.hotelbooking.database.DatabaseHelper;
import com.example.hotelbooking.database.models.Room;

public class AddRoomDialog extends DialogFragment {

    private DatabaseHelper databaseHelper;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(getContext());

        // Inflate the dialog layout
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_room, null);

        // Initialize views
        EditText roomTypeEditText = view.findViewById(R.id.roomTypeEditText);
        EditText roomNumberEditText = view.findViewById(R.id.roomNumberEditText);
        EditText pricePerNightEditText = view.findViewById(R.id.pricePerNightEditText);
        EditText maxGuestsEditText = view.findViewById(R.id.maxGuestsEditText);
        Button addButton = view.findViewById(R.id.addButton);

        // Handle Add Button Click
        addButton.setOnClickListener(v -> {
            // Get input values
            String roomType = roomTypeEditText.getText().toString().trim();
            String roomNumber = roomNumberEditText.getText().toString().trim();
            String pricePerNightStr = pricePerNightEditText.getText().toString().trim();
            String maxGuestsStr = maxGuestsEditText.getText().toString().trim();

            // Validate inputs
            if (roomType.isEmpty() || roomNumber.isEmpty() || pricePerNightStr.isEmpty() || maxGuestsStr.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double pricePerNight = Double.parseDouble(pricePerNightStr);
            int maxGuests = Integer.parseInt(maxGuestsStr);

            // Add the room to the database
            databaseHelper.addRoom(roomType, roomNumber, pricePerNight, maxGuests);

            // Notify the listener (if any) that a room was added
            if (listener != null) {
                listener.onRoomAdded();
            }

            // Dismiss the dialog
            dismiss();
        });

        // Build the dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(view);
        return builder.create();
    }

    // Listener for room addition
    private OnRoomAddedListener listener;

    public interface OnRoomAddedListener {
        void onRoomAdded();
    }

    public void setOnRoomAddedListener(OnRoomAddedListener listener) {
        this.listener = listener;
    }
}