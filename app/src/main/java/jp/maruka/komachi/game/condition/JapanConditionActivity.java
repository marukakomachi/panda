package jp.maruka.komachi.game.condition;

import java.util.ArrayList;
import java.util.List;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.db.data.PlayerInfo;
import jp.maruka.komachi.entry.PlayerListAdapter;
import jp.maruka.komachi.game.data.JapanInfo;
import jp.maruka.komachi.game.data.MatchInfo;
import jp.maruka.komachi.view.ColorDialog;
import jp.maruka.komachi.view.util.ViewSetting;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup.LayoutParams;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;

public class JapanConditionActivity extends ConditionActivity {

    private RadioButton radioRack5, radioRack10;
    private PlayerInfo[] players;

    protected static final String TARGET_C = "C";
    protected static final String TARGET_D = "D";
    protected static final String TARGET_E = "E";
    protected static final String TARGET_F = "F";

    protected PlayerInfo playerInfo_C = new PlayerInfo();
    protected PlayerInfo playerInfo_D = new PlayerInfo();
    protected PlayerInfo playerInfo_E = new PlayerInfo();
    protected PlayerInfo playerInfo_F = new PlayerInfo();

    protected TextView textName_C;
    protected TextView textName_D;
    protected TextView textName_E;
    protected TextView textName_F;

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.japan_condition);

        // ビュー準備
        prepareViews();
    }

    /**
     * テキスト設定
     */
    protected void prepareViews() {
        super.prepareViews();

        // プレイヤー情報準備
        textName_C = (TextView) findViewById(R.id.name_C);
        if (textName_C != null) {
            textName_C.setOnClickListener(this);
        }

        textName_D = (TextView) findViewById(R.id.name_D);
        if (textName_D != null) {
            textName_D.setOnClickListener(this);
        }

        textName_E = (TextView) findViewById(R.id.name_E);
        if (textName_E != null) {
            textName_E.setOnClickListener(this);
        }

        textName_F = (TextView) findViewById(R.id.name_F);
        if (textName_F != null) {
            textName_F.setOnClickListener(this);
        }

        // 必要なプレイヤーだけ表示する
        setPlayersDisplay();

        // ラック数
        radioRack5 = (RadioButton) findViewById(R.id.rack5);
        radioRack10 = (RadioButton) findViewById(R.id.rack10);
        radioRack10.setChecked(true); // デフォルト
    }

    private void setPlayersDisplay() {
        textName_C.setVisibility(playerInfo_A.getId() < 0 || playerInfo_B.getId() < 0 ? View.INVISIBLE : View.VISIBLE);
        textName_D.setVisibility(playerInfo_C.getId() < 0 ? View.INVISIBLE : View.VISIBLE);
        textName_E.setVisibility(playerInfo_D.getId() < 0 ? View.INVISIBLE : View.VISIBLE);
        textName_F.setVisibility(playerInfo_E.getId() < 0 ? View.INVISIBLE : View.VISIBLE);
    }

    @Override
    protected MatchInfo getMatchInfoInstance() {
        int playerNum = 2;
        if (playerInfo_F.getId() > 0) {
            playerNum = 6;
        } else if (playerInfo_E.getId() > 0) {
            playerNum = 5;
        } else if (playerInfo_D.getId() > 0) {
            playerNum = 4;
        } else if (playerInfo_C.getId() > 0) {
            playerNum = 3;
        }
        setPlayersInfo(playerNum);
        return new JapanInfo(players, getRackCount());
    }

    private void setPlayersInfo(int playerNum) {
        players = new PlayerInfo[playerNum];

        switch (playerNum) {
        case 6:
            players[5] = playerInfo_F;
        case 5:
            players[4] = playerInfo_E;
        case 4:
            players[3] = playerInfo_D;
        case 3:
            players[2] = playerInfo_C;
        case 2:
            players[1] = playerInfo_B;
        case 1:
            players[0] = playerInfo_A;
        default:
            break;
        }
    }

    private int getRackCount() {
        int ret = 10;
        if (radioRack5.isChecked()) {
            ret = 5;
        } else if (radioRack10.isChecked()) {
            ret = 10;
        }
        return ret;
    }

    /**
     * 入力情報の収集
     */
    @Override
    protected void collectInputCondition() {
        super.collectInputCondition();

    }

    @Override
    public void onClick(View v) {

        if (v.equals(textName_C)) {
            targetText = TARGET_C;
            showEntryList();
        } else if (v.equals(textName_D)) {
            targetText = TARGET_D;
            showEntryList();
        } else if (v.equals(textName_E)) {
            targetText = TARGET_E;
            showEntryList();
        } else if (v.equals(textName_F)) {
            targetText = TARGET_F;
            showEntryList();
        } else {
            super.onClick(v);
        }
    }

    @Override
    protected void showEntryList() {

        makeButtonsDisable();

        if (targetText.equals(TARGET_L)) {
            super.showEntryList();
            return;
        }

        entrySelectDialog = new ColorDialog(this, themeColor);
        entrySelectDialog.setTitle(targetText.equals(TARGET_A) ? getString(R.string.hint_player_A)
                : targetText.equals(TARGET_B) ? getString(R.string.hint_player_B)
                        : targetText.equals(TARGET_C) ? getString(R.string.hint_player_C)
                                : targetText.equals(TARGET_D) ? getString(R.string.hint_player_D)
                                        : targetText.equals(TARGET_E) ? getString(R.string.hint_player_E)
                                                : targetText.equals(TARGET_F) ? getString(R.string.hint_player_F)
                                                        : "");
        if (isAlreadySelectedTarget()) {
            entrySelectDialog.setOkButtonListner(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    se_click04.start();
                    clearPlayer();
                    entrySelectDialog.dismiss();
                    makeButtonsAble();
                }
            }, getString(R.string.clear));
        }
        entrySelectDialog.setCancelButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                entrySelectDialog.dismiss();
                makeButtonsAble();
            }
        }, getString(R.string.cancel));

        ListView entryListView = getEntryListView();

        entryListView.setOnItemClickListener(this);
        entryListView.setLayoutParams(new LayoutParams(ViewSetting.getPixcelFromDip(this, 250), ViewSetting.getPixcelFromDip(this, 140)));
        entryListView.setCacheColorHint(0x00000000);

        entrySelectDialog.setContent(entryListView);
        entrySelectDialog.show();
    }

    @Override
    protected ListView getEntryListView() {
        ListView ret = new ListView(this);
        List<EntryInfo> entryList = new ArrayList<EntryInfo>();
        ArrayAdapter<EntryInfo> entryListAdapter;

        if (targetText.equals(TARGET_L)) {
            ret = super.getEntryListView();
        } else {

            for (EntryInfo entry : playerDao.list()) {
                if (canSelect(entry)) {
                    entryList.add(entry);
                }
            }
            entryListAdapter = new PlayerListAdapter(this, entryList);
            ret.setAdapter(entryListAdapter);
        }
        return ret;
    }

    private boolean canSelect(EntryInfo entry) {
        boolean ret = false;

        if (!entry.getId().equals(playerInfo_A.getId())
                && !entry.getId().equals(playerInfo_B.getId())
                && !entry.getId().equals(playerInfo_C.getId())
                && !entry.getId().equals(playerInfo_D.getId())
                && !entry.getId().equals(playerInfo_E.getId())
                && !entry.getId().equals(playerInfo_F.getId())) {
            ret = true;
        }
        return ret;
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

        if (targetText.equals(TARGET_A) || targetText.equals(TARGET_B) || targetText.equals(TARGET_L)) {
            super.onItemClick(parent, view, position, id);
            return;
        }

        ListView listView = (ListView) parent;
        EntryInfo info = (EntryInfo) listView.getItemAtPosition(position);

        se_select01.start();

        if (targetText.equals(TARGET_C)) {
            playerInfo_C.setId(info.getId());
            playerInfo_C.setName(info.getName());
            playerInfo_C.setFaceType(((PlayerInfo) info).getFaceType());
        } else if (targetText.equals(TARGET_D)) {
            playerInfo_D.setId(info.getId());
            playerInfo_D.setName(info.getName());
            playerInfo_D.setFaceType(((PlayerInfo) info).getFaceType());
        } else if (targetText.equals(TARGET_E)) {
            playerInfo_E.setId(info.getId());
            playerInfo_E.setName(info.getName());
            playerInfo_E.setFaceType(((PlayerInfo) info).getFaceType());
        } else if (targetText.equals(TARGET_F)) {
            playerInfo_F.setId(info.getId());
            playerInfo_F.setName(info.getName());
            playerInfo_F.setFaceType(((PlayerInfo) info).getFaceType());
        }

        updateNames();
        entrySelectDialog.dismiss();
        makeButtonsAble();
    }

    /**
     * すでに選択されているプレイヤーの変更であるか
     */
    private boolean isAlreadySelectedTarget() {
        boolean ret = false;

        if (targetText.equals(TARGET_A)) {
            ret = playerInfo_A.getId() > 0;
        } else if (targetText.equals(TARGET_B)) {
            ret = playerInfo_B.getId() > 0;
        } else if (targetText.equals(TARGET_C)) {
            ret = playerInfo_C.getId() > 0;
        } else if (targetText.equals(TARGET_D)) {
            ret = playerInfo_D.getId() > 0;
        } else if (targetText.equals(TARGET_E)) {
            ret = playerInfo_E.getId() > 0;
        } else if (targetText.equals(TARGET_F)) {
            ret = playerInfo_F.getId() > 0;
        }
        return ret;
    }

    /**
     * プレイヤーをクリアする場合、上につめる
     */
    private void clearPlayer() {
        if (targetText.equals(TARGET_A)) {
            playerInfo_A = playerInfo_B;
            playerInfo_B = playerInfo_C;
            playerInfo_C = playerInfo_D;
            playerInfo_D = playerInfo_E;
            playerInfo_E = playerInfo_F;
            playerInfo_F = new PlayerInfo();
        } else if (targetText.equals(TARGET_B)) {
            playerInfo_B = playerInfo_C;
            playerInfo_C = playerInfo_D;
            playerInfo_D = playerInfo_E;
            playerInfo_E = playerInfo_F;
            playerInfo_F = new PlayerInfo();
        } else if (targetText.equals(TARGET_C)) {
            playerInfo_C = playerInfo_D;
            playerInfo_D = playerInfo_E;
            playerInfo_E = playerInfo_F;
            playerInfo_F = new PlayerInfo();
        } else if (targetText.equals(TARGET_D)) {
            playerInfo_D = playerInfo_E;
            playerInfo_E = playerInfo_F;
            playerInfo_F = new PlayerInfo();
        } else if (targetText.equals(TARGET_E)) {
            playerInfo_E = playerInfo_F;
            playerInfo_F = new PlayerInfo();
        } else if (targetText.equals(TARGET_F)) {
            playerInfo_F = new PlayerInfo();
        }
        updateNames();
    }

    @Override
    protected void makeButtonsDisable() {
        textName_A.setEnabled(false);
        textName_B.setEnabled(false);
        textName_C.setEnabled(false);
        textName_D.setEnabled(false);
        textName_E.setEnabled(false);
        textName_F.setEnabled(false);
        textLocation.setEnabled(false);
    }

    @Override
    protected void makeButtonsAble() {
        textName_A.setEnabled(true);
        textName_B.setEnabled(true);
        textName_C.setEnabled(true);
        textName_D.setEnabled(true);
        textName_E.setEnabled(true);
        textName_F.setEnabled(true);
        textLocation.setEnabled(true);
    }

    @Override
    protected void updateNames() {

        if (playerInfo_A.getId() > 0) {
            textName_A.setText(playerInfo_A.getName());
            textName_A.setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(playerInfo_A.getFaceType()).getMiniId(), 0, 0, 0);
        } else {
            textName_A.setText("");
            textName_A.setCompoundDrawablesWithIntrinsicBounds(R.drawable.user_icon, 0, 0, 0);
        }

        if (textName_B != null && playerInfo_B.getId() > 0) {
            textName_B.setText(playerInfo_B.getName());
            textName_B.setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(playerInfo_B.getFaceType()).getMiniId(), 0, 0, 0);
        } else {
            textName_B.setText("");
            textName_B.setCompoundDrawablesWithIntrinsicBounds(R.drawable.user_icon, 0, 0, 0);
        }

        if (textName_C != null && playerInfo_C.getId() > 0) {
            textName_C.setText(playerInfo_C.getName());
            textName_C.setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(playerInfo_C.getFaceType()).getMiniId(), 0, 0, 0);
        } else {
            textName_C.setText("");
            textName_C.setCompoundDrawablesWithIntrinsicBounds(R.drawable.user_icon, 0, 0, 0);
        }

        if (textName_D != null && playerInfo_D.getId() > 0) {
            textName_D.setText(playerInfo_D.getName());
            textName_D.setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(playerInfo_D.getFaceType()).getMiniId(), 0, 0, 0);
        } else {
            textName_D.setText("");
            textName_D.setCompoundDrawablesWithIntrinsicBounds(R.drawable.user_icon, 0, 0, 0);
        }

        if (textName_E != null && playerInfo_E.getId() > 0) {
            textName_E.setText(playerInfo_E.getName());
            textName_E.setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(playerInfo_E.getFaceType()).getMiniId(), 0, 0, 0);
        } else {
            textName_E.setText("");
            textName_E.setCompoundDrawablesWithIntrinsicBounds(R.drawable.user_icon, 0, 0, 0);
        }

        if (textName_F != null && playerInfo_F.getId() > 0) {
            textName_F.setText(playerInfo_F.getName());
            textName_F.setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(playerInfo_F.getFaceType()).getMiniId(), 0, 0, 0);
        } else {
            textName_F.setText("");
            textName_F.setCompoundDrawablesWithIntrinsicBounds(R.drawable.user_icon, 0, 0, 0);
        }

        if (locationInfo.getId() > 0) {
            textLocation.setText(locationInfo.getName());
        }

        setPlayersDisplay();
    }
}
