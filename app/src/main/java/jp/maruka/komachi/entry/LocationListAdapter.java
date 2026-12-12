package jp.maruka.komachi.entry;

import java.util.List;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.EntryInfo;
import android.content.Context;

/**
 * エントリーリスト用アダプタ
 */
public class LocationListAdapter extends EntryListAdapter {

    /**
     * コンストラクタ
     *
     * @param context
     * @param objects
     */
    public LocationListAdapter(Context context, List<EntryInfo> objects) {
        super(context, objects);
        layoutId = R.layout.locationlist_row;
    }
}
