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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ViewFlipper;

public class CaromActivity extends MatchActivity {

    /** 全体 */
    private FrameLayout playField;

    /** スコア表用 */
    private LinearLayout scoreInfo;
    private LinearLayout scorePlayerInfo;
    private ScrollView scoreListView;

    private int inningHeight;
    private int scoreInfoHeight;
    private int analyzeHeight;
    private int displayInningNum;

    /** プレイヤー情報ビュー */
    private class PlayerView {
        private TextView name;
        private ImageView image;
        private TextView goal;
        private TextView btnPoint;
        private TextView btnShift;
    }

    private PlayerView[] playerViews;

    /** イニング情報ビュー */
    private class InningView {
        TextView[] inningNo;
        TextView[] score;
        TextView[] scoreTotal;
    };

    private InningView[] inningViews;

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

        // バックライト消灯設定の反映
        setScreenBackLight();
    }

    /**
     * 各テキストの設定
     */
    protected void prepareTextViews() {

        // スコア表作成
        createScoreListBase();

        // ボタンの配置
        createButton();

        // テキスト情報をリフレッシュ
        setAllTextInfo();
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
        btnSwitchOrder = (TextView) findViewById(R.id.switch_order);
        btnSwitchOrder.setOnClickListener(this);
        btnStart = (TextView) findViewById(R.id.start);
        btnStart.setOnClickListener(this);
        preGameMenu = (LinearLayout) findViewById(R.id.preGameMenu);
    }

    /**
     * スコア表の作成
     */
    private void createScoreListBase() {

        inningHeight = ViewSetting.getPixcelFromDip(this, 25);
        scoreInfoHeight = ViewSetting.getFullHeight(this) / 2 - inningHeight * 2;
        displayInningNum = scoreInfoHeight / inningHeight - 2;
        analyzeHeight = ViewSetting.getPixcelFromDip(this, 100);
        int analyzeMargin = ViewSetting.getPixcelFromDip(this, 5);
        LinearLayout.LayoutParams lp;

        scoreInfo = (LinearLayout) findViewById(R.id.scoreInfo);

        // プレイヤー情報部分
        scorePlayerInfo = new LinearLayout(this);
        scorePlayerInfo.setOrientation(LinearLayout.HORIZONTAL);
        scorePlayerInfo.setLayoutParams(new LayoutParams(FP, inningHeight * 2));

        playerViews = new PlayerView[CaromInfo.PLAYER_COUNT];
        for (int i = 0; i < CaromInfo.PLAYER_COUNT; i++) {
            playerViews[i] = new PlayerView();

            playerViews[i].image = new ImageView(this);
            lp = new LinearLayout.LayoutParams(WC, WC);
            lp.setMargins(analyzeMargin, analyzeMargin, analyzeMargin, analyzeMargin);
            playerViews[i].image.setLayoutParams(lp);
            if (i == CaromInfo.INDEX_A) {
                imgUser1 = playerViews[i].image;
            } else {
                imgUser2 = playerViews[i].image;
            }

            playerViews[i].name = new TextView(this);
            playerViews[i].name.setGravity(Gravity.CENTER);
            playerViews[i].name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            playerViews[i].name.setTextColor(Color.BLACK);
            playerViews[i].name.setEllipsize(TextUtils.TruncateAt.END);
            playerViews[i].name.setHorizontallyScrolling(true);
            playerViews[i].name.setTransformationMethod(SingleLineTransformationMethod.getInstance());

            playerViews[i].goal = new TextView(this);
            playerViews[i].goal.setGravity(Gravity.CENTER);
            playerViews[i].goal.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            playerViews[i].goal.setTextColor(Color.BLACK);

            LinearLayout playerRightLine = new LinearLayout(this);
            playerRightLine.setOrientation(LinearLayout.VERTICAL);
            playerRightLine.addView(playerViews[i].name, new LinearLayout.LayoutParams(FP, 0, 1));
            playerRightLine.addView(playerViews[i].goal, new LinearLayout.LayoutParams(FP, 0, 1));

            LinearLayout playerLine = new LinearLayout(this);
            playerLine.setOrientation(LinearLayout.HORIZONTAL);
            playerLine.setBackgroundResource(R.drawable.bg_white);
            playerLine.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));
            playerLine.addView(playerViews[i].image);
            playerLine.addView(playerRightLine, new LinearLayout.LayoutParams(0, FP, 1));

            scorePlayerInfo.addView(playerLine);
        }

        // スコア部分
        LinearLayout scoreAll = new LinearLayout(this);
        scoreAll.setOrientation(LinearLayout.VERTICAL);
        scoreAll.setLayoutParams(new LayoutParams(FP, FP));

        int inningCount = matchInfo.getMaxInning();
        inningViews = new InningView[inningCount];
        for (int i = 0; i < inningCount; i++) {
            LinearLayout scoreLine = new LinearLayout(this);
            scoreLine.setOrientation(LinearLayout.HORIZONTAL);
            scoreLine.setLayoutParams(new LayoutParams(FP, inningHeight));

            inningViews[i] = new InningView();

            inningViews[i].inningNo = new TextView[CaromInfo.PLAYER_COUNT];
            inningViews[i].score = new TextView[CaromInfo.PLAYER_COUNT];
            inningViews[i].scoreTotal = new TextView[CaromInfo.PLAYER_COUNT];
            for (int j = 0; j < CaromInfo.PLAYER_COUNT; j++) {

                inningViews[i].inningNo[j] = new TextView(this);
                inningViews[i].inningNo[j].setGravity(Gravity.CENTER);
                inningViews[i].inningNo[j].setTextColor(Color.WHITE);
                inningViews[i].inningNo[j].setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
                inningViews[i].inningNo[j].setText(String.valueOf(i + 1));
                inningViews[i].inningNo[j].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);

                inningViews[i].score[j] = new TextView(this);
                inningViews[i].score[j].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                inningViews[i].score[j].setTextColor(Color.BLACK);
                inningViews[i].score[j].setBackgroundResource(R.drawable.bg_gray);
                inningViews[i].score[j].setGravity(Gravity.CENTER);

                inningViews[i].scoreTotal[j] = new TextView(this);
                inningViews[i].scoreTotal[j].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                inningViews[i].scoreTotal[j].setTextColor(Color.BLACK);
                inningViews[i].scoreTotal[j].setGravity(Gravity.CENTER);
                inningViews[i].scoreTotal[j].setBackgroundResource(R.drawable.bg_white);

                scoreLine.addView(inningViews[i].inningNo[j], new LinearLayout.LayoutParams(0, FP, 1));
                scoreLine.addView(inningViews[i].score[j], new LinearLayout.LayoutParams(0, FP, 2));
                scoreLine.addView(inningViews[i].scoreTotal[j], new LinearLayout.LayoutParams(0, FP, 3));
            }

            scoreAll.addView(scoreLine);
        }

        // ScrollView に View を追加
        scoreListView = new ScrollView(this);
        scoreListView.setLayoutParams(new LayoutParams(FP, scoreInfoHeight - inningHeight * 2));
        scoreListView.setVerticalScrollBarEnabled(false);
        scoreListView.setBackgroundResource(R.drawable.bg_white);
        scoreListView.addView(scoreAll);

        // 分析部分
        LinearLayout analyzeLine = new LinearLayout(this);
        analyzeLine.setOrientation(LinearLayout.HORIZONTAL);
        lp = new LinearLayout.LayoutParams(FP, analyzeHeight);
        lp.setMargins(0, analyzeMargin, 0, analyzeMargin);
        analyzeLine.setLayoutParams(lp);

        LinearLayout averageLine = new LinearLayout(this);
        averageLine.setOrientation(LinearLayout.HORIZONTAL);
        lp = new LinearLayout.LayoutParams(FP, inningHeight * 2);
        averageLine.setLayoutParams(lp);

        analyzeViews = new AnalyzeView[CaromInfo.PLAYER_COUNT];
        for (int i = 0; i < CaromInfo.PLAYER_COUNT; i++) {
            FrameLayout analyzeField = (FrameLayout) this.getLayoutInflater().inflate(R.layout.carom_analyze, null);
            analyzeViews[i] = new AnalyzeView();

            analyzeViews[i].analyzeTotal = (TextView) analyzeField.findViewById(R.id.score);
            analyzeViews[i].highRun = (TextView) analyzeField.findViewById(R.id.highrun);
            analyzeViews[i].inningNow = (TextView) analyzeField.findViewById(R.id.inning);
            analyzeViews[i].progress = (ProgressCircle) analyzeField.findViewById(R.id.progress);
            analyzeViews[i].progress.setColor(ThemeColorDao.getInstance(getResources()).getSoftColorId(themeColor));

            lp = new LinearLayout.LayoutParams(0, FP, 1);
            lp.setMargins(analyzeMargin, analyzeMargin, analyzeMargin, analyzeMargin);
            analyzeLine.addView(analyzeField, lp);

            analyzeViews[i].average = new TextView(this);
            analyzeViews[i].average.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 25);
            analyzeViews[i].average.setGravity(Gravity.CENTER);
            averageLine.addView(analyzeViews[i].average, lp);
        }

        scoreInfo.addView(scorePlayerInfo);
        scoreInfo.addView(scoreListView);
        scoreInfo.addView(analyzeLine);
        scoreInfo.addView(averageLine);
    }

    /**
     * ボタンの配置
     */
    private void createButton() {

        FrameLayout.LayoutParams flp;
        int spaceV = ViewSetting.getFullHeight(this) - scoreInfoHeight - analyzeHeight - ViewSetting.getPixcelFromDip(this, 50) * 4;
        int buttonMarginBottom = spaceV / 2;

        btnFlipper = (ViewFlipper) this.getLayoutInflater().inflate(R.layout.carom_button, null);
        flp = new FrameLayout.LayoutParams(FP, WC, Gravity.BOTTOM | Gravity.CENTER);
        flp.setMargins(0, 0, 0, buttonMarginBottom);
        playField.addView(btnFlipper, flp);

        playerViews[CaromInfo.INDEX_A].btnPoint = (TextView) btnFlipper.findViewById(R.id.btnPoint_A);
        playerViews[CaromInfo.INDEX_A].btnPoint.setOnClickListener(this);
        playerViews[CaromInfo.INDEX_B].btnPoint = (TextView) btnFlipper.findViewById(R.id.btnPoint_B);
        playerViews[CaromInfo.INDEX_B].btnPoint.setOnClickListener(this);
        playerViews[CaromInfo.INDEX_A].btnShift = (TextView) btnFlipper.findViewById(R.id.flipNext);
        playerViews[CaromInfo.INDEX_A].btnShift.setOnClickListener(this);
        playerViews[CaromInfo.INDEX_B].btnShift = (TextView) btnFlipper.findViewById(R.id.flipPrevious);
        playerViews[CaromInfo.INDEX_B].btnShift.setOnClickListener(this);

        // アニメーション
        setAnimations();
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
        for (PlayerView playerView : playerViews) {
            playerView.btnShift.setEnabled(touchable);
            playerView.btnPoint.setEnabled(touchable);
        }
    }

    /**
     * スコア履歴、Ontable等を更新し、現イニングにフォーカス
     */
    private void setScoreCommon() {
        // フォーカス移動
        focusCurrentInning();

        // 現イニングのスコア部分の背景を変える
        for (int i = 0; i < matchInfo.getMaxInning(); i++) {
            for (int j = 0; j < CaromInfo.PLAYER_COUNT; j++) {
                if (i == matchInfo.getInningNo() && !matchInfo.isPreGame()
                        && ((matchInfo.isTurn_A() && j == CaromInfo.INDEX_A)
                        || (!matchInfo.isTurn_A() && j == CaromInfo.INDEX_B))) {
                    inningViews[i].score[j].setBackgroundResource(R.drawable.bg_pink);
                } else {
                    inningViews[i].score[j].setBackgroundResource(R.drawable.bg_gray);
                }
            }
        }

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
            PlayerInfo playerInfo = i == CaromInfo.INDEX_A ? matchInfo.getPlayerInfo_A() : matchInfo.getPlayerInfo_B();
            playerViews[i].name.setText(playerInfo.getName());
            playerViews[i].goal.setText(playerInfo.getGoalPoint().toString());
            playerViews[i].image.setImageResource(FaceIcon.getFaceType(playerInfo.getFaceType()).getNormalId());

            analyzeViews[i].progress.setMax(playerInfo.getGoalPoint());
        }
    }

    /**
     * スコアの更新 全て
     */
    private void setAllScore() {

        // イニング別得点初期化
        for (int i = 0; i < matchInfo.getMaxInning(); i++) {
            for (int j = 0; j < CaromInfo.PLAYER_COUNT; j++) {
                inningViews[i].score[j].setText("");
                inningViews[i].scoreTotal[j].setText("");
            }
        }

        // イニング別得点
        for (int i = 0; i <= matchInfo.getInningNo(); i++) {
            if (i >= matchInfo.getMaxInning()) {
                break;
            }

            for (int j = 0; j < CaromInfo.PLAYER_COUNT; j++) {
                inningViews[i].score[j].setText(((CaromInfo) matchInfo).getInningPoint(j, i));

                if (i < matchInfo.getInningNo()) {
                    inningViews[i].scoreTotal[j].setText(((CaromInfo) matchInfo).getTotalPoint(j, i));
                }
            }
        }

        setScoreCommon();
    }

    /**
     * スコアの更新 更新分のみ
     *
     */
    private void setLastScore() {

        // 現イニング
        int innigNo = matchInfo.getInningNo();

        if (matchInfo.isTurn_A()) { // 先手の場合

            // 後手のトータルを出力
            if (innigNo > 0) {
                inningViews[innigNo - 1].scoreTotal[CaromInfo.INDEX_B].setText(((CaromInfo) matchInfo).getTotalPoint(CaromInfo.INDEX_B, innigNo - 1));
            }

            if (innigNo < matchInfo.getMaxInning()) {
                // 後手の現イニングのスコアをクリアする
                inningViews[innigNo].score[CaromInfo.INDEX_B].setText("");
                inningViews[innigNo].scoreTotal[CaromInfo.INDEX_B].setText("");
                // 自身のトータルをクリア
                inningViews[innigNo].scoreTotal[CaromInfo.INDEX_A].setText("");
                // 自身のイニング得点を更新
                inningViews[innigNo].score[CaromInfo.INDEX_A].setText(((CaromInfo) matchInfo).getInningPoint(CaromInfo.INDEX_A, innigNo));
            }
        } else { // 後手の場合
            // 先手のトータルを出力
            inningViews[innigNo].scoreTotal[CaromInfo.INDEX_A].setText(((CaromInfo) matchInfo).getTotalPoint(CaromInfo.INDEX_A, innigNo));
            // 自身のトータルをクリア
            inningViews[innigNo].scoreTotal[CaromInfo.INDEX_B].setText("");
            // 自身のイニング得点を更新
            inningViews[innigNo].score[CaromInfo.INDEX_B].setText(((CaromInfo) matchInfo).getInningPoint(CaromInfo.INDEX_B, innigNo));
            if (innigNo + 1 < matchInfo.getMaxInning()) {
                // 先手の次イニングのスコアをクリアする
                inningViews[innigNo + 1].score[CaromInfo.INDEX_A].setText("");
                inningViews[innigNo + 1].scoreTotal[CaromInfo.INDEX_A].setText("");
            }
        }

        if (matchInfo.isGameSet()) {
            endGame();
        }

        setScoreCommon();
    }

    /**
     * スコアカウントアップ
     */
    private void setBall() {
        ((CaromInfo) matchInfo).setBall();
        setLastScore();
    }

    /**
     * プレイヤー交代
     */
    private void shiftPlayer() {
        ((CaromInfo) matchInfo).shiftPlayer();
        setLastScore();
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
        int offset = 0;
        if (matchInfo.getInningNo() > (displayInningNum - 1)) {
            offset = inningHeight * (matchInfo.getInningNo() - displayInningNum + 2);
        }
        scoreListView.smoothScrollTo(0, offset);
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
        setTotalTime();
        totalTime.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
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

        // 履歴参照用表示
        if (isHistory) {
            showHistoryView();
        }
    }
}