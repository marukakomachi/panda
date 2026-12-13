package jp.maruka.komachi.game;

import java.util.Date;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.game.calc.ApaScoreAnalyzer;
import jp.maruka.komachi.game.data.Apa9Info;
import jp.maruka.komachi.view.ColorDialog;
import jp.maruka.komachi.view.util.ViewSetting;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup.LayoutParams;
import android.view.animation.Animation;
import android.view.animation.Animation.AnimationListener;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

public class Apa9Activity extends MatchActivity {

    /** 順序入れ替えメニュー */
    private LinearLayout preGameMenu;
    private TextView btnSwitchOrder;
    private TextView btnStart;

    /** スコア表用 */
    private HorizontalScrollView scoreListView;
    private LinearLayout scoreHeader;
    private LinearLayout scoreAll;
    private InningView[] inningViews;
    private int inningWidth;
    private static final int displayInningNum = 4;

    private class InningView {
        TextView inningNo;
        TextView score_A;
        TextView score_B;
        TextView scoreTotal_A;
        TextView scoreTotal_B;
    }

    /** スコア - 固定部分 */
    private TextView scoreHead;
    private TextView textName_A;
    private TextView textName_B;
    private TextView textGoalPoint_A;
    private TextView textGoalPoint_B;
    private ProgressBar progress_A;
    private ProgressBar progress_B;

    /** 入力メニュー */
    private FrameLayout inputMenu;
    private TextView btnDead;
    private TextView btnShift;
    private TextView btnSafety;
    private TextView textDeadBallCount;

    /** ボールアイコン */
    private BallIcon[] ballIcons = new BallIcon[9];

    /**
     * 球アイコン管理用クラス
     */
    private class BallIcon {
        private ImageView image;
        // private int startX;
        // private int startY;
    };

    /** ボールアイコンリスト */
    private int[] ballIconIds = {
            R.drawable.pool1_mini,
            R.drawable.pool2_mini,
            R.drawable.pool3_mini,
            R.drawable.pool4_mini,
            R.drawable.pool5_mini,
            R.drawable.pool6_mini,
            R.drawable.pool7_mini,
            R.drawable.pool8_mini,
            R.drawable.pool9_mini,
    };

    /** 結果メニュー */
    private LinearLayout resultMenu;
    private TextView textTeamPoint_A;
    private TextView textTeamPoint_B;

    /** 分析 */
    private ColorDialog analyzeDialog;

    /** スコア計算 */
    private ApaScoreAnalyzer asa;

    /** デッドボールカウント */
    private boolean deadMode = false;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.apa9);

        // 各フィールド設定
        prepareFields();

        // テキスト設定
        prepareTextViews();

        // バックライト消灯設定の反映
        setScreenBackLight();
    }

    /**
     * 引継ぎ情報の設定
     *
     */
    protected void prepareExtras() {

        super.prepareExtras();

        asa = new ApaScoreAnalyzer();
        asa.setCondition((Apa9Info) matchInfo);

        matchInfo.getPlayerInfo_A().setGoalPoint(asa.getGoalPoint_A());
        matchInfo.getPlayerInfo_B().setGoalPoint(asa.getGoalPoint_B());
    }

    /**
     * 各テキストの設定
     */
    protected void prepareTextViews() {

        super.prepareTextViews();

        // スコアヘッダ
        scoreHead = (TextView) findViewById(R.id.scoreHead);
        scoreHead.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));

        // 固定情報
        textName_A = (TextView) findViewById(R.id.name_A);
        textGoalPoint_A = (TextView) findViewById(R.id.goalPoint_A);
        textName_B = (TextView) findViewById(R.id.name_B);
        textGoalPoint_B = (TextView) findViewById(R.id.goalPoint_B);

        // スコア表作成
        createScoreListBase();

        // ボタン配置
        createButton();

        // その他
        textTeamPoint_A = (TextView) findViewById(R.id.teamPointA);
        textTeamPoint_B = (TextView) findViewById(R.id.teamPointB);

        setAllTextInfo();
    }

    /**
     * テキストビューの更新
     */
    protected void setAllTextInfo() {

        super.setAllTextInfo();

        textName_A.setText(((Apa9Info) matchInfo).getPlayerInfo_A().getName());
        textName_B.setText(((Apa9Info) matchInfo).getPlayerInfo_B().getName());

        textGoalPoint_A.setText(matchInfo.getPlayerInfo_A().getGoalPoint().toString());
        textGoalPoint_B.setText(matchInfo.getPlayerInfo_B().getGoalPoint().toString());

        progress_A.setMax(matchInfo.getPlayerInfo_A().getGoalPoint());
        progress_B.setMax(matchInfo.getPlayerInfo_B().getGoalPoint());

        setAllScore();
    }

    /**
     * スコア表の作成
     */
    private void createScoreListBase() {

        scoreAll = new LinearLayout(this);
        scoreAll.setOrientation(LinearLayout.HORIZONTAL);
        scoreAll.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        inningViews = new InningView[((Apa9Info) matchInfo).getMaxInning() + 1];
        for (int i = 0; i < ((Apa9Info) matchInfo).getMaxInning(); i++) {

            LinearLayout inning = (LinearLayout) this.getLayoutInflater().inflate(R.layout.straight_score, null);

            inningViews[i] = new InningView();
            // イニング番号
            inningViews[i].inningNo = (TextView) inning.findViewById(R.id.inningNo);
            inningViews[i].inningNo.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
            // スコア
            inningViews[i].score_A = (TextView) inning.findViewById(R.id.score_A);
            inningViews[i].score_B = (TextView) inning.findViewById(R.id.score_B);
            // スコアトータル
            inningViews[i].scoreTotal_A = (TextView) inning.findViewById(R.id.scoreTotal_A);
            inningViews[i].scoreTotal_B = (TextView) inning.findViewById(R.id.scoreTotal_B);

            // イニング番号
            inningViews[i].inningNo.setText(String.valueOf(i + 1));

            scoreAll.addView(inning);
        }
        // ScrollView に View を追加
        scoreListView.addView(scoreAll);

        // 最終イニング用ダミー
        inningViews[((Apa9Info) matchInfo).getMaxInning()] = new InningView();
    }

    /**
     * ボタンの配置
     */
    private void createButton() {

        int scoreInfoHeight = ViewSetting.getPixcelFromDip(this, 135);

        // アイコンのサイズ見積もり
        int ballIconSize = ViewSetting.getPixcelFromDip(this, 50);
        int shiftButtonSize = ViewSetting.getPixcelFromDip(this, 65);
        int footerHeight = ViewSetting.getPixcelFromDip(this, 50);

        // スペース計算
        int spaceH = ViewSetting.getFullWidth(this) - (ballIconSize * 8) - shiftButtonSize;
        int spaceV = ViewSetting.getFullHeight(this) - scoreInfoHeight - footerHeight - ballIconSize;

        // ボタンマージン
        int buttonMargin = spaceH / 10;
        int buttonMarginBottomHigh = 3 * spaceV / 4;
        int buttonMarginBottomLow = 1 * spaceV / 4;

        FrameLayout.LayoutParams buttonLayoutParams;

        // ボールボタン
        for (int i = 0; i < ballIcons.length; i++) {
            ballIcons[i] = new BallIcon();

            ballIcons[i].image = new ImageView(this);
            ballIcons[i].image.setImageResource(ballIconIds[i]);
            ballIcons[i].image.setOnClickListener(this);

            buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.LEFT);
            buttonLayoutParams.setMargins(buttonMargin + ballIconSize * i * 3 / 5, 0, 0,
                    i % 2 == 0 ? buttonMarginBottomHigh : buttonMarginBottomLow);
            ballIcons[i].image.setLayoutParams(buttonLayoutParams);

            inputMenu.addView(ballIcons[i].image);
        }

        // デッドボールアイコン
        btnDead = new TextView(this);
        btnDead.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        btnDead.setGravity(Gravity.CENTER);
        btnDead.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.icon_dead, 0, 0);
        btnDead.setText(getString(R.string.deadBall));
        btnDead.setOnClickListener(this);
        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.RIGHT);
        buttonLayoutParams.setMargins(0, 0, ViewSetting.getPixcelFromDip(this, 60) + shiftButtonSize * 2, ViewSetting.getPixcelFromDip(this, 10));
        btnDead.setLayoutParams(buttonLayoutParams);
        inputMenu.addView(btnDead);

        textDeadBallCount = new TextView(this);
        textDeadBallCount.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 30);
        textDeadBallCount.setGravity(Gravity.CENTER);
        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.RIGHT);
        buttonLayoutParams.setMargins(0, 0, ViewSetting.getPixcelFromDip(this, 25) + shiftButtonSize * 2, ViewSetting.getPixcelFromDip(this, 10));
        textDeadBallCount.setLayoutParams(buttonLayoutParams);
        inputMenu.addView(textDeadBallCount);

        // セーフティボタン
        btnSafety = new TextView(this);
        btnSafety.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        btnSafety.setGravity(Gravity.CENTER);
        btnSafety.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.icon_safty, 0, 0);
        btnSafety.setText(getString(R.string.safety));
        btnSafety.setOnClickListener(this);
        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.RIGHT);
        buttonLayoutParams.setMargins(0, 0, ViewSetting.getPixcelFromDip(this, 15) + shiftButtonSize, ViewSetting.getPixcelFromDip(this, 10));
        btnSafety.setLayoutParams(buttonLayoutParams);
        inputMenu.addView(btnSafety);

        // 次ラックボタン
        btnShift = new TextView(this);
        btnShift.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        btnShift.setGravity(Gravity.CENTER);
        btnShift.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.icon_shift, 0, 0);
        btnShift.setText(getString(R.string.change_player));
        btnShift.setOnClickListener(this);
        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.RIGHT);
        buttonLayoutParams.setMargins(0, 0, ViewSetting.getPixcelFromDip(this, 10), ViewSetting.getPixcelFromDip(this, 10));
        btnShift.setLayoutParams(buttonLayoutParams);
        inputMenu.addView(btnShift);
    }

    /**
     * スコア履歴、Ontable等を更新し、現イニングにフォーカス
     */
    private void setScoreCommon() {
        // フォーカス移動
        focusCurrentInning();

        // デッドボール
        textDeadBallCount.setText(((Apa9Info) matchInfo).getDeadBallCount().toString());

        // プログレスバー
        progress_A.invalidate();
        progress_A.setProgress(((Apa9Info) matchInfo).getTotalPoint_A());
        progress_B.invalidate();
        progress_B.setProgress(((Apa9Info) matchInfo).getTotalPoint_B());

        // アイコンの状態設定
        setIconViews();

        // 顔アイコン
        setFaceIcon();
    }

    /**
     * スコアの更新 更新分のみ
     *
     */
    private void setLastScore() {

        // 最新イニングを更新
        int inning = matchInfo.getInningNo();
        if (inning > 0) {
            inningViews[inning - 1].score_B.setText(((Apa9Info) matchInfo).getInningPoint_B(inning - 1));
            inningViews[inning - 1].scoreTotal_B.setText(((Apa9Info) matchInfo).getTotalPoint_B(inning - 1));
        }
        if (inning < ((Apa9Info) matchInfo).getMaxInning()) {
            // スコア
            inningViews[inning].score_A.setText(((Apa9Info) matchInfo).getInningPoint_A(inning));
            inningViews[inning].score_B.setText(((Apa9Info) matchInfo).getInningPoint_B(inning));
            // スコアトータル
            inningViews[inning].scoreTotal_A.setText(((Apa9Info) matchInfo).getTotalPoint_A(inning));
            inningViews[inning].scoreTotal_B.setText(((Apa9Info) matchInfo).getTotalPoint_B(inning));
        }
        // 次のイニングを空文字に(Undoの考慮)
        if (inning + 1 < ((Apa9Info) matchInfo).getMaxInning()) {
            // スコア
            inningViews[inning + 1].score_A.setText("");
            // スコアトータル
            inningViews[inning + 1].scoreTotal_A.setText("");
        }

        if (matchInfo.isGameSet()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                // ignore
            }
            se_end.start();
            matchInfo.setEndDate(sdf.format(new Date()));
        }

        setScoreCommon();
    }

    /**
     * スコアの更新 全て
     */
    private void setAllScore() {

        // リストビュー更新
        for (int i = 0; i < ((Apa9Info) matchInfo).getMaxInning(); i++) {
            // スコア
            inningViews[i].score_A.setText(((Apa9Info) matchInfo).getInningPoint_A(i));
            inningViews[i].score_B.setText(((Apa9Info) matchInfo).getInningPoint_B(i));

            // スコアトータル
            inningViews[i].scoreTotal_A.setText(((Apa9Info) matchInfo).getTotalPoint_A(i));
            inningViews[i].scoreTotal_B.setText(((Apa9Info) matchInfo).getTotalPoint_B(i));
        }

        setScoreCommon();
    }

    /**
     * 現イニングスコアにフォーカス
     */
    private void focusCurrentInning() {

        // スクロール位置の移動
        int offset = 0;
        if (matchInfo.getInningNo() > displayInningNum) {
            offset = inningWidth * (matchInfo.getInningNo() - displayInningNum);
        }
        scoreListView.smoothScrollTo(offset, 0);

        // 現イニングを色付け
        for (int i = 0; i < ((Apa9Info) matchInfo).getMaxInning(); i++) {
            inningViews[i].scoreTotal_A.setBackgroundResource(R.drawable.bg_white);
            inningViews[i].scoreTotal_B.setBackgroundResource(R.drawable.bg_white);
        }

        if (matchInfo.getInningNo() < ((Apa9Info) matchInfo).getMaxInning()) {
            if (matchInfo.isTurn_A()) {
                inningViews[matchInfo.getInningNo()].scoreTotal_A.setBackgroundResource(R.drawable.bg_pink);
            } else {
                inningViews[matchInfo.getInningNo()].scoreTotal_B.setBackgroundResource(R.drawable.bg_pink);
            }
        }
    }

    /**
     * 各フィールドの設定
     */
    protected void prepareFields() {

        super.prepareFields();

        // スコア部分
        scoreListView = (HorizontalScrollView) findViewById(R.id.scoreList);
        scoreHeader = (LinearLayout) findViewById(R.id.scoreHeader);
        scoreHeader.setOnClickListener(this);

        progress_A = (ProgressBar) findViewById(R.id.progress_A);
        progress_A.setProgressDrawable(getResources().getDrawable(ThemeColorDao.getInstance(getResources()).getProgressDrawableId(themeColor)));
        progress_B = (ProgressBar) findViewById(R.id.progress_B);
        progress_B.setProgressDrawable(getResources().getDrawable(ThemeColorDao.getInstance(getResources()).getProgressDrawableId(themeColor)));

        // 入力部分
        inputMenu = (FrameLayout) findViewById(R.id.field_input);

        // 結果メニュー
        resultMenu = (LinearLayout) findViewById(R.id.resultMenu);

        // 先行決めメニュー
        btnSwitchOrder = (TextView) findViewById(R.id.switch_order);
        btnSwitchOrder.setOnClickListener(this);
        btnStart = (TextView) findViewById(R.id.start);
        btnStart.setOnClickListener(this);
        preGameMenu = (LinearLayout) findViewById(R.id.preGameMenu);
    }

    /**
     * アイコンの表示非表示を切り替える
     */
    private void setIconViews() {
        // ボールアイコンの解放
        setIconsTouchable(true);

        showPreGameMenu(matchInfo.isPreGame());
        showResultMenu(matchInfo.isGameSet());
        showNormalMenu(!matchInfo.isGameSet() && !matchInfo.isPreGame());
    }

    /**
     * ゲーム前メニューの表示
     */
    private void showPreGameMenu(boolean show) {
        preGameMenu.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /**
     * 通常メニューの表示
     */
    private void showNormalMenu(boolean show) {

        // ボールアイコンの表示・非表示
        for (int i = 0; i < ballIcons.length; i++) {
            ballIcons[i].image.setVisibility(show && ((Apa9Info) matchInfo).isBallVisible(i + 1) ? View.VISIBLE : View.INVISIBLE);
        }
        inputMenu.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /**
     * 結果メニューの表示
     */
    private void showResultMenu(boolean show) {
        if (show) {
            textTeamPoint_A.setText(asa.getTeamPoint_A().toString());
            textTeamPoint_B.setText(asa.getTeamPoint_B().toString());
            setTotalTime();
        }
        resultMenu.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /**
     * 各アイコンのアニメーション
     */
    AnimationListener animListener = new AnimationListener() {

        @Override
        public void onAnimationStart(Animation animation) {
        }

        @Override
        public void onAnimationRepeat(Animation animation) {
        }

        @Override
        public void onAnimationEnd(Animation animation) {
            // ポイントを反映する
            setLastScore();
        }
    };

    private void ballActionStart(View v) {
        for (int i = 0; i < ballIcons.length; i++) {
            if (v.equals(ballIcons[i].image)) {
                // アイコンロック
                setIconsTouchable(false);

                // スコアセット
                int ballNumber = i + 1;
                if (deadMode) {
                    se_click04.start();
                    ((Apa9Info) matchInfo).setDeadBall(ballNumber);
                } else {
                    se_point02.start();
                    ((Apa9Info) matchInfo).setBall(ballNumber);
                }
                // アニメーション
                Animation anime = AnimationUtils.loadAnimation(this, selectAnimId(ballNumber));
                anime.setAnimationListener(animListener);
                ballIcons[i].image.setAnimation(anime);
                ballIcons[i].image.startAnimation(anime);
                break;
            }
        }
    }

    private int selectAnimId(int ballNumber) {
        int ret;
        if (deadMode) {
            ret = R.anim.fadeout;
        } else {
            ret = R.anim.translate_up;
        }
        return ret;
    }

    /**
     * アイコンを使用可能にする
     */
    private void setIconsTouchable(boolean touchable) {
        for (BallIcon icon : ballIcons) {
            icon.image.setEnabled(touchable);
        }
        btnDead.setEnabled(touchable);
        btnShift.setEnabled(touchable);
        btnSafety.setEnabled(touchable);
    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {
        super.onClick(v);

        if (v.equals(btnSwitchOrder)) {
            se_select01.start();
            switchOrder();
        } else if (v.equals(btnStart)) {
            se_click01.start();
            startConfirm();
        } else if (v.equals(btnShift)) {
            se_select01.start();
            shiftPlayer();
        } else if (v.equals(btnSafety)) {
            se_select01.start();
            ((Apa9Info) matchInfo).setSafety();
            shiftPlayer();
        } else if (v.equals(btnDead)) {
            se_select01.start();
            startDeadMode();
        } else if (v.equals(btnRematch)) {
            se_click01.start();
            rematchConfirm();
        } else if (v.equals(scoreHeader)) {
            se_click01.start();
            analyzeDialogOpen();
        } else {
            ballActionStart(v);
        }
    }

    private void switchOrder() {
        ((Apa9Info) matchInfo).switchOrder();
        setAllTextInfo();
    }

    @Override
    protected void startGame() {
        matchInfo.setPreGame(false);
        setAllScore();
    }

    private void shiftPlayer() {
        ((Apa9Info) matchInfo).shiftPlayer();
        stopDeadMode();
        setLastScore();

        if (matchInfo.isGameSet()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                // ignore
            }
            se_end.start();
            matchInfo.setEndDate(sdf.format(new Date()));
        }
    }

    private void startDeadMode() {
        deadMode = true;
        // アニメーション
        Animation anime = AnimationUtils.loadAnimation(this, R.anim.scale);
        btnDead.setAnimation(anime);
        btnDead.setEnabled(false);
        btnDead.startAnimation(anime);
    }

    private void stopDeadMode() {
        deadMode = false;
        btnDead.clearAnimation();
        btnDead.setEnabled(true);
    }

    @Override
    void rematch() {
        setAllTextInfo();
    }

    /**
     * やり直し
     */
    protected void undo() {
        matchInfo.undo();

        // デッドボールモードの制御
        if (!deadMode && ((Apa9Info) matchInfo).isTurnDead()) {
            startDeadMode();
        } else if (deadMode && !((Apa9Info) matchInfo).isTurnDead()) {
            stopDeadMode();
        }

        setLastScore();
    }

    /**
     * スコア分析ダイアログを出す
     */
    private void analyzeDialogOpen() {

        // 分析ダイアログ生成
        analyzeDialog = new ColorDialog(Apa9Activity.this, themeColor);
        analyzeDialog.clearContent();

        ScrollView content = (ScrollView) this.getLayoutInflater().inflate(R.layout.apa9_dialog, null);

        TextView playerA = (TextView) content.findViewById(R.id.playerA);
        playerA.setText(matchInfo.getPlayerInfo_A().getName());
        TextView playerB = (TextView) content.findViewById(R.id.playerB);
        playerB.setText(matchInfo.getPlayerInfo_B().getName());

        TextView inning = (TextView) content.findViewById(R.id.inning);
        inning.setText(getString(R.string.inning));
        TextView totalPoint = (TextView) content.findViewById(R.id.totalPoint);
        totalPoint.setText(getString(R.string.totalPoint));
        TextView safetyCount = (TextView) content.findViewById(R.id.safetyCount);
        safetyCount.setText(getString(R.string.safety));
        TextView average = (TextView) content.findViewById(R.id.average);
        average.setText(getString(R.string.average));
        TextView highRun = (TextView) content.findViewById(R.id.highRun);
        highRun.setText(getString(R.string.highRun));

        // 分析
        TextView inningA = (TextView) content.findViewById(R.id.inningA);
        inningA.setText(String.valueOf(asa.getInningA() + 1));
        TextView totalPointA = (TextView) content.findViewById(R.id.totalPointA);
        totalPointA.setText(String.valueOf(((Apa9Info) matchInfo).getTotalPoint_A()));
        TextView safetyCountA = (TextView) content.findViewById(R.id.safetyCountA);
        safetyCountA.setText(String.valueOf(asa.getSafetyCountA()));
        TextView averageA = (TextView) content.findViewById(R.id.averageA);
        averageA.setText(asa.getAverageA());
        TextView highRunA = (TextView) content.findViewById(R.id.highRunA);
        highRunA.setText(asa.getHighrunA());

        TextView inningB = (TextView) content.findViewById(R.id.inningB);
        inningB.setText(String.valueOf(asa.getInningB() + 1));
        TextView totalPointB = (TextView) content.findViewById(R.id.totalPointB);
        totalPointB.setText(String.valueOf(((Apa9Info) matchInfo).getTotalPoint_B()));
        TextView safetyCountB = (TextView) content.findViewById(R.id.safetyCountB);
        safetyCountB.setText(String.valueOf(asa.getSafetyCountB()));
        TextView averageB = (TextView) content.findViewById(R.id.averageB);
        averageB.setText(asa.getAverageB());
        TextView highRunB = (TextView) content.findViewById(R.id.highRunB);
        highRunB.setText(asa.getHighrunB());

        analyzeDialog.setTitle(getString(R.string.msg_score_analyze));
        analyzeDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                analyzeDialog.dismiss();
            }
        }, null);
        analyzeDialog.setContent(content);
        analyzeDialog.show();
    }

    /**
     * 画面が完全に生成されてからサイズ取得する
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // フォーカス移動
        inningWidth = scoreAll.getWidth() / matchInfo.getMaxInning();
        focusCurrentInning();
    }

    /**
     * 画面が戻った時に復元する
     */
    @Override
    protected void onResume() {
        super.onResume();

        setAllScore();
        setScreenBackLight();

        // 履歴参照用表示
        if (isHistory) {
            showHistoryView();
        }
    }
}