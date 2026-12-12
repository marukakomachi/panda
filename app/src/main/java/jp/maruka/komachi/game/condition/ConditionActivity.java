package jp.maruka.komachi.game.condition;

import java.util.List;

import jp.maruka.komachi.GameSelectActivity;
import jp.maruka.komachi.PandaActivity;
import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.db.data.GameInfo;
import jp.maruka.komachi.db.data.LocationInfo;
import jp.maruka.komachi.db.data.PlayerInfo;
import jp.maruka.komachi.entry.LocationListActivity;
import jp.maruka.komachi.entry.LocationListAdapter;
import jp.maruka.komachi.entry.PlayerListActivity;
import jp.maruka.komachi.entry.PlayerListAdapter;
import jp.maruka.komachi.game.data.MatchInfo;
import jp.maruka.komachi.view.ColorDialog;
import jp.maruka.komachi.view.util.ViewSetting;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.view.View.OnTouchListener;
import android.view.ViewGroup.LayoutParams;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

public abstract class ConditionActivity extends PandaActivity implements OnClickListener, OnLongClickListener, OnTouchListener, OnItemClickListener {

    protected GameInfo selectedGame;

    /** 入力情報 */
    protected MatchInfo inputCondition;
    protected PlayerInfo playerInfo_A = new PlayerInfo();
    protected PlayerInfo playerInfo_B = new PlayerInfo();
    protected LocationInfo locationInfo = new LocationInfo();
    protected String targetText;
    protected static final String TARGET_A = "A";
    protected static final String TARGET_B = "B";
    protected static final String TARGET_L = "L";

    /** 固定情報 */
    private static final int maxInning = 100;
    private ImageView logoGame;
    private TextView btnGameStart;

    /** 名前 */
    protected TextView textName_A;
    protected TextView textName_B;
    protected ColorDialog entrySelectDialog;

    /** セット数、ポイント数 */
    protected TextView textRaceTo;
    private ImageView btnRaceToPlus;
    private ImageView btnRaceToMinus;

    /** ハンデ */
    protected TextView textHandi_A;
    protected TextView textHandi_B;

    /** スキルレベル */
    protected TextView textSk_A;
    protected TextView textSk_B;
    private ImageView btnSkPlus_A;
    private ImageView btnSkminus_A;
    private ImageView btnSkPlus_B;
    private ImageView btnSkminus_B;

    /** イニング */
    protected TextView textInning;
    private ImageView btnInningPlus;
    private ImageView btnInningMinus;

    /** 場所 */
    protected TextView textLocation;

    /** 長押しスレッド用 */
    private String countTarget;
    private Thread timer_thread;
    private int plus_minus = 0;
    private boolean onFastCount = false;

    /** 確認ダイアログ */
    private ColorDialog confirmDialog;

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // 引継ぎ情報取得
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            // ゲーム情報
            String gameName = extras.getString(getString(R.string.key_game_kind));
            selectedGame = gameDao.getGameInfo(gameName);
        }
    }

    /**
     * テキスト設定
     */
    protected void prepareViews() {

        logoGame = (ImageView) findViewById(R.id.gameKind);
        logoGame.setImageResource(selectedGame.getLogoId());

        textName_A = (TextView) findViewById(R.id.name_A);
        if (textName_A != null) {
            textName_A.setOnClickListener(this);
        }

        textName_B = (TextView) findViewById(R.id.name_B);
        if (textName_B != null) {
            textName_B.setOnClickListener(this);
        }

        textRaceTo = (TextView) findViewById(R.id.setCountTotal);

        textInning = (TextView) findViewById(R.id.textInning);

        textHandi_A = (TextView) findViewById(R.id.handi_A);
        if (textHandi_A != null) {
            textHandi_A.setOnClickListener(this);
            textHandi_A.setOnLongClickListener(this);
            textHandi_A.setOnTouchListener(this);
        }

        textHandi_B = (TextView) findViewById(R.id.handi_B);
        if (textHandi_B != null) {
            textHandi_B.setOnClickListener(this);
            textHandi_B.setOnLongClickListener(this);
            textHandi_B.setOnTouchListener(this);
        }

        textSk_A = (TextView) findViewById(R.id.sk_A);
        textSk_B = (TextView) findViewById(R.id.sk_B);

        textLocation = (TextView) findViewById(R.id.location);
        textLocation.setOnClickListener(this);

        btnGameStart = (TextView) findViewById(R.id.btn_game_start);
        btnGameStart.setCompoundDrawablesWithIntrinsicBounds(0, selectedGame.getStartIconId(), 0, 0);
        btnGameStart.setOnClickListener(this);

        btnRaceToMinus = (ImageView) findViewById(R.id.btn_setCount_minus);
        if (btnRaceToMinus != null) {
            btnRaceToMinus.setOnClickListener(this);
            btnRaceToMinus.setOnLongClickListener(this);
            btnRaceToMinus.setOnTouchListener(this);
        }

        btnRaceToPlus = (ImageView) findViewById(R.id.btn_setCount_plus);
        if (btnRaceToPlus != null) {
            btnRaceToPlus.setOnClickListener(this);
            btnRaceToPlus.setOnLongClickListener(this);
            btnRaceToPlus.setOnTouchListener(this);
        }

        btnInningMinus = (ImageView) findViewById(R.id.btn_inning_minus);
        if (btnInningMinus != null) {
            btnInningMinus.setOnClickListener(this);
            btnInningMinus.setOnLongClickListener(this);
            btnInningMinus.setOnTouchListener(this);
        }

        btnInningPlus = (ImageView) findViewById(R.id.btn_inning_plus);
        if (btnInningPlus != null) {
            btnInningPlus.setOnClickListener(this);
            btnInningPlus.setOnLongClickListener(this);
            btnInningPlus.setOnTouchListener(this);
        }

        btnSkminus_A = (ImageView) findViewById(R.id.btn_sk_minus_A);
        if (btnSkminus_A != null) {
            btnSkminus_A.setOnClickListener(this);
            btnSkminus_A.setOnLongClickListener(this);
            btnSkminus_A.setOnTouchListener(this);
        }

        btnSkPlus_A = (ImageView) findViewById(R.id.btn_sk_plus_A);
        if (btnSkPlus_A != null) {
            btnSkPlus_A.setOnClickListener(this);
            btnSkPlus_A.setOnLongClickListener(this);
            btnSkPlus_A.setOnTouchListener(this);
        }

        btnSkminus_B = (ImageView) findViewById(R.id.btn_sk_minus_B);
        if (btnSkminus_B != null) {
            btnSkminus_B.setOnClickListener(this);
            btnSkminus_B.setOnLongClickListener(this);
            btnSkminus_B.setOnTouchListener(this);
        }

        btnSkPlus_B = (ImageView) findViewById(R.id.btn_sk_plus_B);
        if (btnSkPlus_B != null) {
            btnSkPlus_B.setOnClickListener(this);
            btnSkPlus_B.setOnLongClickListener(this);
            btnSkPlus_B.setOnTouchListener(this);
        }
    }

    /**
     * RaceTo--
     */
    private void minusRaceTo() {
        Integer raceTo = getRaceTo();
        Integer handi_A = getHandi_A();
        Integer handi_B = getHandi_B();

        if (raceTo - 1 > 0) {
            raceTo--;
            if (handi_A >= raceTo) {
                handiB_Plus();
            } else if (handi_B >= raceTo) {
                handiA_Plus();
            }
        }
        textRaceTo.setText(raceTo.toString());
    }

    /**
     * RaceTo++
     */
    private void plusRaceTo() {
        Integer raceTo = getRaceTo();
        textRaceTo.setText(String.valueOf(countPlus(raceTo)));
    }

    protected Integer getRaceTo() {
        return Integer.parseInt(textRaceTo.getText().toString());
    }

    /**
     * ハンデＡ++
     */
    private void handiA_Plus() {
        Integer raceTo = getRaceTo();
        Integer handi_A = getHandi_A();
        Integer handi_B = getHandi_B();

        if (handi_B > 0) {
            handi_B--;
        } else {
            handi_A++;
            if (handi_A + 1 > raceTo) {
                handi_A--;
            }
        }

        setHandi(handi_A, handi_B);
    }

    /**
     * ハンデＢ++
     */
    private void handiB_Plus() {
        Integer raceTo = getRaceTo();
        Integer handi_A = getHandi_A();
        Integer handi_B = getHandi_B();

        if (handi_A > 0) {
            handi_A--;
        } else {
            handi_B++;
            if (handi_B + 1 > raceTo) {
                handi_B--;
            }
        }

        setHandi(handi_A, handi_B);
    }

    protected Integer getHandi_A() {
        String handiAStr = textHandi_A.getText().toString();
        return handiAStr.equals(getString(R.string.nohandi)) ? 0 : Integer.valueOf(replacePlus(handiAStr));
    }

    protected Integer getHandi_B() {
        String handiBStr = textHandi_B.getText().toString();
        return handiBStr.equals(getString(R.string.nohandi)) ? 0 : Integer.valueOf(replacePlus(handiBStr));
    }

    protected void setHandi(Integer handi_A, Integer handi_B) {
        textHandi_A.setText(handi_A.equals(0) ? "-" : "+" + handi_A.toString());
        textHandi_B.setText(handi_B.equals(0) ? "-" : "+" + handi_B.toString());
    }

    private String replacePlus(String target) {
        String ret = null;
        if (target.startsWith("+")) {
            ret = target.replace("+", "");
        } else {
            ret = target;
        }
        return ret;
    }

    /**
     * イニング--
     */
    private void inningMinus() {
        int inning = getInning();
        textInning.setText(String.valueOf(countMinus(inning)));
    }

    /**
     * イニング++
     */
    private void inningPlus() {
        int inning = getInning();
        if (inning < maxInning) {
            inning++;
        }
        textInning.setText(String.valueOf(inning));
    }

    private Integer getInning() {
        return Integer.parseInt(textInning.getText().toString());
    }

    /**
     * スキルレベルA--
     */
    private void skMinus_A() {
        int sklevel = Integer.parseInt(textSk_A.getText().toString());
        textSk_A.setText(String.valueOf(countMinus(sklevel)));
    }

    /**
     * スキルレベルB--
     */
    private void skMinus_B() {
        int sklevel = Integer.parseInt(textSk_B.getText().toString());
        textSk_B.setText(String.valueOf(countMinus(sklevel)));
    }

    /**
     * スキルレベルA++
     */
    private void skPlus_A() {
        int sklevel = Integer.parseInt(textSk_A.getText().toString());
        textSk_A.setText(String.valueOf(countPlus(sklevel)));
    }

    /**
     * スキルレベルB++
     */
    private void skPlus_B() {
        int sklevel = Integer.parseInt(textSk_B.getText().toString());
        textSk_B.setText(String.valueOf(countPlus(sklevel)));
    }

    private int countPlus(int count) {
        if (count < selectedGame.getMaxPoint()) {
            count++;
        }
        return count;
    }

    /**
     * 0以下にならないようにデクリメント
     *
     * @param count
     * @return
     */
    private int countMinus(int count) {
        if (count > 1) {
            count--;
        }
        return count;
    }

    /**
     * ゲーム開始
     */
    protected void startMatch() {
        // 入力情報収集
        collectInputCondition();

        if (isPlayerInputOk()) {
            se_click01.start();
            startConfirm();

        } else {
            se_error.start();
            Toast toast = Toast.makeText(getApplicationContext(), getString(R.string.toast_input_player), Toast.LENGTH_SHORT);
            toast.show();
        }
    }

    /**
     * 開始の確認（条件チェックをうながす）
     */
    private void startConfirm() {

        // 確認ダイアログ生成
        confirmDialog = new ColorDialog(this, themeColor);
        confirmDialog.setTitle(getString(R.string.ready));
        confirmDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_start.start();
                // 遷移
                Intent nextIntent = new Intent(ConditionActivity.this, selectedGame.getGameActivity());
                nextIntent.putExtra(getString(R.string.key_game_condition), inputCondition);
                startActivity(nextIntent);

                confirmDialog.dismiss();
                ConditionActivity.this.finish();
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

    boolean isPlayerInputOk() {
        return inputCondition.getPlayerInfo_A().getId() > 0
                && (inputCondition.getPlayerInfo_B().getId() > 0 || selectedGame.getName().equals(getString(R.string.game_bowlliard)));
    }

    /**
     * 入力情報の収集
     */
    protected void collectInputCondition() {

        inputCondition = getMatchInfoInstance();

        inputCondition.setGameKind(selectedGame.getName());

        inputCondition.setLocationInfo(locationInfo);

        if (textHandi_A != null) {
            playerInfo_A.setGoalPoint(getRaceTo() - getHandi_A());
            playerInfo_A.setPlusWin(getHandi_A());
            playerInfo_B.setGoalPoint(getRaceTo() - getHandi_B());
            playerInfo_B.setPlusWin(getHandi_B());
        } else if (textSk_A != null) {
            playerInfo_A.setSkl(Integer.parseInt(textSk_A.getText().toString()));
            playerInfo_B.setSkl(Integer.parseInt(textSk_B.getText().toString()));
        }
        inputCondition.setPlayerInfo_A(playerInfo_A);
        inputCondition.setPlayerInfo_B(playerInfo_B);
    }

    /**
     * ゲーム情報インスタンスの取得
     *
     * @return
     */
    abstract protected MatchInfo getMatchInfoInstance();

    /**
     * 入力情報の設定
     */
    protected void setInputCondition() {
        locationInfo = inputCondition.getLocationInfo();
        playerInfo_A = inputCondition.getPlayerInfo_A();
        playerInfo_B = inputCondition.getPlayerInfo_B();
        updateNames();

        if (textInning != null) {
            textInning.setText(inputCondition.getMaxInning().toString());
        }

        if (textHandi_A != null) {
            int point_A = playerInfo_A.getGoalPoint();
            int point_B = playerInfo_B.getGoalPoint();
            Integer raceTo = point_A >= point_B ? point_A : point_B;
            textRaceTo.setText(raceTo.toString());

            Integer handi_A = raceTo - playerInfo_A.getGoalPoint();
            Integer handi_B = raceTo - playerInfo_B.getGoalPoint();
            setHandi(handi_A, handi_B);
        }

        if (textSk_A != null) {
            textSk_A.setText(playerInfo_A.getSkl().toString());
            textSk_B.setText(playerInfo_B.getSkl().toString());
        }
    }

    @Override
    public void onClick(View v) {

        if (!v.equals(btnGameStart)) {
            se_click01.start();
        }

        if (v.equals(btnRaceToMinus)) {
            minusRaceTo();
        } else if (v.equals(btnRaceToPlus)) {
            plusRaceTo();
        } else if (v.equals(textHandi_A)) {
            handiA_Plus();
        } else if (v.equals(textHandi_B)) {
            handiB_Plus();
        } else if (v.equals(btnInningMinus)) {
            inningMinus();
        } else if (v.equals(btnInningPlus)) {
            inningPlus();
        } else if (v.equals(btnGameStart)) {
            startMatch();
        } else if (v.equals(btnSkminus_A)) {
            skMinus_A();
        } else if (v.equals(btnSkPlus_A)) {
            skPlus_A();
        } else if (v.equals(btnSkminus_B)) {
            skMinus_B();
        } else if (v.equals(btnSkPlus_B)) {
            skPlus_B();
        } else if (v.equals(textName_A)) {
            targetText = TARGET_A;
            showEntryList();
        } else if (v.equals(textName_B)) {
            targetText = TARGET_B;
            showEntryList();
        } else if (v.equals(textLocation)) {
            targetText = TARGET_L;
            showEntryList();
        }
    }

    protected void showEntryList() {

        makeButtonsDisable();

        entrySelectDialog = new ColorDialog(this, themeColor);
        entrySelectDialog.setTitle(targetText.equals(TARGET_A) ? getString(R.string.hint_player_A)
                : targetText.equals(TARGET_B) ? getString(R.string.hint_player_B)
                        : getString(R.string.hint_location));
        entrySelectDialog.setBackPressEnable(false);
        entrySelectDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click01.start();
                entrySelectDialog.dismiss();
                goListMenu();
                makeButtonsAble();
            }
        }, getString(R.string.alert_title_add));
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

    protected ListView getEntryListView() {
        ListView ret = new ListView(this);
        List<EntryInfo> entryList;
        ArrayAdapter<EntryInfo> entryListAdapter;

        if (targetText.equals(TARGET_L)) {
            entryList = locationDao.list();
            entryListAdapter = new LocationListAdapter(this, entryList);
        } else {
            entryList = playerDao.list();
            for (int i = 0; i < entryList.size(); i++) {
                if (entryList.get(i).getId() == (targetText.equals(TARGET_B) ? playerInfo_A.getId() : playerInfo_B.getId())) {
                    entryList.remove(i);
                    break;
                }
            }
            entryListAdapter = new PlayerListAdapter(this, entryList);
        }
        ret.setAdapter(entryListAdapter);

        return ret;
    }

    private void goListMenu() {
        Intent nextIntent = new Intent(this, targetText.equals(TARGET_L) ? LocationListActivity.class : PlayerListActivity.class);
        startActivity(nextIntent);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        ListView listView = (ListView) parent;
        EntryInfo info = (EntryInfo) listView.getItemAtPosition(position);

        se_select01.start();

        if (targetText.equals(TARGET_A)) {
            playerInfo_A.setId(info.getId());
            playerInfo_A.setName(info.getName());
            playerInfo_A.setFaceType(((PlayerInfo) info).getFaceType());
        } else if (targetText.equals(TARGET_B)) {
            playerInfo_B.setId(info.getId());
            playerInfo_B.setName(info.getName());
            playerInfo_B.setFaceType(((PlayerInfo) info).getFaceType());
        } else if (targetText.equals(TARGET_L)) {
            locationInfo.setId(info.getId());
            locationInfo.setName(info.getName());
        }

        updateNames();
        entrySelectDialog.dismiss();
        makeButtonsAble();
    }

    protected void makeButtonsDisable() {
        textName_A.setEnabled(false);
        if (textName_B != null)
            textName_B.setEnabled(false);
        textLocation.setEnabled(false);
    }

    protected void makeButtonsAble() {
        textName_A.setEnabled(true);
        if (textName_B != null)
            textName_B.setEnabled(true);
        textLocation.setEnabled(true);
    }

    protected void updateNames() {
        if (textName_A != null && playerInfo_A.getId() > 0) {
            textName_A.setText(playerInfo_A.getName());
            textName_A.setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(playerInfo_A.getFaceType()).getMiniId(), 0, 0, 0);
        }

        if (textName_B != null && playerInfo_B.getId() > 0) {
            textName_B.setText(playerInfo_B.getName());
            textName_B.setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(playerInfo_B.getFaceType()).getMiniId(), 0, 0, 0);
        }

        if (locationInfo.getId() > 0) {
            textLocation.setText(locationInfo.getName());
        }
    }

    @Override
    public boolean onLongClick(View v) {

        if (v.equals(btnRaceToMinus) || v.equals(btnInningMinus) || v.equals(textHandi_A) || v.equals(btnSkminus_A) || v.equals(btnSkminus_B)) {
            plus_minus = -1;
        } else if (v.equals(btnRaceToPlus) || v.equals(btnInningPlus) || v.equals(textHandi_B) || v.equals(btnSkPlus_A) || v.equals(btnSkPlus_B)) {
            plus_minus = 1;
        }

        if (v.equals(btnRaceToMinus) || v.equals(btnRaceToPlus)) {
            countTarget = "R";
        } else if (v.equals(btnInningMinus) || v.equals(btnInningPlus)) {
            countTarget = "I";
        } else if (v.equals(textHandi_A) || v.equals(textHandi_B)) {
            countTarget = "H";
        } else if (v.equals(btnSkminus_A) || v.equals(btnSkPlus_A)) {
            countTarget = "SA";
        } else if (v.equals(btnSkminus_B) || v.equals(btnSkPlus_B)) {
            countTarget = "SB";
        } else {
            return false;
        }

        onFastCount = true;
        timer_thread = new Thread(timer);
        timer_thread.start();

        return false;
    }

    public boolean onTouch(View v, MotionEvent event) {

        int action = event.getAction();
        switch (action) {
        case MotionEvent.ACTION_DOWN:
            break;
        case MotionEvent.ACTION_UP:
            onFastCount = false;
            // 終了通知
            handler.sendEmptyMessage(0);

            break;
        }
        return false;
    }

    /**
     * カウントスレッド
     */
    private Runnable timer = new Runnable() {

        @Override
        public void run() {

            while (onFastCount) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    ;
                }

                handler.post(
                        new Runnable() {
                            @Override
                            public void run() {

                                if (countTarget.equals("R")) {
                                    if (plus_minus == -1) {
                                        minusRaceTo();
                                    } else if (plus_minus == 1) {
                                        plusRaceTo();
                                    }

                                } else if (countTarget.equals("I")) {
                                    if (plus_minus == -1) {
                                        inningMinus();
                                    } else if (plus_minus == 1) {
                                        inningPlus();
                                    }
                                } else if (countTarget.equals("H")) {
                                    if (plus_minus == -1) {
                                        handiA_Plus();
                                    } else if (plus_minus == 1) {
                                        handiB_Plus();
                                    }
                                } else if (countTarget.equals("SA")) {
                                    if (plus_minus == -1) {
                                        skMinus_A();
                                    } else if (plus_minus == 1) {
                                        skPlus_A();
                                    }
                                } else if (countTarget.equals("SB")) {
                                    if (plus_minus == -1) {
                                        skMinus_B();
                                    } else if (plus_minus == 1) {
                                        skPlus_B();
                                    }
                                }
                            }
                        }
                        );
            }
        }
    };

    /**
     * カウントスレッドハンドラ
     */
    private Handler handler = new Handler() {
        public void handleMessage(Message msg) {
            if (timer_thread != null) {
                timer_thread.interrupt();
                timer_thread = null;
            }
        }
    };

    /**
     * 画面が消える時に状態を保存する
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        collectInputCondition();
        outState.putSerializable(getString(R.string.key_game_info), inputCondition);
    }

    /**
     * 画面が戻った時に復元する
     */
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.inputCondition = (MatchInfo) savedInstanceState.getSerializable(getString(R.string.key_game_info));
        setInputCondition();
    }

    /**
     * バックキーが押されるときの対応
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode != KeyEvent.KEYCODE_BACK) {
            return super.onKeyDown(keyCode, event);
        } else {
            backToGameSelect();
            return false;
        }
    }

    private void backToGameSelect() {
        // 遷移
        Intent nextIntent = new Intent(this, GameSelectActivity.class);
        startActivity(nextIntent);
        ConditionActivity.this.finish();
    }
}
