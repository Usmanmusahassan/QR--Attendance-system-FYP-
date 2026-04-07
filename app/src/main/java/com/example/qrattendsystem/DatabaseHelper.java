package com.example.qrattendsystem;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // ================= DATABASE =================
    private static final String DATABASE_NAME = "QR_Attend_DB";
    private static final int DATABASE_VERSION = 1;

    // ================= USERS TABLE =================
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";

    // ================= STUDENTS TABLE =================
    private static final String TABLE_STUDENTS = "students";
    private static final String COL_STUDENT_ID = "id";
    private static final String COL_STUDENT_NAME = "student_name";
    private static final String COL_REG_NO = "reg_no";
    private static final String COL_PICTURE = "picture_path";

    // ================= ATTENDANCE TABLE =================
    public static final String TABLE_ATTENDANCE = "attendance";
    public static final String COL_ATT_ID = "id";
    public static final String COL_ATT_NAME = "student_name";
    public static final String COL_ATT_REGNO = "reg_no";
    public static final String COL_ATT_DATE = "date";
    public static final String COL_ATT_TIME = "time";
    public static final String COL_ATT_PHOTO = "photo_path";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // USERS TABLE
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT UNIQUE, "
                + COL_PASSWORD + " TEXT)";
        db.execSQL(CREATE_USERS_TABLE);

        // DEFAULT ADMIN
        ContentValues admin = new ContentValues();
        admin.put(COL_USERNAME, "admin");
        admin.put(COL_PASSWORD, "admin123");
        db.insert(TABLE_USERS, null, admin);

        // STUDENTS TABLE
        String CREATE_STUDENTS_TABLE = "CREATE TABLE " + TABLE_STUDENTS + "("
                + COL_STUDENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_STUDENT_NAME + " TEXT, "
                + COL_REG_NO + " TEXT UNIQUE, "
                + COL_PICTURE + " TEXT)";
        db.execSQL(CREATE_STUDENTS_TABLE);

        // ATTENDANCE TABLE
        String CREATE_ATTENDANCE_TABLE = "CREATE TABLE " + TABLE_ATTENDANCE + "("
                + COL_ATT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ATT_NAME + " TEXT, "
                + COL_ATT_REGNO + " TEXT, "
                + COL_ATT_DATE + " TEXT, "
                + COL_ATT_TIME + " TEXT, "
                + COL_ATT_PHOTO + " TEXT)";
        db.execSQL(CREATE_ATTENDANCE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
        onCreate(db);
    }

    // ================= USER LOGIN =================
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USERNAME + "=? AND " + COL_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // ================= STUDENT METHODS =================
    public boolean addStudent(String regNo, String name, String picturePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_REG_NO, regNo);
        values.put(COL_STUDENT_NAME, name);
        values.put(COL_PICTURE, picturePath);
        long result = db.insert(TABLE_STUDENTS, null, values);
        db.close();
        return result != -1;
    }

    public boolean studentExists(String regNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_STUDENTS,
                new String[]{COL_STUDENT_ID},
                COL_REG_NO + "=?",
                new String[]{regNo},
                null, null, null
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // ================= INSERT ATTENDANCE METHOD =================
    public boolean insertAttendance(String name, String regNo,
                                    String date, String time, String photoPath) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ATT_NAME, name);
        values.put(COL_ATT_REGNO, regNo);
        values.put(COL_ATT_DATE, date);
        values.put(COL_ATT_TIME, time);
        values.put(COL_ATT_PHOTO, photoPath);
        long result = db.insert(TABLE_ATTENDANCE, null, values);
        db.close();
        return result != -1;
    }

    // ================= FETCH TODAY ATTENDANCE =================
    public Cursor getTodayAttendance(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_ATTENDANCE,
                null,
                COL_ATT_DATE + "=?",
                new String[]{date},
                null,
                null,
                COL_ATT_TIME + " ASC"
        );
    }
}
