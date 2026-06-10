package br.edu.ppdm.missoesdodia;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class MissionRepository {
    private static MissionRepository instance;

    private final MissionDbHelper dbHelper;

    public static synchronized MissionRepository getInstance(Context context) {
        if (instance == null) {
            instance = new MissionRepository(context.getApplicationContext());
        }
        return instance;
    }

    private MissionRepository(Context context) {
        this.dbHelper = MissionDbHelper.getInstance(context);
    }

    public synchronized long createMission(Mission mission) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long now = System.currentTimeMillis();

        ContentValues values = new ContentValues();
        values.put(MissionDbHelper.COL_TITLE, mission.getTitle());
        values.put(MissionDbHelper.COL_DESCRIPTION, mission.getDescription());
        values.put(MissionDbHelper.COL_PRIORITY, mission.getPriority());
        values.put(MissionDbHelper.COL_STATUS, mission.getStatus());
        values.put(MissionDbHelper.COL_CREATED_AT, now);
        values.put(MissionDbHelper.COL_UPDATED_AT, now);

        return db.insert(MissionDbHelper.TABLE_MISSIONS, null, values);
    }

    public synchronized boolean updateMission(Mission mission) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(MissionDbHelper.COL_TITLE, mission.getTitle());
        values.put(MissionDbHelper.COL_DESCRIPTION, mission.getDescription());
        values.put(MissionDbHelper.COL_PRIORITY, mission.getPriority());
        values.put(MissionDbHelper.COL_STATUS, mission.getStatus());
        values.put(MissionDbHelper.COL_UPDATED_AT, System.currentTimeMillis());

        int rows = db.update(
                MissionDbHelper.TABLE_MISSIONS,
                values,
                MissionDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(mission.getId())}
        );
        return rows > 0;
    }

    public synchronized boolean deleteMission(long missionId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(
                MissionDbHelper.TABLE_MISSIONS,
                MissionDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(missionId)}
        );
        return rows > 0;
    }

    public synchronized Mission getMission(long missionId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                MissionDbHelper.TABLE_MISSIONS,
                null,
                MissionDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(missionId)},
                null,
                null,
                null
        );

        Mission mission = null;
        if (cursor.moveToFirst()) {
            mission = mapCursor(cursor);
        }
        cursor.close();
        return mission;
    }

    public synchronized List<Mission> getAllMissions(int sortMode) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                MissionDbHelper.TABLE_MISSIONS,
                null,
                null,
                null,
                null,
                null,
                resolveSortOrder(sortMode)
        );

        List<Mission> missions = new ArrayList<>();
        while (cursor.moveToNext()) {
            missions.add(mapCursor(cursor));
        }
        cursor.close();
        return missions;
    }

    public synchronized boolean toggleMissionStatus(long missionId) {
        Mission mission = getMission(missionId);
        if (mission == null) {
            return false;
        }

        mission.setStatus(mission.isCompleted()
                ? AppConstants.STATUS_PENDING
                : AppConstants.STATUS_COMPLETED);
        return updateMission(mission);
    }

    public synchronized int countAll() {
        return countBySelection(null);
    }

    public synchronized int countPending() {
        return countBySelection(MissionDbHelper.COL_STATUS + " = '" + AppConstants.STATUS_PENDING + "'");
    }

    public synchronized int countCompleted() {
        return countBySelection(
                MissionDbHelper.COL_STATUS + " = '" + AppConstants.STATUS_COMPLETED + "'"
        );
    }

    public synchronized int countCriticalPending() {
        return countBySelection(
                MissionDbHelper.COL_STATUS + " = '" + AppConstants.STATUS_PENDING + "' AND "
                        + MissionDbHelper.COL_PRIORITY + " = " + Mission.PRIORITY_HIGH
        );
    }

    public synchronized String getTopPendingMissionTitle() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                MissionDbHelper.TABLE_MISSIONS,
                new String[]{MissionDbHelper.COL_TITLE},
                MissionDbHelper.COL_STATUS + " = ?",
                new String[]{AppConstants.STATUS_PENDING},
                null,
                null,
                MissionDbHelper.COL_PRIORITY + " DESC, " + MissionDbHelper.COL_UPDATED_AT + " DESC",
                "1"
        );

        String title = null;
        if (cursor.moveToFirst()) {
            title = cursor.getString(cursor.getColumnIndexOrThrow(MissionDbHelper.COL_TITLE));
        }
        cursor.close();
        return title;
    }

    private int countBySelection(String selection) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + MissionDbHelper.TABLE_MISSIONS;
        if (selection != null && !selection.isEmpty()) {
            query += " WHERE " + selection;
        }
        Cursor cursor = db.rawQuery(query, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    private String resolveSortOrder(int sortMode) {
        switch (sortMode) {
            case AppConstants.SORT_PRIORITY:
                return MissionDbHelper.COL_PRIORITY + " DESC, "
                        + MissionDbHelper.COL_UPDATED_AT + " DESC";
            case AppConstants.SORT_STATUS:
                return "CASE "
                        + "WHEN " + MissionDbHelper.COL_STATUS + " = '" + AppConstants.STATUS_PENDING + "' THEN 0 "
                        + "ELSE 1 END, "
                        + MissionDbHelper.COL_PRIORITY + " DESC, "
                        + MissionDbHelper.COL_UPDATED_AT + " DESC";
            case AppConstants.SORT_RECENT:
            default:
                return MissionDbHelper.COL_UPDATED_AT + " DESC";
        }
    }

    private Mission mapCursor(Cursor cursor) {
        return new Mission(
                cursor.getLong(cursor.getColumnIndexOrThrow(MissionDbHelper.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(MissionDbHelper.COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(MissionDbHelper.COL_DESCRIPTION)),
                cursor.getInt(cursor.getColumnIndexOrThrow(MissionDbHelper.COL_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(MissionDbHelper.COL_STATUS)),
                cursor.getLong(cursor.getColumnIndexOrThrow(MissionDbHelper.COL_CREATED_AT)),
                cursor.getLong(cursor.getColumnIndexOrThrow(MissionDbHelper.COL_UPDATED_AT))
        );
    }
}

