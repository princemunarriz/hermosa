package com.hermosas.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.hermosas.app.utils.HashUtils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hermosa_db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_RESERVATIONS = "reservations";
    public static final String TABLE_AVAILABLE_SLOTS = "available_slots";

    // Common column names
    public static final String KEY_ID = "id";
    public static final String KEY_CREATED_AT = "created_at";

    // USERS Table - column names
    public static final String KEY_FULL_NAME = "full_name";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_PASSWORD = "password";
    public static final String KEY_PHONE = "phone";
    public static final String KEY_ROLE = "role";

    // RESERVATIONS Table - column names
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_CUSTOMER_NAME = "customer_name";
    public static final String KEY_CONTACT_NUMBER = "contact_number";
    public static final String KEY_EVENT_TYPE = "event_type";
    public static final String KEY_EVENT_DATE = "event_date";
    public static final String KEY_EVENT_TIME = "event_time";
    public static final String KEY_PACKAGE_TYPE = "package_type";
    public static final String KEY_GUESTS = "number_of_guests";
    public static final String KEY_NOTES = "notes";
    public static final String KEY_STATUS = "status";
    public static final String KEY_PACKAGE_PRICE = "package_price";
    public static final String KEY_EXTENSION_HOURS = "extension_hours";
    public static final String KEY_TOTAL_AMOUNT = "total_amount";

    // AVAILABLE_SLOTS Table - column names
    public static final String KEY_SLOT_DATE = "slot_date";
    public static final String KEY_IS_AVAILABLE = "is_available";

    // Table Create Statements
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_FULL_NAME + " TEXT NOT NULL,"
            + KEY_EMAIL + " TEXT NOT NULL UNIQUE,"
            + KEY_PASSWORD + " TEXT NOT NULL,"
            + KEY_PHONE + " TEXT,"
            + KEY_ROLE + " TEXT NOT NULL DEFAULT 'customer',"
            + KEY_CREATED_AT + " TEXT NOT NULL" + ")";

    private static final String CREATE_TABLE_RESERVATIONS = "CREATE TABLE " + TABLE_RESERVATIONS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_USER_ID + " INTEGER,"
            + KEY_CUSTOMER_NAME + " TEXT NOT NULL,"
            + KEY_CONTACT_NUMBER + " TEXT NOT NULL,"
            + KEY_EMAIL + " TEXT NOT NULL,"
            + KEY_EVENT_TYPE + " TEXT NOT NULL,"
            + KEY_EVENT_DATE + " TEXT NOT NULL,"
            + KEY_EVENT_TIME + " TEXT NOT NULL,"
            + KEY_PACKAGE_TYPE + " TEXT,"
            + KEY_GUESTS + " INTEGER,"
            + KEY_NOTES + " TEXT,"
            + KEY_STATUS + " TEXT NOT NULL DEFAULT 'pending',"
            + KEY_CREATED_AT + " TEXT NOT NULL,"
            + KEY_PACKAGE_PRICE + " INTEGER,"
            + KEY_EXTENSION_HOURS + " INTEGER,"
            + KEY_TOTAL_AMOUNT + " INTEGER,"
            + "FOREIGN KEY(" + KEY_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + KEY_ID + ")" + ")";

    private static final String CREATE_TABLE_AVAILABLE_SLOTS = "CREATE TABLE " + TABLE_AVAILABLE_SLOTS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_SLOT_DATE + " TEXT NOT NULL UNIQUE,"
            + KEY_IS_AVAILABLE + " INTEGER NOT NULL DEFAULT 1,"
            + KEY_NOTES + " TEXT" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_RESERVATIONS);
        db.execSQL(CREATE_TABLE_AVAILABLE_SLOTS);

        // Seed admin account
        seedAdmin(db);
    }

    private void seedAdmin(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(KEY_FULL_NAME, "Admin");
        values.put(KEY_EMAIL, "admin@hermosa.com");
        values.put(KEY_PASSWORD, HashUtils.sha256("admin123"));
        values.put(KEY_ROLE, "admin");
        values.put(KEY_CREATED_AT, getDateTime());
        db.insert(TABLE_USERS, null, values);
    }

    private String getDateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Date date = new Date();
        return dateFormat.format(date);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_AVAILABLE_SLOTS);
        onCreate(db);
    }
}