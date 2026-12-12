package jp.maruka.komachi.game;

import java.util.Date;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.game.data.JapanInfo;
import jp.maruka.komachi.view.ColorDialog;
import jp.maruka.komachi.view.util.ViewSetting;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.SingleLineTransformationMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.ViewGroup.LayoutParams;
import android.view.animation.Animation;
import android.view.animation.Animation.AnimationListener;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class JapanActivity extends MatchActivity implements OnTouchListener {

    /** 全体 */
    private FrameLayout playField;

    /** スコア表用 */
    private LinearLayout scoreInfo;
    private LinearLayout scorePlayerInfo;
    private TextView[] playerViews;
    private TextView[] preScoreViews;
    private HorizontalScrollView scoreListView;
    private RackView[] rackViews;
    private int rackWidth;
    private int scoreInfoHeight;
    private int displayRackNum;

    /** 判定処理用 */
    int countUpTargetIndex;

    /**
     * スコア表示用クラス
     */
    private class RackView {
        TextView rackNo;
        TextView[] score;
        TextView[] scoreTotal;
    };

    /** アイコン */
    private PointIcon[] pointIcons;
    private PointIcon selectedIcon = null;

    /** ボタン */
    private TextView buttonContinue;
    private TextView buttonNextRack;
    private TextView[] nextIcons;
    private static final int NEXT_RUNOUT = 0;
    private static final int NEXT_HALFCUT = 1;
    private static final int NEXT_NORMAL = 2;
    private static final int[] buttonNextIds = { R.drawable.icon_pocket, R.drawable.icon_foul, R.drawable.icon_safty };

    /** 順序入れ替えメニュー */
    private LinearLayout preGameMenu;
    private TextView btnSwitchOrder;
    private TextView btnStart;

    /** スコア分析ダイアログ */
    private ColorDialog analyzeDialog;

    /** スコア用アイコンリスト */
    private int[] pointIconIds = { R.drawable.pool5_mini, R.drawable.pool5_double_mini,
            R.drawable.pool9_mini, R.drawable.pool9_double_mini,
            R.drawable.icon_pocket_mini, R.drawable.icon_foul_mini };

    /**
     * 点球アイコン管理用クラス
     */
    private class PointIcon {
        private int kind;
        private ImageView image;
        private int startX;
        private int startY;
        private int currentX;
        private int currentY;
        private int offsetX;
        private int offsetY;
        private Animation anime;
    };

    /**
     * スコアリストの高さ配列<BR>
     * アイコンのドロップ位置を高さで判定する
     */
    private Range[] playerFieldRanges;

    private class Range {
        private int start = 0;
        private int end = 0;

        private boolean isInRange(int value) {
            return start <= value && value <= end;
        }
    };

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.japan);

        // 各フィールド設定
        prepareFields();

        // テキスト設定
        prepareTextViews();

        // スコア初期化
        setAllScore();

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

        // 継続確認ボタン
        buttonContinue = (TextView) findViewById(R.id.oneMore);
        buttonContinue.setOnClickListener(this);
        buttonContinue.setCompoundDrawablesWithIntrinsicBounds(isBlackTheme ? R.drawable.hand_2_icon_white : R.drawable.hand_2_icon, 0, 0, 0);

        btnRematch.setVisibility(View.GONE);
        totalTime.setVisibility(View.GONE);
    }

    @Override
    protected void showHistoryView() {
        buttonContinue.setVisibility(View.INVISIBLE);
        buttonNextRack.setVisibility(View.INVISIBLE);
    }

    /**
     * スコア表の作成
     */
    private void createScoreListBase() {

        rackWidth = ViewSetting.getPixcelFromDip(this, 60);
        int pointRackHeight = ViewSetting.getPixcelFromDip(this, 25);
        int pointTotalHeight = ViewSetting.getPixcelFromDip(this, 30);
        int playerInfoWidth = ViewSetting.getPixcelFromDip(this, 130);
        int playerInfoHeight = pointRackHeight + pointTotalHeight;

        scoreInfoHeight = playerInfoHeight * ((JapanInfo) matchInfo).getPlayerCount() + pointRackHeight;

        scoreInfo = (LinearLayout) findViewById(R.id.scoreInfo);

        // プレイヤー情報部分
        scorePlayerInfo = new LinearLayout(this);
        scorePlayerInfo.setOrientation(LinearLayout.VERTICAL);
        scorePlayerInfo.setLayoutParams(new LayoutParams(playerInfoWidth, scoreInfoHeight));

        TextView scorePlayerHead = new TextView(this);
        scorePlayerHead.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
        scorePlayerInfo.addView(scorePlayerHead, new LayoutParams(FP, pointRackHeight));

        playerViews = new TextView[((JapanInfo) matchInfo).getPlayerCount()];
        playerFieldRanges = new Range[((JapanInfo) matchInfo).getPlayerCount()];
        for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
            playerViews[i] = new TextView(this);
            playerViews[i].setGravity(Gravity.CENTER);
            playerViews[i].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            playerViews[i].setTextColor(Color.BLACK);
            playerViews[i].setBackgroundResource(R.drawable.bg_white);
            playerViews[i].setEllipsize(TextUtils.TruncateAt.END);
            playerViews[i].setHorizontallyScrolling(true);
            playerViews[i].setTransformationMethod(SingleLineTransformationMethod.getInstance());
            playerViews[i].setOnClickListener(this);
            scorePlayerInfo.addView(playerViews[i], new LayoutParams(FP, playerInfoHeight));

            playerFieldRanges[i] = new Range();
            playerFieldRanges[i].start = pointTotalHeight + pointRackHeight + (playerInfoHeight * i);
            playerFieldRanges[i].end = pointTotalHeight + pointRackHeight + (playerInfoHeight * (i + 1));
        }

        scoreInfo.addView(scorePlayerInfo);

        // スコア部分
        LinearLayout scoreAll = new LinearLayout(this);
        scoreAll.setOrientation(LinearLayout.HORIZONTAL);
        scoreAll.setLayoutParams(new LayoutParams(FP, FP));

        // 前回までのスコア合計部分
        LinearLayout prePoint = new LinearLayout(this);
        prePoint.setLayoutParams(new LayoutParams(rackWidth, scoreInfoHeight));
        prePoint.setOrientation(LinearLayout.VERTICAL);
        TextView prePointHead = new TextView(this);
        prePointHead.setGravity(Gravity.CENTER);
        prePointHead.setTextColor(Color.WHITE);
        prePointHead.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
        prePointHead.setText("Pre");
        prePointHead.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        prePoint.addView(prePointHead, new LayoutParams(FP, pointRackHeight));
        preScoreViews = new TextView[((JapanInfo) matchInfo).getPlayerCount()];
        for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
            // 点球合計
            preScoreViews[i] = new TextView(this);
            preScoreViews[i].setTextColor(Color.BLACK);
            preScoreViews[i].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            preScoreViews[i].setBackgroundResource(R.drawable.bg_white);
            preScoreViews[i].setGravity(Gravity.CENTER);
            prePoint.addView(preScoreViews[i], new LayoutParams(FP, playerInfoHeight));
        }
        scoreAll.addView(prePoint);

        // ラック別スコア部分(最終ラック用ダミーも作成する)
        rackViews = new RackView[((JapanInfo) matchInfo).getMaxRackCount() + 1];
        for (int i = 0; i < ((JapanInfo) matchInfo).getMaxRackCount(); i++) {

            LinearLayout rack = new LinearLayout(this);
            rack.setLayoutParams(new LayoutParams(rackWidth, scoreInfoHeight));
            rack.setOrientation(LinearLayout.VERTICAL);

            rackViews[i] = new RackView();
            // ラック番号
            rackViews[i].rackNo = new TextView(this);
            rackViews[i].rackNo.setGravity(Gravity.CENTER);
            rackViews[i].rackNo.setTextColor(Color.WHITE);
            rackViews[i].rackNo.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
            rackViews[i].rackNo.setText(String.valueOf(i + 1));
            rackViews[i].rackNo.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            rack.addView(rackViews[i].rackNo, new LayoutParams(FP, pointRackHeight));

            // スコア部分
            rackViews[i].score = new TextView[((JapanInfo) matchInfo).getPlayerCount()];
            rackViews[i].scoreTotal = new TextView[((JapanInfo) matchInfo).getPlayerCount()];
            for (int j = 0; j < ((JapanInfo) matchInfo).getPlayerCount(); j++) {
                // 点球合計
                rackViews[i].score[j] = new TextView(this);
                rackViews[i].score[j].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                rackViews[i].score[j].setTextColor(Color.BLACK);
                rackViews[i].score[j].setBackgroundResource(R.drawable.bg_gray);
                rackViews[i].score[j].setGravity(Gravity.CENTER);
                rackViews[i].score[j].setOnClickListener(this);
                rack.addView(rackViews[i].score[j], new LayoutParams(FP, pointRackHeight));
                // スコア合計
                rackViews[i].scoreTotal[j] = new TextView(this);
                rackViews[i].scoreTotal[j].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
                rackViews[i].scoreTotal[j].setTextColor(Color.BLACK);
                rackViews[i].scoreTotal[j].setGravity(Gravity.CENTER);
                rackViews[i].scoreTotal[j].setBackgroundResource(R.drawable.bg_white);
                rackViews[i].scoreTotal[j].setOnClickListener(this);
                rack.addView(rackViews[i].scoreTotal[j], new LayoutParams(FP, pointTotalHeight));
            }

            // 最終ラック用ダミー以外をViewに追加する
            if (i < ((JapanInfo) matchInfo).getMaxRackCount())
                scoreAll.addView(rack);
        }
        // ScrollView に View を追加
        scoreListView = new HorizontalScrollView(this);
        scoreListView.setLayoutParams(new LayoutParams(FP, WC));
        scoreListView.setHorizontalScrollBarEnabled(false);
        scoreListView.addView(scoreAll);

        scoreInfo.addView(scoreListView);

        // 表示するラック数を画面サイズから計算しておく
        displayRackNum = (ViewSetting.getFullWidth(this) - playerInfoWidth) / rackWidth;
    }

    /**
     * ボタンの配置
     */
    private void createButton() {

        // 点球ボタン
        pointIcons = new PointIcon[4];
        for (int i = 0; i < pointIcons.length; i++) {
            pointIcons[i] = new PointIcon();
            pointIcons[i].kind = i;
            pointIcons[i].image = new ImageView(this);
            pointIcons[i].image.setImageResource(pointIconIds[i]);
            pointIcons[i].image.setOnTouchListener(this);
            pointIcons[i].anime = AnimationUtils.loadAnimation(this, R.anim.rotate);
            pointIcons[i].anime.setAnimationListener(animListener);
        }

        // アイコンのサイズ見積もり
        int pointButtonSize = ViewSetting.getPixcelFromDip(this, 50);
        int pointNextButtonSize = ViewSetting.getPixcelFromDip(this, 65);

        // スペース計算
        int spaceH = ViewSetting.getFullWidth(this) - (pointButtonSize * 5);
        int spaceV = ViewSetting.getFullHeight(this) - scoreInfoHeight - ViewSetting.getPixcelFromDip(this, 50) - pointButtonSize;

        // ボタンマージン
        int buttonMargin = spaceH / 10;
        int buttonMarginBottom = 3 * (spaceV - pointButtonSize) / 4;

        FrameLayout.LayoutParams buttonLayoutParams;

        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.LEFT);
        buttonLayoutParams.setMargins(buttonMargin * 2, 0, 0, buttonMarginBottom);
        pointIcons[0].image.setLayoutParams(buttonLayoutParams);
        playField.addView(pointIcons[0].image);

        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.LEFT);
        buttonLayoutParams.setMargins(buttonMargin * 2 + pointButtonSize * 1, 0, 0, buttonMarginBottom);
        pointIcons[1].image.setLayoutParams(buttonLayoutParams);
        playField.addView(pointIcons[1].image);

        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.LEFT);
        buttonLayoutParams.setMargins(buttonMargin * 5 + pointButtonSize * 2, 0, 0, buttonMarginBottom);
        pointIcons[2].image.setLayoutParams(buttonLayoutParams);
        playField.addView(pointIcons[2].image);

        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.LEFT);
        buttonLayoutParams.setMargins(buttonMargin * 5 + pointButtonSize * 3, 0, 0, buttonMarginBottom);
        pointIcons[3].image.setLayoutParams(buttonLayoutParams);
        playField.addView(pointIcons[3].image);

        // 次ラックボタン
        buttonNextRack = new TextView(this);
        buttonNextRack.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);

        buttonNextRack.setGravity(Gravity.CENTER);
        buttonNextRack.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.icon_illigal, 0, 0);
        buttonNextRack.setText(getString(R.string.nextRack));
        buttonNextRack.setOnClickListener(this);
        buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.RIGHT);
        buttonLayoutParams.setMargins(0, 0, ViewSetting.getPixcelFromDip(this, 10), ViewSetting.getPixcelFromDip(this, 10));
        buttonNextRack.setLayoutParams(buttonLayoutParams);
        playField.addView(buttonNextRack);

        nextIcons = new TextView[3];
        for (int i = 0; i < nextIcons.length; i++) {
            nextIcons[i] = new TextView(this);
            nextIcons[i].setGravity(Gravity.CENTER);
            nextIcons[i].setText(i == NEXT_NORMAL ? getString(R.string.nextNormal)
                    : i == NEXT_RUNOUT ? getString(R.string.nextRunout)
                            : i == NEXT_HALFCUT ? getString(R.string.nextHalfcut) : "");
            nextIcons[i].setCompoundDrawablesWithIntrinsicBounds(0, buttonNextIds[i], 0, 0);
            nextIcons[i].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
            nextIcons[i].setOnClickListener(this);
            buttonLayoutParams = new FrameLayout.LayoutParams(WC, WC, Gravity.BOTTOM | Gravity.LEFT);
            buttonLayoutParams.setMargins(buttonMargin * 4 + pointNextButtonSize * i, 0, 0, buttonMarginBottom);
            nextIcons[i].setLayoutParams(buttonLayoutParams);
            playField.addView(nextIcons[i]);
        }
    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {

        pauseSound();

        if (v.equals(buttonNextRack)) {
            if (((JapanInfo) matchInfo).currentRackHas9ball()) {
                se_click01.start();
                ((JapanInfo) matchInfo).setRackInterim(true);
                setScoreCommon();
            } else {
                se_error.start();
                Toast toast = Toast.makeText(getApplicationContext(), getString(R.string.toast_input_9ball), Toast.LENGTH_SHORT);
                toast.show();
            }
        } else if (v.equals(btnSwitchOrder)) {
            se_select01.start();
            switchOrder();
        } else if (v.equals(btnStart)) {
            se_click01.start();
            startConfirm();
        } else if (v.equals(buttonContinue)) {
            se_click01.start();
            rematchConfirm();
        } else if (v.equals(nextIcons[NEXT_NORMAL])) {
            nextRack(NEXT_NORMAL);
        } else if (v.equals(nextIcons[NEXT_RUNOUT])) {
            nextRack(NEXT_RUNOUT);
        } else if (v.equals(nextIcons[NEXT_HALFCUT])) {
            nextRack(NEXT_HALFCUT);
        } else {
            boolean scoreClick = false;
            for (int i = 0; i < playerViews.length; i++) {
                if (v.equals(playerViews[i])) {
                    scoreClick = true;
                    se_select01.start();
                    analyzeDialogOpen(i, -1);
                }
            }

            if (!scoreClick) {
                for (int i = 0; i < ((JapanInfo) matchInfo).getMaxRackCount(); i++) {
                    for (int j = 0; j < ((JapanInfo) matchInfo).getPlayerCount(); j++) {
                        // 点球合計
                        if (v.equals(rackViews[i].score[j]) || v.equals(rackViews[i].scoreTotal[j])) {
                            scoreClick = true;
                            se_select01.start();
                            analyzeDialogOpen(j, i);
                        }
                    }
                }
            }

            if (!scoreClick) {
                super.onClick(v);
            }
        }
    }

    /**
     * タッチリスナ
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {

        for (PointIcon icon : pointIcons) {
            if (v.equals(icon.image)) {
                selectedIcon = icon;
                break;
            }
        }

        int x = (int) event.getRawX();
        int y = (int) event.getRawY();

        if (event.getAction() == MotionEvent.ACTION_MOVE) {

            int diffX = selectedIcon.offsetX - x;
            int diffY = selectedIcon.offsetY - y;

            selectedIcon.currentX -= diffX;
            selectedIcon.currentY -= diffY;
            moveIcon();

            selectedIcon.offsetX = x;
            selectedIcon.offsetY = y;

            int targetIndex = getCountUpTargetIndex(x, y);
            if (targetIndex != -1) {
                for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
                    if (i == targetIndex) {
                        playerViews[i].setBackgroundResource(R.drawable.bg_pink);
                    } else {
                        playerViews[i].setBackgroundResource(R.drawable.bg_white);
                    }
                }
            }

        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            selectedIcon.offsetX = x;
            selectedIcon.offsetY = y;
        } else if (event.getAction() == MotionEvent.ACTION_UP) {

            // 座標判定
            countUpTargetIndex = getCountUpTargetIndex(x, y);

            // カウントアップ対象であればアニメーション
            if (countUpTargetIndex >= 0) {

                // 他のアイコンをロックする
                setIconsTouchable(false);

                // アニメーション
                selectedIcon.image.setAnimation(selectedIcon.anime);
                selectedIcon.image.startAnimation(selectedIcon.anime);
            } else {
                // アイコンを戻す
                selectedIcon.currentX = selectedIcon.startX;
                selectedIcon.currentY = selectedIcon.startY;
                moveIcon();

                for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
                    playerViews[i].setBackgroundResource(R.drawable.bg_white);
                }
            }
        }
        return true;
    }

    /**
     * アイコンの移動
     */
    private void moveIcon() {
        selectedIcon.image.layout(selectedIcon.currentX, selectedIcon.currentY, selectedIcon.currentX + selectedIcon.image.getWidth(),
                selectedIcon.currentY + selectedIcon.image.getHeight());
    }

    /**
     * アイコンの制御
     */
    private void setIconsTouchable(boolean touchable) {
        for (PointIcon icon : pointIcons) {
            icon.image.setEnabled(touchable);
        }

        for (TextView playerView : playerViews) {
            playerView.setEnabled(touchable);
        }

        for (int i = 0; i < ((JapanInfo) matchInfo).getMaxRackCount(); i++) {
            for (int j = 0; j < ((JapanInfo) matchInfo).getPlayerCount(); j++) {
                rackViews[i].score[j].setEnabled(touchable);
                rackViews[i].scoreTotal[j].setEnabled(touchable);
            }
        }
    }

    /**
     * 座標を受け取り、加点対象を判定する
     *
     * @param x
     * @param y
     */
    private int getCountUpTargetIndex(int x, int y) {
        int ret = -1;
        for (int i = 0; i < playerFieldRanges.length; i++) {
            if (playerFieldRanges[i].isInRange(y)) {
                ret = i;
                break;
            }
        }
        return ret;
    }

    /**
     * 各アイコンのアニメーション
     */
    AnimationListener animListener = new AnimationListener() {

        @Override
        public void onAnimationStart(Animation animation) {
            se_point01.start();
        }

        @Override
        public void onAnimationRepeat(Animation animation) {
        }

        @Override
        public void onAnimationEnd(Animation animation) {

            // 点数の反映
            scoreUpdate();

            // 対象のアイコンを戻す
            selectedIcon.currentX = selectedIcon.startX;
            selectedIcon.currentY = selectedIcon.startY;
            moveIcon();

            // プレイヤーの背景を戻す
            for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
                playerViews[i].setBackgroundResource(R.drawable.bg_white);
            }

            // アイコンを使用可能にする
            setIconsTouchable(true);
        }
    };

    /**
     * スコア履歴、Ontable等を更新し、現イニングにフォーカス
     */
    private void setScoreCommon() {
        // フォーカス移動
        focusCurrentInning();

        // 現イニングのスコア部分の背景を変える
        for (int i = 0; i < ((JapanInfo) matchInfo).getMaxRackCount(); i++) {
            for (int j = 0; j < ((JapanInfo) matchInfo).getPlayerCount(); j++) {
                if (i == ((JapanInfo) matchInfo).getRackIndex()
                        && !matchInfo.isPreGame()) {
                    rackViews[i].score[j].setBackgroundResource(R.drawable.bg_pink);
                } else {
                    rackViews[i].score[j].setBackgroundResource(R.drawable.bg_gray);
                }
            }
        }

        // 不要ボタンの非表示
        swtchButtonDisplay();
    }

    /**
     * プレイヤー情報更新
     */
    private void setAllPlayers() {
        // プレイヤー情報部分
        for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
            playerViews[i].setText(((JapanInfo) matchInfo).getPlayerInfo(i).getName());
            playerViews[i].setCompoundDrawablesWithIntrinsicBounds(FaceIcon.getFaceType(((JapanInfo) matchInfo).getPlayerInfo(i).getFaceType()).getMiniId(), 0, 0, 0);
        }
    }

    /**
     * スコアの更新 全て
     */
    private void setAllScore() {

        // 前回までの合計
        for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
            preScoreViews[i].setText(((JapanInfo) matchInfo).getPreScoreString(i));
        }

        // ラック別得点初期化
        for (int i = 0; i < ((JapanInfo) matchInfo).getMaxRackCount(); i++) {
            // ラック番号
            rackViews[i].rackNo.setText(String.valueOf(((JapanInfo) matchInfo).getPreRackCount() + i + 1));

            for (int j = 0; j < ((JapanInfo) matchInfo).getPlayerCount(); j++) {
                rackViews[i].score[j].setText("");
                rackViews[i].scoreTotal[j].setText("");
            }
        }

        // ラック別得点
        for (int i = 0; i <= ((JapanInfo) matchInfo).getRackIndex(); i++) {
            if (i >= ((JapanInfo) matchInfo).getMaxRackCount()) {
                break;
            }

            for (int j = 0; j < ((JapanInfo) matchInfo).getPlayerCount(); j++) {
                rackViews[i].score[j].setText(((JapanInfo) matchInfo).getRackScoreString(j, i));
                rackViews[i].score[j].setTextColor(getResources().getColor(((JapanInfo) matchInfo).getRackScoreColorId(j, i)));

                if (i < ((JapanInfo) matchInfo).getRackIndex()) {
                    rackViews[i].scoreTotal[j].setText(((JapanInfo) matchInfo).getTotalScoreString(j, i));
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
        int rackNo = ((JapanInfo) matchInfo).getRackIndex();

        // 前イニングを更新(NextRackの考慮)
        if (rackNo > 0) {
            // トータルを出力
            for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
                rackViews[rackNo - 1].scoreTotal[i].setText(((JapanInfo) matchInfo).getTotalScoreString(i, rackNo - 1));
            }

            // 半減の場合を考慮して点球を更新
            for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
                rackViews[rackNo - 1].score[i].setText(((JapanInfo) matchInfo).getRackScoreString(i, rackNo - 1));
                rackViews[rackNo - 1].score[i].setTextColor(getResources().getColor(((JapanInfo) matchInfo).getRackScoreColorId(i, rackNo - 1)));
            }
        }

        if (rackNo < ((JapanInfo) matchInfo).getMaxRackCount()) {
            // 現イニングの点球を更新
            for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
                rackViews[rackNo].score[i].setText(((JapanInfo) matchInfo).getRackScoreString(i, rackNo));
                rackViews[rackNo].score[i].setTextColor(getResources().getColor(((JapanInfo) matchInfo).getRackScoreColorId(i, rackNo)));
            }

            // 次イニングの点球と現イニングのトータルを空文字に(Undoの考慮)
            for (int i = 0; i < ((JapanInfo) matchInfo).getPlayerCount(); i++) {
                if (rackNo + 1 < ((JapanInfo) matchInfo).getMaxRackCount()) {
                    rackViews[rackNo + 1].score[i].setText("");
                }
                rackViews[rackNo].scoreTotal[i].setText("");
            }
        }

        setScoreCommon();
    }

    /**
     * スコアカウントアップ
     */
    private void scoreUpdate() {

        switch (selectedIcon.kind) {

        case 0:
            ((JapanInfo) matchInfo).setSingle1(countUpTargetIndex);
            break;
        case 1:
            ((JapanInfo) matchInfo).setSingle2(countUpTargetIndex);
            break;
        case 2:
            ((JapanInfo) matchInfo).setDouble1(countUpTargetIndex);
            break;
        case 3:
            ((JapanInfo) matchInfo).setDouble2(countUpTargetIndex);
            break;
        default:
            break;
        }

        // 表示更新
        setLastScore();
    }

    /**
     * 現イニングスコアにフォーカス
     */
    private void focusCurrentInning() {

        // スクロール位置の移動
        int offset = 0;
        if ((((JapanInfo) matchInfo).getRackIndex() + 1) > (displayRackNum - 1)) { // preラックの考慮で+1
            offset = rackWidth * (((JapanInfo) matchInfo).getRackIndex() - displayRackNum + 2);
        }
        scoreListView.smoothScrollTo(offset, 0);
    }

    /**
     * ボタンの表示を切り替える
     */
    private void swtchButtonDisplay() {
        showPreGameMenu(matchInfo.isPreGame());
        showNextMenu(((JapanInfo) matchInfo).isRackInterim());
        showInterimMenu(((JapanInfo) matchInfo).isMaxRack());
        showNormalMenu(!(matchInfo.isPreGame() || ((JapanInfo) matchInfo).isMaxRack() || ((JapanInfo) matchInfo).isRackInterim()));
    }

    /**
     * ゲーム前メニューの表示
     */
    private void showPreGameMenu(boolean show) {
        preGameMenu.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
        if (show && ((JapanInfo) matchInfo).getPlayerCount() < 3) {
            btnSwitchOrder.setVisibility(View.GONE);
        }
    }

    /**
     * 通常メニューの表示
     */
    private void showNormalMenu(boolean show) {
        for (int i = 0; i < pointIcons.length; i++) {
            pointIcons[i].image.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
        }
        buttonNextRack.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 次ラック遷移メニューの表示
     */
    private void showNextMenu(boolean show) {
        for (int i = 0; i < nextIcons.length; i++) {
            if (i == NEXT_RUNOUT && !((JapanInfo) matchInfo).isRunoutPossible()) {
                nextIcons[i].setVisibility(View.INVISIBLE);
            } else {
                nextIcons[i].setVisibility(show ? View.VISIBLE : View.INVISIBLE);
            }
        }
    }

    /**
     * ゲーム区切りメニューの表示
     */
    private void showInterimMenu(boolean show) {
        buttonContinue.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 次ラック
     */
    private void nextRack(int rackResult) {
        if (rackResult == NEXT_NORMAL) {
            se_click03.start();
            ((JapanInfo) matchInfo).nextRackNormal();
        } else if (rackResult == NEXT_RUNOUT) {
            se_human01.start();
            ((JapanInfo) matchInfo).nextRackRunOut();
        } else if (rackResult == NEXT_HALFCUT) {
            se_human02.start();
            ((JapanInfo) matchInfo).nextRackHalfCut();
        }

        // 表示更新
        setLastScore();
    }

    /**
     * 順替え
     */
    private void switchOrder() {
        ((JapanInfo) matchInfo).shuffle();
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
        ((JapanInfo) matchInfo).setNewRacks();
        switchOrder();
    }

    /**
     * 再ゲーム確認
     */
    protected void rematchConfirm() {

        // 確認ダイアログ生成
        rematchDialog = new ColorDialog(this, themeColor);
        rematchDialog.setTitle(((JapanInfo) matchInfo).getMaxRackCount() + " more racks , OK ?");
        rematchDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_start.start();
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

    /**
     * 画面が完全に生成されてからサイズ取得する
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // フォーカス移動
        focusCurrentInning();

        // アイコンの座標取得
        for (PointIcon icon : pointIcons) {
            icon.currentX = icon.startX = icon.image.getLeft();
            icon.currentY = icon.startY = icon.image.getTop();
        }
    }

    /**
     * 画面が戻った時に復元する
     */
    @Override
    protected void onResume() {
        super.onResume();

        setAllScore();

        // 履歴参照用表示
        if (isHistory) {
            showHistoryView();
        }
    }

    /**
     * ゲームを終了する
     */
    @Override
    protected void quit() {

        // 確認ダイアログ生成
        quitDialog = new ColorDialog(this, themeColor);
        quitDialog.setTitle(getString(R.string.msg_game_quit));
        quitDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click01.start();
                ((JapanInfo) matchInfo).setGameEnd();
                matchInfo.setEndDate(sdf.format(new Date()));
                quitDialog.dismiss();
                JapanActivity.this.finish();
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

    /**
     * スコア分析ダイアログを出す<BR>
     *
     * rackCount が -1の時はトータルを出す
     */
    private void analyzeDialogOpen(int orderIndex, int rackCount) {

        // サイズ定義
        int dataWidth = ViewSetting.getPixcelFromDip(this, 150);
        int dataHeight = ViewSetting.getPixcelFromDip(this, 20);
        int iconSize = ViewSetting.getPixcelFromDip(this, 15);

        // コンテンツ作成
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new LayoutParams(FP, FP));

        // 名前
        TextView playerName = new TextView(this);
        playerName.setBackgroundResource(R.drawable.bg_gray);
        playerName.setText(((JapanInfo) matchInfo).getPlayerInfo(orderIndex).getName());
        playerName.setGravity(Gravity.CENTER);
        playerName.setEllipsize(TextUtils.TruncateAt.END);
        playerName.setHorizontallyScrolling(true);
        playerName.setTransformationMethod(SingleLineTransformationMethod.getInstance());
        content.addView(playerName, new LayoutParams(dataWidth, dataHeight));

        // イニング
        TextView inningInfo = new TextView(this);
        inningInfo.setBackgroundResource(R.drawable.bg_gray);
        inningInfo.setText(rackCount == -1 ? getString(R.string.rackTotal)
                : getString(R.string.rack) + " " + (((JapanInfo) matchInfo).getPreRackCount() + rackCount + 1));
        inningInfo.setGravity(Gravity.CENTER);
        inningInfo.setEllipsize(TextUtils.TruncateAt.END);
        inningInfo.setHorizontallyScrolling(true);
        inningInfo.setTransformationMethod(SingleLineTransformationMethod.getInstance());
        content.addView(inningInfo, new LayoutParams(dataWidth, dataHeight));

        // スコア
        int[] playerScoreValues;
        if (rackCount == -1) {
            playerScoreValues = ((JapanInfo) matchInfo).getPlayerScores(orderIndex);
        } else {
            playerScoreValues = ((JapanInfo) matchInfo).getPlayerScores(orderIndex, rackCount);
        }
        for (int j = 0; j < ((JapanInfo) matchInfo).getScoreKindCount(); j++) {

            LinearLayout scoreLine = new LinearLayout(this);
            scoreLine.setOrientation(LinearLayout.HORIZONTAL);
            scoreLine.setLayoutParams(new LayoutParams(dataWidth, dataHeight));

            ImageView scoreHead = new ImageView(this);
            scoreHead.setBackgroundResource(R.drawable.bg_gray);
            Drawable iconImage = getResources().getDrawable(pointIconIds[j]);
            iconImage.setBounds(0, 0, iconSize, iconSize);
            scoreHead.setImageDrawable(iconImage);
            scoreHead.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 1));

            TextView scoreBody = new TextView(this);
            scoreBody.setGravity(Gravity.CENTER);
            scoreBody.setBackgroundResource(R.drawable.bg_white);
            scoreBody.setText(String.valueOf(playerScoreValues[j]));
            scoreBody.setLayoutParams(new LinearLayout.LayoutParams(0, FP, 3));

            scoreLine.addView(scoreHead);
            scoreLine.addView(scoreBody);

            content.addView(scoreLine);
        }

        // 分析ダイアログ生成
        analyzeDialog = new ColorDialog(JapanActivity.this, themeColor);
        analyzeDialog.clearContent();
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
}