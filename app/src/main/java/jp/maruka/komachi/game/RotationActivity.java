package jp.maruka.komachi.game;

import java.util.Date;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.db.data.PlayerInfo;
import jp.maruka.komachi.game.data.RotationInfo;
import jp.maruka.komachi.view.ColorDialog;
import jp.maruka.komachi.view.util.ViewSetting;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.SingleLineTransformationMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup.LayoutParams;
import android.view.animation.Animation;
import android.view.animation.Animation.AnimationListener;
import android.view.animation.TranslateAnimation;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class RotationActivity extends MatchActivity {

    /** 全体 */
    private FrameLayout playField;

    /** 順序入れ替えメニュー */
    private LinearLayout preGameMenu;
    private TextView btnSwitchOrder;
    private TextView btnStart;

    /** スコア表用 */
    private HorizontalScrollView scoreListView;
    private InningView[] inningViews;

    private int inningWidth;
    private int pointInningHeight;
    private int pointTotalHeight;
    private int playerInfoWidth;
    private int playerImageWidth;
    private int playerTextWidth;
    private int playerInfoHeight;
    private int scoreInfoHeight;
    private int displayInningNum;

    private class InningView {
        TextView inningNo;
        TextView score_A;
        TextView score_B;
        TextView scoreTotal_A;
        TextView scoreTotal_B;
    }

    /** スコア - 固定部分 */
    private PlayerView[] playerViews = new PlayerView[2];
    LinearLayout[] playerLines = new LinearLayout[2];;
    private final int INDEX_A = 0;
    private final int INDEX_B = 1;

    private class PlayerView {
        private ImageView image;
        private TextView textName;
        private TextView textGoalPoint;
        private ProgressBar progress;
    }

    /** 入力メニュー */
    private TextView btnShift;
    private TextView btnSafety;

    /** ボールアイコン */
    private BallIcon[] ballIcons = new BallIcon[RotationInfo.BALL_COUNT];

    /**
     * 球アイコン管理用クラス
     */
    private class BallIcon {
        private int point;
        private ImageView image;
        private int startX;
        private int startY;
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
            R.drawable.pool10_mini,
            R.drawable.pool11_mini,
            R.drawable.pool12_mini,
            R.drawable.pool13_mini,
            R.drawable.pool14_mini,
            R.drawable.pool15_mini,
    };

    /** ボール確認ダイアログ */
    private ColorDialog ballDialog;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.rotation);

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

        super.prepareTextViews();

        // スコア表作成
        createScoreListBase();

        // 入力部分作成
        createButton();

        // テキスト出力
        setAllTextInfo();
    }

    /**
     * スコア表の作成
     */
    private void createScoreListBase() {

        inningWidth = ViewSetting.getPixcelFromDip(this, 60);
        pointInningHeight = ViewSetting.getPixcelFromDip(this, 25);
        pointTotalHeight = ViewSetting.getPixcelFromDip(this, 30);
        playerInfoWidth = ViewSetting.getPixcelFromDip(this, 180);
        playerImageWidth = ViewSetting.getPixcelFromDip(this, 50);
        playerTextWidth = playerInfoWidth - playerImageWidth;
        playerInfoHeight = pointInningHeight + pointTotalHeight;
        scoreInfoHeight = playerInfoHeight * 2 + pointInningHeight;

        LinearLayout scoreInfo = (LinearLayout) findViewById(R.id.scoreInfo);

        // プレイヤー情報部分
        LinearLayout scorePlayerInfo = new LinearLayout(this);
        scorePlayerInfo.setOrientation(LinearLayout.VERTICAL);
        scorePlayerInfo.setLayoutParams(new LayoutParams(playerInfoWidth, scoreInfoHeight));

        TextView scorePlayerHead = new TextView(this);
        scorePlayerHead.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
        scorePlayerInfo.addView(scorePlayerHead, new LayoutParams(FP, pointInningHeight));

        for (int i = 0; i < playerLines.length; i++) {
            playerLines[i] = new LinearLayout(this);
            playerLines[i].setOrientation(LinearLayout.HORIZONTAL);
            playerLines[i].setLayoutParams(new LayoutParams(FP, playerInfoHeight));
            playerLines[i].setOnClickListener(this);

            playerViews[i] = new PlayerView();

            playerViews[i].image = new ImageView(this);
            playerViews[i].image.setBackgroundResource(R.drawable.bg_white);
            playerViews[i].image.setScaleType(ImageView.ScaleType.CENTER);
            playerLines[i].addView(playerViews[i].image, new LayoutParams(playerImageWidth, FP));
            if (i == INDEX_A) {
                imgUser1 = playerViews[i].image;
            } else {
                imgUser2 = playerViews[i].image;
            }

            LinearLayout playerText = new LinearLayout(this);
            playerText.setOrientation(LinearLayout.VERTICAL);
            playerText.setLayoutParams(new LayoutParams(playerTextWidth, FP));

            playerViews[i].textName = new TextView(this);
            playerViews[i].textName.setTextColor(Color.BLACK);
            playerViews[i].textName.setGravity(Gravity.CENTER);
            playerViews[i].textName.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            playerViews[i].textName.setBackgroundResource(R.drawable.bg_white);
            playerViews[i].textName.setEllipsize(TextUtils.TruncateAt.END);
            playerViews[i].textName.setHorizontallyScrolling(true);
            playerViews[i].textName.setTransformationMethod(SingleLineTransformationMethod.getInstance());
            playerText.addView(playerViews[i].textName, new LayoutParams(FP, pointInningHeight));

            FrameLayout playerTotalText = new FrameLayout(this);
            playerTotalText.setBackgroundResource(R.drawable.bg_white);
            playerTotalText.setLayoutParams(new LayoutParams(FP, pointTotalHeight));

            playerViews[i].progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            playerViews[i].progress.setPadding(0, 0, ViewSetting.getPixcelFromDip(this, 2), ViewSetting.getPixcelFromDip(this, 2));
            playerViews[i].progress.setProgressDrawable(getResources().getDrawable(ThemeColorDao.getInstance(getResources()).getProgressDrawableId(themeColor)));
            playerTotalText.addView(playerViews[i].progress, new LayoutParams(FP, FP));

            playerViews[i].textGoalPoint = new TextView(this);
            playerViews[i].textGoalPoint.setTextColor(Color.BLACK);
            playerViews[i].textGoalPoint.setGravity(Gravity.CENTER);
            playerViews[i].textGoalPoint.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            playerViews[i].textGoalPoint.setBackgroundResource(android.R.color.transparent);
            playerTotalText.addView(playerViews[i].textGoalPoint, new LayoutParams(FP, FP));

            playerText.addView(playerTotalText);

            playerLines[i].addView(playerText);

            scorePlayerInfo.addView(playerLines[i]);
        }

        scoreInfo.addView(scorePlayerInfo);

        // スコア部分
        LinearLayout scoreAll = new LinearLayout(this);
        scoreAll.setOrientation(LinearLayout.HORIZONTAL);
        scoreAll.setLayoutParams(new LayoutParams(FP, FP));

        // イニング別スコア(最終イニング用ダミーも作成する)
        inningViews = new InningView[matchInfo.getMaxInning() + 1];
        for (int i = 0; i <= matchInfo.getMaxInning(); i++) {

            LinearLayout inningView = new LinearLayout(this);
            inningView.setLayoutParams(new LayoutParams(inningWidth, scoreInfoHeight));
            inningView.setOrientation(LinearLayout.VERTICAL);

            inningViews[i] = new InningView();
            // ラック番号
            inningViews[i].inningNo = new TextView(this);
            inningViews[i].inningNo.setGravity(Gravity.CENTER);
            inningViews[i].inningNo.setTextColor(Color.WHITE);
            inningViews[i].inningNo.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
            inningViews[i].inningNo.setText(String.valueOf(i + 1));
            inningViews[i].inningNo.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            inningView.addView(inningViews[i].inningNo, new LayoutParams(FP, pointInningHeight));

            // スコア部分
            inningViews[i].score_A = new TextView(this);
            inningViews[i].score_A.setTextColor(Color.BLACK);
            inningViews[i].score_A.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            inningViews[i].score_A.setBackgroundResource(R.drawable.bg_gray);
            inningViews[i].score_A.setGravity(Gravity.CENTER);
            inningViews[i].score_A.setOnClickListener(this);
            inningView.addView(inningViews[i].score_A, new LayoutParams(FP, pointInningHeight));

            inningViews[i].scoreTotal_A = new TextView(this);
            inningViews[i].scoreTotal_A.setTextColor(Color.BLACK);
            inningViews[i].scoreTotal_A.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            inningViews[i].scoreTotal_A.setGravity(Gravity.CENTER);
            inningViews[i].scoreTotal_A.setBackgroundResource(R.drawable.bg_white);
            inningViews[i].scoreTotal_A.setOnClickListener(this);
            inningView.addView(inningViews[i].scoreTotal_A, new LayoutParams(FP, pointTotalHeight));

            inningViews[i].score_B = new TextView(this);
            inningViews[i].score_B.setTextColor(Color.BLACK);
            inningViews[i].score_B.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            inningViews[i].score_B.setBackgroundResource(R.drawable.bg_gray);
            inningViews[i].score_B.setGravity(Gravity.CENTER);
            inningViews[i].score_B.setOnClickListener(this);
            inningView.addView(inningViews[i].score_B, new LayoutParams(FP, pointInningHeight));

            inningViews[i].scoreTotal_B = new TextView(this);
            inningViews[i].scoreTotal_B.setTextColor(Color.BLACK);
            inningViews[i].scoreTotal_B.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            inningViews[i].scoreTotal_B.setGravity(Gravity.CENTER);
            inningViews[i].scoreTotal_B.setBackgroundResource(R.drawable.bg_white);
            inningViews[i].scoreTotal_B.setOnClickListener(this);
            inningView.addView(inningViews[i].scoreTotal_B, new LayoutParams(FP, pointTotalHeight));

            // 最終ラック用ダミー以外をViewに追加する
            if (i < matchInfo.getMaxInning())
                scoreAll.addView(inningView);
        }

        // ScrollView に View を追加
        scoreListView = new HorizontalScrollView(this);
        scoreListView.setLayoutParams(new LayoutParams(FP, WC));
        scoreListView.setHorizontalScrollBarEnabled(false);
        scoreListView.addView(scoreAll);

        scoreInfo.addView(scoreListView);

        // 表示するラック数を画面サイズから計算しておく
        displayInningNum = (ViewSetting.getFullWidth(this) - playerInfoWidth) / inningWidth - 1;
    }

    /**
     * ボタンの配置
     */
    private void createButton() {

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

            ballIcons[i].point = i + 1;

            ballIcons[i].image = new ImageView(this);
            ballIcons[i].image.setImageResource(ballIconIds[i]);
            ballIcons[i].image.setOnClickListener(this);

            buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.LEFT);
            buttonLayoutParams.setMargins(buttonMargin + ballIconSize * i / 2, 0, 0,
                    i % 2 == 0 ? buttonMarginBottomHigh : buttonMarginBottomLow);
            ballIcons[i].image.setLayoutParams(buttonLayoutParams);

            playField.addView(ballIcons[i].image);
        }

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
        playField.addView(btnSafety);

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
        playField.addView(btnShift);
    }

    /**
     * テキストビューの更新
     */
    protected void setAllTextInfo() {

        super.setAllTextInfo();

        for (int i = 0; i < playerViews.length; i++) {
            PlayerInfo playerInfo = (i == INDEX_A) ? matchInfo.getPlayerInfo_A() : matchInfo.getPlayerInfo_B();

            playerViews[i].image.setImageResource(FaceIcon.getFaceType(playerInfo.getFaceType()).getNormalId());
            playerViews[i].textName.setText(playerInfo.getName());
            playerViews[i].textGoalPoint.setText(playerInfo.getGoalPoint().toString());
            playerViews[i].progress.setMax(playerInfo.getGoalPoint());
        }

        setAllScore();
    }

    /**
     * スコア履歴、Ontable等を更新し、現イニングにフォーカス
     */
    private void setScoreCommon() {
        // フォーカス移動
        focusCurrentInning();

        // プログレスバー
        playerViews[INDEX_A].progress.invalidate();
        playerViews[INDEX_A].progress.setProgress(matchInfo.getTotalPoint_A());
        playerViews[INDEX_B].progress.invalidate();
        playerViews[INDEX_B].progress.setProgress(matchInfo.getTotalPoint_B());

        // アイコンの状態設定
        setIconViews();

        // 顔アイコン
        setFaceIcon();
    }

    /**
     * アイコンの表示非表示を切り替える
     */
    private void setIconViews() {
        showPreGameMenu(matchInfo.isPreGame());
        showResultMenu(matchInfo.isGameSet());
        showNormalMenu(!matchInfo.isGameSet() && !matchInfo.isPreGame());
    }

    /**
     * ゲーム前メニューの表示
     */
    private void showPreGameMenu(boolean show) {
        preGameMenu.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 通常メニューの表示
     */
    private void showNormalMenu(boolean show) {
        for (int i = 0; i < ballIcons.length; i++) {
            ballIcons[i].image.setVisibility(show && ((RotationInfo) matchInfo).isBallVisible(i + 1) ? View.VISIBLE : View.INVISIBLE);
        }
        btnSafety.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
        btnShift.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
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
     * スコアの更新 更新分のみ
     *
     */
    private void setLastScore() {

        // 最新イニングを更新
        int inning = matchInfo.getInningNo();
        if (inning > 0) {
            // スコア
            inningViews[inning - 1].score_B.setText(((RotationInfo) matchInfo).getInningPoint_B(inning - 1));
            // スコアトータル
            inningViews[inning - 1].scoreTotal_B.setText(((RotationInfo) matchInfo).getTotalPoint_B(inning - 1));
        }
        if (inning < ((RotationInfo) matchInfo).getMaxInning()) {
            // スコア
            inningViews[inning].score_A.setText(((RotationInfo) matchInfo).getInningPoint_A(inning));
            inningViews[inning].score_B.setText(((RotationInfo) matchInfo).getInningPoint_B(inning));
            // スコアトータル
            inningViews[inning].scoreTotal_A.setText(((RotationInfo) matchInfo).getTotalPoint_A(inning));
            inningViews[inning].scoreTotal_B.setText(((RotationInfo) matchInfo).getTotalPoint_B(inning));
        }
        // 次のイニングを空文字に(Undoの考慮)
        if (inning + 1 < ((RotationInfo) matchInfo).getMaxInning()) {
            // スコア
            inningViews[inning + 1].score_A.setText("");
            // スコアトータル
            inningViews[inning + 1].scoreTotal_A.setText("");
        }

        if (matchInfo.isGameSet()) {
            try {
                Thread.sleep(300);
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
        for (int i = 0; i < ((RotationInfo) matchInfo).getMaxInning(); i++) {
            // スコア
            inningViews[i].score_A.setText(((RotationInfo) matchInfo).getInningPoint_A(i));
            inningViews[i].score_B.setText(((RotationInfo) matchInfo).getInningPoint_B(i));

            // スコアトータル
            inningViews[i].scoreTotal_A.setText(((RotationInfo) matchInfo).getTotalPoint_A(i));
            inningViews[i].scoreTotal_B.setText(((RotationInfo) matchInfo).getTotalPoint_B(i));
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
        for (int i = 0; i < ((RotationInfo) matchInfo).getMaxInning(); i++) {
            inningViews[i].scoreTotal_A.setBackgroundResource(R.drawable.bg_white);
            inningViews[i].scoreTotal_B.setBackgroundResource(R.drawable.bg_white);
        }

        if (matchInfo.getInningNo() < ((RotationInfo) matchInfo).getMaxInning()) {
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

        // 全体
        playField = (FrameLayout) findViewById(R.id.playField);

        // 先行決めメニュー
        btnSwitchOrder = (TextView) findViewById(R.id.switch_order);
        btnSwitchOrder.setOnClickListener(this);
        btnStart = (TextView) findViewById(R.id.start);
        btnStart.setOnClickListener(this);
        preGameMenu = (LinearLayout) findViewById(R.id.preGameMenu);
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

            // ポイントの反映
            setLastScore();

            // アイコンを使用可能にする
            setIconsTouchable(true);
        }
    };

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {
        super.onClick(v);

        if (v.equals(btnRematch)) {
            se_click01.start();
            rematchConfirm();
        } else if (v.equals(btnSwitchOrder)) {
            se_select01.start();
            switchOrder();
        } else if (v.equals(btnStart)) {
            se_click01.start();
            startConfirm();
        } else if (v.equals(btnSafety)) {
            ((RotationInfo) matchInfo).setSafety();
            shiftPlayer();
        } else if (v.equals(btnShift)) {
            shiftPlayer();
        } else {

            boolean analyze = false;
            for (int i = 0; i < playerLines.length; i++) {
                if (v.equals(playerLines[i])) {
                    showBallDialog(i, -1);
                    analyze = true;
                }
            }

            for (int i = 0; i < inningViews.length; i++) {
                if (v.equals(inningViews[i].score_A) || v.equals(inningViews[i].scoreTotal_A)) {
                    showBallDialog(INDEX_A, i);
                    analyze = true;
                } else if (v.equals(inningViews[i].score_B) || v.equals(inningViews[i].scoreTotal_B)) {
                    showBallDialog(INDEX_B, i);
                    analyze = true;
                }
            }

            if (!analyze) {
                ballActionStart(v);
            }
        }
    }

    private void shiftPlayer() {
        se_select01.start();
        ((RotationInfo) matchInfo).shiftPlayer();
        if (matchInfo.isGameSet()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                // ignore
            }
            se_end.start();
            matchInfo.setEndDate(sdf.format(new Date()));
        }
        setLastScore();
    }

    private void switchOrder() {
        ((RotationInfo) matchInfo).switchOrder();
        setAllTextInfo();
    }

    @Override
    protected void startGame() {
        matchInfo.setPreGame(false);
        setAllTextInfo();
    }

    private void ballActionStart(View v) {
        for (int i = 0; i < ballIcons.length; i++) {
            if (v.equals(ballIcons[i].image)) {

                se_point02.start();

                // アイコンロック
                setIconsTouchable(false);

                // 得点セット
                ((RotationInfo) matchInfo).setBall(ballIcons[i].point);

                // アニメーション
                int playerIndex = matchInfo.isTurn_A() ? INDEX_A : INDEX_B;
                Animation anime = new TranslateAnimation(0, playerImageWidth / 2 - ballIcons[i].startX
                        , 0, pointInningHeight + playerInfoHeight * playerIndex - ballIcons[i].startY);
                anime.setDuration(500);
                anime.setAnimationListener(animListener);
                ballIcons[i].image.setAnimation(anime);
                ballIcons[i].image.startAnimation(anime);
                break;
            }
        }
    }

    /**
     * やり直し
     */
    protected void undo() {
        matchInfo.undo();
        setAllTextInfo();
    }

    /**
     * もう一度最初から
     */
    protected void rematch() {
        setAllScore();
    }

    /**
     * アイコンのクリック制御
     */
    private void setIconsTouchable(boolean touchable) {
        for (BallIcon icon : ballIcons) {
            icon.image.setEnabled(touchable);
        }
        btnSafety.setEnabled(touchable);
        btnShift.setEnabled(touchable);
    }

    /**
     * 分析ダイアログを出す
     */
    private void showBallDialog(int playerIndex, int inningCount) {

        // サイズ定義
        int dataWidth = ViewSetting.getPixcelFromDip(this, 240);
        int dataHeight = ViewSetting.getPixcelFromDip(this, 25);
        int iconSize = ViewSetting.getPixcelFromDip(this, 15);

        // コンテンツ作成
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new LayoutParams(FP, FP));

        // 名前 イニング
        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setLayoutParams(new LayoutParams(dataWidth, dataHeight));

        // 名前
        TextView playerName = new TextView(this);
        playerName.setBackgroundResource(R.drawable.bg_gray);
        playerName.setTextColor(Color.BLACK);
        playerName.setText(playerViews[playerIndex].textName.getText());
        playerName.setGravity(Gravity.CENTER);
        playerName.setEllipsize(TextUtils.TruncateAt.END);
        playerName.setHorizontallyScrolling(true);
        playerName.setTransformationMethod(SingleLineTransformationMethod.getInstance());
        topLine.addView(playerName, new LinearLayout.LayoutParams(0, FP, 1));

        // イニング
        TextView inningInfo = new TextView(this);
        inningInfo.setTextColor(Color.BLACK);
        inningInfo.setBackgroundResource(R.drawable.bg_gray);
        inningInfo.setText(inningCount == -1 ? getString(R.string.rackTotal)
                : getString(R.string.inning) + " " + (inningCount + 1));
        inningInfo.setGravity(Gravity.CENTER);
        topLine.addView(inningInfo, new LinearLayout.LayoutParams(0, FP, 1));

        content.addView(topLine);

        // アベレージとハイラン
        if (inningCount < 0) {
            LinearLayout analyzeLine = new LinearLayout(this);
            analyzeLine.setOrientation(LinearLayout.HORIZONTAL);
            analyzeLine.setLayoutParams(new LayoutParams(dataWidth, dataHeight));

            TextView averageTitle = new TextView(this);
            averageTitle.setTextColor(Color.BLACK);
            averageTitle.setGravity(Gravity.CENTER);
            averageTitle.setBackgroundResource(R.drawable.bg_gray);
            averageTitle.setText(getString(R.string.average));
            averageTitle.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

            TextView average = new TextView(this);
            average.setTextColor(Color.BLACK);
            average.setGravity(Gravity.CENTER);
            average.setBackgroundResource(R.drawable.bg_white);
            average.setText(((RotationInfo) matchInfo).getAverage(playerIndex));
            average.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

            TextView highRunTitle = new TextView(this);
            highRunTitle.setTextColor(Color.BLACK);
            highRunTitle.setGravity(Gravity.CENTER);
            highRunTitle.setBackgroundResource(R.drawable.bg_gray);
            highRunTitle.setText(getString(R.string.highRun));
            highRunTitle.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

            TextView highrun = new TextView(this);
            highrun.setTextColor(Color.BLACK);
            highrun.setGravity(Gravity.CENTER);
            highrun.setBackgroundResource(R.drawable.bg_white);
            highrun.setText(((RotationInfo) matchInfo).getHighRun(playerIndex));
            highrun.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

            analyzeLine.addView(averageTitle);
            analyzeLine.addView(average);
            analyzeLine.addView(highRunTitle);
            analyzeLine.addView(highrun);

            content.addView(analyzeLine);
        }

        // スコア
        int lineCount = 4;
        LinearLayout[] scoreLines = new LinearLayout[lineCount];
        for (int i = 0; i < scoreLines.length; i++) {
            scoreLines[i] = new LinearLayout(this);
            scoreLines[i].setOrientation(LinearLayout.HORIZONTAL);
            scoreLines[i].setLayoutParams(new LayoutParams(dataWidth, dataHeight));
        }

        int[] playerScoreValues;
        if (inningCount < 0) {
            playerScoreValues = ((RotationInfo) matchInfo).getPlayerScores(playerIndex);
        } else {
            playerScoreValues = ((RotationInfo) matchInfo).getPlayerScores(playerIndex, inningCount);
        }
        for (int j = 0; j < ballIcons.length; j++) {

            LinearLayout ballScore = new LinearLayout(this);
            ballScore.setOrientation(LinearLayout.HORIZONTAL);
            ballScore.setLayoutParams(new LayoutParams(dataWidth / 4, dataHeight));

            ImageView scoreHead = new ImageView(this);
            scoreHead.setBackgroundResource(R.drawable.bg_gray);
            Drawable iconImage = getResources().getDrawable(ballIconIds[j]);
            iconImage.setBounds(0, 0, iconSize, iconSize);
            scoreHead.setImageDrawable(iconImage);
            scoreHead.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

            TextView scoreBody = new TextView(this);
            scoreBody.setTextColor(Color.BLACK);
            scoreBody.setGravity(Gravity.CENTER);
            scoreBody.setBackgroundResource(R.drawable.bg_white);
            scoreBody.setText(String.valueOf(playerScoreValues[j]));
            scoreBody.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

            ballScore.addView(scoreHead);
            ballScore.addView(scoreBody);

            scoreLines[j % 4].addView(ballScore);
        }

        // セーフティ
        LinearLayout safetyScore = new LinearLayout(this);
        safetyScore.setOrientation(LinearLayout.HORIZONTAL);
        safetyScore.setLayoutParams(new LayoutParams(dataWidth / 4, dataHeight));

        ImageView scoreHead = new ImageView(this);
        scoreHead.setBackgroundResource(R.drawable.bg_gray);
        Drawable iconImage = getResources().getDrawable(R.drawable.icon_safty);
        iconImage.setBounds(0, 0, iconSize, iconSize);
        scoreHead.setImageDrawable(iconImage);
        scoreHead.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

        TextView scoreBody = new TextView(this);
        scoreBody.setGravity(Gravity.CENTER);
        scoreBody.setTextColor(Color.BLACK);
        scoreBody.setBackgroundResource(R.drawable.bg_white);
        scoreBody.setText(String.valueOf(playerScoreValues[15]));
        scoreBody.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

        safetyScore.addView(scoreHead);
        safetyScore.addView(scoreBody);

        scoreLines[3].addView(safetyScore);

        for (int i = 0; i < scoreLines.length; i++) {
            content.addView(scoreLines[i]);
        }

        // 分析ダイアログ生成
        ballDialog = new ColorDialog(RotationActivity.this, themeColor);
        ballDialog.clearContent();
        ballDialog.setTitle(getString(R.string.msg_score_analyze));
        ballDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                ballDialog.dismiss();
            }
        }, null);
        ballDialog.setContent(content);
        ballDialog.show();
    }

    /**
     * 画面が完全に生成されてからサイズ取得する
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // フォーカス移動
        focusCurrentInning();

        // アイコンの座標取得
        for (BallIcon icon : ballIcons) {
            icon.startX = icon.image.getLeft();
            icon.startY = icon.image.getTop();
        }
    }

    /**
     * 画面が戻った時に復元する
     */
    @Override
    protected void onResume() {
        super.onResume();

        setAllTextInfo();
        setScreenBackLight();

        // 履歴参照用表示
        if (isHistory) {
            showHistoryView();
        }
    }
}