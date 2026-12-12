package jp.maruka.komachi.entry;

import java.util.List;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.EntryInfo;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

/**
 * エントリーリスト用アダプタ
 */
public class EntryListAdapter extends ArrayAdapter<EntryInfo> {
    LayoutInflater mInflater;
    TextView id;
    TextView name;
    int layoutId = R.layout.entrylist_row;

    /**
     * コンストラクタ
     *
     * @param context
     * @param objects
     */
    public EntryListAdapter(Context context, List<EntryInfo> objects) {
        super(context, 0, objects);
        mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    /**
     * ビューのカスタマイズ
     */
    public View getView(final int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = mInflater.inflate(layoutId, null);
        }

        final EntryInfo item = this.getItem(position);

        if (item != null) {
            // ID
            id = (TextView) convertView.findViewById(R.id.hiddenId);
            id.setText(Long.toString(item.getId()));
            // 名前
            name = (TextView) convertView.findViewById(R.id.nameText);
            name.setText(item.getName());
        }
        return convertView;
    }
}
