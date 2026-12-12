package jp.maruka.komachi.game.condition;

import jp.maruka.komachi.R;
import jp.maruka.komachi.game.data.MatchInfo;
import jp.maruka.komachi.game.data.SetMatchInfo;
import jp.maruka.komachi.game.data.TakeBallsInfo;
import android.os.Bundle;

public class SetMatchConditionActivity extends ConditionActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.setmatch_condition);

        // ビュー準備
        prepareViews();
    }

    /**
     * テキスト設定
     */
    protected void prepareViews() {
        super.prepareViews();

        textRaceTo.setText(isSetMatch(selectedGame.getName()) ? "5" : "2");
    }

    @Override
    protected MatchInfo getMatchInfoInstance() {
        return isSetMatch(selectedGame.getName()) ? new SetMatchInfo(getRaceTo()) : new TakeBallsInfo(getRaceTo());
    }

    private boolean isSetMatch(String gameName) {
        return gameName.equals(getString(R.string.game_7ball))
                || gameName.equals(getString(R.string.game_8ball))
                || gameName.equals(getString(R.string.game_9ball))
                || gameName.equals(getString(R.string.game_10ball));
    }
}
