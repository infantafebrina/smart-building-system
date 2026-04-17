package com.example.finalbuilding.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "BuildSmart.db";
    private static final int DATABASE_VERSION = 8;

    // User Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_U_ID = "id";
    public static final String COLUMN_U_USERNAME = "username";
    public static final String COLUMN_U_PASSWORD = "password";

    // Worker Table
    public static final String TABLE_WORKERS = "workers";
    public static final String COLUMN_W_ID = "id";
    public static final String COLUMN_W_NAME = "name";
    public static final String COLUMN_W_ROLE = "role";
    public static final String COLUMN_W_TYPE = "type";
    public static final String COLUMN_W_SAFETY = "safety_compliant";
    public static final String COLUMN_W_PROJECT_ID = "project_id";

    // Attendance Table
    public static final String TABLE_ATTENDANCE = "attendance";
    public static final String COLUMN_A_ID = "id";
    public static final String COLUMN_A_WORKER_ID = "worker_id";
    public static final String COLUMN_A_DATE = "date";
    public static final String COLUMN_A_ENTRY_TIME = "entry_time";
    public static final String COLUMN_A_EXIT_TIME = "exit_time";
    public static final String COLUMN_A_HOURS = "hours_worked";

    // Material Table
    public static final String TABLE_MATERIALS = "materials";
    public static final String COLUMN_M_ID = "id";
    public static final String COLUMN_M_NAME = "name";
    public static final String COLUMN_M_QTY = "quantity";
    public static final String COLUMN_M_COST = "cost";
    public static final String COLUMN_M_PROJECT_ID = "project_id";

    // Project Table
    public static final String TABLE_PROJECTS = "projects";
    public static final String COLUMN_P_ID = "id";
    public static final String COLUMN_P_NAME = "name";
    public static final String COLUMN_P_LOCATION = "location";
    public static final String COLUMN_P_PROGRESS = "progress";
    public static final String COLUMN_P_DESC = "description";

    // Project Media Table
    public static final String TABLE_PROJECT_MEDIA = "project_media";
    public static final String COLUMN_PM_ID = "id";
    public static final String COLUMN_PM_PROJECT_ID = "project_id";
    public static final String COLUMN_PM_PATH = "path";
    public static final String COLUMN_PM_TYPE = "type";
    public static final String COLUMN_PM_LOCATION = "media_location";
    public static final String COLUMN_PM_TIMESTAMP = "timestamp";

    // Equipment Table
    public static final String TABLE_EQUIPMENT = "equipment";
    public static final String COLUMN_E_ID = "id";
    public static final String COLUMN_E_NAME = "name";
    public static final String COLUMN_E_COUNT = "total_count";
    public static final String COLUMN_E_WORKING = "working_count";
    public static final String COLUMN_E_PROJECT_ID = "project_id";

    // Schedule Table
    public static final String TABLE_SCHEDULES = "schedules";
    public static final String COLUMN_S_ID = "id";
    public static final String COLUMN_S_PROJECT_ID = "project_id";
    public static final String COLUMN_S_DATE = "visit_date";
    public static final String COLUMN_S_TIME = "visit_time";
    public static final String COLUMN_S_PURPOSE = "purpose";
    public static final String COLUMN_S_LOCATION = "location";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" + COLUMN_U_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_U_USERNAME + " TEXT, " + COLUMN_U_PASSWORD + " TEXT);";

    private static final String CREATE_TABLE_WORKERS =
            "CREATE TABLE " + TABLE_WORKERS + " (" + COLUMN_W_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_W_NAME + " TEXT, " + COLUMN_W_ROLE + " TEXT, " + COLUMN_W_TYPE + " TEXT, " + COLUMN_W_SAFETY + " INTEGER, " + COLUMN_W_PROJECT_ID + " INTEGER);";

    private static final String CREATE_TABLE_ATTENDANCE =
            "CREATE TABLE " + TABLE_ATTENDANCE + " (" + COLUMN_A_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_A_WORKER_ID + " INTEGER, " + COLUMN_A_DATE + " TEXT, " + COLUMN_A_ENTRY_TIME + " INTEGER, " + COLUMN_A_EXIT_TIME + " INTEGER, " + COLUMN_A_HOURS + " REAL);";

    private static final String CREATE_TABLE_MATERIALS =
            "CREATE TABLE " + TABLE_MATERIALS + " (" + COLUMN_M_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_M_NAME + " TEXT, " + COLUMN_M_QTY + " INTEGER, " + COLUMN_M_COST + " REAL, " + COLUMN_M_PROJECT_ID + " INTEGER);";

    private static final String CREATE_TABLE_PROJECTS =
            "CREATE TABLE " + TABLE_PROJECTS + " (" + COLUMN_P_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_P_NAME + " TEXT, " + COLUMN_P_LOCATION + " TEXT, " + COLUMN_P_PROGRESS + " INTEGER, " + COLUMN_P_DESC + " TEXT);";

    private static final String CREATE_TABLE_PROJECT_MEDIA =
            "CREATE TABLE " + TABLE_PROJECT_MEDIA + " (" + COLUMN_PM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_PM_PROJECT_ID + " INTEGER, " + COLUMN_PM_PATH + " TEXT, " + COLUMN_PM_TYPE + " TEXT, " + COLUMN_PM_LOCATION + " TEXT, " + COLUMN_PM_TIMESTAMP + " TEXT);";

    private static final String CREATE_TABLE_EQUIPMENT =
            "CREATE TABLE " + TABLE_EQUIPMENT + " (" + COLUMN_E_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_E_NAME + " TEXT, " + COLUMN_E_COUNT + " INTEGER, " + COLUMN_E_WORKING + " INTEGER, " + COLUMN_E_PROJECT_ID + " INTEGER);";

    private static final String CREATE_TABLE_SCHEDULES =
            "CREATE TABLE " + TABLE_SCHEDULES + " (" + COLUMN_S_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_S_PROJECT_ID + " INTEGER, " + COLUMN_S_DATE + " TEXT, " + COLUMN_S_TIME + " TEXT, " + COLUMN_S_PURPOSE + " TEXT, " + COLUMN_S_LOCATION + " TEXT);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_WORKERS);
        db.execSQL(CREATE_TABLE_ATTENDANCE);
        db.execSQL(CREATE_TABLE_MATERIALS);
        db.execSQL(CREATE_TABLE_PROJECTS);
        db.execSQL(CREATE_TABLE_PROJECT_MEDIA);
        db.execSQL(CREATE_TABLE_EQUIPMENT);
        db.execSQL(CREATE_TABLE_SCHEDULES);
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_U_USERNAME, "admin");
        values.put(COLUMN_U_PASSWORD, "admin123");
        db.insert(TABLE_USERS, null, values);

        insertSampleProjects(db);
    }

    private void insertSampleProjects(SQLiteDatabase db) {
        String[][] samples = {
                {"Skyline Tower", "New York", "75", "High-rise construction site."},
                {"Riverside Bridge", "London", "40", "Infrastructure project."},
                {"Metro Phase 2", "Dubai", "60", "Transportation network extension."}
        };
        for (String[] s : samples) {
            ContentValues v = new ContentValues();
            v.put(COLUMN_P_NAME, s[0]);
            v.put(COLUMN_P_LOCATION, s[1]);
            v.put(COLUMN_P_PROGRESS, Integer.parseInt(s[2]));
            v.put(COLUMN_P_DESC, s[3]);
            db.insert(TABLE_PROJECTS, null, v);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORKERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MATERIALS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROJECTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROJECT_MEDIA);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EQUIPMENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCHEDULES);
        onCreate(db);
    }

    // Projects
    public long insertProject(String name, String location, int progress, String desc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_P_NAME, name);
        v.put(COLUMN_P_LOCATION, location);
        v.put(COLUMN_P_PROGRESS, progress);
        v.put(COLUMN_P_DESC, desc);
        return db.insert(TABLE_PROJECTS, null, v);
    }

    public Cursor getAllProjects() {
        return getReadableDatabase().query(TABLE_PROJECTS, null, null, null, null, null, null);
    }

    public Cursor searchProjects(String query) {
        return getReadableDatabase().query(TABLE_PROJECTS, null, COLUMN_P_NAME + " LIKE ?", new String[]{"%" + query + "%"}, null, null, null);
    }

    public Cursor getProjectById(int id) {
        return getReadableDatabase().query(TABLE_PROJECTS, null, COLUMN_P_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
    }

    // Workers
    public long insertWorker(String name, String role, String type, boolean isSafe, int projectId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_W_NAME, name);
        v.put(COLUMN_W_ROLE, role);
        v.put(COLUMN_W_TYPE, type);
        v.put(COLUMN_W_SAFETY, isSafe ? 1 : 0);
        v.put(COLUMN_W_PROJECT_ID, projectId);
        return db.insert(TABLE_WORKERS, null, v);
    }

    public Cursor getAllWorkers() {
        return getReadableDatabase().query(TABLE_WORKERS, null, null, null, null, null, null);
    }

    public Cursor getWorkersByProject(int projectId) {
        return getReadableDatabase().query(TABLE_WORKERS, null, COLUMN_W_PROJECT_ID + "=?", new String[]{String.valueOf(projectId)}, null, null, null);
    }

    // Attendance
    public long markAttendance(int workerId, String date, long entryTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_A_WORKER_ID, workerId);
        v.put(COLUMN_A_DATE, date);
        v.put(COLUMN_A_ENTRY_TIME, entryTime);
        return db.insert(TABLE_ATTENDANCE, null, v);
    }

    public boolean markDeparture(int workerId, String date, long exitTime, double hours) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_A_EXIT_TIME, exitTime);
        v.put(COLUMN_A_HOURS, hours);
        return db.update(TABLE_ATTENDANCE, v, COLUMN_A_WORKER_ID + "=? AND " + COLUMN_A_DATE + "=? AND " + COLUMN_A_EXIT_TIME + " IS NULL", new String[]{String.valueOf(workerId), date}) > 0;
    }

    public Cursor getAttendanceByWorker(int workerId) {
        return getReadableDatabase().query(TABLE_ATTENDANCE, null, COLUMN_A_WORKER_ID + "=?", new String[]{String.valueOf(workerId)}, null, null, COLUMN_A_DATE + " DESC");
    }

    public Cursor getActiveAttendance(int workerId, String date) {
        return getReadableDatabase().query(TABLE_ATTENDANCE, null, COLUMN_A_WORKER_ID + "=? AND " + COLUMN_A_DATE + "=? AND " + COLUMN_A_EXIT_TIME + " IS NULL", new String[]{String.valueOf(workerId), date}, null, null, null);
    }

    // Materials
    public long insertMaterial(String name, int qty, double cost, int projectId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_M_NAME, name);
        v.put(COLUMN_M_QTY, qty);
        v.put(COLUMN_M_COST, cost);
        v.put(COLUMN_M_PROJECT_ID, projectId);
        return db.insert(TABLE_MATERIALS, null, v);
    }

    public Cursor getAllMaterials() {
        return getReadableDatabase().query(TABLE_MATERIALS, null, null, null, null, null, null);
    }

    public Cursor getMaterialsByProject(int projectId) {
        return getReadableDatabase().query(TABLE_MATERIALS, null, COLUMN_M_PROJECT_ID + "=?", new String[]{String.valueOf(projectId)}, null, null, null);
    }

    // Equipment
    public long insertEquipment(String name, int count, int working, int projectId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_E_NAME, name);
        v.put(COLUMN_E_COUNT, count);
        v.put(COLUMN_E_WORKING, working);
        v.put(COLUMN_E_PROJECT_ID, projectId);
        return db.insert(TABLE_EQUIPMENT, null, v);
    }

    public boolean updateEquipment(int id, int count, int working) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_E_COUNT, count);
        v.put(COLUMN_E_WORKING, working);
        return db.update(TABLE_EQUIPMENT, v, COLUMN_E_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public Cursor getAllEquipment() {
        return getReadableDatabase().query(TABLE_EQUIPMENT, null, null, null, null, null, null);
    }

    // Media
    public long insertMedia(int projectId, String path, String type, String location, String timestamp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_PM_PROJECT_ID, projectId);
        v.put(COLUMN_PM_PATH, path);
        v.put(COLUMN_PM_TYPE, type);
        v.put(COLUMN_PM_LOCATION, location);
        v.put(COLUMN_PM_TIMESTAMP, timestamp);
        return db.insert(TABLE_PROJECT_MEDIA, null, v);
    }

    public Cursor getAllMedia() {
        return getReadableDatabase().query(TABLE_PROJECT_MEDIA, null, null, null, null, null, null);
    }

    public Cursor getAllMediaWithProjectInfo() {
        String query = "SELECT m." + COLUMN_PM_PATH + ", m." + COLUMN_PM_TIMESTAMP + ", p." + COLUMN_P_NAME +
                " FROM " + TABLE_PROJECT_MEDIA + " m" +
                " JOIN " + TABLE_PROJECTS + " p ON m." + COLUMN_PM_PROJECT_ID + " = p." + COLUMN_P_ID +
                " ORDER BY m." + COLUMN_PM_TIMESTAMP + " DESC";
        return getReadableDatabase().rawQuery(query, null);
    }

    // Schedules
    public long insertSchedule(int projectId, String date, String time, String purpose, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_S_PROJECT_ID, projectId);
        v.put(COLUMN_S_DATE, date);
        v.put(COLUMN_S_TIME, time);
        v.put(COLUMN_S_PURPOSE, purpose);
        v.put(COLUMN_S_LOCATION, location);
        return db.insert(TABLE_SCHEDULES, null, v);
    }

    public Cursor getAllSchedules() {
        return getReadableDatabase().query(TABLE_SCHEDULES, null, null, null, null, null, "visit_date ASC");
    }

    public boolean checkUser(String username, String password) {
        Cursor c = getReadableDatabase().query(TABLE_USERS, null, COLUMN_U_USERNAME + "=? AND " + COLUMN_U_PASSWORD + "=?", new String[]{username, password}, null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }
}
