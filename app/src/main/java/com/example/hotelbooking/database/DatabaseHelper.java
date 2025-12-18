package com.example.hotelbooking.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.hotelbooking.database.models.Booking;
import com.example.hotelbooking.database.models.Room;
import com.example.hotelbooking.database.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HotelBooking.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_ROOMS = "rooms";
    private static final String TABLE_BOOKINGS = "bookings";

    // Common Column Names
    private static final String COLUMN_ID = "id";

    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_IS_ADMIN = "is_admin";

    // Rooms Table Columns
    private static final String COLUMN_ROOM_TYPE = "room_type";
    private static final String COLUMN_ROOM_NUMBER = "room_number";
    private static final String COLUMN_PRICE_PER_NIGHT = "price_per_night";
    private static final String COLUMN_MAX_GUESTS = "max_guests";
    private static final String COLUMN_STATUS = "status";

    // Bookings Table Columns
    private static final String COLUMN_CUSTOMER_ID = "user_id";
    private static final String COLUMN_ROOM_ID = "room_id";
    private static final String COLUMN_CHECK_IN_DATE = "check_in_date";
    private static final String COLUMN_CHECK_OUT_DATE = "check_out_date";
    private static final String COLUMN_TOTAL_PRICE = "total_price";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_IS_ADMIN + " INTEGER DEFAULT 0"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_ROOMS_TABLE = "CREATE TABLE " + TABLE_ROOMS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ROOM_TYPE + " TEXT,"
                + COLUMN_ROOM_NUMBER + " TEXT,"
                + COLUMN_PRICE_PER_NIGHT + " REAL,"
                + COLUMN_MAX_GUESTS + " INTEGER,"
                + COLUMN_STATUS + " TEXT"
                + ")";
        db.execSQL(CREATE_ROOMS_TABLE);

        String CREATE_BOOKINGS_TABLE = "CREATE TABLE " + TABLE_BOOKINGS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CUSTOMER_ID + " INTEGER,"
                + COLUMN_ROOM_ID + " INTEGER,"
                + COLUMN_CHECK_IN_DATE + " TEXT,"
                + COLUMN_CHECK_OUT_DATE + " TEXT,"
                + COLUMN_TOTAL_PRICE + " REAL,"
                + COLUMN_STATUS + " TEXT"
                + ")";
        db.execSQL(CREATE_BOOKINGS_TABLE);

        // Insert default admin user
        ContentValues adminValues = new ContentValues();
        adminValues.put(COLUMN_USERNAME, "admin");
        adminValues.put(COLUMN_PASSWORD, "admin");
        adminValues.put(COLUMN_IS_ADMIN, 1);
        db.insert(TABLE_USERS, null, adminValues);

        // Insert some sample rooms
        insertSampleRooms(db);
    }

    private void insertSampleRooms(SQLiteDatabase db) {
        String[] roomTypes = {"Standard", "Deluxe", "Suite"};
        double[] prices = {100.0, 200.0, 300.0};

        for (int i = 1; i <= 6; i++) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_ROOM_NUMBER, "Room " + i);
            values.put(COLUMN_ROOM_TYPE, roomTypes[i % 3]);
            values.put(COLUMN_PRICE_PER_NIGHT, prices[i % 3]);
            values.put(COLUMN_STATUS, "available");
            db.insert(TABLE_ROOMS, null, values);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        onCreate(db);
    }

    // Add a new customer
    public long addUser(String name, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, name);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_IS_ADMIN, 0);
        long result = db.insert(TABLE_USERS, null, values);
        db.close();

        return result;
    }

    public User getUserByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID, COLUMN_USERNAME, COLUMN_PASSWORD};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        cursor.moveToFirst();
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)));
        cursor.close();
        return user;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID};
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public User loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?",
                new String[]{username, password}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            User user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_ADMIN)) == 1
            );
            cursor.close();
            return user;
        }
        return null;
    }

    public void printAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS, null);
        if (cursor.moveToFirst()) {
            do {
                Log.d("DatabaseHelper", "User: " + cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)) + ", Password: " + cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
    }

    public boolean isAdmin(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_IS_ADMIN};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        cursor.moveToFirst();
        int isAdmin = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_ADMIN));
        cursor.close();
        return isAdmin == 1;
    }

    // Add a new room
    public void addRoom(String roomType, String roomNumber, double pricePerNight, int maxGuests) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROOM_TYPE, roomType);
        values.put(COLUMN_ROOM_NUMBER, roomNumber);
        values.put(COLUMN_PRICE_PER_NIGHT, pricePerNight);
        values.put(COLUMN_MAX_GUESTS, maxGuests);
        values.put(COLUMN_STATUS, "available");
        db.insert(TABLE_ROOMS, null, values);
        db.close();
    }

    // Fetch all available rooms based on dates and number of guests
    public List<Room> getAvailableRooms(String checkInDate, String checkOutDate, int guests) {
        List<Room> roomList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to find rooms that are not booked for the given dates
        String query = "SELECT * FROM " + TABLE_ROOMS + " WHERE " + COLUMN_MAX_GUESTS + " >= " + guests + " AND " + COLUMN_ID + " NOT IN (" + "SELECT " + COLUMN_ROOM_ID + " FROM " + TABLE_BOOKINGS + " WHERE (" + COLUMN_CHECK_IN_DATE + " <= ? AND " + COLUMN_CHECK_OUT_DATE + " >= ?)" + " OR (" + COLUMN_CHECK_IN_DATE + " BETWEEN ? AND ?)" + " OR (" + COLUMN_CHECK_OUT_DATE + " BETWEEN ? AND ?))";

        String[] selectionArgs = {checkOutDate, checkInDate, checkInDate, checkOutDate, checkInDate, checkOutDate};

        Cursor cursor = db.rawQuery(query, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                Room room = new Room();
                room.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                room.setRoomType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE)));
                room.setRoomNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER)));
                room.setPricePerNight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE_PER_NIGHT)));
                room.setMaxGuests(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MAX_GUESTS)));
                roomList.add(room);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return roomList;
    }

    // Add a new booking
    public void addBooking(int customerId, int roomId, String checkInDate, String checkOutDate, double totalPrice, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CUSTOMER_ID, customerId);
        values.put(COLUMN_ROOM_ID, roomId);
        values.put(COLUMN_CHECK_IN_DATE, checkInDate);
        values.put(COLUMN_CHECK_OUT_DATE, checkOutDate);
        values.put(COLUMN_TOTAL_PRICE, totalPrice);
        values.put(COLUMN_STATUS, status);
        db.insert(TABLE_BOOKINGS, null, values);
        db.close();
    }

    // Fetch booking history for a customer
    public List<Booking> getBookingHistory() {
        List<Booking> bookingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_BOOKINGS;
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Booking booking = new Booking();
                booking.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                booking.setCustomerId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CUSTOMER_ID)));
                booking.setRoomId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ROOM_ID)));
                booking.setCheckInDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHECK_IN_DATE)));
                booking.setCheckOutDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHECK_OUT_DATE)));
                booking.setTotalPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_PRICE)));
                booking.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                bookingList.add(booking);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return bookingList;
    }

    // Fetch all rooms from the database
    public List<Room> getAllRooms() {
        List<Room> roomList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to fetch all rooms
        String query = "SELECT * FROM " + TABLE_ROOMS;
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Room room = new Room();
                room.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                room.setRoomType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE)));
                room.setRoomNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER)));
                room.setPricePerNight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE_PER_NIGHT)));
                room.setMaxGuests(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MAX_GUESTS)));
                roomList.add(room);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return roomList;
    }

    public Room getRoomById(int roomId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ROOMS, null, COLUMN_ID + " = ?", new String[]{String.valueOf(roomId)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Room room = new Room();
            room.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            room.setRoomType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE)));
            room.setRoomNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER)));
            room.setPricePerNight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE_PER_NIGHT)));
            room.setMaxGuests(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MAX_GUESTS)));
            room.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
            cursor.close();
            return room;
        }
        return null;
    }

    public void updateRoomStatus(int roomId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);

        db.update(TABLE_ROOMS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(roomId)});
        db.close();
    }

    public List<Room> getAllAvailableRooms() {
        List<Room> roomList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to fetch only available rooms
        String query = "SELECT * FROM " + TABLE_ROOMS + " WHERE " + COLUMN_STATUS + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{"available"});

        if (cursor.moveToFirst()) {
            do {
                Room room = new Room();
                room.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                room.setRoomType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE)));
                room.setRoomNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER)));
                room.setPricePerNight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE_PER_NIGHT)));
                room.setMaxGuests(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MAX_GUESTS)));
                roomList.add(room);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return roomList;
    }
}