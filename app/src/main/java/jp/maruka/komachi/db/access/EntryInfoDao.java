package jp.maruka.komachi.db.access;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import jp.maruka.komachi.db.DatabaseOpenHelper;
import jp.maruka.komachi.db.data.EntryInfo;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public abstract class EntryInfoDao {
    DatabaseOpenHelper helper = null;
    String TABLE_NAME;

    public EntryInfoDao(Context context) {
        Context appContext = context.getApplicationContext();
        helper = new DatabaseOpenHelper(appContext != null ? appContext : context);
    }

    String createSelectAllSql() {
        StringBuilder ret = new StringBuilder();
        ret.append("select * from ");
        ret.append(TABLE_NAME);
        ret.append("\n");

        return ret.toString();
    }

    String createSelectOneSql() {
        return createSelectAllSql() + " where _id = ?";
    }

    String createSelectCountSql() {
        StringBuilder ret = new StringBuilder();
        ret.append("select count(1) from ");
        ret.append(TABLE_NAME);
        ret.append("\n");

        return ret.toString();
    }

    /**
     * 保存 rowidがnullの場合はinsert、rowidが!nullの場合はupdate
     *
     * @param 保存対象のオブジェクト
     * @return 保存結果
     */
    public EntryInfo save(EntryInfo entryInfo) {
        SQLiteDatabase db = helper.getWritableDatabase();
        EntryInfo result = null;
        try {
            ContentValues values = createContentValues(entryInfo);

            Long entryId = entryInfo.getId();
            // IDが-1Lの場合はinsert
            if (entryId == -1L) {
                entryId = db.insert(TABLE_NAME, null, values);
            } else {
                db.update(TABLE_NAME, values, EntryInfo.COLUMN_ID + "=?", new String[] { String.valueOf(entryId) });
            }
            result = load(db, entryId);
        } finally {
            db.close();
        }
        return result;
    }

    ContentValues createContentValues(EntryInfo entryInfo) {
        ContentValues values = new ContentValues();
        values.put(EntryInfo.COLUMN_NAME, entryInfo.getName());

        return values;
    }

    /**
     * レコードの削除
     *
     * @param 削除対象のオブジェクト
     */
    public void delete(EntryInfo entryInfo) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.delete(TABLE_NAME, EntryInfo.COLUMN_ID + "=?", new String[] { String.valueOf(entryInfo.getId()) });
        } finally {
            db.close();
        }
    }

    /**
     * idで１件ロードする
     *
     * @param uid
     *            PK
     * @return ロード結果
     */
    public EntryInfo load(Long id) {
        SQLiteDatabase db = helper.getReadableDatabase();

        try {
            return load(db, id);
        } finally {
            db.close();
        }
    }

    private EntryInfo load(SQLiteDatabase db, Long id) {
        try (Cursor cursor = db.rawQuery(createSelectOneSql(), new String[] { String.valueOf(id) })) {
            cursor.moveToFirst();
            return getEntryInfo(cursor);
        }
    }

    /**
     * 一覧を取得する
     *
     * @return 検索結果
     */
    public List<EntryInfo> list() {
        SQLiteDatabase db = helper.getReadableDatabase();

        List<EntryInfo> entryInfoList = new ArrayList<EntryInfo>();
        try (Cursor cursor = db.rawQuery(createSelectAllSql(), null)) {
            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                entryInfoList.add(getEntryInfo(cursor));
                cursor.moveToNext();
            }
        } finally {
            db.close();
        }
        Collections.sort(entryInfoList, new Comparator<EntryInfo>() {

            public int compare(EntryInfo arg0, EntryInfo arg1) {
                return compareItem(arg0, arg1);
            }
        });
        return entryInfoList;
    }

    /**
     * テーブルによってソート条件を変えたいので
     *
     * @param arg0
     * @param arg1
     * @return
     */
    int compareItem(EntryInfo arg0, EntryInfo arg1) {
        if (arg0 == null && arg1 == null) {
            return 0;
        } else if (arg0 == null) {
            return 1; // arg0 > arg1
        } else if (arg1 == null) {
            return -1; // arg0 < arg1
        }
        return arg0.getName().compareTo(arg1.getName());
    }

    /**
     * 存在確認
     *
     * @return
     */
    public int count() {

        int ret = 0;
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(createSelectCountSql(), null)) {
            if (cursor.moveToFirst()) {
                ret = cursor.getInt(0);
            }
        } finally {
            db.close();
        }

        return ret;
    }

    /**
     * カーソルからオブジェクトへの変換
     *
     * @param cursor
     *            カーソル
     * @return 変換結果
     */
    abstract EntryInfo getEntryInfo(Cursor cursor);
}
