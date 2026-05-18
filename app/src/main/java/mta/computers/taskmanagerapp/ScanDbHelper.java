package mta.computers.taskmanagerapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ScanDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "deepforce.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "scan_stats";
    private static final String COL_ID = "id";
    private static final String COL_FAKE = "fake_count";
    private static final String COL_REAL = "real_count";
    private static final String COL_UPDATED = "last_updated";

    public ScanDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FAKE + " INTEGER DEFAULT 0, " +
                COL_REAL + " INTEGER DEFAULT 0, " +
                COL_UPDATED + " INTEGER DEFAULT 0)");
        db.execSQL("INSERT INTO " + TABLE + " (" + COL_FAKE + "," + COL_REAL + "," + COL_UPDATED + ") VALUES (0,0,0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public void saveStats(int fakeCount, int realCount) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FAKE, fakeCount);
        values.put(COL_REAL, realCount);
        values.put(COL_UPDATED, System.currentTimeMillis());
        db.update(TABLE, values, COL_ID + "=1", null);
    }

    // Returns [fakeCount, realCount]
    public int[] getStats() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE, new String[]{COL_FAKE, COL_REAL}, COL_ID + "=1", null, null, null, null);
        int[] result = {0, 0};
        if (cursor.moveToFirst()) {
            result[0] = cursor.getInt(0);
            result[1] = cursor.getInt(1);
        }
        cursor.close();
        return result;
    }
}
