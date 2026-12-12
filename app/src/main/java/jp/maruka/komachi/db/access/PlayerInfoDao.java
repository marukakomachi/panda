package jp.maruka.komachi.db.access;

import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.PlayerInfo;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

public class PlayerInfoDao extends EntryInfoDao {

    public PlayerInfoDao(Context context) {
        super(context);
        TABLE_NAME = PlayerInfo.TABLE_NAME;
    }

    @Override
    ContentValues createContentValues(EntryInfo entryInfo) {
        ContentValues values = super.createContentValues(entryInfo);
        values.put(PlayerInfo.COLUMN_FACE, ((PlayerInfo) entryInfo).getFaceType());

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
        EntryInfo playerInfo = new PlayerInfo();

        if (cursor.getCount() > 0) {
            playerInfo.setId(cursor.getLong(0));
            playerInfo.setName(cursor.getString(1));
            ((PlayerInfo) playerInfo).setFaceType(cursor.getInt(2));
        }
        return playerInfo;
    }
}
