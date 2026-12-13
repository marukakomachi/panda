package jp.maruka.komachi.entry;

import java.util.List;

import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.EntryInfoDao;
import jp.maruka.komachi.db.access.PlayerInfoDao;
import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.db.data.PlayerInfo;

public class PlayerListActivity extends EntryListActivity {

    private int faceIndex = 0;
    private ImageView faceIcon;
    private ImageView btnFaceChange;

    @Override
    EntryInfoDao getEntryInfoDao() {
        return new PlayerInfoDao(PlayerListActivity.this);
    }

    @Override
    Integer getContentLayoutId() {
        return R.layout.playerlist;
    }

    @Override
    protected EntryRecyclerAdapter<?> createRecyclerAdapter(
            List<EntryInfo> items,
            EntryRecyclerAdapter.OnEntryLongClickListener longClickListener) {
        return new PlayerRecyclerAdapter(items, longClickListener);
    }

    @Override
    LinearLayout createModDialogContents() {
        LinearLayout ret = (LinearLayout) this.getLayoutInflater().inflate(R.layout.playerlist_dialog, null);
        // 名前
        nameText = (EditText) ret.findViewById(R.id.name);
        if (selectedId >= 0) {
            EntryInfo info = infoDao.load(selectedId);
            nameText.setText(info.getName());
        }
        // 顔
        faceIcon = (ImageView) ret.findViewById(R.id.faceIcon);
        if (selectedId >= 0) {
            PlayerInfo info = (PlayerInfo) infoDao.load(selectedId);
            faceIndex = info.getFaceType();
        } else {
            faceIndex = 0;
        }
        faceIcon.setImageResource(FaceIcon.getMiniFaceList().get(faceIndex));
        btnFaceChange = (ImageView) ret.findViewById(R.id.faceIconChange);
        btnFaceChange.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                faceIndex++;
                if (faceIndex >= FaceIcon.getMiniFaceList().size()) {
                    faceIndex = 0;
                }
                faceIcon.setImageResource(FaceIcon.getMiniFaceList().get(faceIndex));
            }
        });
        return ret;
    }

    /**
     * 入力情報を収集
     *
     * @return
     */
    @Override
    EntryInfo collectEntryInfo() {
        PlayerInfo retInfo = new PlayerInfo();

        // UID
        if (selectedId >= 0) {
            retInfo.setId(selectedId);
        }
        // 名前
        retInfo.setName(nameText.getText().toString());
        // 顔
        retInfo.setFaceType(faceIndex);

        return retInfo;
    }
}
