package jp.maruka.komachi.db.access;

import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.HistoryInfo;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class HistoryInfoDao extends EntryInfoDao {

    public HistoryInfoDao(Context context) {
        super(context);
        TABLE_NAME = HistoryInfo.TABLE_NAME;
    }

    /**
     * 最新データの取得
     *
     * @return
     */
    public HistoryInfo loadLatest() {
        SQLiteDatabase db = helper.getReadableDatabase();

        HistoryInfo entryInfo = null;
        try (Cursor cursor = db.query(TABLE_NAME, null,
                EntryInfo.COLUMN_ID + "=(SELECT MAX(" + EntryInfo.COLUMN_ID + ") FROM " + TABLE_NAME + ")",
                null, null, null, null)) {

            if (cursor.moveToFirst()) {
                entryInfo = (HistoryInfo) getEntryInfo(cursor);
            }
        } finally {
            db.close();
        }
        return entryInfo;
    }

    @Override
    ContentValues createContentValues(EntryInfo entryInfo) {
        ContentValues values = new ContentValues();

        values.put(HistoryInfo.COLUMN_GAME, ((HistoryInfo) entryInfo).getGame());
        values.put(HistoryInfo.COLUMN_START, ((HistoryInfo) entryInfo).getStart());
        values.put(HistoryInfo.COLUMN_END, ((HistoryInfo) entryInfo).getEnd());
        values.put(HistoryInfo.COLUMN_PLAYER_A, ((HistoryInfo) entryInfo).getPlayerId_A());
        values.put(HistoryInfo.COLUMN_POINT_A, ((HistoryInfo) entryInfo).getPoint_A());
        values.put(HistoryInfo.COLUMN_PLAYER_B, ((HistoryInfo) entryInfo).getPlayerId_B());
        values.put(HistoryInfo.COLUMN_POINT_B, ((HistoryInfo) entryInfo).getPoint_B());
        values.put(HistoryInfo.COLUMN_INNING, ((HistoryInfo) entryInfo).getInning());
        values.put(HistoryInfo.COLUMN_LOCATION, ((HistoryInfo) entryInfo).getLocationId());
        values.put(HistoryInfo.COLUMN_RESULT, ((HistoryInfo) entryInfo).getResult());
        values.put(HistoryInfo.COLUMN_STATE, ((HistoryInfo) entryInfo).getState());

        return values;
    }

    /**
     * カーソルからオブジェクトへの変換
     *
     * @param cursor
     *            カーソル
     * @return 変換結果
     */
    @Override
    EntryInfo getEntryInfo(Cursor cursor) {
        EntryInfo historyInfo = new HistoryInfo();

        if (cursor.getCount() > 0) {
            historyInfo.setId(cursor.getLong(0));
            ((HistoryInfo) historyInfo).setGame(cursor.getString(1));
            ((HistoryInfo) historyInfo).setStart(cursor.getString(2));
            ((HistoryInfo) historyInfo).setEnd(cursor.getString(3));
            ((HistoryInfo) historyInfo).setPlayerId_A(cursor.getLong(4));
            ((HistoryInfo) historyInfo).setPoint_A(cursor.getInt(5));
            ((HistoryInfo) historyInfo).setPlayerId_B(cursor.getLong(6));
            ((HistoryInfo) historyInfo).setPoint_B(cursor.getInt(7));
            ((HistoryInfo) historyInfo).setInning(cursor.getInt(8));
            ((HistoryInfo) historyInfo).setLocationId(cursor.getLong(9));
            ((HistoryInfo) historyInfo).setResult(cursor.getString(10));
            ((HistoryInfo) historyInfo).setState(cursor.getBlob(11));
        }

        return historyInfo;
    }

    @Override
    int compareItem(EntryInfo arg0, EntryInfo arg1) {
        if ((arg0 == null || ((HistoryInfo) arg0).getEnd() == null)
                && (arg1 == null || ((HistoryInfo) arg1).getEnd() == null)) {
            return 0;
        } else if (arg0 == null || ((HistoryInfo) arg0).getEnd() == null) {
            return 1; // arg0 > arg1
        } else if (arg1 == null || ((HistoryInfo) arg1).getEnd() == null) {
            return -1; // arg0 < arg1
        }
        // 終了日時の新しい順
        return ((HistoryInfo) arg1).getEnd().compareTo(((HistoryInfo) arg0).getEnd());
    }
}
