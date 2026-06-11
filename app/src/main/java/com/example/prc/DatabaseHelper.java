package com.example.prc;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CoupleApp.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table Constants
    private static final String TABLE_USERS = "users";
    private static final String COL_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";

    // Letters Table Constants
    private static final String TABLE_LETTERS = "letters";
    private static final String COL_LETTER_ID = "id";
    private static final String COL_LETTER_TEXT = "message";
    private static final String COL_LETTER_DATE = "date";

    // Moments Table Constants
    private static final String TABLE_MOMENTS = "moments";
    private static final String COL_MOMENT_ID = "id";
    private static final String COL_MOMENT_IMAGE = "image_path";
    private static final String COL_MOMENT_CAPTION = "caption";
    private static final String COL_MOMENT_DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT)";
        db.execSQL(createUsersTable);

        // Create Letters Table
        String createLettersTable = "CREATE TABLE " + TABLE_LETTERS + " (" +
                COL_LETTER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LETTER_TEXT + " TEXT, " +
                COL_LETTER_DATE + " TEXT)";
        db.execSQL(createLettersTable);

        // Create Moments Table
        String createMomentsTable = "CREATE TABLE " + TABLE_MOMENTS + " (" +
                COL_MOMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MOMENT_IMAGE + " TEXT, " +
                COL_MOMENT_CAPTION + " TEXT, " +
                COL_MOMENT_DATE + " TEXT)";
        db.execSQL(createMomentsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LETTERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOMENTS);
        onCreate(db);
    }

    // ==========================================
    // USER AUTHENTICATION METHODS
    // ==========================================

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_USERNAME, username);
        contentValues.put(COL_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, contentValues);
        return result != -1; // Returns false if username already exists
    }

    public boolean checkUserLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " +
                COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ==========================================
    // LETTERS FEATURE METHODS
    // ==========================================

    public boolean addLetter(String message, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_LETTER_TEXT, message);
        values.put(COL_LETTER_DATE, date);

        long result = db.insert(TABLE_LETTERS, null, values);
        return result != -1;
    }

    public Cursor getAllLetters() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_LETTERS + " ORDER BY " + COL_LETTER_ID + " DESC", null);
    }

    // ==========================================
    // MOMENTS FEATURE METHODS
    // ==========================================

    public boolean addMoment(String imagePath, String caption, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MOMENT_IMAGE, imagePath);
        values.put(COL_MOMENT_CAPTION, caption);
        values.put(COL_MOMENT_DATE, date);

        long result = db.insert(TABLE_MOMENTS, null, values);
        return result != -1;
    }

    public Cursor getAllMoments() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_MOMENTS + " ORDER BY " + COL_MOMENT_ID + " DESC", null);
    }

    public boolean updateLetter(int id, String newMessage) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("message", newMessage);

        // Updates where id match is found
        int result = db.update("letters", values, "id = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }
}