package jp.maruka.komachi.entry;

import java.util.List;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.db.data.PlayerInfo;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * プレイヤーリスト用アダプタ
 */
public class PlayerListAdapter extends EntryListAdapter {
    ImageView face;

    /**
     * コンストラクタ
     *
     * @param context
     * @param objects
     */
    public PlayerListAdapter(Context context, List<EntryInfo> objects) {
        super(context, objects);
        mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    /**
     * ビューのカスタマイズ
     */
    public View getView(final int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = mInflater.inflate(R.layout.playerlist_row, null);
        }

        final EntryInfo item = this.getItem(position);

        if (item != null) {
            // UID
            id = (TextView) convertView.findViewById(R.id.hiddenUid);
            id.setText(Long.toString(item.getId()));
            // 顔
            face = (ImageView) convertView.findViewById(R.id.face);
            face.setImageResource(FaceIcon.getFaceType(((PlayerInfo) item).getFaceType()).getMiniId());
            // 名前
            name = (TextView) convertView.findViewById(R.id.nameText);
            name.setText(item.getName());
        }
        return convertView;
    }
}
