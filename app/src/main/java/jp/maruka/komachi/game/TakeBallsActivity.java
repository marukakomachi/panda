package jp.maruka.komachi.game;

import java.util.Date;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.game.data.TakeBallsInfo;
import jp.maruka.komachi.view.BallProgress;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class TakeBallsActivity extends MatchActivity {

    /** 各フィールド */
    private BallProgress progress_A;
    private BallProgress progress_B;
    private ImageView btnBallCount_A;
    private ImageView btnBallCount_B;
    private ImageView btnFoulCount_A;
    private ImageView btnFoulCount_B;

    private ImageView logoGame_A;
    private ImageView logoBall_A;
    private ImageView logoGame_B;
    private ImageView logoBall_B;

    private LinearLayout fieldBallCount;
    private LinearLayout fieldFoulCount;

    /** 各情報 */
    private TextView textRaceTo;
    private TextView textSetCount_A;
    private TextView textSetCount_B;
    private TextView textPlusWin_A;
    private TextView textPlusWin_B;
    private TextView textName_A;
    private TextView textName_B;
    private TextView textBalls_A;
    private TextView textBalls_B;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.takeballs);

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

        textRaceTo = (TextView) findViewById(R.id.setCountTotal);
        textSetCount_A = (TextView) findViewById(R.id.setCount_A);
        textSetCount_B = (TextView) findViewById(R.id.setCount_B);
        textPlusWin_A = (TextView) findViewById(R.id.plusWin_A);
        textPlusWin_B = (TextView) findViewById(R.id.plusWin_B);
        textName_A = (TextView) findViewById(R.id.name_A);
        textName_B = (TextView) findViewById(R.id.name_B);
        textBalls_A = (TextView) findViewById(R.id.ball_A);
        textBalls_B = (TextView) findViewById(R.id.ball_B);

        setAllTextInfo();
    }

    /**
     * テキストビューの更新
     */
    protected void setAllTextInfo() {

        super.setAllTextInfo();

        textRaceTo.setText(matchInfo.getRaceTo().toString());

        textPlusWin_A.setText(matchInfo.getPlayerInfo_A().getPlusWin() != 0 ? "( +" + matchInfo.getPlayerInfo_A().getPlusWin().toString() + " )" : "");
        textPlusWin_B.setText(matchInfo.getPlayerInfo_B().getPlusWin() != 0 ? "( +" + matchInfo.getPlayerInfo_B().getPlusWin().toString() + " )" : "");
        textName_A.setText(matchInfo.getPlayerInfo_A().getName());
        textName_B.setText(matchInfo.getPlayerInfo_B().getName());

        setScore();
    }

    /**
     * スコアの更新
     *
     */
    private void setScore() {

        textSetCount_A.setText(((TakeBallsInfo) matchInfo).getSetCount_A().toString());
        textSetCount_B.setText(((TakeBallsInfo) matchInfo).getSetCount_B().toString());

        textBalls_A.setText(((TakeBallsInfo) matchInfo).getBallCount_A().toString());
        textBalls_B.setText(((TakeBallsInfo) matchInfo).getBallCount_B().toString());

        progress_A.invalidate();
        progress_A.setProgress(((TakeBallsInfo) matchInfo).getBallCount_A());
        progress_B.invalidate();
        progress_B.setProgress(((TakeBallsInfo) matchInfo).getBallCount_B());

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
            btnRematch.setVisibility(View.VISIBLE);
            fieldBallCount.setVisibility(View.GONE);
            fieldFoulCount.setVisibility(View.GONE);
            setTotalTime();
            totalTime.setVisibility(View.VISIBLE);
        } else {
            btnRematch.setVisibility(View.GONE);
            totalTime.setVisibility(View.GONE);
            fieldBallCount.setVisibility(View.VISIBLE);
            fieldFoulCount.setVisibility(View.VISIBLE);
        }

        setFaceIcon();
    }

    /**
     * 各フィールドの設定
     */
    protected void prepareFields() {

        super.prepareFields();

        progress_A = (BallProgress) findViewById(R.id.progress_A);
        progress_A.setColor(ThemeColorDao.getInstance(getResources()).getSoftColorId(themeColor));
        progress_A.setMax(7);
        progress_B = (BallProgress) findViewById(R.id.progress_B);
        progress_B.setColor(ThemeColorDao.getInstance(getResources()).getSoftColorId(themeColor));
        progress_B.setMax(7);

        btnBallCount_A = (ImageView) findViewById(R.id.ballCount_A);
        btnBallCount_A.setOnClickListener(this);
        btnBallCount_A.setImageResource(isBlackTheme ? R.drawable.finger_left_white : R.drawable.finger_left);
        btnBallCount_B = (ImageView) findViewById(R.id.ballCount_B);
        btnBallCount_B.setOnClickListener(this);
        btnBallCount_B.setImageResource(isBlackTheme ? R.drawable.finger_right_white : R.drawable.finger_right);
        btnFoulCount_A = (ImageView) findViewById(R.id.foulCount_A);
        btnFoulCount_A.setOnClickListener(this);
        btnFoulCount_A.setImageResource(isBlackTheme ? R.drawable.finger_left_white : R.drawable.finger_left);
        btnFoulCount_B = (ImageView) findViewById(R.id.foulCount_B);
        btnFoulCount_B.setOnClickListener(this);
        btnFoulCount_B.setImageResource(isBlackTheme ? R.drawable.finger_right_white : R.drawable.finger_right);

        logoGame_A = (ImageView) findViewById(R.id.logo_game_A);
        logoGame_A.setImageResource(isBlackTheme ? R.drawable.logo_game_white : R.drawable.logo_game);
        logoGame_B = (ImageView) findViewById(R.id.logo_game_B);
        logoGame_B.setImageResource(isBlackTheme ? R.drawable.logo_game_white : R.drawable.logo_game);
        logoBall_A = (ImageView) findViewById(R.id.logo_ball_A);
        logoBall_A.setImageResource(isBlackTheme ? R.drawable.logo_ball_white : R.drawable.logo_ball);
        logoBall_B = (ImageView) findViewById(R.id.logo_ball_B);
        logoBall_B.setImageResource(isBlackTheme ? R.drawable.logo_ball_white : R.drawable.logo_ball);

        fieldBallCount = (LinearLayout) findViewById(R.id.ballCountField);
        fieldFoulCount = (LinearLayout) findViewById(R.id.foulCountField);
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
        } else {
            updateScore(v);
        }
    }

    private void updateScore(View v) {
        if (v.equals(btnBallCount_A)) {
            se_point02.start();
            ((TakeBallsInfo) matchInfo).setBallToA();
        } else if (v.equals(btnFoulCount_A)) {
            se_click04.start();
            ((TakeBallsInfo) matchInfo).setFoulToA();
        } else if (v.equals(btnBallCount_B)) {
            se_point02.start();
            ((TakeBallsInfo) matchInfo).setBallToB();
        } else if (v.equals(btnFoulCount_B)) {
            se_click04.start();
            ((TakeBallsInfo) matchInfo).setFoulToB();
        }
        setScore();

        if (matchInfo.isGameSet() &&
                (v.equals(btnBallCount_A) || v.equals(btnBallCount_B))) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                // ignore
            }
            se_end.start();
            matchInfo.setEndDate(sdf.format(new Date()));
        }
    }

    /**
     * やり直し
     */
    protected void undo() {
        matchInfo.undo();
        setScore();
        matchInfo.setEndDate("");
    }

    /**
     * もう一度最初から
     */
    protected void rematch() {
        setAllTextInfo();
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