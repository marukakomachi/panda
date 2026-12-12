package jp.maruka.komachi.game.condition;

import jp.maruka.komachi.R;
import jp.maruka.komachi.game.data.Apa9Info;
import jp.maruka.komachi.game.data.MatchInfo;
import android.os.Bundle;

public class Apa9ConditionActivity extends ConditionActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.apa9_condition);

        // 各テキスト設定
        prepareViews();
    }

    /**
     * テキスト設定
     */
    protected void prepareViews() {
        super.prepareViews();

        textSk_A.setText(Apa9Info.DEFALUT_SK);
        textSk_B.setText(Apa9Info.DEFALUT_SK);

        textInning.setText(Apa9Info.DEFALT_INNING_NUM);
    }

    @Override
    protected MatchInfo getMatchInfoInstance() {
        return new Apa9Info(Integer.valueOf(textInning.getText().toString()));
    }
}
