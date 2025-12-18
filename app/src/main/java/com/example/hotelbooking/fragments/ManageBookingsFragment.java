package com.example.hotelbooking.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hotelbooking.R;
import com.example.hotelbooking.adapters.BookingAdapter;
import com.example.hotelbooking.database.DatabaseHelper;
import com.example.hotelbooking.database.models.Booking;
import java.util.List;

public class ManageBookingsFragment extends Fragment {

    private RecyclerView bookingsRecyclerView;
    private BookingAdapter bookingAdapter;
    private DatabaseHelper databaseHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_manage_bookings, container, false);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(getContext());

        // Initialize RecyclerView
        bookingsRecyclerView = view.findViewById(R.id.bookingRecyclerView);
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Fetch bookings from the database
        List<Booking> bookings = databaseHelper.getBookingHistory();

        // Set Adapter
        bookingAdapter = new BookingAdapter(bookings);
        bookingsRecyclerView.setAdapter(bookingAdapter);

        return view;
    }
}