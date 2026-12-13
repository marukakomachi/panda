package jp.maruka.komachi.game;

import java.util.Date;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.game.data.SetMatchInfo;
import jp.maruka.komachi.view.ColorDialog;
import android.graphics.Rect;
import android.os.Bundle;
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

public class SetMatchActivity extends MatchActivity implements OnTouchListener {

    /** 各フィールド */
    private FrameLayout field_A;
    private FrameLayout field_B;
    private LinearLayout linearRaceTo;

    /** 各イメージ */
    private ImageView imgSetIcon;

    /** 各情報 */
    private TextView textRaceTo;
    private TextView textSetCount_A;
    private TextView textPlusWin_A;
    private TextView textName_A;
    private TextView textSetCount_B;
    private TextView textPlusWin_B;
    private TextView textName_B;

    /** 座標 */
    private int startX;
    private int startY;
    private int currentX;
    private int currentY;
    private int offsetX;
    private int offsetY;

    private Animation anime;
    private Rect rect = new Rect();

    /** 判定処理用 */
    private TextView countUpTarget = null;
    private boolean isCountUp = false;

    /** 履歴ダイアログ */
    ColorDialog historyDialog;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.setmatch);

        // 各フィールド設定
        prepareFields();

        // アニメ設定
        prepareAnimes();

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

        textRaceTo = (TextView) findViewById(R.id.setCountTotal);
        textSetCount_A = (TextView) findViewById(R.id.setCount_A);
        textSetCount_B = (TextView) findViewById(R.id.setCount_B);
        textPlusWin_A = (TextView) findViewById(R.id.plusWin_A);
        textPlusWin_B = (TextView) findViewById(R.id.plusWin_B);
        textName_A = (TextView) findViewById(R.id.name_A);
        textName_B = (TextView) findViewById(R.id.name_B);

        setAllTextInfo();
    }

    /**
     * テキストビューの更新
     */
    protected void setAllTextInfo() {

        super.setAllTextInfo();

        textRaceTo.setText(matchInfo.getRaceTo().toString());
        setScore();
        textPlusWin_A.setText(matchInfo.getPlayerInfo_A().getPlusWin() != 0 ? "( +" + matchInfo.getPlayerInfo_A().getPlusWin().toString() + " )" : "");
        textPlusWin_B.setText(matchInfo.getPlayerInfo_B().getPlusWin() != 0 ? "( +" + matchInfo.getPlayerInfo_B().getPlusWin().toString() + " )" : "");
        textName_A.setText(matchInfo.getPlayerInfo_A().getName());
        textName_B.setText(matchInfo.getPlayerInfo_B().getName());
    }

    /**
     * スコアの更新
     *
     */
    private void setScore() {

        textSetCount_A.setText(((SetMatchInfo) matchInfo).getSetCount_A().toString());
        textSetCount_B.setText(((SetMatchInfo) matchInfo).getSetCount_B().toString());
        if (matchInfo.isGameSet()) {

            if (matchInfo.winsA()) {
                textSetCount_A.setText("W");
            } else {
                textSetCount_B.setText("W");
            }

            // ゲーム終了時は終了時刻を設定
            if (matchInfo.getEndDate() == null || matchInfo.getEndDate().length() == 0) {
                se_end.start();
                matchInfo.setEndDate(sdf.format(new Date()));
            }

            // ゲーム終了していたらアイコンを消す
            imgSetIcon.setVisibility(View.INVISIBLE);
            btnRematch.setVisibility(View.VISIBLE);
            setTotalTime();
            totalTime.setVisibility(View.VISIBLE);
        } else {
            imgSetIcon.setVisibility(View.VISIBLE);
            btnRematch.setVisibility(View.GONE);
            totalTime.setVisibility(View.GONE);
        }

        setFaceIcon();
    }

    /**
     * 各フィールドの設定
     */
    protected void prepareFields() {

        super.prepareFields();

        linearRaceTo = (LinearLayout) findViewById(R.id.raceTo);
        linearRaceTo.setOnClickListener(this);

        imgSetIcon = (ImageView) findViewById(R.id.image_set_icon);
        imgSetIcon.setImageResource(gameDao.getGameInfo(matchInfo.getGameKind()).getIconId());
        imgSetIcon.setOnTouchListener(this);

        field_A = (FrameLayout) findViewById(R.id.field_A);
        field_B = (FrameLayout) findViewById(R.id.field_B);
    }

    /**
     * アニメの設定
     */
    private void prepareAnimes() {
        anime = AnimationUtils.loadAnimation(this, R.anim.rotate);
        anime.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {
                se_point01.start();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                // アイコンを戻す
                currentX = startX;
                currentY = startY;
                moveIcon();

                // カウントアップ
                countUpSetNum();
            }
        });
    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {
        super.onClick(v);

        if (v.equals(btnRematch)) {
            se_click01.start();
            rematchConfirm();
        } else if (v.equals(linearRaceTo)) {
            se_click01.start();
            displayHistory();
        }
    }

    /**
     * 対戦履歴の表示
     */
    private void displayHistory() {

        historyDialog = new ColorDialog(this, themeColor);
        historyDialog.setTitle(getString(R.string.history));
        historyDialog.setContent(createHistoryTable());
        historyDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                historyDialog.dismiss();
            }
        }, null);
        historyDialog.show();
    }

    private LinearLayout createHistoryTable() {

        LinearLayout retView = new LinearLayout(this);
        retView.setOrientation(LinearLayout.HORIZONTAL);
        retView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        // ヘッダ部分
        LinearLayout scoreHead = (LinearLayout) this.getLayoutInflater().inflate(R.layout.setmatch_score_head, null);
        TextView nameHead = (TextView) scoreHead.findViewById(R.id.gameNo);
        nameHead.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
        TextView nameA = (TextView) scoreHead.findViewById(R.id.score_A);
        nameA.setText(((SetMatchInfo) matchInfo).getPlayerInfo_A().getName());
        TextView nameB = (TextView) scoreHead.findViewById(R.id.score_B);
        nameB.setText(((SetMatchInfo) matchInfo).getPlayerInfo_B().getName());
        retView.addView(scoreHead);

        // スコア部分
        LinearLayout scoreAll = new LinearLayout(this);
        scoreAll.setOrientation(LinearLayout.HORIZONTAL);
        scoreAll.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        for (int i = 0; i < (((SetMatchInfo) matchInfo).getRaceTo() * 2 - 1 - matchInfo.getPlayerInfo_A().getPlusWin() - matchInfo.getPlayerInfo_B().getPlusWin()); i++) {

            LinearLayout game = (LinearLayout) this.getLayoutInflater().inflate(R.layout.setmatch_score, null);

            // ゲーム番号
            TextView gameNo = (TextView) game.findViewById(R.id.gameNo);
            gameNo.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
            gameNo.setText(String.valueOf(i + 1));
            // スコア
            TextView score_A = (TextView) game.findViewById(R.id.score_A);
            score_A.setText(((SetMatchInfo) matchInfo).gameGotA(i) ? getString(R.string.get) : "");
            TextView score_B = (TextView) game.findViewById(R.id.score_B);
            score_B.setText(((SetMatchInfo) matchInfo).gameGotB(i) ? getString(R.string.get) : "");

            scoreAll.addView(game);
        }

        // 合計部分
        LinearLayout total = (LinearLayout) this.getLayoutInflater().inflate(R.layout.setmatch_score, null);
        TextView totalHead = (TextView) total.findViewById(R.id.gameNo);
        totalHead.setText(getString(R.string.total));
        totalHead.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));
        TextView totalA = (TextView) total.findViewById(R.id.score_A);
        totalA.setText(((SetMatchInfo) matchInfo).getSetCount_A().toString());
        TextView totalB = (TextView) total.findViewById(R.id.score_B);
        totalB.setText(((SetMatchInfo) matchInfo).getSetCount_B().toString());
        scoreAll.addView(total);

        HorizontalScrollView scoreList = new HorizontalScrollView(this);
        scoreList.setHorizontalScrollBarEnabled(false);
        scoreList.addView(scoreAll);

        retView.addView(scoreList);

        return retView;
    }

    /**
     * やり直し
     */
    protected void undo() {
        super.undo();
        matchInfo.undo();
        setAllTextInfo();
        matchInfo.setEndDate("");
    }

    /**
     * もう一度最初から
     */
    protected void rematch() {
        ((SetMatchInfo) matchInfo).init();
        setAllTextInfo();
    }

    /**
     * タッチリスナ
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        int x = (int) event.getRawX();
        int y = (int) event.getRawY();

        if (event.getAction() == MotionEvent.ACTION_MOVE) {

            int diffX = offsetX - x;
            int diffY = offsetY - y;

            currentX -= diffX;
            currentY -= diffY;
            moveIcon();

            offsetX = x;
            offsetY = y;

        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            offsetX = x;
            offsetY = y;
        } else if (event.getAction() == MotionEvent.ACTION_UP) {

            // 座標判定
            checkIconOffset(x, y);

            // カウントアップ対象であればアニメーション
            if (isCountUp) {
                // アニメーション
                imgSetIcon.setAnimation(anime);
                imgSetIcon.startAnimation(anime);
            } else {
                // アイコンを戻す
                currentX = startX;
                currentY = startY;
                moveIcon();
            }
        }

        return true;
    }

    /**
     * アイコンの移動
     */
    private void moveIcon() {
        imgSetIcon.layout(currentX, currentY, currentX + imgSetIcon.getWidth(), currentY + imgSetIcon.getHeight());
    }

    /**
     * 座標を受け取り、そこがスコアフィールドならセットカウントを増やす
     *
     * @param x
     * @param y
     */
    private void checkIconOffset(int x, int y) {

        // 初期化
        countUpTarget = null;

        // プレイヤーA
        field_A.getHitRect(rect);
        if (rect.contains(x, y)) {
            countUpTarget = textSetCount_A;
        } else {
            // プレイヤーB
            field_B.getHitRect(rect);
            if (rect.contains(x, y)) {
                countUpTarget = textSetCount_B;
            }
        }

        isCountUp = countUpTarget != null;
    }

    /**
     * セット数のカウントアップ
     *
     */
    private void countUpSetNum() {

        if (countUpTarget.equals(textSetCount_A)) {
            ((SetMatchInfo) matchInfo).setCountToA();
        } else {
            ((SetMatchInfo) matchInfo).setCountToB();
        }

        setScore();
    }

    /**
     * 画面が完全に生成されてから座標を取得する
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        currentX = startX = imgSetIcon.getLeft();
        currentY = startY = imgSetIcon.getTop();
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