package com.example.hotelbooking.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.hotelbooking.R;
import com.example.hotelbooking.database.DatabaseHelper;
import com.example.hotelbooking.database.models.Room;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class BookingActivity extends AppCompatActivity {
    private TextView roomDetails, totalCostValue;
    private Button startDateButton, endDateButton, confirmBookingButton;
    private Room room;
    private DatabaseHelper databaseHelper;
    private Calendar startDateCalendar = Calendar.getInstance();
    private Calendar endDateCalendar = Calendar.getInstance();
    private static final int MAX_BOOKING_DAYS = 30;
    private static final int MIN_BOOKING_DAYS = 1;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);
        initializeViews();
        setupRoom();
        setupDatePickers();
    }

    private void initializeViews() {
        roomDetails = findViewById(R.id.roomDetails);
        startDateButton = findViewById(R.id.startDateButton);
        endDateButton = findViewById(R.id.endDateButton);
        totalCostValue = findViewById(R.id.totalCostValue);
        confirmBookingButton = findViewById(R.id.confirmBookingButton);
        databaseHelper = new DatabaseHelper(this);
    }

    private void setupRoom() {
        int roomId = getIntent().getIntExtra("roomId", -1);
        if (roomId == -1) {
            showError("Invalid room selected");
            return;
        }

        room = databaseHelper.getRoomById(roomId);
        if (room == null) {
            showError("Room not found");
            return;
        }

        if (!isRoomAvailable(room.getId())) {
            showError("Room is not available for booking");
            return;
        }

        displayRoomDetails();
    }

    private void setupDatePickers() {
        startDateButton.setOnClickListener(v -> showDatePicker(startDateCalendar, true));
        endDateButton.setOnClickListener(v -> showDatePicker(endDateCalendar, false));
        confirmBookingButton.setOnClickListener(v -> validateAndConfirmBooking());

        // Set initial end date to tomorrow
        endDateCalendar.add(Calendar.DAY_OF_MONTH, 1);
        updateDateButtonText(startDateCalendar, true);
        updateDateButtonText(endDateCalendar, false);
    }

    private void showDatePicker(Calendar calendar, boolean isStartDate) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);

                    if (isStartDate) {
                        // Ensure end date is at least one day after start date
                        Calendar minEndDate = (Calendar) calendar.clone();
                        minEndDate.add(Calendar.DAY_OF_MONTH, 1);
                        endDateCalendar.setTime(minEndDate.getTime());
                        updateDateButtonText(endDateCalendar, false);
                    }

                    updateDateButtonText(calendar, isStartDate);
                    validateDateRange();
                    calculateTotalCost();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Set date constraints
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.MONTH, 6); // Allow booking up to 6 months in advance

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());

        if (!isStartDate) {
            // For end date, minimum is day after start date
            Calendar minDate = (Calendar) startDateCalendar.clone();
            minDate.add(Calendar.DAY_OF_MONTH, 1);
            datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        }

        datePickerDialog.show();
    }

    private boolean isRoomAvailable(int roomId) {
        Room room = databaseHelper.getRoomById(roomId);

        if (room == null) {
            return false;
        }

        return room.getStatus().equals("available");
    }

    private void validateDateRange() {
        long diffInMillies = endDateCalendar.getTimeInMillis() - startDateCalendar.getTimeInMillis();
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillies);

        if (diffInDays > MAX_BOOKING_DAYS) {
            showError("Maximum booking duration is " + MAX_BOOKING_DAYS + " days");
            endDateCalendar = (Calendar) startDateCalendar.clone();
            endDateCalendar.add(Calendar.DAY_OF_MONTH, MAX_BOOKING_DAYS);
            updateDateButtonText(endDateCalendar, false);
        }
    }

    private void validateAndConfirmBooking() {
        if (!isRoomAvailable(room.getId())) {
            showError("Selected dates are no longer available");
            return;
        }

        try {
            String startDateStr = dateFormat.format(startDateCalendar.getTime());
            String endDateStr = dateFormat.format(endDateCalendar.getTime());
            Date startDate = dateFormat.parse(startDateStr);
            Date endDate = dateFormat.parse(endDateStr);

            if (startDate == null || endDate == null) {
                showError("Invalid date format");
                return;
            }

            long diffInMillies = endDate.getTime() - startDate.getTime();
            long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillies);

            if (diffInDays < MIN_BOOKING_DAYS || diffInDays > MAX_BOOKING_DAYS) {
                showError("Booking duration must be between " + MIN_BOOKING_DAYS + " and " + MAX_BOOKING_DAYS + " days");
                return;
            }

            double totalCost = diffInDays * room.getPricePerNight();
            databaseHelper.addBooking(1, room.getId(), startDateStr, endDateStr, totalCost, "Confirmed");
            databaseHelper.updateRoomStatus(room.getId(), "booked");

            Toast.makeText(this, "Booking confirmed successfully!", Toast.LENGTH_SHORT).show();
            finish();

        } catch (ParseException e) {
            showError("Error processing dates");
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        if (message.contains("Invalid room") || message.contains("Room not found") ||
                message.contains("not available")) {
            finish();
        }
    }

    private void displayRoomDetails() {
        String details = String.format("Room Type: %s\nRoom #%s\nPrice per night: $%.2f",
                room.getRoomType(), room.getRoomNumber(), room.getPricePerNight());
        roomDetails.setText(details);
    }

    private void updateDateButtonText(Calendar calendar, boolean isStartDate) {
        String dateStr = dateFormat.format(calendar.getTime());
        if (isStartDate) {
            startDateButton.setText(dateStr);
        } else {
            endDateButton.setText(dateStr);
        }
    }

    private void calculateTotalCost() {
        long diffInMillies = endDateCalendar.getTimeInMillis() - startDateCalendar.getTimeInMillis();
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillies);

        if (diffInDays < 0) {
            totalCostValue.setText("Invalid date range");
            return;
        }

        double totalCost = diffInDays * room.getPricePerNight();
        totalCostValue.setText(String.format(Locale.getDefault(), "$%.2f", totalCost));
    }
}