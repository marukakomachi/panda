package jp.maruka.komachi;

import jp.maruka.komachi.view.ColorDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainMenuActivity extends PandaActivity implements OnClickListener {

    /** 各フィールド */
    LinearLayout btnGame;
    LinearLayout btnSettings;

    /** 終了ダイアログ */
    private ColorDialog quitDialog;

    /** 初期登録ダイアログ */
    private ColorDialog firstResisterDialog;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.main);

        // 各ボタン設定
        prepareFields();
    }

    /**
     * 各フィールドの設定
     */
    private void prepareFields() {

        btnGame = (LinearLayout) findViewById(R.id.game);
        btnGame.setOnClickListener(this);

        btnSettings = (LinearLayout) findViewById(R.id.settings);
        btnSettings.setOnClickListener(this);
    }

    /**
     * ボタンの活性非活性切り替え
     */
    private void switchAbleDisableButton() {
        if (playerDao.count() < 2) {
            btnGame.setVisibility(View.INVISIBLE);
            openFirstResisterDialog();
        } else {
            btnGame.setVisibility(View.VISIBLE);
        }
    }

    private void openFirstResisterDialog() {
        // ダイアログ生成
        firstResisterDialog = new ColorDialog(this, themeColor);
        firstResisterDialog.setTitle(getString(R.string.msg_resister_player));
        firstResisterDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click01.start();
                firstResisterDialog.dismiss();
            }
        }, null);

        TextView text = new TextView(this);
        text.setText(R.string.msg_first_resister);
        text.setTextColor(getResources().getColor(R.color.Black));

        firstResisterDialog.setContent(text);
        firstResisterDialog.show();
    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {

        se_click01.start();

        if (v.equals(btnGame)) {
            Intent nextIntent = new Intent(this, GameMenuActivity.class);
            startActivity(nextIntent);
        } else if (v.equals(btnSettings)) {
            Intent nextIntent = new Intent(this, SettingMenuActivity.class);
            startActivity(nextIntent);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        switchAbleDisableButton();
    }

    /**
     * ゲームを終了する
     */
    protected void quit() {
        if (quitDialog != null && quitDialog.isShowing()) {
            return;
        }
        // 確認ダイアログ生成
        quitDialog = new ColorDialog(this, themeColor);
        quitDialog.setTitle(getString(R.string.msg_exit));
        quitDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click01.start();
                quitDialog.dismiss();
                moveTaskToBack(false);
                MainMenuActivity.this.finish();
            }
        }, null);
        quitDialog.setCancelButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                quitDialog.cancel();
            }
        }, null);
        quitDialog.show();
    }

    @Override
    protected boolean shouldInterceptBack() {
        return true;
    }

    @Override
    protected void onHandleBack() {
        quit();
    }

    @Override
    protected void onDestroy() {
        if (quitDialog != null && quitDialog.isShowing()) {
            quitDialog.dismiss();
        }
        super.onDestroy();
    }
}