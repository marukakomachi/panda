package jp.maruka.komachi.db;

import jp.maruka.komachi.db.data.HistoryInfo;
import jp.maruka.komachi.db.data.LocationInfo;
import jp.maruka.komachi.db.data.PlayerInfo;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseOpenHelper extends SQLiteOpenHelper {

    // データベース名の定数
    private static final String DB_NAME = "poolDb";

    /**
     * コンストラクタ
     */
    public DatabaseOpenHelper(Context context) {
        // 指定したデータベース名が存在しない場合は、新たに作成されonCreate()が呼ばれる
        // バージョンを変更するとonUpgrade()が呼ばれる
        super(context, DB_NAME, null, 1);
    }

    /**
     * データベースの生成に呼び出されるので、 スキーマの生成を行う
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.beginTransaction();

        try {
            // テーブルの生成
            createHistoryTable(db);
            createPlayerTable(db);
            createLocationTable(db);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /**
     * データベースの更新
     *
     * 親クラスのコンストラクタに渡すversionを変更したときに呼び出される
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // データベースの更新
    }

    public void createHistoryTable(SQLiteDatabase db) {
        StringBuilder createSql = new StringBuilder();
        createSql.append("create table " + HistoryInfo.TABLE_NAME + " (");
        createSql.append(HistoryInfo.COLUMN_ID + " integer primary key autoincrement not null,");
        createSql.append(HistoryInfo.COLUMN_GAME + " text not null,");
        createSql.append(HistoryInfo.COLUMN_START + " text,");
        createSql.append(HistoryInfo.COLUMN_END + " text,");
        createSql.append(HistoryInfo.COLUMN_PLAYER_A + " integer,");
        createSql.append(HistoryInfo.COLUMN_POINT_A + " integer,");
        createSql.append(HistoryInfo.COLUMN_PLAYER_B + " integer,");
        createSql.append(HistoryInfo.COLUMN_POINT_B + " integer,");
        createSql.append(HistoryInfo.COLUMN_INNING + " integer,");
        createSql.append(HistoryInfo.COLUMN_LOCATION + " integer,");
        createSql.append(HistoryInfo.COLUMN_RESULT + " text,");
        createSql.append(HistoryInfo.COLUMN_STATE + " text not null");
        createSql.append(")");

        db.execSQL(createSql.toString());
    }

    public void dropHistoryTable(SQLiteDatabase db) {
        StringBuilder createSql = new StringBuilder();
        createSql.append("drop table " + HistoryInfo.TABLE_NAME);

        db.execSQL(createSql.toString());
    }

    private void createPlayerTable(SQLiteDatabase db) {
        StringBuilder createSql = new StringBuilder();
        createSql.append("create table player (");
        createSql.append(PlayerInfo.COLUMN_ID + " integer primary key autoincrement not null,");
        createSql.append(PlayerInfo.COLUMN_NAME + " text not null,");
        createSql.append(PlayerInfo.COLUMN_FACE + " integer not null");
        createSql.append(")");

        db.execSQL(createSql.toString());
    }

    private void createLocationTable(SQLiteDatabase db) {
        StringBuilder createSql = new StringBuilder();
        createSql.append("create table location (");
        createSql.append(LocationInfo.COLUMN_ID + " integer primary key autoincrement not null,");
        createSql.append(LocationInfo.COLUMN_NAME + " text not null");
        createSql.append(")");

        db.execSQL(createSql.toString());
    }
}
