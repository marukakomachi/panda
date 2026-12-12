package jp.maruka.komachi;

import jp.maruka.komachi.entry.LocationListActivity;
import jp.maruka.komachi.entry.PlayerListActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.LinearLayout;

public class SettingMenuActivity extends PandaActivity implements OnClickListener {

    /** 各フィールド */
    LinearLayout btnPlayerList;
    LinearLayout btnLocationList;
    LinearLayout btnConfig;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.setting_menu);

        // 各ボタン設定
        prepareFields();
    }

    /**
     * 各フィールドの設定
     */
    private void prepareFields() {

        btnPlayerList = (LinearLayout) findViewById(R.id.playerList);
        btnPlayerList.setOnClickListener(this);

        btnLocationList = (LinearLayout) findViewById(R.id.locationList);
        btnLocationList.setOnClickListener(this);

        btnConfig = (LinearLayout) findViewById(R.id.config);
        btnConfig.setOnClickListener(this);
    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {

        se_click01.start();

        Intent nextIntent = null;
        if (v.equals(btnPlayerList)) {
            nextIntent = new Intent(this, PlayerListActivity.class);
        } else if (v.equals(btnLocationList)) {
            nextIntent = new Intent(this, LocationListActivity.class);
        } else if (v.equals(btnConfig)) {
            nextIntent = new Intent(this, ConfigActivity.class);
        }
        startActivity(nextIntent);
    }
}