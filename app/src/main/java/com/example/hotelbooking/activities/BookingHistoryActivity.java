package com.example.hotelbooking.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotelbooking.R;
import com.example.hotelbooking.adapters.BookingAdapter;
import com.example.hotelbooking.database.DatabaseHelper;
import com.example.hotelbooking.database.models.Booking;

import java.util.List;

public class BookingHistoryActivity extends AppCompatActivity {

    private RecyclerView bookingsRecyclerView;
    private BookingAdapter bookingAdapter;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_history);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Initialize RecyclerView
        bookingsRecyclerView = findViewById(R.id.bookingHistoryRecyclerView);
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch bookings from the database
        List<Booking> bookings = databaseHelper.getBookingHistory();

        // Set Adapter
        bookingAdapter = new BookingAdapter(bookings);
        bookingsRecyclerView.setAdapter(bookingAdapter);
    }
}