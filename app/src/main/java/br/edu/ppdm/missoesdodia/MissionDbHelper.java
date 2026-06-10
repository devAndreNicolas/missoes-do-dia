package br.edu.ppdm.missoesdodia;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MissionDbHelper extends SQLiteOpenHelper {
    public static final String TABLE_MISSIONS = "missions";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_PRIORITY = "priority";
    public static final String COL_STATUS = "status";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_UPDATED_AT = "updated_at";

    private static final int DATABASE_VERSION = 1;

    private static MissionDbHelper instance;

    public static synchronized MissionDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new MissionDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private MissionDbHelper(Context context) {
        // Null database name keeps the SQLite database in memory for the app process.
        super(context, null, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_MISSIONS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT NOT NULL, "
                + COL_PRIORITY + " INTEGER NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL, "
                + COL_CREATED_AT + " INTEGER NOT NULL, "
                + COL_UPDATED_AT + " INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MISSIONS);
        onCreate(db);
    }
}

