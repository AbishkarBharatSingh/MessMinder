package com.jignesh.messminder;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Build;
import android.util.Log;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String TAG = "DBHelper";
    private static final String DATABASE_NAME = "UserDB";
    private static final int DATABASE_VERSION = 9;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_REGISTER = "register";
    private static final String COLUMN_STATUS = "status";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_PAYMENT_DATE = "payment_date";
    private static final String COLUMN_GENDER = "gender";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + "("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_USERNAME + " TEXT,"
                    + COLUMN_EMAIL + " TEXT UNIQUE,"
                    + COLUMN_PASSWORD + " TEXT UNIQUE,"
                    + COLUMN_STATUS + " TEXT,"
                    + COLUMN_PHONE + " TEXT UNIQUE,"
                    + COLUMN_PAYMENT_DATE + " TEXT,"
                    + COLUMN_GENDER + " TEXT,"
                    + COLUMN_REGISTER + " TEXT"
                    + ")";

    // Settings table
    private static final String TABLE_SETTINGS = "settings";
    private static final String COLUMN_SETTINGS_ID = "id";
    private static final String COLUMN_SETTINGS_KEY = "day";
    private static final String COLUMN_SETTINGS_VALUE = "value";

    private static final String CREATE_TABLE_SETTINGS =
            "CREATE TABLE " + TABLE_SETTINGS + "("
                    + COLUMN_SETTINGS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_SETTINGS_KEY + " TEXT,"
                    + COLUMN_SETTINGS_VALUE + " TEXT"
                    + ")";

    // Payments table
    private static final String TABLE_PAYMENTS = "payments";
    private static final String COLUMN_PAYMENT_ID = "id";
    private static final String COLUMN_PAYMENT_EMAIL = "email";
    private static final String COLUMN_PAYMENT_MONTH = "month";
    private static final String COLUMN_PAYMENT_AMOUNT = "amount";
    private static final String COLUMN_PAYMENT_DATE2 = "payment_date";
    private static final String COLUMN_PAYMENT_STATUS = "status";

    private static final String CREATE_TABLE_PAYMENTS =
            "CREATE TABLE " + TABLE_PAYMENTS + "("
                    + COLUMN_PAYMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_PAYMENT_EMAIL + " TEXT,"
                    + COLUMN_PAYMENT_MONTH + " TEXT,"
                    + COLUMN_PAYMENT_AMOUNT + " TEXT,"
                    + COLUMN_PAYMENT_DATE2 + " TEXT,"
                    + COLUMN_PAYMENT_STATUS + " TEXT"
                    + ")";

    // User Additional Details table
    private static final String TABLE_USER_ADDITIONAL_DETAILS = "user_additional_details";
    private static final String COLUMN_DETAIL_ID = "id";
    private static final String COLUMN_USER_EMAIL = "user_email";
    private static final String COLUMN_EMERGENCY_CONTACT = "emergency_contact";
    private static final String COLUMN_EMERGENCY_NAME = "emergency_name";
    private static final String COLUMN_ADDRESS = "address";
    private static final String COLUMN_WORKPLACE_NAME = "workplace_name";
    private static final String COLUMN_WORKPLACE_LOCATION = "workplace_location";
    private static final String COLUMN_REFERENCE_NAME = "reference_name";
    private static final String COLUMN_REFERENCE_NUMBER = "reference_number";
    private static final String COLUMN_SHARING_TYPE = "sharing_type";
    private static final String COLUMN_AADHAR = "aadhar";

    private static final String CREATE_TABLE_USER_ADDITIONAL_DETAILS =
            "CREATE TABLE " + TABLE_USER_ADDITIONAL_DETAILS + "("
                    + COLUMN_DETAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                    + COLUMN_EMERGENCY_CONTACT + " TEXT,"
                    + COLUMN_EMERGENCY_NAME + " TEXT,"
                    + COLUMN_ADDRESS + " TEXT,"
                    + COLUMN_WORKPLACE_NAME + " TEXT,"
                    + COLUMN_WORKPLACE_LOCATION + " TEXT,"
                    + COLUMN_REFERENCE_NAME + " TEXT,"
                    + COLUMN_REFERENCE_NUMBER + " TEXT,"
                    + COLUMN_SHARING_TYPE + " TEXT,"
                    + COLUMN_AADHAR + " TEXT UNIQUE,"
                    + "FOREIGN KEY(" + COLUMN_USER_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_EMAIL + ")"
                    + ")";

    // Bookings table
    private static final String TABLE_BOOKINGS = "bookings";
    private static final String COLUMN_BOOKING_ID = "booking_id";
    private static final String COLUMN_BOOKING_USER_ID = "user_id";
    private static final String COLUMN_BOOKING_FLOOR = "allocated_floor";
    private static final String COLUMN_BOOKING_ROOM = "allocated_room";
    private static final String COLUMN_BOOKING_SHARING = "sharing_type";
    private static final String COLUMN_BOOKING_STATUS = "booking_status";
    private static final String COLUMN_BOOKING_DATE = "booking_date";
    private static final String COLUMN_CHECK_IN_TIME = "check_in_time";
    private static final String COLUMN_CHECK_OUT_TIME = "check_out_time";

    private static final String CREATE_TABLE_BOOKINGS =
            "CREATE TABLE " + TABLE_BOOKINGS + "("
                    + COLUMN_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_BOOKING_USER_ID + " TEXT,"
                    + COLUMN_BOOKING_FLOOR + " TEXT,"
                    + COLUMN_BOOKING_ROOM + " TEXT,"
                    + COLUMN_BOOKING_SHARING + " TEXT,"
                    + COLUMN_BOOKING_STATUS + " TEXT DEFAULT 'pending',"
                    + COLUMN_BOOKING_DATE + " TEXT,"
                    + COLUMN_CHECK_IN_TIME + " TEXT,"
                    + COLUMN_CHECK_OUT_TIME + " TEXT"
                    + ")";

    // Room Availability table
    private static final String TABLE_ROOM_AVAILABILITY = "room_availability";
    private static final String COLUMN_AVAILABILITY_ID = "id";
    private static final String COLUMN_AVAILABILITY_FLOOR = "floor";
    private static final String COLUMN_AVAILABILITY_SHARING_TYPE = "sharing_type";
    private static final String COLUMN_AVAILABLE_ROOMS = "available_rooms";
    private static final String COLUMN_TOTAL_ROOMS = "total_rooms";

    private static final String CREATE_TABLE_ROOM_AVAILABILITY =
            "CREATE TABLE " + TABLE_ROOM_AVAILABILITY + "("
                    + COLUMN_AVAILABILITY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_AVAILABILITY_FLOOR + " TEXT,"
                    + COLUMN_AVAILABILITY_SHARING_TYPE + " TEXT,"
                    + COLUMN_AVAILABLE_ROOMS + " INTEGER DEFAULT 0,"
                    + COLUMN_TOTAL_ROOMS + " INTEGER DEFAULT 0,"
                    + "UNIQUE(" + COLUMN_AVAILABILITY_FLOOR + ", " + COLUMN_AVAILABILITY_SHARING_TYPE + ")"
                    + ")";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_SETTINGS);
        db.execSQL(CREATE_TABLE_PAYMENTS);
        db.execSQL(CREATE_TABLE_USER_ADDITIONAL_DETAILS);
        db.execSQL(CREATE_TABLE_BOOKINGS);
        db.execSQL(CREATE_TABLE_ROOM_AVAILABILITY);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            db.execSQL(CREATE_TABLE_USER_ADDITIONAL_DETAILS);
        }
        if (oldVersion < 5) {
            db.execSQL(CREATE_TABLE_BOOKINGS);
        }
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " RENAME TO " + TABLE_USERS + "_temp");
            db.execSQL(CREATE_TABLE_USERS);
            db.execSQL("INSERT INTO " + TABLE_USERS + " (" + COLUMN_ID + ", " + COLUMN_USERNAME + ", "
                    + COLUMN_EMAIL + ", " + COLUMN_PASSWORD + ", " + COLUMN_STATUS
                    + ", " + COLUMN_PHONE + ", " + COLUMN_PAYMENT_DATE + ", " + COLUMN_GENDER + ", "
                    + COLUMN_REGISTER + ") SELECT " + COLUMN_ID + ", " + COLUMN_USERNAME + ", "
                    + COLUMN_EMAIL + ", " + COLUMN_PASSWORD + ", " + COLUMN_STATUS
                    + ", " + COLUMN_PHONE + ", " + COLUMN_PAYMENT_DATE + ", " + COLUMN_GENDER + ", "
                    + COLUMN_REGISTER + " FROM " + TABLE_USERS + "_temp");
            db.execSQL("DROP TABLE " + TABLE_USERS + "_temp");
        }
        if (oldVersion < 7) {
            db.execSQL(CREATE_TABLE_ROOM_AVAILABILITY);
        }
        if (oldVersion < 8) {
            db.execSQL("DELETE FROM " + TABLE_ROOM_AVAILABILITY);
        }
        if (oldVersion < 9) {
            // Add Aadhar column to user_additional_details table
            db.execSQL("ALTER TABLE " + TABLE_USER_ADDITIONAL_DETAILS + " ADD COLUMN " + COLUMN_AADHAR + " TEXT");
        }
    }

    // ========== ADDED METHOD: updateRoomAvailability ==========
    public boolean updateRoomAvailability(String floor, String sharingType, int change) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            return updateRoomAvailabilityInternal(db, floor, sharingType, change);
        } catch (Exception e) {
            Log.e(TAG, "Error in updateRoomAvailability: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // ========== NEW METHOD: Get User Room Allocation for Checked-out Users ==========
    public String[] getUserRoomAllocationForCheckedOut(String userId) {
        Log.d(TAG, "=== GET USER ROOM ALLOCATION FOR CHECKED-OUT ===");
        Log.d(TAG, "Querying for Checked-out User ID: " + userId);

        SQLiteDatabase db = this.getReadableDatabase();
        String[] allocation = new String[3];

        // Query to get the last allocated room for checked-out users
        String query = "SELECT " + COLUMN_BOOKING_FLOOR + ", " + COLUMN_BOOKING_ROOM +
                ", " + COLUMN_BOOKING_SHARING + " FROM " + TABLE_BOOKINGS +
                " WHERE " + COLUMN_BOOKING_USER_ID + " = ? " +
                " AND " + COLUMN_BOOKING_STATUS + " = 'checked_out' " +
                " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";

        Cursor cursor = db.rawQuery(query, new String[]{userId});

        if (cursor.moveToFirst()) {
            allocation[0] = cursor.getString(0);
            allocation[1] = cursor.getString(1);
            allocation[2] = cursor.getString(2);
            Log.d(TAG, "✓ Checked-out allocation found - Floor: " + allocation[0] + ", Room: " + allocation[1] + ", Sharing: " + allocation[2]);
        } else {
            allocation[0] = "Not Allocated";
            allocation[1] = "Not Allocated";
            allocation[2] = "Not Allocated";
            Log.d(TAG, "✗ No checked-out allocation found for user");
        }

        cursor.close();
        db.close();
        return allocation;
    }

    // ========== UPDATED METHOD: Get User Room Allocation ==========
    public String[] getUserRoomAllocation(String userId) {
        Log.d(TAG, "=== GET USER ROOM ALLOCATION ===");
        Log.d(TAG, "Querying for User ID: " + userId);

        SQLiteDatabase db = this.getReadableDatabase();
        String[] allocation = new String[3];

        // First try to get current checked-in allocation
        String query = "SELECT " + COLUMN_BOOKING_FLOOR + ", " + COLUMN_BOOKING_ROOM +
                ", " + COLUMN_BOOKING_SHARING + " FROM " + TABLE_BOOKINGS +
                " WHERE " + COLUMN_BOOKING_USER_ID + " = ? " +
                " AND " + COLUMN_BOOKING_STATUS + " = 'checked_in' " +
                " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";

        Cursor cursor = db.rawQuery(query, new String[]{userId});

        if (cursor.moveToFirst()) {
            allocation[0] = cursor.getString(0);
            allocation[1] = cursor.getString(1);
            allocation[2] = cursor.getString(2);
            Log.d(TAG, "✓ Checked-in allocation found - Floor: " + allocation[0] + ", Room: " + allocation[1] + ", Sharing: " + allocation[2]);
        } else {
            // If no checked-in allocation, try to get the last checked-out allocation
            cursor.close();
            String checkedOutQuery = "SELECT " + COLUMN_BOOKING_FLOOR + ", " + COLUMN_BOOKING_ROOM +
                    ", " + COLUMN_BOOKING_SHARING + " FROM " + TABLE_BOOKINGS +
                    " WHERE " + COLUMN_BOOKING_USER_ID + " = ? " +
                    " AND " + COLUMN_BOOKING_STATUS + " = 'checked_out' " +
                    " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";

            cursor = db.rawQuery(checkedOutQuery, new String[]{userId});

            if (cursor.moveToFirst()) {
                allocation[0] = cursor.getString(0);
                allocation[1] = cursor.getString(1);
                allocation[2] = cursor.getString(2);
                Log.d(TAG, "✓ Checked-out allocation found - Floor: " + allocation[0] + ", Room: " + allocation[1] + ", Sharing: " + allocation[2]);
            } else {
                allocation[0] = "Not Allocated";
                allocation[1] = "Not Allocated";
                allocation[2] = "Not Allocated";
                Log.d(TAG, "✗ No allocation found for user");
            }
        }

        cursor.close();
        db.close();
        return allocation;
    }

    // ========== NEW METHOD: Get Last Booking Details for User ==========
    public String[] getLastBookingDetails(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] bookingDetails = null;
        try {
            String query = "SELECT * FROM " + TABLE_BOOKINGS +
                    " WHERE " + COLUMN_BOOKING_USER_ID + " = ? " +
                    " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";
            Cursor cursor = db.rawQuery(query, new String[]{userId});
            if (cursor.moveToFirst()) {
                bookingDetails = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    bookingDetails[i] = cursor.getString(i);
                }
            }
            cursor.close();
        } catch (Exception e) {
            Log.e(TAG, "Error getting last booking details: " + e.getMessage());
        } finally {
            db.close();
        }
        return bookingDetails;
    }

    // ========== EXISTING METHODS (UNCHANGED) ==========

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        Log.d(TAG, "Email exists check for " + email + ": " + exists);
        return exists;
    }

    public boolean isPhoneExists(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_PHONE + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{phone});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        Log.d(TAG, "Phone exists check for " + phone + ": " + exists);
        return exists;
    }

    public boolean isPasswordExists(String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        Log.d(TAG, "Password exists check: " + exists);
        return exists;
    }

    public boolean isAadharExists(String aadhar) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USER_ADDITIONAL_DETAILS + " WHERE " + COLUMN_AADHAR + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{aadhar});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        Log.d(TAG, "Aadhar exists check for " + aadhar + ": " + exists);
        return exists;
    }

    public boolean isAadharExistsForOtherUser(String aadhar, String currentUserEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USER_ADDITIONAL_DETAILS +
                " WHERE " + COLUMN_AADHAR + " = ? AND " + COLUMN_USER_EMAIL + " != ?";
        Cursor cursor = db.rawQuery(query, new String[]{aadhar, currentUserEmail});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        Log.d(TAG, "Aadhar exists for other user check: " + exists);
        return exists;
    }

    public List<String[]> getPendingCheckInUsers() {
        List<String[]> usersList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT u." + COLUMN_ID + ", u." + COLUMN_USERNAME + ", u." + COLUMN_EMAIL +
                ", u." + COLUMN_PHONE + ", u." + COLUMN_PAYMENT_DATE + ", u." + COLUMN_GENDER +
                ", u." + COLUMN_REGISTER + " FROM " + TABLE_USERS + " u " +
                "WHERE u." + COLUMN_ID + " NOT IN (" +
                "    SELECT " + COLUMN_BOOKING_USER_ID +
                "    FROM " + TABLE_BOOKINGS +
                "    WHERE " + COLUMN_BOOKING_STATUS + " IN ('checked_in', 'checked_out')" +
                "    AND " + COLUMN_BOOKING_USER_ID + " IS NOT NULL" +
                ")";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                String[] user = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    user[i] = cursor.getString(i);
                }
                usersList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return usersList;
    }

    public boolean reallocateUserRoom(String userId, String oldFloor, String oldSharingType,
                                      String newFloor, String newRoom, String newSharingType) {
        Log.d(TAG, "=== REALLOCATE USER ROOM ===");
        Log.d(TAG, "User ID: " + userId);
        Log.d(TAG, "Old Floor: " + oldFloor + ", Old Sharing: " + oldSharingType);
        Log.d(TAG, "New Floor: " + newFloor + ", New Room: " + newRoom + ", New Sharing: " + newSharingType);

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Step 1: Free up the old room (increase availability)
            boolean oldRoomFreed = updateRoomAvailabilityInternal(db, oldFloor, oldSharingType, 1);
            if (!oldRoomFreed) {
                Log.e(TAG, "Failed to free old room");
                db.endTransaction();
                return false;
            }

            // Step 2: Check if new room is available
            int availableRooms = getAvailableRoomsInternal(db, newFloor, newSharingType);
            if (availableRooms <= 0) {
                Log.e(TAG, "No available rooms in new allocation");
                // Rollback old room freeing
                updateRoomAvailabilityInternal(db, oldFloor, oldSharingType, -1);
                db.endTransaction();
                return false;
            }

            // Step 3: Update the booking record with new allocation
            ContentValues values = new ContentValues();
            values.put(COLUMN_BOOKING_FLOOR, newFloor);
            values.put(COLUMN_BOOKING_ROOM, newRoom);
            values.put(COLUMN_BOOKING_SHARING, newSharingType);

            int result = db.update(TABLE_BOOKINGS, values,
                    COLUMN_BOOKING_USER_ID + " = ? AND " + COLUMN_BOOKING_STATUS + " = ?",
                    new String[]{userId, "checked_in"});

            if (result <= 0) {
                Log.e(TAG, "Failed to update booking record");
                // Rollback old room freeing
                updateRoomAvailabilityInternal(db, oldFloor, oldSharingType, -1);
                db.endTransaction();
                return false;
            }

            // Step 4: Occupy the new room (decrease availability)
            boolean newRoomOccupied = updateRoomAvailabilityInternal(db, newFloor, newSharingType, -1);
            if (!newRoomOccupied) {
                Log.e(TAG, "Failed to occupy new room");
                // Rollback everything
                updateRoomAvailabilityInternal(db, oldFloor, oldSharingType, -1);
                db.endTransaction();
                return false;
            }

            db.setTransactionSuccessful();
            Log.d(TAG, "✓ Room reallocation successful");
            return true;

        } catch (Exception e) {
            Log.e(TAG, "✗ Exception during reallocation: " + e.getMessage(), e);
            return false;
        } finally {
            db.endTransaction();
            // Don't close the database here - let the caller handle it
        }
    }

    private boolean updateRoomAvailabilityInternal(SQLiteDatabase db, String floor, String sharingType, int change) {
        try {
            Log.d(TAG, "Updating availability: " + floor + " " + sharingType + " " + change);
            Cursor cursor = db.query(TABLE_ROOM_AVAILABILITY,
                    new String[]{COLUMN_AVAILABLE_ROOMS, COLUMN_TOTAL_ROOMS},
                    COLUMN_AVAILABILITY_FLOOR + "=? AND " + COLUMN_AVAILABILITY_SHARING_TYPE + "=?",
                    new String[]{floor, sharingType}, null, null, null);

            int currentAvailable = 0;
            int totalRooms = 0;
            boolean recordExists = false;

            if (cursor.moveToFirst()) {
                currentAvailable = cursor.getInt(0);
                totalRooms = cursor.getInt(1);
                recordExists = true;
            }
            cursor.close();

            if (!recordExists) {
                Log.e(TAG, "No room availability record found for: " + floor + " " + sharingType);
                return false;
            } else {
                int newAvailable = currentAvailable + change;
                if (newAvailable < 0 || newAvailable > totalRooms) {
                    Log.e(TAG, "Invalid availability: " + newAvailable);
                    return false;
                }

                ContentValues values = new ContentValues();
                values.put(COLUMN_AVAILABLE_ROOMS, newAvailable);
                int result = db.update(TABLE_ROOM_AVAILABILITY, values,
                        COLUMN_AVAILABILITY_FLOOR + "=? AND " + COLUMN_AVAILABILITY_SHARING_TYPE + "=?",
                        new String[]{floor, sharingType});
                return result > 0;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating availability: " + e.getMessage());
            return false;
        }
    }

    private int getAvailableRoomsInternal(SQLiteDatabase db, String floor, String sharingType) {
        int availableRooms = 0;
        Cursor cursor = db.query(TABLE_ROOM_AVAILABILITY,
                new String[]{COLUMN_AVAILABLE_ROOMS},
                COLUMN_AVAILABILITY_FLOOR + "=? AND " + COLUMN_AVAILABILITY_SHARING_TYPE + "=?",
                new String[]{floor, sharingType}, null, null, null);
        if (cursor.moveToFirst()) {
            availableRooms = cursor.getInt(0);
        }
        cursor.close();
        return availableRooms;
    }

    public List<String[]> getAllUsersWithBookingStatus() {
        List<String[]> usersList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT u." + COLUMN_ID + ", u." + COLUMN_USERNAME + ", u." + COLUMN_EMAIL +
                ", u." + COLUMN_PHONE + ", u." + COLUMN_PAYMENT_DATE + ", u." + COLUMN_GENDER +
                ", u." + COLUMN_REGISTER + " FROM " + TABLE_USERS + " u " +
                "WHERE u." + COLUMN_ID + " NOT IN (" +
                "    SELECT " + COLUMN_BOOKING_USER_ID +
                "    FROM " + TABLE_BOOKINGS +
                "    WHERE " + COLUMN_BOOKING_STATUS + " = 'checked_out'" +
                "    AND " + COLUMN_BOOKING_USER_ID + " IS NOT NULL" +
                ")";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                String[] user = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    user[i] = cursor.getString(i);
                }
                usersList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return usersList;
    }

    public boolean createBasicBooking(String userId) {
        Log.d(TAG, "=== CREATE BASIC BOOKING ===");
        Log.d(TAG, "User ID: " + userId);

        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_BOOKING_USER_ID, userId);
            values.put(COLUMN_BOOKING_FLOOR, "Not Allocated");
            values.put(COLUMN_BOOKING_ROOM, "Not Allocated");
            values.put(COLUMN_BOOKING_SHARING, "Not Allocated");
            values.put(COLUMN_BOOKING_STATUS, "pending");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                values.put(COLUMN_BOOKING_DATE, String.valueOf(LocalDate.now()));
            } else {
                values.put(COLUMN_BOOKING_DATE, new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date()));
            }

            long result = db.insert(TABLE_BOOKINGS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e(TAG, "✗ Exception creating basic booking: " + e.getMessage(), e);
            return false;
        } finally {
            db.close();
        }
    }

    public boolean createBookingWithAllocation(String userId, String floor, String room, String sharingType) {
        Log.d(TAG, "=== CREATE BOOKING WITH ALLOCATION ===");
        Log.d(TAG, "User ID: " + userId);
        Log.d(TAG, "Floor: " + floor);
        Log.d(TAG, "Room: " + room);
        Log.d(TAG, "Sharing Type: " + sharingType);

        SQLiteDatabase db = this.getWritableDatabase();
        try {
            // Delete any existing booking for this user
            int deletedRows = db.delete(TABLE_BOOKINGS, COLUMN_BOOKING_USER_ID + " = ?", new String[]{userId});
            if (deletedRows > 0) {
                Log.d(TAG, "Deleted " + deletedRows + " existing booking(s) for user: " + userId);
            }

            ContentValues values = new ContentValues();
            values.put(COLUMN_BOOKING_USER_ID, userId);
            values.put(COLUMN_BOOKING_FLOOR, floor);
            values.put(COLUMN_BOOKING_ROOM, room);
            values.put(COLUMN_BOOKING_SHARING, sharingType);
            values.put(COLUMN_BOOKING_STATUS, "pending");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                values.put(COLUMN_BOOKING_DATE, String.valueOf(LocalDate.now()));
            } else {
                values.put(COLUMN_BOOKING_DATE, new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date()));
            }

            long result = db.insert(TABLE_BOOKINGS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e(TAG, "✗ Exception creating booking with allocation: " + e.getMessage(), e);
            return false;
        } finally {
            db.close();
        }
    }

    public boolean directCheckOutUser(String userId) {
        Log.d(TAG, "=== DIRECT CHECK OUT USER ===");
        Log.d(TAG, "User ID: " + userId);

        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_BOOKING_STATUS, "checked_out");

            String currentDateTime;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                currentDateTime = java.time.LocalDateTime.now().toString();
            } else {
                currentDateTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date());
            }
            values.put(COLUMN_CHECK_OUT_TIME, currentDateTime);

            int result = db.update(TABLE_BOOKINGS, values,
                    COLUMN_BOOKING_USER_ID + " = ? AND " + COLUMN_BOOKING_STATUS + " IN ('pending', 'checked_in')",
                    new String[]{userId});

            Log.d(TAG, "Direct checkout result: " + result + " rows updated");
            return result > 0;
        } catch (Exception e) {
            Log.e(TAG, "✗ Direct checkout error: " + e.getMessage(), e);
            return false;
        } finally {
            db.close();
        }
    }

    public String getLatestPaymentDate(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        String latestDate = null;

        String query = "SELECT " + COLUMN_PAYMENT_DATE2 + " FROM " + TABLE_PAYMENTS +
                " WHERE " + COLUMN_PAYMENT_EMAIL + " = ? AND " + COLUMN_PAYMENT_STATUS + " = '1' " +
                " ORDER BY " + COLUMN_PAYMENT_DATE2 + " DESC LIMIT 1";

        Cursor cursor = db.rawQuery(query, new String[]{userEmail});

        if (cursor.moveToFirst()) {
            latestDate = cursor.getString(0);
        }
        cursor.close();
        db.close();

        Log.d(TAG, "Latest payment date for " + userEmail + ": " + latestDate);
        return latestDate;
    }

    public boolean getMemberPaymentStatusForYearMonth(String memberId, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean isPaid = false;

        try {
            String email = null;
            Cursor userCursor = db.query(TABLE_USERS, new String[]{COLUMN_EMAIL},
                    COLUMN_ID + " = ?", new String[]{memberId}, null, null, null);
            if (userCursor.moveToFirst()) {
                email = userCursor.getString(0);
            }
            userCursor.close();

            if (email == null) {
                Log.e(TAG, "No email found for member ID: " + memberId);
                db.close();
                return false;
            }

            String[] monthNames = {
                    "January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"
            };
            String monthName = monthNames[month - 1];

            String query = "SELECT " + COLUMN_PAYMENT_STATUS + " FROM " + TABLE_PAYMENTS +
                    " WHERE " + COLUMN_PAYMENT_EMAIL + " = ? AND " + COLUMN_PAYMENT_MONTH + " = ? AND " +
                    "strftime('%Y', " + COLUMN_PAYMENT_DATE2 + ") = ?";

            Cursor cursor = db.rawQuery(query, new String[]{email, monthName, String.valueOf(year)});

            if (cursor.moveToFirst()) {
                String status = cursor.getString(0);
                isPaid = "1".equals(status);
            }
            cursor.close();

        } catch (Exception e) {
            Log.e(TAG, "Error getting payment status: " + e.getMessage(), e);
        } finally {
            db.close();
        }

        return isPaid;
    }

    public List<String[]> getUniqueUsers() {
        List<String[]> usersList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT u." + COLUMN_ID + ", u." + COLUMN_USERNAME + ", u." + COLUMN_EMAIL +
                ", u." + COLUMN_PHONE + ", u." + COLUMN_PAYMENT_DATE +
                ", u." + COLUMN_GENDER + ", u." + COLUMN_REGISTER +
                " FROM " + TABLE_USERS + " u " +
                " ORDER BY u." + COLUMN_USERNAME;

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String[] user = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    user[i] = cursor.getString(i);
                }
                usersList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        Log.d(TAG, "Retrieved " + usersList.size() + " unique users");
        return usersList;
    }

    public boolean isFloorConfigured() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ROOM_AVAILABILITY +
                " WHERE " + COLUMN_TOTAL_ROOMS + " > 0", null);
        boolean configured = false;
        if (cursor.moveToFirst()) {
            configured = cursor.getInt(0) > 0;
        }
        cursor.close();
        db.close();
        return configured;
    }

    public void clearRoomAvailability() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_ROOM_AVAILABILITY);
        db.close();
        Log.d(TAG, "Room availability data cleared");
    }

    public void insertUser(String username, String email, String password,
                           String phoneNumber, String gender) {

        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, username);
            values.put(COLUMN_EMAIL, email);
            values.put(COLUMN_PHONE, phoneNumber);
            values.put(COLUMN_PASSWORD, password);
            values.put(COLUMN_STATUS, "0");
            values.put(COLUMN_PAYMENT_DATE, "1111-11-11");
            values.put(COLUMN_GENDER, gender);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                values.put(COLUMN_REGISTER, String.valueOf(LocalDate.now()));
            } else {
                values.put(COLUMN_REGISTER, new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date()));
            }

            db.insert(TABLE_USERS, null, values);

            String[] months = {"January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"};

            for (String month : months) {
                ContentValues values2 = new ContentValues();
                values2.put(COLUMN_PAYMENT_EMAIL, email);
                values2.put(COLUMN_PAYMENT_MONTH, month);
                values2.put(COLUMN_PAYMENT_AMOUNT, "0");
                values2.put(COLUMN_PAYMENT_DATE2, "");
                values2.put(COLUMN_PAYMENT_STATUS, "0");
                db.insert(TABLE_PAYMENTS, null, values2);
            }
            db.close();
        } catch (Exception e) {
            Log.d("DB_ERROR", e.toString());
        }
    }

    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?",
                new String[]{email, password}, null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public String[] getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID, COLUMN_USERNAME, COLUMN_EMAIL,
                COLUMN_PHONE, COLUMN_PAYMENT_DATE, COLUMN_GENDER, COLUMN_REGISTER};
        String selection = COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);

        String[] userDetailsArray = null;
        if (cursor.moveToFirst()) {
            userDetailsArray = new String[cursor.getColumnCount()];
            for (int i = 0; i < cursor.getColumnCount(); i++) {
                userDetailsArray[i] = cursor.getString(i);
            }
        }
        cursor.close();
        db.close();
        return userDetailsArray;
    }

    public List<String[]> getAllUsers() {
        List<String[]> usersList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID, COLUMN_USERNAME, COLUMN_EMAIL,
                COLUMN_PHONE, COLUMN_PAYMENT_DATE, COLUMN_GENDER, COLUMN_REGISTER};
        Cursor cursor = db.query(TABLE_USERS, columns, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                String[] user = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    user[i] = cursor.getString(i);
                }
                usersList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return usersList;
    }

    public List<String[]> getNewRegisteredUsers() {
        List<String[]> usersList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT u." + COLUMN_ID + ", u." + COLUMN_USERNAME + ", u." + COLUMN_EMAIL +
                ", u." + COLUMN_PASSWORD + ", u." + COLUMN_STATUS + ", u." + COLUMN_PAYMENT_DATE +
                ", u." + COLUMN_GENDER + " FROM " + TABLE_USERS + " u " +
                "WHERE u." + COLUMN_ID + " NOT IN (" +
                "    SELECT " + COLUMN_BOOKING_USER_ID +
                "    FROM " + TABLE_BOOKINGS +
                "    WHERE " + COLUMN_BOOKING_STATUS + " IN ('checked_in', 'checked_out')" +
                "    AND " + COLUMN_BOOKING_USER_ID + " IS NOT NULL" +
                ")";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                String[] user = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    user[i] = cursor.getString(i);
                }
                usersList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return usersList;
    }

    public boolean hasActiveBooking(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_BOOKINGS +
                " WHERE " + COLUMN_BOOKING_USER_ID + " = ? " +
                " AND " + COLUMN_BOOKING_STATUS + " IN ('checked_in', 'checked_out')";
        Cursor cursor = db.rawQuery(query, new String[]{userId});
        boolean hasActive = false;
        if (cursor.moveToFirst()) {
            hasActive = cursor.getInt(0) > 0;
        }
        cursor.close();
        db.close();
        return hasActive;
    }

    public boolean resetUserToNewRegistration(String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_BOOKINGS, COLUMN_BOOKING_USER_ID + " = ?", new String[]{userId});
        db.close();
        return result > 0;
    }

    public boolean createBooking(String userId, String floor, String room, String sharingType) {
        Log.d(TAG, "=== CREATE BOOKING START ===");
        Log.d(TAG, "User ID: " + userId);
        Log.d(TAG, "Floor: " + floor);
        Log.d(TAG, "Room: " + room);
        Log.d(TAG, "Sharing Type: " + sharingType);

        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int deletedRows = db.delete(TABLE_BOOKINGS, COLUMN_BOOKING_USER_ID + " = ?", new String[]{userId});
            if (deletedRows > 0) {
                Log.d(TAG, "Deleted " + deletedRows + " existing booking(s) for user: " + userId);
            }

            ContentValues values = new ContentValues();
            values.put(COLUMN_BOOKING_USER_ID, userId);
            values.put(COLUMN_BOOKING_FLOOR, floor);
            values.put(COLUMN_BOOKING_ROOM, room);
            values.put(COLUMN_BOOKING_SHARING, sharingType);
            values.put(COLUMN_BOOKING_STATUS, "pending");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                values.put(COLUMN_BOOKING_DATE, String.valueOf(LocalDate.now()));
            } else {
                values.put(COLUMN_BOOKING_DATE, new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date()));
            }

            long result = db.insert(TABLE_BOOKINGS, null, values);
            if (result != -1) {
                Log.d(TAG, "✓ Booking created successfully with ID: " + result);

                String query = "SELECT * FROM " + TABLE_BOOKINGS + " WHERE " + COLUMN_BOOKING_ID + " = ?";
                Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(result)});
                if (cursor.moveToFirst()) {
                    Log.d(TAG, "✓ Booking verified in database");
                    Log.d(TAG, "  - Booking ID: " + cursor.getString(0));
                    Log.d(TAG, "  - User ID: " + cursor.getString(1));
                    Log.d(TAG, "  - Floor: " + cursor.getString(2));
                    Log.d(TAG, "  - Room: " + cursor.getString(3));
                    Log.d(TAG, "  - Sharing: " + cursor.getString(4));
                    Log.d(TAG, "  - Status: " + cursor.getString(5));
                }
                cursor.close();
                return true;
            } else {
                Log.e(TAG, "✗ Failed to insert booking - result: " + result);
            }
            return false;
        } catch (Exception e) {
            Log.e(TAG, "✗ Exception creating booking: " + e.getMessage(), e);
            return false;
        } finally {
            db.close();
            Log.d(TAG, "=== CREATE BOOKING END ===");
        }
    }

    public boolean checkInUser(String userId) {
        Log.d(TAG, "=== CHECK IN USER START ===");
        Log.d(TAG, "User ID: " + userId);

        android.database.Cursor verifyCursor = null;
        String floor = null;
        String sharingType = null;
        String currentDateTime = null;

        try {
            SQLiteDatabase db1 = this.getReadableDatabase();
            String verifyQuery = "SELECT * FROM " + TABLE_BOOKINGS +
                    " WHERE " + COLUMN_BOOKING_USER_ID + " = ?" +
                    " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";
            verifyCursor = db1.rawQuery(verifyQuery, new String[]{userId});

            if (!verifyCursor.moveToFirst()) {
                Log.e(TAG, "✗ No booking exists for user: " + userId);
                verifyCursor.close();
                db1.close();
                return false;
            }

            String currentStatus = verifyCursor.getString(5);
            floor = verifyCursor.getString(2);
            sharingType = verifyCursor.getString(4);

            verifyCursor.close();
            db1.close();

            Log.d(TAG, "Found booking - Status: " + currentStatus + ", Floor: " + floor + ", Sharing: " + sharingType);

            if ("checked_in".equals(currentStatus)) {
                Log.w(TAG, "User already checked in");
                return true;
            }

            int availableRooms = getAvailableRooms(floor, sharingType);
            Log.d(TAG, "Available rooms before check-in: " + availableRooms);

            if (availableRooms <= 0) {
                Log.e(TAG, "✗ No available rooms for " + sharingType + " on " + floor);
                return false;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                currentDateTime = java.time.LocalDateTime.now().toString();
            } else {
                currentDateTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date());
            }
            Log.d(TAG, "Check-in time: " + currentDateTime);

            SQLiteDatabase db2 = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_BOOKING_STATUS, "checked_in");
            values.put(COLUMN_CHECK_IN_TIME, currentDateTime);

            int result = db2.update(TABLE_BOOKINGS, values,
                    COLUMN_BOOKING_USER_ID + " = ?",
                    new String[]{userId});

            db2.close();

            Log.d(TAG, "Update result: " + result + " rows updated");

            if (result > 0) {
                Log.d(TAG, "✓ Booking status updated to checked_in");

                boolean updated = updateRoomAvailability(floor, sharingType, -1);
                if (updated) {
                    Log.d(TAG, "✓ Room availability updated successfully");
                    Log.d(TAG, "✓ Check-in completed for user: " + userId);
                    return true;
                } else {
                    Log.e(TAG, "✗ Failed to update room availability - rolling back");
                    SQLiteDatabase db3 = this.getWritableDatabase();
                    ContentValues rollback = new ContentValues();
                    rollback.put(COLUMN_BOOKING_STATUS, "pending");
                    rollback.putNull(COLUMN_CHECK_IN_TIME);
                    db3.update(TABLE_BOOKINGS, rollback, COLUMN_BOOKING_USER_ID + " = ?", new String[]{userId});
                    db3.close();
                    return false;
                }
            } else {
                Log.e(TAG, "✗ Failed to update booking status - 0 rows affected");
            }
            return false;
        } catch (Exception e) {
            Log.e(TAG, "✗ Exception during check-in: " + e.getMessage(), e);
            e.printStackTrace();
            return false;
        } finally {
            if (verifyCursor != null && !verifyCursor.isClosed()) {
                try {
                    verifyCursor.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing cursor: " + e.getMessage());
                }
            }
            Log.d(TAG, "=== CHECK IN USER END ===");
        }
    }

    public boolean checkOutUser(String userId) {
        Log.d(TAG, "=== CHECK OUT USER START ===");
        Log.d(TAG, "User ID: " + userId);

        android.database.Cursor cursor = null;
        String floor = null;
        String sharingType = null;

        try {
            SQLiteDatabase db1 = this.getReadableDatabase();
            String query = "SELECT * FROM " + TABLE_BOOKINGS +
                    " WHERE " + COLUMN_BOOKING_USER_ID + " = ?" +
                    " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";
            cursor = db1.rawQuery(query, new String[]{userId});

            if (!cursor.moveToFirst()) {
                Log.e(TAG, "✗ No booking details for user: " + userId);
                cursor.close();
                db1.close();
                return false;
            }

            floor = cursor.getString(2);
            sharingType = cursor.getString(4);

            cursor.close();
            db1.close();

            Log.d(TAG, "Found booking - Floor: " + floor + ", Sharing: " + sharingType);

            String currentDateTime;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                currentDateTime = java.time.LocalDateTime.now().toString();
            } else {
                currentDateTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date());
            }

            SQLiteDatabase db2 = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_BOOKING_STATUS, "checked_out");
            values.put(COLUMN_CHECK_OUT_TIME, currentDateTime);

            int result = db2.update(TABLE_BOOKINGS, values,
                    COLUMN_BOOKING_USER_ID + " = ? AND " + COLUMN_BOOKING_STATUS + " = ?",
                    new String[]{userId, "checked_in"});

            db2.close();

            Log.d(TAG, "Update result: " + result + " rows updated");

            if (result > 0) {
                Log.d(TAG, "✓ Booking status updated to checked_out");

                boolean updated = updateRoomAvailability(floor, sharingType, 1);
                if (updated) {
                    Log.d(TAG, "✓ Check-out successful: " + userId);
                    return true;
                } else {
                    Log.e(TAG, "✗ Failed to update room availability during checkout");
                }
            } else {
                Log.e(TAG, "✗ Failed to update booking status - user may not be checked in");
            }
            return false;
        } catch (Exception e) {
            Log.e(TAG, "✗ Check-out error: " + e.getMessage(), e);
            e.printStackTrace();
            return false;
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                try {
                    cursor.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing cursor: " + e.getMessage());
                }
            }
            Log.d(TAG, "=== CHECK OUT USER END ===");
        }
    }

    public List<String[]> getCheckedInUsers() {
        List<String[]> usersList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT u." + COLUMN_ID + ", u." + COLUMN_USERNAME + ", u." + COLUMN_EMAIL +
                ", b." + COLUMN_BOOKING_ROOM + ", b." + COLUMN_BOOKING_FLOOR + ", u." + COLUMN_PASSWORD +
                ", u." + COLUMN_STATUS + ", u." + COLUMN_PAYMENT_DATE + ", u." + COLUMN_GENDER +
                ", b." + COLUMN_BOOKING_SHARING + ", b." + COLUMN_CHECK_IN_TIME +
                " FROM " + TABLE_USERS + " u " +
                "INNER JOIN " + TABLE_BOOKINGS + " b ON u." + COLUMN_ID + " = b." + COLUMN_BOOKING_USER_ID +
                " WHERE b." + COLUMN_BOOKING_STATUS + " = 'checked_in'";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                String[] user = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    user[i] = cursor.getString(i);
                }
                usersList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return usersList;
    }

    public List<String[]> getCheckedOutUsers() {
        List<String[]> usersList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT u." + COLUMN_ID + ", u." + COLUMN_USERNAME + ", u." + COLUMN_EMAIL +
                ", b." + COLUMN_BOOKING_ROOM + ", b." + COLUMN_BOOKING_FLOOR + ", u." + COLUMN_PASSWORD +
                ", u." + COLUMN_STATUS + ", u." + COLUMN_PAYMENT_DATE + ", u." + COLUMN_GENDER +
                ", b." + COLUMN_BOOKING_SHARING + ", b." + COLUMN_CHECK_OUT_TIME +
                " FROM " + TABLE_USERS + " u " +
                "INNER JOIN " + TABLE_BOOKINGS + " b ON u." + COLUMN_ID + " = b." + COLUMN_BOOKING_USER_ID +
                " WHERE b." + COLUMN_BOOKING_STATUS + " = 'checked_out'";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                String[] user = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    user[i] = cursor.getString(i);
                }
                usersList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return usersList;
    }

    public String[] getBookingDetails(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] bookingDetails = null;
        try {
            String query = "SELECT * FROM " + TABLE_BOOKINGS +
                    " WHERE " + COLUMN_BOOKING_USER_ID + " = ? " +
                    " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";
            Cursor cursor = db.rawQuery(query, new String[]{userId});
            if (cursor.moveToFirst()) {
                bookingDetails = new String[cursor.getColumnCount()];
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    bookingDetails[i] = cursor.getString(i);
                }
            }
            cursor.close();
        } catch (Exception e) {
            Log.e(TAG, "Error getting booking details: " + e.getMessage());
        } finally {
            db.close();
        }
        return bookingDetails;
    }

    public String[] getRoomAllocationDetails(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] allocationDetails = null;
        try {
            String query = "SELECT " + COLUMN_BOOKING_FLOOR + ", " + COLUMN_BOOKING_ROOM +
                    ", " + COLUMN_BOOKING_SHARING + " FROM " + TABLE_BOOKINGS +
                    " WHERE " + COLUMN_BOOKING_USER_ID + " = ? " +
                    " AND " + COLUMN_BOOKING_STATUS + " IN ('pending', 'checked_in') " +
                    " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";
            Cursor cursor = db.rawQuery(query, new String[]{userId});
            if (cursor.moveToFirst()) {
                allocationDetails = new String[3];
                allocationDetails[0] = cursor.getString(0);
                allocationDetails[1] = cursor.getString(1);
                allocationDetails[2] = cursor.getString(2);
            }
            cursor.close();
        } catch (Exception e) {
            Log.e(TAG, "Error getting allocation details: " + e.getMessage());
        } finally {
            db.close();
        }
        return allocationDetails;
    }

    public boolean isUserCheckedOut(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean isCheckedOut = false;

        try {
            String query = "SELECT " + COLUMN_BOOKING_STATUS + " FROM " + TABLE_BOOKINGS +
                    " WHERE " + COLUMN_BOOKING_USER_ID + " = ? " +
                    " ORDER BY " + COLUMN_BOOKING_ID + " DESC LIMIT 1";

            Cursor cursor = db.rawQuery(query, new String[]{userId});

            if (cursor.moveToFirst()) {
                String status = cursor.getString(0);
                if ("checked_out".equals(status)) {
                    isCheckedOut = true;
                }
            }
            cursor.close();

        } catch (Exception e) {
            Log.e(TAG, "Error checking if user is checked out: " + e.getMessage(), e);
        } finally {
            db.close();
        }

        Log.d(TAG, "User " + userId + " checked out status: " + isCheckedOut);
        return isCheckedOut;
    }

    public int getAvailableRooms(String floor, String sharingType) {
        SQLiteDatabase db = this.getReadableDatabase();
        try {
            return getAvailableRoomsInternal(db, floor, sharingType);
        } catch (Exception e) {
            Log.e(TAG, "Error getting available rooms: " + e.getMessage());
            return 0;
        } finally {
            db.close();
        }
    }

    public List<String[]> getAllRoomAvailability() {
        List<String[]> availabilityList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_AVAILABILITY_FLOOR + ", " + COLUMN_AVAILABILITY_SHARING_TYPE +
                ", " + COLUMN_AVAILABLE_ROOMS + ", " + COLUMN_TOTAL_ROOMS +
                " FROM " + TABLE_ROOM_AVAILABILITY +
                " ORDER BY " + COLUMN_AVAILABILITY_FLOOR + ", " + COLUMN_AVAILABILITY_SHARING_TYPE;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                String[] availability = new String[4];
                availability[0] = cursor.getString(0);
                availability[1] = cursor.getString(1);
                availability[2] = cursor.getString(2);
                availability[3] = cursor.getString(3);
                availabilityList.add(availability);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return availabilityList;
    }

    public boolean setTotalRooms(String floor, String sharingType, int totalRooms) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TOTAL_ROOMS, totalRooms);
        values.put(COLUMN_AVAILABLE_ROOMS, totalRooms);

        int result = db.update(TABLE_ROOM_AVAILABILITY, values,
                COLUMN_AVAILABILITY_FLOOR + "=? AND " + COLUMN_AVAILABILITY_SHARING_TYPE + "=?",
                new String[]{floor, sharingType});

        if (result == 0) {
            values.put(COLUMN_AVAILABILITY_FLOOR, floor);
            values.put(COLUMN_AVAILABILITY_SHARING_TYPE, sharingType);
            long insertResult = db.insert(TABLE_ROOM_AVAILABILITY, null, values);
            db.close();
            return insertResult != -1;
        }
        db.close();
        return result > 0;
    }

    // Room number management methods
    public List<String> getRoomNumbersForFloorAndSharing(String floor, String sharingType) {
        List<String> roomNumbers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String query = "SELECT " + COLUMN_TOTAL_ROOMS +
                    " FROM " + TABLE_ROOM_AVAILABILITY +
                    " WHERE " + COLUMN_AVAILABILITY_FLOOR + "=? AND " +
                    COLUMN_AVAILABILITY_SHARING_TYPE + "=?";

            Cursor cursor = db.rawQuery(query, new String[]{floor, sharingType});

            if (cursor.moveToFirst()) {
                int totalRooms = cursor.getInt(0);
                int floorNumber = getFloorNumberFromName(floor);

                for (int i = 1; i <= totalRooms; i++) {
                    String roomNum = generateRoomNumber(floorNumber, i);
                    roomNumbers.add(roomNum);
                }
            }
            cursor.close();

        } catch (Exception e) {
            Log.e(TAG, "Error getting room numbers: " + e.getMessage());
        } finally {
            db.close();
        }

        return roomNumbers;
    }

    public List<String> getAvailableRoomNumbersForFloorAndSharing(String floor, String sharingType) {
        List<String> roomNumbers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String query = "SELECT " + COLUMN_AVAILABLE_ROOMS + ", " + COLUMN_TOTAL_ROOMS +
                    " FROM " + TABLE_ROOM_AVAILABILITY +
                    " WHERE " + COLUMN_AVAILABILITY_FLOOR + "=? AND " +
                    COLUMN_AVAILABILITY_SHARING_TYPE + "=?";

            Cursor cursor = db.rawQuery(query, new String[]{floor, sharingType});

            if (cursor.moveToFirst()) {
                int availableRooms = cursor.getInt(0);
                int floorNumber = getFloorNumberFromName(floor);

                for (int i = 1; i <= availableRooms; i++) {
                    String roomNum = generateRoomNumber(floorNumber, i);
                    roomNumbers.add(roomNum);
                }
            }
            cursor.close();

        } catch (Exception e) {
            Log.e(TAG, "Error getting available room numbers: " + e.getMessage());
        } finally {
            db.close();
        }

        return roomNumbers;
    }

    public List<String> getOccupiedRoomNumbersForFloorAndSharing(String floor, String sharingType) {
        List<String> roomNumbers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String query = "SELECT " + COLUMN_AVAILABLE_ROOMS + ", " + COLUMN_TOTAL_ROOMS +
                    " FROM " + TABLE_ROOM_AVAILABILITY +
                    " WHERE " + COLUMN_AVAILABILITY_FLOOR + "=? AND " +
                    COLUMN_AVAILABILITY_SHARING_TYPE + "=?";

            Cursor cursor = db.rawQuery(query, new String[]{floor, sharingType});

            if (cursor.moveToFirst()) {
                int availableRooms = cursor.getInt(0);
                int totalRooms = cursor.getInt(1);
                int floorNumber = getFloorNumberFromName(floor);

                for (int i = availableRooms + 1; i <= totalRooms; i++) {
                    String roomNum = generateRoomNumber(floorNumber, i);
                    roomNumbers.add(roomNum);
                }
            }
            cursor.close();

        } catch (Exception e) {
            Log.e(TAG, "Error getting occupied room numbers: " + e.getMessage());
        } finally {
            db.close();
        }

        return roomNumbers;
    }

    private int getFloorNumberFromName(String floorName) {
        if (floorName.equals("Ground Floor")) return 0;
        if (floorName.startsWith("1st")) return 1;
        if (floorName.startsWith("2nd")) return 2;
        if (floorName.startsWith("3rd")) return 3;
        if (floorName.startsWith("4th")) return 4;
        if (floorName.startsWith("5th")) return 5;
        if (floorName.startsWith("6th")) return 6;
        if (floorName.startsWith("7th")) return 7;
        if (floorName.startsWith("8th")) return 8;
        if (floorName.startsWith("9th")) return 9;
        if (floorName.startsWith("10th")) return 10;
        return 0;
    }

    private String generateRoomNumber(int floor, int roomIndex) {
        if (floor == 0) {
            return String.format("%03d", roomIndex);
        } else {
            return String.format("%d%02d", floor, roomIndex);
        }
    }

    public List<String> getAllConfiguredFloors() {
        List<String> floors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String query = "SELECT DISTINCT " + COLUMN_AVAILABILITY_FLOOR +
                    " FROM " + TABLE_ROOM_AVAILABILITY +
                    " WHERE " + COLUMN_TOTAL_ROOMS + " > 0" +
                    " ORDER BY " + COLUMN_AVAILABILITY_FLOOR;

            Cursor cursor = db.rawQuery(query, null);

            if (cursor.moveToFirst()) {
                do {
                    String floor = cursor.getString(0);
                    floors.add(floor);
                } while (cursor.moveToNext());
            }
            cursor.close();

        } catch (Exception e) {
            Log.e(TAG, "Error getting configured floors: " + e.getMessage());
        } finally {
            db.close();
        }

        return floors;
    }

    public int[] getFloorRoomSummary(String floor) {
        int[] summary = new int[3];
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String query = "SELECT " + COLUMN_AVAILABILITY_SHARING_TYPE + ", " + COLUMN_TOTAL_ROOMS +
                    " FROM " + TABLE_ROOM_AVAILABILITY +
                    " WHERE " + COLUMN_AVAILABILITY_FLOOR + "=?";

            Cursor cursor = db.rawQuery(query, new String[]{floor});

            if (cursor.moveToFirst()) {
                do {
                    String sharingType = cursor.getString(0);
                    int totalRooms = cursor.getInt(1);

                    if (sharingType.equals("1-sharing")) {
                        summary[0] = totalRooms;
                    } else if (sharingType.equals("2-sharing")) {
                        summary[1] = totalRooms;
                    } else if (sharingType.equals("3-sharing")) {
                        summary[2] = totalRooms;
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();

        } catch (Exception e) {
            Log.e(TAG, "Error getting floor room summary: " + e.getMessage());
        } finally {
            db.close();
        }

        return summary;
    }

    public boolean isRoomNumberAvailable(String floor, String sharingType, String roomNumber) {
        List<String> availableRooms = getAvailableRoomNumbersForFloorAndSharing(floor, sharingType);
        return availableRooms.contains(roomNumber);
    }

    public String getRoomStatus(String floor, String sharingType, String roomNumber) {
        List<String> availableRooms = getAvailableRoomNumbersForFloorAndSharing(floor, sharingType);
        List<String> occupiedRooms = getOccupiedRoomNumbersForFloorAndSharing(floor, sharingType);

        if (availableRooms.contains(roomNumber)) {
            return "Available";
        } else if (occupiedRooms.contains(roomNumber)) {
            return "Occupied";
        } else {
            return "Not Found";
        }
    }

    // ========== PAYMENT METHODS ==========

    public void updatePaymentDetails(String userEmail, String month, String amount, String todayDate, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = null;
        try {
            Log.d("DBHelper", "=== Updating Payment Details ===");
            Log.d("DBHelper", "Email: " + userEmail);
            Log.d("DBHelper", "Month: " + month);
            Log.d("DBHelper", "Amount: " + amount);
            Log.d("DBHelper", "Date: " + todayDate);
            Log.d("DBHelper", "Status: " + status);

            cursor = db.query(TABLE_PAYMENTS, null,
                    COLUMN_PAYMENT_EMAIL + "=? AND " + COLUMN_PAYMENT_MONTH + "=?",
                    new String[]{userEmail, month}, null, null, null);

            ContentValues values = new ContentValues();
            values.put(COLUMN_PAYMENT_EMAIL, userEmail);
            values.put(COLUMN_PAYMENT_MONTH, month);
            values.put(COLUMN_PAYMENT_AMOUNT, amount);
            values.put(COLUMN_PAYMENT_DATE2, todayDate);
            values.put(COLUMN_PAYMENT_STATUS, status);

            if (cursor != null && cursor.moveToFirst()) {
                int rowsUpdated = db.update(TABLE_PAYMENTS, values,
                        COLUMN_PAYMENT_EMAIL + "=? AND " + COLUMN_PAYMENT_MONTH + "=?",
                        new String[]{userEmail, month});
                Log.d("DBHelper", "Updated existing record. Rows affected: " + rowsUpdated);
            } else {
                long newRowId = db.insert(TABLE_PAYMENTS, null, values);
                Log.d("DBHelper", "Inserted new record. Row ID: " + newRowId);
            }

            verifyPaymentUpdate(db, userEmail, month);

        } catch (Exception e) {
            Log.e("DBHelper", "Error in updatePaymentDetails", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    private void verifyPaymentUpdate(SQLiteDatabase db, String userEmail, String month) {
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_PAYMENTS, null,
                    COLUMN_PAYMENT_EMAIL + "=? AND " + COLUMN_PAYMENT_MONTH + "=?",
                    new String[]{userEmail, month}, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PAYMENT_STATUS));
                String amount = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PAYMENT_AMOUNT));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PAYMENT_DATE2));
                Log.d("DBHelper", "Verification - Status: " + status + ", Amount: " + amount + ", Date: " + date);
            } else {
                Log.e("DBHelper", "Verification failed - record not found");
            }
        } catch (Exception e) {
            Log.e("DBHelper", "Error in verification", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public String[] getPaymentDetails(String userEmail, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PAYMENTS,
                new String[]{COLUMN_PAYMENT_AMOUNT, COLUMN_PAYMENT_DATE2, COLUMN_PAYMENT_STATUS},
                COLUMN_PAYMENT_EMAIL + "=? AND " + COLUMN_PAYMENT_MONTH + "=?",
                new String[]{userEmail, month}, null, null, null);
        String[] details = null;
        if (cursor.moveToFirst()) {
            details = new String[3];
            details[0] = cursor.getString(0);
            details[1] = cursor.getString(1);
            details[2] = cursor.getString(2);
        }
        cursor.close();
        db.close();
        return details;
    }

    public void updatePaymentStatus(String email, String paymentDate, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PAYMENT_DATE, paymentDate);
        values.put(COLUMN_STATUS, status);
        db.update(TABLE_USERS, values, COLUMN_EMAIL + " = ?", new String[]{email});
        db.close();
    }

    public void updateSetting(String key, String value) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SETTINGS_VALUE, value);
        int rows = db.update(TABLE_SETTINGS, values, COLUMN_SETTINGS_KEY + " = ?", new String[]{key});
        if (rows == 0) {
            values.put(COLUMN_SETTINGS_KEY, key);
            db.insert(TABLE_SETTINGS, null, values);
        }
        db.close();
    }

    @SuppressLint("Range")
    public String getSetting(String key) {
        String value = null;
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.query(TABLE_SETTINGS, new String[]{COLUMN_SETTINGS_VALUE},
                    COLUMN_SETTINGS_KEY + " = ?", new String[]{key}, null, null, null);
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    value = cursor.getString(cursor.getColumnIndex(COLUMN_SETTINGS_VALUE));
                }
                cursor.close();
            }
            db.close();
        } catch (Exception e) {
            Log.e("getSetting", e.toString());
        }
        return value != null ? value : "";
    }

    public String getUserEmailById(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String email = null;
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_EMAIL},
                COLUMN_ID + " = ?", new String[]{userId}, null, null, null);
        if (cursor.moveToFirst()) {
            email = cursor.getString(0);
        }
        cursor.close();
        return email;
    }

    public UserProfileActivity.UserAdditionalDetails getUserAdditionalDetails(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        UserProfileActivity.UserAdditionalDetails details = null;
        String email = getUserEmailById(userId);
        if (email == null) {
            db.close();
            return null;
        }
        String query = "SELECT * FROM " + TABLE_USER_ADDITIONAL_DETAILS +
                " WHERE " + COLUMN_USER_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        if (cursor.moveToFirst()) {
            details = new UserProfileActivity.UserAdditionalDetails();
            details.setUserId(userId);
            details.setEmergencyContact(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMERGENCY_CONTACT)));
            details.setEmergencyName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMERGENCY_NAME)));
            details.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADDRESS)));
            details.setWorkplaceName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORKPLACE_NAME)));
            details.setWorkplaceLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORKPLACE_LOCATION)));
            details.setReferenceName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REFERENCE_NAME)));
            details.setReferenceNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REFERENCE_NUMBER)));
            details.setAadhar(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AADHAR)));
        }
        cursor.close();
        db.close();
        return details;
    }

    public boolean saveUserAdditionalDetails(UserProfileActivity.UserAdditionalDetails details) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        String email = getUserEmailById(details.getUserId());
        if (email == null) {
            db.close();
            return false;
        }
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_EMERGENCY_CONTACT, details.getEmergencyContact());
        values.put(COLUMN_EMERGENCY_NAME, details.getEmergencyName());
        values.put(COLUMN_ADDRESS, details.getAddress());
        values.put(COLUMN_WORKPLACE_NAME, details.getWorkplaceName());
        values.put(COLUMN_WORKPLACE_LOCATION, details.getWorkplaceLocation());
        values.put(COLUMN_REFERENCE_NAME, details.getReferenceName());
        values.put(COLUMN_REFERENCE_NUMBER, details.getReferenceNumber());
        values.put(COLUMN_AADHAR, details.getAadhar());
        values.put(COLUMN_SHARING_TYPE, "Single");
        long result = db.insertWithOnConflict(TABLE_USER_ADDITIONAL_DETAILS, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return result != -1;
    }

    public List<UserProfileActivity.User> getAllUsersForProfile() {
        List<UserProfileActivity.User> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT u." + COLUMN_ID + ", u." + COLUMN_USERNAME + ", u." + COLUMN_EMAIL +
                ", u." + COLUMN_PHONE + ", u." + COLUMN_GENDER +
                ", COALESCE(d." + COLUMN_SHARING_TYPE + ", 'Single') as sharing" +
                " FROM " + TABLE_USERS + " u LEFT JOIN " + TABLE_USER_ADDITIONAL_DETAILS +
                " d ON u." + COLUMN_EMAIL + " = d." + COLUMN_USER_EMAIL +
                " ORDER BY u." + COLUMN_USERNAME;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                UserProfileActivity.User user = new UserProfileActivity.User();
                user.setId(cursor.getString(0));
                user.setName(cursor.getString(1));
                user.setFloor("");
                user.setRoom("");
                user.setSharing(cursor.getString(5));
                user.setImageUrl("");
                user.setGender(cursor.getString(4));
                users.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return users;
    }

    public List<UserProfileActivity.User> searchUsersForProfile(String searchQuery) {
        List<UserProfileActivity.User> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT u." + COLUMN_ID + ", u." + COLUMN_USERNAME + ", u." + COLUMN_EMAIL +
                ", u." + COLUMN_PHONE + ", u." + COLUMN_GENDER +
                ", COALESCE(d." + COLUMN_SHARING_TYPE + ", 'Single') as sharing" +
                " FROM " + TABLE_USERS + " u LEFT JOIN " + TABLE_USER_ADDITIONAL_DETAILS +
                " d ON u." + COLUMN_EMAIL + " = d." + COLUMN_USER_EMAIL +
                " WHERE u." + COLUMN_USERNAME + " LIKE ? OR u." + COLUMN_ID + " LIKE ?" +
                " ORDER BY u." + COLUMN_USERNAME;
        String searchPattern = "%" + searchQuery + "%";
        Cursor cursor = db.rawQuery(query, new String[]{searchPattern, searchPattern});
        if (cursor.moveToFirst()) {
            do {
                UserProfileActivity.User user = new UserProfileActivity.User();
                user.setId(cursor.getString(0));
                user.setName(cursor.getString(1));
                user.setFloor("");
                user.setRoom("");
                user.setSharing(cursor.getString(5));
                user.setImageUrl("");
                user.setGender(cursor.getString(4));
                users.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return users;
    }

    public boolean deleteUserAdditionalDetails(String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String email = getUserEmailById(userId);
        if (email == null) {
            db.close();
            return false;
        }
        int result = db.delete(TABLE_USER_ADDITIONAL_DETAILS, COLUMN_USER_EMAIL + " = ?",
                new String[]{email});
        db.close();
        return result > 0;
    }

    public boolean getMemberPaymentStatus(String memberId, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean isPaid = false;

        try {
            String email = null;
            Cursor userCursor = db.query(TABLE_USERS, new String[]{COLUMN_EMAIL},
                    COLUMN_ID + " = ?", new String[]{memberId}, null, null, null);
            if (userCursor.moveToFirst()) {
                email = userCursor.getString(0);
            }
            userCursor.close();

            if (email == null) {
                Log.e(TAG, "No email found for member ID: " + memberId);
                db.close();
                return false;
            }

            String[] monthNames = {
                    "January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"
            };
            String monthName = monthNames[month - 1];

            String query = "SELECT " + COLUMN_PAYMENT_STATUS + " FROM " + TABLE_PAYMENTS +
                    " WHERE " + COLUMN_PAYMENT_EMAIL + " = ? AND " + COLUMN_PAYMENT_MONTH + " = ?";
            Cursor cursor = db.rawQuery(query, new String[]{email, monthName});

            if (cursor.moveToFirst()) {
                String status = cursor.getString(0);
                isPaid = "1".equals(status);
            }
            cursor.close();

        } catch (Exception e) {
            Log.e(TAG, "Error getting payment status: " + e.getMessage(), e);
        } finally {
            db.close();
        }

        return isPaid;
    }
}