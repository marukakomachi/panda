package jp.maruka.komachi.game;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import jp.maruka.komachi.PandaActivity;
import jp.maruka.komachi.R;
import jp.maruka.komachi.db.SqlHelper;
import jp.maruka.komachi.db.access.HistoryInfoDao;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.db.data.HistoryInfo;
import jp.maruka.komachi.game.data.MatchInfo;
import jp.maruka.komachi.sound.SoundEffectManager;
import jp.maruka.komachi.view.ColorDialog;
import jp.maruka.komachi.view.util.StringUtil;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.preference.PreferenceManager;

public abstract class MatchActivity extends PandaActivity implements OnClickListener {

    MatchInfo matchInfo;

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm");

    /** 各フィールド */
    LinearLayout linearFooter;
    TextView btnUndo;
    TextView btnLight;
    TextView btnShare;
    TextView btnQuit;

    ImageView imgUser1;
    ImageView imgUser2;

    /** 各情報 */
    TextView textDate;
    TextView textLocation;

    TextView btnRematch;
    TextView totalTime;

    /** ダイアログ */
    ColorDialog confirmDialog; // 開始確認
    ColorDialog waitDialog; // 共有待ち
    ColorDialog quitDialog; // ゲーム終了
    ColorDialog rematchDialog; // 再試合

    /** 共有ボタンの待ち時間用 */
    final static int REQUEST_CODE = 1;

    /** 遷移状態判定 */
    boolean isResume = true; // 再開か
    boolean isHistory = false; // 履歴参照か

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        isBlackTheme = prefs.getString(
                getString(R.string.config_base_color),
                getString(R.string.base_color_black)
        ).equals(getString(R.string.base_color_black));
        setTheme(isBlackTheme ? R.style.game_theme_black : R.style.game_theme_light);

        super.onCreate(savedInstanceState);

        // 引継ぎ情報の設定
        prepareExtras();

        // 再開ではない
        isResume = false;
    }

    @Override
    protected boolean usesNotebookBackground() {
        return false;
    }

    @Override
    protected boolean usesLightSystemBars() {
        return !isBlackTheme;
    }

    /**
     * Activityの表示時に呼ばれる
     */
    @Override
    protected void onResume() {
        super.onResume();

        if (isResume) {
            // 履歴の最新を取得
            getMatchInfoFromHistoryTable();
        }
        setScreenBackLight();
    }

    private void getMatchInfoFromHistoryTable() {

        if (historyDao == null) {
            historyDao = new HistoryInfoDao(this);
        }

        HistoryInfo history = (HistoryInfo) historyDao.loadLatest();
        if (history != null) {
            // 履歴情報を画面に反映
            matchInfo = (MatchInfo) SqlHelper.deserializeObject(history.getState());

            // ゲーム情報メモリが消滅している場合を考慮して、ＩＤを再付与する。
            matchInfo.setHistoryId(history.getId());
        }
    }

    protected void showHistoryView() {
        if (btnRematch != null) {
            btnRematch.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * バックライトの設定
     */
    protected void setScreenBackLight() {
        if (matchInfo == null) {
            return;
        }
        if (matchInfo.getKeepScreenOn() == null) {
            boolean defaultKeepOn = sharedPreferences == null
                    || sharedPreferences.getBoolean(getString(R.string.config_screen_wake), true);
            matchInfo.setKeepScreenOn(defaultKeepOn ? MatchInfo.SCREEN_ON : MatchInfo.SCREEN_OFF);
        }

        boolean keepScreenOn = MatchInfo.SCREEN_ON.equals(matchInfo.getKeepScreenOn());
        if (keepScreenOn) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        if (btnLight != null) {
            btnLight.setCompoundDrawablesWithIntrinsicBounds(0, (keepScreenOn ? R.drawable.on_icon : R.drawable.off_icon), 0, 0);
        }
    }

    /**
     * 引継ぎ情報の設定
     *
     * 1.ゲーム条件画面からの遷移：key_game_condition<BR>
     * 2.ゲーム再開ボタンからの遷移：key_from_main<BR>
     * 3.onStopの後に再開する場合：遷移情報なし<BR>
     *
     */
    protected void prepareExtras() {

        // ゲーム情報を受け取ったか
        if (getIntent().hasExtra(getString(R.string.key_game_condition))) {
            matchInfo = (MatchInfo) getIntent().getSerializableExtra(getString(R.string.key_game_condition));

            // 履歴詳細の表示か
            if (getIntent().hasExtra(getString(R.string.key_from_history))) {
                isHistory = true;
            }

            // 2度目以降はここに来ないようにクリア
            getIntent().removeExtra(getString(R.string.key_game_condition));
            getIntent().removeExtra(getString(R.string.key_from_history));

        } else {
            // その他の場合はゲーム再開の扱い
            getMatchInfoFromHistoryTable();
        }
    }

    /**
     * 各テキストの設定
     */
    protected void prepareTextViews() {

        textDate = (TextView) findViewById(R.id.date);
        textLocation = (TextView) findViewById(R.id.location);

    }

    /**
     * 可変テキストの表示
     */
    protected void setAllTextInfo() {
        if (matchInfo.getStartDate() == null) {
            matchInfo.setStartDate(sdf.format(new Date()));
        }
        textDate.setText(matchInfo.getStartDate() + " Start");
        textLocation.setText(matchInfo.getLocationInfo().getId() > 0
                ? "at " + matchInfo.getLocationInfo().getName()
                : "");
    }

    /**
     * 各フィールドの設定
     */
    protected void prepareFields() {

        imgUser1 = (ImageView) findViewById(R.id.imgUser1);
        imgUser2 = (ImageView) findViewById(R.id.imgUser2);

        linearFooter = (LinearLayout) findViewById(R.id.footer);
        linearFooter.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));

        btnUndo = (TextView) findViewById(R.id.btn_undo);
        btnUndo.setOnClickListener(this);
        btnUndo.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.undo_icon, 0, 0);
        btnUndo.setVisibility(isHistory ? View.INVISIBLE : View.VISIBLE);
        btnLight = (TextView) findViewById(R.id.btn_light);
        btnLight.setOnClickListener(this);
        btnLight.setVisibility(isHistory ? View.INVISIBLE : View.VISIBLE);
        btnQuit = (TextView) findViewById(R.id.btn_quit);
        btnQuit.setOnClickListener(this);
        btnQuit.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.coffe_cup_icon, 0, 0);
        btnShare = (TextView) findViewById(R.id.btn_share);
        btnShare.setOnClickListener(this);
        btnShare.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.share_2_icon, 0, 0);
        btnShare.setVisibility(isHistory ? View.INVISIBLE : View.VISIBLE);

        btnRematch = (TextView) findViewById(R.id.new_game);
        btnRematch.setOnClickListener(this);
        btnRematch.setCompoundDrawablesWithIntrinsicBounds(isBlackTheme ? R.drawable.hand_2_icon_white : R.drawable.hand_2_icon, 0, 0, 0);
        totalTime = (TextView) findViewById(R.id.totalTime);
        totalTime.setCompoundDrawablesWithIntrinsicBounds(0, isBlackTheme ? R.drawable.clock_icon_white : R.drawable.clock_icon, 0, 0);
    }

    /**
     * トータル時間をセット endDateが取れない場合は00:00
     */
    protected void setTotalTime() {
        String totalTimeStr = "00:00";

        if (matchInfo.getEndDate() != null && matchInfo.getStartDate() != null) {

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");

            Calendar start = StringUtil.toCalendar(matchInfo.getStartDate());
            Calendar end = StringUtil.toCalendar(matchInfo.getEndDate());
            Calendar c = Calendar.getInstance();

            // 差分を求めてUTC+9:00を引く
            long sa = end.getTimeInMillis() - start.getTimeInMillis() - c.getTimeZone().getRawOffset();
            c.setTimeInMillis(sa);

            totalTimeStr = sdf.format(c.getTime());
        }
        totalTime.setText(totalTimeStr);
    }

    /**
     * 顔アイコンの制御
     */
    protected void setFaceIcon() {
        if (matchInfo.isGameSet()) {
            if (matchInfo.winsA()) {
                imgUser1.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_A().getFaceType()).getSmailId());
                imgUser2.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_B().getFaceType()).getCryingId());
            } else if (matchInfo.winsB()) {
                imgUser1.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_A().getFaceType()).getCryingId());
                imgUser2.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_B().getFaceType()).getSmailId());
            } else {
                imgUser1.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_A().getFaceType()).getCryingId());
                imgUser2.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_B().getFaceType()).getCryingId());
            }
        } else {
            imgUser1.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_A().getFaceType()).getNormalId());
            imgUser2.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_B().getFaceType()).getNormalId());
        }
    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {

        pauseSound();

        if (v.equals(btnUndo)) {
            se_click01.start();
            undo();
        } else if (v.equals(btnLight)) {
            se_click01.start();
            switchLight();
        } else if (v.equals(btnShare)) {
            se_click01.start();
            share(matchInfo.toMessageText());
        } else if (v.equals(btnQuit)) {
            se_click01.start();
            quit();
        }
    }

    protected void pauseSound() {
        SoundEffectManager.getInstance(this).stopInterruptible();
    }

    /**
     * やり直し
     */
    protected void undo() {
    }

    /**
     * バックライトのON,OFF
     */
    protected void switchLight() {
        if (matchInfo == null) {
            return;
        }
        if (MatchInfo.SCREEN_ON.equals(matchInfo.getKeepScreenOn())) {
            matchInfo.setKeepScreenOn(MatchInfo.SCREEN_OFF);
        } else {
            matchInfo.setKeepScreenOn(MatchInfo.SCREEN_ON);
        }
        setScreenBackLight();
    }

    /**
     * 暗黙的 Intent でテキストを共有する
     */
    protected void share(String shareStr) {

        // お待ちくださいダイアログ
        LinearLayout content = (LinearLayout) this.getLayoutInflater().inflate(R.layout.wait_dialog, null);
        waitDialog = new ColorDialog(this, themeColor);
        waitDialog.clearContent();
        waitDialog.setContent(content);
        waitDialog.show();

        Intent intent = new Intent(android.content.Intent.ACTION_SEND);
        intent.setType("text/plain");

        intent.putExtra(Intent.EXTRA_TEXT, shareStr);
        startActivityForResult(Intent.createChooser(intent, getString(R.string.msg_share_file)), REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (waitDialog != null && waitDialog.isShowing()) {
            waitDialog.dismiss();
        }
    }

    /**
     * ゲームを終了する
     */
    protected void quit() {

        // 履歴参照のときはそのまま終了する
        if (isHistory) {
            MatchActivity.this.finish();
        } else {
            if (quitDialog != null && quitDialog.isShowing()) {
                return;
            }

            // 確認ダイアログ生成
            quitDialog = new ColorDialog(this, themeColor);
            quitDialog.setTitle(getString(R.string.msg_game_quit));
            quitDialog.setOkButtonListner(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    se_click01.start();
                    quitDialog.dismiss();
                    MatchActivity.this.finish();
                }
            }, null);
            quitDialog.setCancelButtonListner(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    se_click02.start();
                    quitDialog.cancel();
                }
            }, null);
            quitDialog.setTitle(R.string.msg_game_quit);
            quitDialog.show();
        }
    }

    /**
     * 再ゲーム確認
     */
    protected void rematchConfirm() {

        // 確認ダイアログ生成
        rematchDialog = new ColorDialog(this, themeColor);
        rematchDialog.setTitle(getString(R.string.msg_rematch));
        rematchDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_start.start();

                // ゲームをセーブしてエントリのIDをクリアする
                initGameInfo();

                rematchDialog.dismiss();
                rematch();
            }
        }, null);
        rematchDialog.setCancelButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                rematchDialog.cancel();
            }
        }, null);
        rematchDialog.show();
    }

    abstract void rematch();

    /**
     * 開始の確認（条件チェックをうながす）
     */
    protected void startConfirm() {

        // 確認ダイアログ生成
        confirmDialog = new ColorDialog(this, themeColor);
        confirmDialog.setTitle(getString(R.string.ready));
        confirmDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click03.start();
                startGame();
                confirmDialog.dismiss();
            }
        }, null);
        confirmDialog.setCancelButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                confirmDialog.cancel();
            }
        }, null);

        confirmDialog.show();
    }

    protected void startGame() {
        // 各ゲームで実装
    }

    void initGameInfo() {
        saveGame();
        matchInfo.init();
        matchInfo.setStartDate(sdf.format(new Date()));
    }

    /**
     * 画面が消える時に状態を保存する
     */
    @Override
    protected void onPause() {
        saveGame();
        super.onPause();
    }

    protected void saveGame() {

        if (!isHistory) {
            if (!matchInfo.isGameSet()) {
                matchInfo.setEndDate(sdf.format(new Date()));
            }
            HistoryInfo history = new HistoryInfo(matchInfo);
            history = (HistoryInfo) historyDao.save(history);
            matchInfo.setHistoryId(history.getId());
        }
    }

    @Override
    protected boolean shouldInterceptBack() {
        return !isHistory;
    }

    @Override
    protected void onHandleBack() {
        quit();
    }

    @Override
    public void onDestroy() {
        if (waitDialog != null && waitDialog.isShowing()) {
            waitDialog.dismiss();
        }
        if (quitDialog != null && quitDialog.isShowing()) {
            quitDialog.dismiss();
        }
        super.onDestroy();
    }
}