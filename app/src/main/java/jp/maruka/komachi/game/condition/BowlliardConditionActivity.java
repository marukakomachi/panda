package jp.maruka.komachi.game.condition;

import jp.maruka.komachi.R;
import jp.maruka.komachi.game.data.BowlliardInfo;
import jp.maruka.komachi.game.data.MatchInfo;
import android.os.Bundle;
import android.widget.RadioButton;

public class BowlliardConditionActivity extends ConditionActivity {

    /** 入力情報 */
    private RadioButton radioScoreNo, radioScoreLast, radioScoreAll;

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.bowlliard_condition);

        // ビュー準備
        prepareViews();
    }

    /**
     * テキスト設定
     */
    protected void prepareViews() {
        super.prepareViews();

        radioScoreLast = (RadioButton) findViewById(R.id.scoreDisp1);
        radioScoreAll = (RadioButton) findViewById(R.id.scoreDisp2);
        radioScoreNo = (RadioButton) findViewById(R.id.scoreDisp3);

        String checkStr = getString(R.string.scoreDisplay_Last);
        if (checkStr.equals(getString(R.string.scoreDisplay_All))) {
            radioScoreAll.setChecked(true);
        } else if (checkStr.equals(getString(R.string.scoreDisplay_No))) {
            radioScoreNo.setChecked(true);
        } else {
            radioScoreLast.setChecked(true);
        }
    }

    /**
     * 入力情報を収集
     *
     * @return
     */
    @Override
    protected void collectInputCondition() {
        super.collectInputCondition();

        if (radioScoreLast.isChecked()) {
            ((BowlliardInfo) inputCondition).setScoreDisplay(BowlliardInfo.scoreDisplayLast);
        } else if (radioScoreAll.isChecked()) {
            ((BowlliardInfo) inputCondition).setScoreDisplay(BowlliardInfo.scoreDisplayAll);
        } else if (radioScoreNo.isChecked()) {
            ((BowlliardInfo) inputCondition).setScoreDisplay(BowlliardInfo.scoreDisplayNo);
        }
    }

    @Override
    protected MatchInfo getMatchInfoInstance() {
        return new BowlliardInfo();
    }
}
