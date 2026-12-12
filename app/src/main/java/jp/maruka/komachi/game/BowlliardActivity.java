package jp.maruka.komachi.game;

import java.util.Date;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.db.data.FaceIcon;
import jp.maruka.komachi.game.calc.BowlliardScoreAnalyzer;
import jp.maruka.komachi.game.data.BowlliardInfo;
import jp.maruka.komachi.view.ColorDialog;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup.LayoutParams;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class BowlliardActivity extends MatchActivity {

    /** 各フィールド */
    LinearLayout linearResultMenu;
    LinearLayout allScore;
    TextView textPlayerName;
    TextView textBowladon;

    ImageView btn1;
    ImageView btn2;
    ImageView btn3;
    ImageView btn4;
    ImageView btn5;
    ImageView btn6;
    ImageView btn7;
    ImageView btn8;
    ImageView btn9;
    TextView btn0;
    TextView btnBonus;

    public class FrameView {
        int frameNumber = -1;
        TextView header;
        TextView point1st;
        TextView point2nd;
        TextView point3rd;
        TextView score;
    }

    private FrameView[] frameArray = new FrameView[10];

    BowlliardScoreAnalyzer analyzer;
    ColorDialog analyzeDialog;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.bowlliard);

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

        textPlayerName = (TextView) findViewById(R.id.name_A);
        textPlayerName.setText(((BowlliardInfo) matchInfo).getPlayerInfo_A().getName());
        imgUser1 = (ImageView) findViewById(R.id.imgUser1);

        allScore = (LinearLayout) findViewById(R.id.scoreInfo);
        allScore.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout score = null;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT);
        for (int i = 0; i < frameArray.length; i++) {
            frameArray[i] = new FrameView();
            if (i == BowlliardInfo.maxInning) {
                params = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT);
                params.weight = 3;
                score = (LinearLayout) this.getLayoutInflater().inflate(R.layout.bowlliard_frame_last, null);
                frameArray[i].point3rd = (TextView) score.findViewById(R.id.score_3);
            } else {
                params.weight = 2;
                score = (LinearLayout) this.getLayoutInflater().inflate(R.layout.bowlliard_frame, null);
            }

            frameArray[i].header = (TextView) score.findViewById(R.id.scoreHead);
            frameArray[i].header.setText(String.valueOf(i + 1));
            frameArray[i].header.setBackgroundResource(ThemeColorDao.getInstance(getResources()).getBackDrawableId(themeColor));

            frameArray[i].point1st = (TextView) score.findViewById(R.id.score_1);
            frameArray[i].point2nd = (TextView) score.findViewById(R.id.score_2);
            frameArray[i].score = (TextView) score.findViewById(R.id.score);

            allScore.addView(score, params);
        }

        allScore.setOnClickListener(this);

        setAllTextInfo();

    }

    /**
     * テキストビューの更新
     */
    protected void setAllTextInfo() {

        super.setAllTextInfo();

        // 画像更新
        imgUser1.setImageResource(FaceIcon.getFaceType(matchInfo.getPlayerInfo_A().getFaceType()).getFineId());

        if (((BowlliardInfo) matchInfo).isStrikeAble()) {
            btnBonus.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.strike_icon, 0, 0);
            btnBonus.setText(getString(R.string.strike));
        } else {
            btnBonus.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.spare_icon, 0, 0);
            btnBonus.setText(getString(R.string.spare));
        }

        // 最後に表示で、REDOするときの考慮で一旦スコアをクリアする
        clearScoreText();

        // スコア更新
        for (int i = 0; i < frameArray.length; i++) {
            frameArray[i].point1st.setText(((BowlliardInfo) matchInfo).getScore1st(i));
            frameArray[i].point2nd.setText(((BowlliardInfo) matchInfo).getScore2nd(i));
            if (i == frameArray.length - 1) {
                frameArray[i].point3rd.setText(((BowlliardInfo) matchInfo).getScore3rd(i));
            }

            if (((BowlliardInfo) matchInfo).getScoreDisplay().equals(BowlliardInfo.scoreDisplayAll)
                    || (((BowlliardInfo) matchInfo).getScoreDisplay().equals(BowlliardInfo.scoreDisplayLast) && ((BowlliardInfo) matchInfo).isGameSet())) {
                frameArray[i].score.setText(((BowlliardInfo) matchInfo).getScore(i));
            }
        }
    }

    /**
     * スコアのクリア
     */
    private void clearScoreText() {
        for (int i = 0; i < frameArray.length; i++) {
            frameArray[i].score.setText("");
        }
    }

    /**
     * 各フィールドの設定
     */
    protected void prepareFields() {
        super.prepareFields();
        textBowladon = (TextView) findViewById(R.id.display_bowladon);
        textBowladon.setOnClickListener(this);
        textBowladon.setCompoundDrawablesWithIntrinsicBounds(isBlackTheme ? R.drawable.emotion_smile_icon_white : R.drawable.emotion_smile_icon, 0, 0, 0);

        linearResultMenu = (LinearLayout) findViewById(R.id.resultMenu);
        linearResultMenu.setVisibility(View.GONE);

        btn0 = (TextView) findViewById(R.id.btn_0);
        btn0.setOnClickListener(this);
        btn1 = (ImageView) findViewById(R.id.btn_1);
        btn1.setOnClickListener(this);
        btn2 = (ImageView) findViewById(R.id.btn_2);
        btn2.setOnClickListener(this);
        btn3 = (ImageView) findViewById(R.id.btn_3);
        btn3.setOnClickListener(this);
        btn4 = (ImageView) findViewById(R.id.btn_4);
        btn4.setOnClickListener(this);
        btn5 = (ImageView) findViewById(R.id.btn_5);
        btn5.setOnClickListener(this);
        btn6 = (ImageView) findViewById(R.id.btn_6);
        btn6.setOnClickListener(this);
        btn7 = (ImageView) findViewById(R.id.btn_7);
        btn7.setOnClickListener(this);
        btn8 = (ImageView) findViewById(R.id.btn_8);
        btn8.setOnClickListener(this);
        btn9 = (ImageView) findViewById(R.id.btn_9);
        btn9.setOnClickListener(this);
        btnBonus = (TextView) findViewById(R.id.btn_bonus);
        btnBonus.setOnClickListener(this);

        analyzer = new BowlliardScoreAnalyzer();
    }

    /**
     * クリックリスナ
     *
     */
    public void onClick(View v) {
        super.onClick(v);

        if (v.equals(allScore)) {
            se_click01.start();
            analyzeDialogOpen();
        } else if (v.equals(textBowladon)) {
            se_click01.start();
            share(((BowlliardInfo) matchInfo).toBowladonText());
        } else if (v.equals(btnRematch)) {
            se_click01.start();
            rematchConfirm();
        } else {
            score(v);
        }
    }

    void rematch() {
        ((BowlliardInfo) matchInfo).init();
        refreshViews();
    }

    /**
     * やり直し
     */
    protected void undo() {

        ((BowlliardInfo) matchInfo).undo();
        refreshViews();
    }

    /**
     * スコアを反映する
     */
    private void score(View v) {

        try {
            if (v.equals(btn0)) {
                se_click04.start();
                ((BowlliardInfo) matchInfo).setScore(0);
            } else if (v.equals(btn1)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(1);
            } else if (v.equals(btn2)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(2);
            } else if (v.equals(btn3)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(3);
            } else if (v.equals(btn4)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(4);
            } else if (v.equals(btn5)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(5);
            } else if (v.equals(btn6)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(6);
            } else if (v.equals(btn7)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(7);
            } else if (v.equals(btn8)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(8);
            } else if (v.equals(btn9)) {
                se_point02.start();
                ((BowlliardInfo) matchInfo).setScore(9);
            } else if (v.equals(btnBonus)) {
                se_point01.start();
                ((BowlliardInfo) matchInfo).setBonus();
            } else {
                return;
            }
        } catch (NumberFormatException e) {
            // ignore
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

        refreshViews();
    }

    private void refreshViews() {
        // テキストビューの更新
        setAllTextInfo();

        // ボタンの表示・非表示
        if (((BowlliardInfo) matchInfo).isGameSet()) {
            displayOptionMenu();
        } else {
            hideBtnField(((BowlliardInfo) matchInfo).getRestPoint());
        }
    }

    /**
     * 得点入力ボタンの表示・非表示
     *
     * @param rest
     *            表示するボタンの最大値 例えば6なら7,8,9が非表示になる 0の場合はすべてのボタンを非表示にする
     */
    private void hideBtnField(int rest) {

        // 初期化
        linearResultMenu.setVisibility(View.GONE);
        btn0.setVisibility(View.VISIBLE);
        btn1.setVisibility(View.VISIBLE);
        btn2.setVisibility(View.VISIBLE);
        btn3.setVisibility(View.VISIBLE);
        btn4.setVisibility(View.VISIBLE);
        btn5.setVisibility(View.VISIBLE);
        btn6.setVisibility(View.VISIBLE);
        btn7.setVisibility(View.VISIBLE);
        btn8.setVisibility(View.VISIBLE);
        btn9.setVisibility(View.VISIBLE);
        btnBonus.setVisibility(View.VISIBLE);

        switch (rest) {

        case 1:
            btn2.setVisibility(View.INVISIBLE);
        case 2:
            btn3.setVisibility(View.INVISIBLE);
        case 3:
            btn4.setVisibility(View.INVISIBLE);
        case 4:
            btn5.setVisibility(View.INVISIBLE);
        case 5:
            btn6.setVisibility(View.INVISIBLE);
        case 6:
            btn7.setVisibility(View.INVISIBLE);
        case 7:
            btn8.setVisibility(View.INVISIBLE);
        case 8:
            btn9.setVisibility(View.INVISIBLE);
            break;
        }
    }

    /**
     * ゲーム終了時の選択メニュー表示
     */
    private void displayOptionMenu() {
        removeBtnField();

        setTotalTime();
        linearResultMenu.setVisibility(View.VISIBLE);
    }

    /**
     * 得点入力ボタンを完全に消す
     */
    private void removeBtnField() {
        btn0.setVisibility(View.GONE);
        btn1.setVisibility(View.GONE);
        btn2.setVisibility(View.GONE);
        btn3.setVisibility(View.GONE);
        btn4.setVisibility(View.GONE);
        btn5.setVisibility(View.GONE);
        btn6.setVisibility(View.GONE);
        btn7.setVisibility(View.GONE);
        btn8.setVisibility(View.GONE);
        btn9.setVisibility(View.GONE);
        btnBonus.setVisibility(View.GONE);
    }

    /**
     * スコア分析ダイアログを出す
     */
    private void analyzeDialogOpen() {

        analyzer.setScoreInfo((BowlliardInfo) matchInfo);
        analyzer.analyze();

        // 確認ダイアログ生成
        analyzeDialog = new ColorDialog(BowlliardActivity.this, themeColor);

        analyzeDialog.setOkButtonListner(new OnClickListener() {
            @Override
            public void onClick(View v) {
                se_click02.start();
                analyzeDialog.dismiss();
            }
        }, null);

        LinearLayout content = (LinearLayout) this.getLayoutInflater().inflate(R.layout.bowlliard_dialog, null);
        TextView strikeNum = (TextView) content.findViewById(R.id.strikeNum);
        strikeNum.setText(getString(R.string.strike) + " : " + analyzer.getStrikeCount());
        TextView spareNum = (TextView) content.findViewById(R.id.spareNum);
        spareNum.setText(getString(R.string.spare) + " : " + analyzer.getSpareCount());
        TextView shootRate = (TextView) content.findViewById(R.id.shootRate);
        shootRate.setText(getString(R.string.shootRate) + " : " + analyzer.getShootRate() + "% (" + analyzer.getShootCount() + " / " + analyzer.getTotalShoot() + ")");
        TextView highRun = (TextView) content.findViewById(R.id.highRun);
        highRun.setText(getString(R.string.highRun) + " : " + analyzer.getHighRun());
        analyzeDialog.setContent(content);

        analyzeDialog.setTitle(getString(R.string.msg_score_analyze));

        analyzeDialog.show();
    }

    /**
     * 画面が戻った時に復元する
     */
    @Override
    protected void onResume() {
        super.onResume();

        refreshViews();
        setScreenBackLight();

        // 履歴参照用表示
        if (isHistory) {
            showHistoryView();
        }
    }
}