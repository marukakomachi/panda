package jp.maruka.komachi.game;

import java.util.Date;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.db.data.PlayerInfo;
import jp.maruka.komachi.game.data.CaromInfo;
import jp.maruka.komachi.view.ProgressCircle;
import jp.maruka.komachi.view.util.ViewSetting;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.SingleLineTransformationMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.Animation.AnimationListener;
import android.view.animation.TranslateAnimation;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.ViewFlipper;

public class SnookerActivity extends MatchActivity {

    /** 全体 */
    private FrameLayout playField;

    /** フレーム */
    private TextView textFrameTotal;

    /** プレイヤー情報ビュー */
    private class PlayerView {
        private ImageView image;
        private TextView textName;
        private TextView textFrame;
        private TextView textPoint;
    }

    /** スコア - 固定部分 */
    private PlayerView[] playerViews = new PlayerView[2];
    private final int INDEX_A = 0;
    private final int INDEX_B = 1;

    /** アナライズ情報ビュー */
    private class AnalyzeView {
        TextView analyzeTotal;
        TextView highRun;
        TextView inningNow;
        TextView average;
        ProgressCircle progress;
    }

    private AnalyzeView[] analyzeViews;

    /** ボタン */
    private ViewFlipper btnFlipper;
    private TextView btnRematch;

    /** 順序入れ替えメニュー */
    private LinearLayout preGameMenu;
    private TextView btnSwitchOrder;
    private TextView btnStart;

    /** アニメーション */
    private Animation inFromRightAnimation;
    private Animation inFromLeftAnimation;
    private Animation outToRightAnimation;
    private Animation outToLeftAnimation;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.carom);

        // 各フィールド設定
        prepareFields();

        // テキスト設定
        prepareTextViews();

        // スコア初期化
        // setAllScore();

        // バックライト消灯設定の反映
        setScreenBackLight();
    }

    /**
     * 各テキストの設定
     */
    protected void prepareTextViews() {

        // スコア表作成
        // createScoreListBase();

        // ボタンの配置
        // createButton();

        // テキスト情報をリフレッシュ
        // setAllTextInfo();
    }

    /**
     * テキストビューの更新
     */
    protected void setAllTextInfo() {

        // 共有のために開始時間を保持する
        if (matchInfo.getStartDate() == null) {
            matchInfo.setStartDate(sdf.format(new Date()));
        }

        // プレイヤー情報部分
        setAllPlayers();

        // スコア部分
        setAllScore();
    }

    /**
     * 各フィールドの設定
     */
    protected void prepareFields() {
        super.prepareFields();

        playField = (FrameLayout) findViewById(R.id.playField);

        // 順番替えメニュー
        // btnSwitchOrder = (TextView) findViewById(R.id.switch_order);
        // btnSwitchOrder.setOnClickListener(this);
        // btnStart = (TextView) findViewById(R.id.start);
        // btnStart.setOnClickListener(this);
        // preGameMenu = (LinearLayout) findViewById(R.id.preGameMenu);

        // 継続確認ボタン
        // btnRematch = (TextView) findViewById(R.id.rematch);
        // btnRematch.setOnClickListener(this);
        // btnRematch.setCompoundDrawablesWithIntrinsicBounds(isBlackTheme ? R.drawable.hand_2_icon_white : R.drawable.hand_2_icon, 0, 0, 0);
    }

    /**
     * スコア表の作成
     */
    private void createScoreListBase() {

        int playerInfoHeight = ViewSetting.getPixcelFromDip(this, 80);

        FrameLayout scoreField_A = (FrameLayout) getLayoutInflater().inflate(R.layout.snooker_player_left, null);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, playerInfoHeight, 4);
        scoreField_A.setLayoutParams(lp);
    }

    /**
     * ボタンの配置
     */
    private void createButton() {

    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {

        pauseSound();

        if (v.getId() == R.id.flipNext) {
            se_click04.start();
            shiftPlayer();
        } else if (v.getId() == R.id.flipPrevious) {
            se_click04.start();
            shiftPlayer();
        } else if (v.getId() == R.id.btnPoint_A || v.getId() == R.id.btnPoint_B) {
            se_point02.start();
            setBall();
        } else if (v.equals(btnSwitchOrder)) {
            se_select01.start();
            switchOrder();
        } else if (v.equals(btnStart)) {
            se_click01.start();
            startConfirm();
        } else if (v.equals(btnRematch)) {
            se_click01.start();
            rematchConfirm();
        } else {
            super.onClick(v);
        }
    }

    /**
     * アイコンのクリック制御
     */
    private void setIconsTouchable(boolean touchable) {
        btnFlipper.setEnabled(touchable);
    }

    /**
     * スコア履歴、Ontable等を更新し、現イニングにフォーカス
     */
    private void setScoreCommon() {
        // フォーカス移動
        focusCurrentInning();

        // 現イニングのスコア部分の背景を変える

        // 分析ビューの更新
        updateAnalyzeView();

        // 不要ボタンの非表示
        switchButtonDisplay();

        // ViewFlipperの制御
        switchFlipper();

        // 顔アイコン
        setFaceIcon();
    }

    /**
     * プレイヤー情報更新
     */
    private void setAllPlayers() {
        // プレイヤー情報部分
        for (int i = 0; i < CaromInfo.PLAYER_COUNT; i++) {

        }
    }

    /**
     * スコアの更新 全て
     */
    private void setAllScore() {

    }

    /**
     * スコアの更新 更新分のみ
     *
     */
    private void setLastScore() {

    }

    /**
     * スコアカウントアップ
     */
    private void setBall() {
        ((CaromInfo) matchInfo).setBall();
        setLastScore();

        if (matchInfo.isGameSet()) {
            endGame();
        }
    }

    /**
     * プレイヤー交代
     */
    private void shiftPlayer() {
        ((CaromInfo) matchInfo).shiftPlayer();
        setLastScore();

        if (matchInfo.isGameSet()) {
            endGame();
        }
    }

    /**
     * 分析ビューの更新
     */
    private void updateAnalyzeView() {
        for (int playerIndex = 0; playerIndex < CaromInfo.PLAYER_COUNT; playerIndex++) {
            analyzeViews[playerIndex].analyzeTotal.setText(((CaromInfo) matchInfo).getTotalPoint(playerIndex));
            int point = ((CaromInfo) matchInfo).getTotalPoint(playerIndex).equals("-") ? 0
                    : Integer.valueOf(((CaromInfo) matchInfo).getTotalPoint(playerIndex));
            analyzeViews[playerIndex].progress.invalidate();
            analyzeViews[playerIndex].progress.setProgress(point);
            analyzeViews[playerIndex].average.setText(((CaromInfo) matchInfo).getAverage(playerIndex));
            analyzeViews[playerIndex].highRun.setText(((CaromInfo) matchInfo).getHighRun(playerIndex));
            int inning = ((CaromInfo) matchInfo).getInning(playerIndex);
            String inningStr = inning < 0 ? "-" : String.valueOf(inning + 1);
            analyzeViews[playerIndex].inningNow.setText(inningStr);
        }
    }

    /**
     * Viewflipperの切り替え
     */
    private void switchFlipper() {
        if (matchInfo.isTurn_A() && btnFlipper.getCurrentView().findViewById(R.id.btnPoint_A) == null) {
            btnFlipper.setInAnimation(inFromRightAnimation);
            btnFlipper.setOutAnimation(outToLeftAnimation);
            btnFlipper.showNext();
        } else if (!matchInfo.isTurn_A() && btnFlipper.getCurrentView().findViewById(R.id.btnPoint_B) == null) {
            btnFlipper.setInAnimation(inFromLeftAnimation);
            btnFlipper.setOutAnimation(outToRightAnimation);
            btnFlipper.showPrevious();
        }

    }

    /**
     * ゲーム終了
     */
    private void endGame() {

        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            // ignore
        }
        se_end.start();
        matchInfo.setEndDate(sdf.format(new Date()));
    }

    /**
     * 現イニングスコアにフォーカス
     */
    private void focusCurrentInning() {

        // スクロール位置の移動
    }

    /**
     * ボタンの表示を切り替える
     */
    private void switchButtonDisplay() {
        showPreGameMenu(matchInfo.isPreGame());
        showResultMenu(matchInfo.isGameSet());
        showNormalMenu(!matchInfo.isGameSet() && !matchInfo.isPreGame());
    }

    /**
     * ゲーム前メニューの表示
     */
    private void showPreGameMenu(boolean show) {
        preGameMenu.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
        btnSwitchOrder.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 通常メニューの表示
     */
    private void showNormalMenu(boolean show) {
        btnFlipper.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 結果メニューの表示
     */
    private void showResultMenu(boolean show) {
        btnRematch.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 順替え
     */
    private void switchOrder() {
        matchInfo.switchOrder();
        setAllTextInfo();
    }

    /**
     * 開始
     */
    @Override
    protected void startGame() {
        matchInfo.setPreGame(false);
        setScoreCommon();
    }

    /**
     * やり直し
     */
    protected void undo() {
        matchInfo.undo();
        setLastScore();
    }

    /**
     * もう一度最初から
     */
    protected void rematch() {
        setAllScore();
    }

    protected void setAnimations() {
        inFromRightAnimation = getInFromRightAnimation();
        inFromLeftAnimation = getInFromLeftAnimation();
        outToLeftAnimation = getOutToLeftAnimation();
        outToRightAnimation = getOutToRightAnimation();
    }

    private Animation getInFromRightAnimation() {
        Animation anim = new TranslateAnimation(
                Animation.RELATIVE_TO_PARENT, 1.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f);
        anim.setDuration(500);
        anim.setInterpolator(new AccelerateInterpolator());
        anim.setAnimationListener(animListener);
        return anim;
    }

    private Animation getOutToLeftAnimation() {
        Animation anim = new TranslateAnimation(
                Animation.RELATIVE_TO_PARENT, 0.0f,
                Animation.RELATIVE_TO_PARENT, -1.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f);
        anim.setDuration(500);
        anim.setInterpolator(new AccelerateInterpolator());
        anim.setAnimationListener(animListener);
        return anim;
    }

    private Animation getInFromLeftAnimation() {
        Animation anim = new TranslateAnimation(
                Animation.RELATIVE_TO_PARENT, -1.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f);
        anim.setDuration(500);
        anim.setInterpolator(new AccelerateInterpolator());
        anim.setAnimationListener(animListener);
        return anim;
    }

    private Animation getOutToRightAnimation() {
        Animation anim = new TranslateAnimation(
                Animation.RELATIVE_TO_PARENT, 0.0f,
                Animation.RELATIVE_TO_PARENT, 1.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f,
                Animation.RELATIVE_TO_PARENT, 0.0f);
        anim.setDuration(500);
        anim.setInterpolator(new AccelerateInterpolator());
        anim.setAnimationListener(animListener);
        return anim;
    }

    /**
     * 各アイコンのアニメーション
     */
    AnimationListener animListener = new AnimationListener() {

        @Override
        public void onAnimationStart(Animation animation) {
            setIconsTouchable(false);
        }

        @Override
        public void onAnimationRepeat(Animation animation) {
        }

        @Override
        public void onAnimationEnd(Animation animation) {
            setIconsTouchable(true);
        }
    };

    /**
     * 画面が完全に生成されてからサイズ取得する
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // フォーカス移動
        // focusCurrentInning();
    }

    /**
     * 画面が戻った時に復元する
     */
    @Override
    protected void onResume() {
        super.onResume();

        // setAllScore();
    }
}