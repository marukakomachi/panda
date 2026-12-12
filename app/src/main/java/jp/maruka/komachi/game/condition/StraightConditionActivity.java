package jp.maruka.komachi.game.condition;

import jp.maruka.komachi.R;
import jp.maruka.komachi.game.data.CaromInfo;
import jp.maruka.komachi.game.data.MatchInfo;
import jp.maruka.komachi.game.data.RotationInfo;
import jp.maruka.komachi.game.data.StraightInfo;
import android.os.Bundle;

public class StraightConditionActivity extends ConditionActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // レイアウトの指定
        setContentView(R.layout.straight_condition);

        // ビュー準備
        prepareViews();
    }

    /**
     * テキスト設定
     */
    protected void prepareViews() {
        super.prepareViews();

        if (selectedGame.getName().equals(getString(R.string.game_14_1))) {
            textRaceTo.setText(StraightInfo.DEFALT_POINT);
            textInning.setText(StraightInfo.DEFALT_INNING_NUM);
        } else if (selectedGame.getName().equals(getString(R.string.game_rotation))) {
            textRaceTo.setText(RotationInfo.DEFALT_POINT);
            textInning.setText(RotationInfo.DEFALT_INNING_NUM);
        } else if (selectedGame.getName().equals(getString(R.string.game_3carom))) {
            textRaceTo.setText(CaromInfo.DEFALT_POINT);
            textInning.setText(CaromInfo.DEFALT_INNING_NUM);
        }
    }

    @Override
    protected MatchInfo getMatchInfoInstance() {
        MatchInfo retInfo = null;
        if (selectedGame.getName().equals(getString(R.string.game_14_1))) {
            retInfo = new StraightInfo(Integer.valueOf(textInning.getText().toString()));
        } else if (selectedGame.getName().equals(getString(R.string.game_rotation))) {
            retInfo = new RotationInfo(Integer.valueOf(textInning.getText().toString()));
        } else if (selectedGame.getName().equals(getString(R.string.game_3carom))) {
            retInfo = new CaromInfo(Integer.valueOf(textInning.getText().toString()));
        }
        return retInfo;
    }
}
