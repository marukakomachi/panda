package jp.maruka.komachi.db.access;

import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.LocationInfo;
import android.content.Context;
import android.database.Cursor;

public class LocationInfoDao extends EntryInfoDao {

    public LocationInfoDao(Context context) {
        super(context);
        TABLE_NAME = LocationInfo.TABLE_NAME;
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
        EntryInfo locationInfo = new LocationInfo();

        if (cursor.getCount() > 0) {
            locationInfo.setId(cursor.getLong(0));
            locationInfo.setName(cursor.getString(1));
        }
        return locationInfo;
    }
}
