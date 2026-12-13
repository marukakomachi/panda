package jp.maruka.komachi.game;

import java.util.Date;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.game.calc.StraightScoreAnalyzer;
import jp.maruka.komachi.game.data.StraightInfo;
import jp.maruka.komachi.view.ColorDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.view.View.OnTouchListener;
import android.view.ViewGroup.LayoutParams;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

public class StraightActivity extends MatchActivity implements OnLongClickListener, OnTouchListener {

    /** 各フィールド */
    private HorizontalScrollView scoreListView;
    private LinearLayout scoreHeader;
    private LinearLayout preGameMenu;
    private TextView btnBreakChange;
    private TextView btnStart;
    private TextView btnPocket;
    private TextView btnSafty;
    private TextView btnFoul;
    private TextView btnBreakFoul;
    private TextView btnShift;
    private LinearLayout scoreAll;
    private LinearLayout scoreHelper;

    /** 各情報 */
    private TextView scoreHead;
    private TextView textName_A;
    private TextView textGoalPoint_A;
    private TextView textName_B;
    private TextView textGoalPoint_B;
    private TextView textScoreHistory;
    private TextView textOnTable;
    private TextView textOnTableAbove;
    private ProgressBar progress_A;
    private ProgressBar progress_B;

    private ColorDialog reRackDialog;
    private ColorDialog analyzeDialog;

    private InningView[] inningViews;
    private int inningWidth;
    private static final int displayInningNum = 4;

    private Thread timer_thread;
    private boolean onFastCount = false;
    private boolean gameEnd = false;

    private class InningView {
        TextView inningNo;
        TextView score_A;
        TextView score_B;
        TextView scoreTotal_A;
        TextView scoreTotal_B;
    }

    private StraightScoreAnalyzer analyzer;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.straight);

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

        // スコアヘッダ
        scoreHead = (TextView) findViewById(R.id.scoreHead);
        scoreHead.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));

        // 固定情報
        textName_A = (TextView) findViewById(R.id.name_A);
        textGoalPoint_A = (TextView) findViewById(R.id.goalPoint_A);
        textName_B = (TextView) findViewById(R.id.name_B);
        textGoalPoint_B = (TextView) findViewById(R.id.goalPoint_B);

        textScoreHistory = (TextView) findViewById(R.id.scoreHistory);
        textOnTable = (TextView) findViewById(R.id.on_table);
        textOnTableAbove = (TextView) findViewById(R.id.on_table_above);

        // テキストビュー更新
        setAllTextInfo();

        // スコア表作成
        createScoreListBase();

        // スコア初期化
        setAllScore();
    }

    /**
     * テキストビューの更新
     */
    protected void setAllTextInfo() {

        super.setAllTextInfo();

        textName_A.setText(((StraightInfo) matchInfo).getPlayerInfo_A().getName());
        textName_B.setText(((StraightInfo) matchInfo).getPlayerInfo_B().getName());

        textGoalPoint_A.setText(matchInfo.getPlayerInfo_A().getGoalPoint().toString());
        textGoalPoint_B.setText(matchInfo.getPlayerInfo_B().getGoalPoint().toString());

        progress_A.setMax(matchInfo.getPlayerInfo_A().getGoalPoint());
        progress_B.setMax(matchInfo.getPlayerInfo_B().getGoalPoint());
    }

    /**
     * スコア表の作成
     */
    private void createScoreListBase() {

        scoreAll = new LinearLayout(this);
        scoreAll.setOrientation(LinearLayout.HORIZONTAL);
        scoreAll.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        inningViews = new InningView[((StraightInfo) matchInfo).getMaxInning() + 1];
        for (int i = 0; i < ((StraightInfo) matchInfo).getMaxInning(); i++) {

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
        inningViews[((StraightInfo) matchInfo).getMaxInning()] = new InningView();
    }

    /**
     * スコアの更新 更新分のみ
     *
     */
    private void setLastScore() {

        // 最新イニングを更新
        int inning = matchInfo.getInningNo();
        if (inning < ((StraightInfo) matchInfo).getMaxInning()) {
            // スコア
            inningViews[inning].score_A.setText(((StraightInfo) matchInfo).getInningScoreA(inning));
            inningViews[inning].score_B.setText(((StraightInfo) matchInfo).getInningScoreB(inning));
            // スコアトータル
            inningViews[inning].scoreTotal_A.setText(((StraightInfo) matchInfo).getScoreTotalA(inning));
            inningViews[inning].scoreTotal_B.setText(((StraightInfo) matchInfo).getScoreTotalB(inning));
        }
        // 次のイニングを空文字に(Undoの考慮)
        if (inning + 1 < ((StraightInfo) matchInfo).getMaxInning()) {
            // スコア
            inningViews[inning + 1].score_A.setText("");
            inningViews[inning + 1].score_B.setText("");
            // スコアトータル
            inningViews[inning + 1].scoreTotal_A.setText("");
            inningViews[inning + 1].scoreTotal_B.setText("");
        }

        if (matchInfo.isGameSet() && !gameEnd) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                // ignore
            }
            se_end.start();
            matchInfo.setEndDate(sdf.format(new Date()));
            gameEnd = true;
        }

        setScoreCommon();
    }

    /**
     * スコアの更新 全て
     */
    private void setAllScore() {

        // リストビュー更新
        for (int i = 0; i < ((StraightInfo) matchInfo).getMaxInning(); i++) {
            // スコア
            inningViews[i].score_A.setText(((StraightInfo) matchInfo).getInningScoreA(i));
            inningViews[i].score_B.setText(((StraightInfo) matchInfo).getInningScoreB(i));

            // スコアトータル
            inningViews[i].scoreTotal_A.setText(((StraightInfo) matchInfo).getScoreTotalA(i));
            inningViews[i].scoreTotal_B.setText(((StraightInfo) matchInfo).getScoreTotalB(i));
        }

        setScoreCommon();
    }

    /**
     * スコア履歴、Ontable等を更新し、現イニングにフォーカス
     */
    private void setScoreCommon() {
        // フォーカス移動
        focusCurrentInning();

        // スコア履歴更新
        textScoreHistory.setText(((StraightInfo) matchInfo).getScoreHistory());

        // OnTable
        String onTableText = ((StraightInfo) matchInfo).getOnTableCount();
        if (((StraightInfo) matchInfo).isNewBreak()) {
            onTableText = "Break";
            textOnTable.setTextColor(getResources().getColor(R.color.Red));
            textOnTableAbove.setVisibility(View.GONE);
        } else {
            textOnTable.setTextColor(getResources().getColor(isBlackTheme ? R.color.White : R.color.Black));
            textOnTableAbove.setVisibility(View.VISIBLE);
        }
        textOnTable.setText(onTableText);

        // プログレスバー更新
        progress_A.setProgress(((StraightInfo) matchInfo).getTotalPoint_A());
        progress_B.setProgress(((StraightInfo) matchInfo).getTotalPoint_B());

        // 顔アイコン
        setFaceIcon();

        if (matchInfo.isGameSet()) {
            // ゲーム終了していたらアイコンを消す
            // ロングタッチ中だった場合は止める
            onFastCount = false;
            handler.sendEmptyMessage(0);

            // 通常メニューを消す
            deleteNormalMenus();
            // 結果メニューを出す
            displayResultMenus();

        } else {
            // 通常メニューを出す
            displayNormalMenu();
        }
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
        for (int i = 0; i < ((StraightInfo) matchInfo).getMaxInning(); i++) {
            inningViews[i].scoreTotal_A.setBackgroundResource(R.drawable.bg_white);
            inningViews[i].scoreTotal_B.setBackgroundResource(R.drawable.bg_white);
        }

        if (matchInfo.getInningNo() < ((StraightInfo) matchInfo).getMaxInning()) {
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

        scoreListView = (HorizontalScrollView) findViewById(R.id.scoreList);
        scoreHeader = (LinearLayout) findViewById(R.id.scoreHeader);
        scoreHeader.setOnClickListener(this);

        preGameMenu = (LinearLayout) findViewById(R.id.preGameMenu);

        btnBreakChange = (TextView) findViewById(R.id.break_change);
        btnBreakChange.setOnClickListener(this);
        btnStart = (TextView) findViewById(R.id.start);
        btnStart.setOnClickListener(this);

        btnPocket = (TextView) findViewById(R.id.pocket);
        btnPocket.setOnClickListener(this);
        btnPocket.setOnLongClickListener(this);
        btnPocket.setOnTouchListener(this);
        btnSafty = (TextView) findViewById(R.id.safety);
        btnSafty.setOnClickListener(this);
        btnFoul = (TextView) findViewById(R.id.foul);
        btnFoul.setOnClickListener(this);
        btnBreakFoul = (TextView) findViewById(R.id.break_foul);
        btnBreakFoul.setOnClickListener(this);
        btnShift = (TextView) findViewById(R.id.change_player);
        btnShift.setOnClickListener(this);

        progress_A = (ProgressBar) findViewById(R.id.progress_A);
        progress_A.setProgressDrawable(getResources().getDrawable(ThemeColorDao.getInstance(getResources()).getProgressDrawableId(themeColor)));

        progress_B = (ProgressBar) findViewById(R.id.progress_B);
        progress_B.setProgressDrawable(getResources().getDrawable(ThemeColorDao.getInstance(getResources()).getProgressDrawableId(themeColor)));

        scoreHelper = (LinearLayout) findViewById(R.id.score_helper);
    }

    /**
     * スコアの更新
     *
     * @param v
     */
    private void scoreUpdate(View v) {

        if (v.equals(btnPocket)) {
            se_click01.start();
            ((StraightInfo) matchInfo).setPocket();
            setLastScore();
        } else if (v.equals(btnSafty)) {
            se_click03.start();
            ((StraightInfo) matchInfo).setSafety();
            setLastScore();
        } else if (v.equals(btnFoul)) {
            se_click04.start();
            if (((StraightInfo) matchInfo).isThreeFoul()) {
                ((StraightInfo) matchInfo).set3Foul();
                if (matchInfo.getInningNo() < matchInfo.getMaxInning() - 1) {
                    reRackConfirm();
                } else {
                    setLastScore();
                }
            } else {
                ((StraightInfo) matchInfo).setFoul();
                setLastScore();
            }
        } else if (v.equals(btnBreakFoul)) {
            se_click01.start();
            reRackConfirm();
        } else if (v.equals(btnShift)) {
            se_select01.start();
            ((StraightInfo) matchInfo).shiftPlayer();
            setLastScore();
        } else if (v.equals(scoreHeader)) {
            se_click01.start();
            analyzeDialogOpen();
        }

        if (matchInfo.isGameSet() &&
                (v.equals(btnPocket) || v.equals(btnSafty) || v.equals(btnFoul) || v.equals(btnBreakFoul) || v.equals(btnShift))) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                // ignore
            }
            se_end.start();
            matchInfo.setEndDate(sdf.format(new Date()));
        }
    }

    public boolean onLongClick(View v) {
        if (v.equals(btnPocket)) {
            onFastCount = true;
            timer_thread = new Thread(timer);
            timer_thread.start();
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
                                ((StraightInfo) matchInfo).setPocket();
                                setLastScore();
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
     * クリックリスナ
     */
    public void onClick(View v) {
        super.onClick(v);

        if (v.equals(btnRematch)) {
            se_click01.start();
            rematchConfirm();
        } else if (v.equals(btnBreakChange)) {
            se_select01.start();
            changeBreak();
        } else if (v.equals(btnStart)) {
            se_click01.start();
            startConfirm();
        } else {
            scoreUpdate(v);
        }
    }

    @Override
    protected void startGame() {
        ((StraightInfo) matchInfo).setPreGame(false);
        setScoreCommon();
    }

    /**
     * やり直し
     */
    protected void undo() {
        matchInfo.undo();
        setLastScore();
        gameEnd = false;
    }

    /**
     * 再ラックの確認
     */
    private void reRackConfirm() {

        // 確認ダイアログ生成
        reRackDialog = new ColorDialog(this, themeColor);
        reRackDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {

                se_click01.start();

                if (!((StraightInfo) matchInfo).isThreeFoul()) {
                    ((StraightInfo) matchInfo).setIllegalBreak();
                }
                setLastScore();
                ((StraightInfo) matchInfo).shiftPlayer();
                setLastScore();
                ((StraightInfo) matchInfo).shiftPlayer();
                setLastScore();
                ((StraightInfo) matchInfo).setNewBreak();
                setLastScore();
                reRackDialog.dismiss();
            }
        }, null);
        reRackDialog.setCancelButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {

                se_click01.start();

                if (!((StraightInfo) matchInfo).isThreeFoul()) {
                    ((StraightInfo) matchInfo).setIllegalBreak();
                    setLastScore();
                }
                ((StraightInfo) matchInfo).shiftPlayer();
                setLastScore();
                reRackDialog.dismiss();
            }
        }, getString(R.string.no));
        reRackDialog.setTitle(getString(R.string.msg_rerack_confirm));
        reRackDialog.show();
    }

    /**
     * もう一度最初から
     */
    protected void rematch() {
        setAllScore();
    }

    /**
     * ブレイクを交代。
     */
    private void changeBreak() {
        matchInfo.switchOrder();

        setAllTextInfo();
        setFaceIcon();
    }

    /**
     * スコア分析ダイアログを出す
     */
    private void analyzeDialogOpen() {

        // 分析ダイアログ生成
        analyzeDialog = new ColorDialog(StraightActivity.this, themeColor);
        analyzeDialog.clearContent();

        ScrollView content = (ScrollView) this.getLayoutInflater().inflate(R.layout.straight_dialog, null);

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
        analyzer = new StraightScoreAnalyzer((StraightInfo) matchInfo);

        TextView inningA = (TextView) content.findViewById(R.id.inningA);
        inningA.setText(String.valueOf(analyzer.getInningA() + 1));
        TextView totalPointA = (TextView) content.findViewById(R.id.totalPointA);
        totalPointA.setText(String.valueOf(((StraightInfo) matchInfo).getTotalPoint_A()));
        TextView safetyCountA = (TextView) content.findViewById(R.id.safetyCountA);
        safetyCountA.setText(String.valueOf(analyzer.getSafetyCountA()));
        TextView averageA = (TextView) content.findViewById(R.id.averageA);
        averageA.setText(analyzer.getAverageA());
        TextView highRunA = (TextView) content.findViewById(R.id.highRunA);
        highRunA.setText(analyzer.getHighrunA());

        TextView inningB = (TextView) content.findViewById(R.id.inningB);
        inningB.setText(String.valueOf(analyzer.getInningB() + 1));
        TextView totalPointB = (TextView) content.findViewById(R.id.totalPointB);
        totalPointB.setText(String.valueOf(((StraightInfo) matchInfo).getTotalPoint_B()));
        TextView safetyCountB = (TextView) content.findViewById(R.id.safetyCountB);
        safetyCountB.setText(String.valueOf(analyzer.getSafetyCountB()));
        TextView averageB = (TextView) content.findViewById(R.id.averageB);
        averageB.setText(analyzer.getAverageB());
        TextView highRunB = (TextView) content.findViewById(R.id.highRunB);
        highRunB.setText(analyzer.getHighrunB());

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
     * 通常メニューを出す
     */
    private void displayNormalMenu() {

        if (((StraightInfo) matchInfo).isPreGame()) {
            preGameMenu.setVisibility(View.VISIBLE);
            deleteNormalMenus();
        } else {
            // スコア用アイコンの表示・非表示
            preGameMenu.setVisibility(View.GONE);
            btnPocket.setVisibility(((StraightInfo) matchInfo).isPocketable() ? View.VISIBLE : View.INVISIBLE);
            btnSafty.setVisibility(((StraightInfo) matchInfo).isPocketable() ? View.VISIBLE : ((StraightInfo) matchInfo).isNewBreak() ? View.GONE : View.INVISIBLE);
            btnBreakFoul.setVisibility(((StraightInfo) matchInfo).isNewBreak() && !((StraightInfo) matchInfo).isFoul() ? View.VISIBLE : View.GONE);
            btnFoul.setVisibility(((StraightInfo) matchInfo).isFoul() ? View.INVISIBLE : View.VISIBLE);
            // onTableとshiftのボタンは常に出す
            scoreHelper.setVisibility(View.VISIBLE);
            btnShift.setVisibility(((StraightInfo) matchInfo).isNewBreak() ? View.GONE : View.VISIBLE);
        }
        // 結果ビューを消す
        btnRematch.setVisibility(View.GONE);
        totalTime.setVisibility(View.GONE);
    }

    /**
     * 通常メニューを消す
     */
    private void deleteNormalMenus() {
        scoreHelper.setVisibility(View.GONE);
        btnPocket.setVisibility(View.GONE);
        btnFoul.setVisibility(View.GONE);
        btnBreakFoul.setVisibility(View.GONE);
        btnSafty.setVisibility(View.GONE);
        btnShift.setVisibility(View.GONE);
    }

    /**
     * 結果メニューを出す
     */
    private void displayResultMenus() {
        btnRematch.setVisibility(View.VISIBLE);
        setTotalTime();
        totalTime.setVisibility(View.VISIBLE);
        deleteNormalMenus();
        preGameMenu.setVisibility(View.GONE);
    }

    /**
     * 顔アイコンの制御
     */
    @Override
    protected void setFaceIcon() {
        super.setFaceIcon();
    }

    /**
     * 画面が完全に生成されてからサイズ取得する
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // フォーカス移動
        inningWidth = scoreAll.getWidth() / ((StraightInfo) matchInfo).getMaxInning();
        focusCurrentInning();
    }

    /**
     * 画面が消える時に状態を保存する
     */
    @Override
    protected void onPause() {
        super.onPause();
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