package jp.maruka.komachi.db.access;

import java.util.LinkedHashMap;
import java.util.Map;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.GameInfo;
import jp.maruka.komachi.game.Apa9Activity;
import jp.maruka.komachi.game.BowlliardActivity;
import jp.maruka.komachi.game.CaromActivity;
import jp.maruka.komachi.game.JapanActivity;
import jp.maruka.komachi.game.RotationActivity;
import jp.maruka.komachi.game.SetMatchActivity;
import jp.maruka.komachi.game.StraightActivity;
import jp.maruka.komachi.game.TakeBallsActivity;
import jp.maruka.komachi.game.condition.Apa9ConditionActivity;
import jp.maruka.komachi.game.condition.BowlliardConditionActivity;
import jp.maruka.komachi.game.condition.JapanConditionActivity;
import jp.maruka.komachi.game.condition.SetMatchConditionActivity;
import jp.maruka.komachi.game.condition.StraightConditionActivity;
import android.content.res.Resources;

public class GameInfoDao {

    Resources resouces;

    static Map<String, GameInfo> gameInfoMap = null;

    /** ゲーム種別 */
    public enum matchType {
        SET_MATCH(SetMatchConditionActivity.class, SetMatchActivity.class, 100),
        TAKE_BALLS(SetMatchConditionActivity.class, TakeBallsActivity.class, 10),
        BOWLLIARD(BowlliardConditionActivity.class, BowlliardActivity.class, 100),
        APA9(Apa9ConditionActivity.class, Apa9Activity.class, 9),
        ROTATION(StraightConditionActivity.class, RotationActivity.class, 999),
        STRAIGHT(StraightConditionActivity.class, StraightActivity.class, 999),
        CAROM(StraightConditionActivity.class, CaromActivity.class, 999),
        JAPAN(JapanConditionActivity.class, JapanActivity.class, 999);

        private final Class<?> conditionActivity;
        private final Class<?> gameActivity;
        private final int maxPoint;

        private matchType(Class<?> conditionActivity, Class<?> gameActivity, int maxPoint) {
            this.conditionActivity = conditionActivity;
            this.gameActivity = gameActivity;
            this.maxPoint = maxPoint;
        }

        public Class<?> getConditionActivity() {
            return conditionActivity;
        }

        public Class<?> getGameActivity() {
            return gameActivity;
        }

        public int getMaxPoint() {
            return maxPoint;
        }
    }

    /** シングルトン */
    private static final GameInfoDao instance = new GameInfoDao();

    /** シングルトン */
    private GameInfoDao() {
    };

    /** シングルトン */
    public static GameInfoDao getInstance(Resources resouces) {
        instance.setResouces(resouces);

        if (gameInfoMap == null) {
            gameInfoMap = new LinkedHashMap<String, GameInfo>();

            gameInfoMap.put(resouces.getString(R.string.game_7ball),
                    new GameInfo(resouces.getString(R.string.game_7ball), R.drawable.game_7ball, R.drawable.logo_7ball, R.drawable.logo_7ball_mini, R.drawable.start_7,
                            R.drawable.pool7, matchType.SET_MATCH));

            gameInfoMap.put(resouces.getString(R.string.game_8ball),
                    new GameInfo(resouces.getString(R.string.game_8ball), R.drawable.game_8ball, R.drawable.logo_8ball, R.drawable.logo_8ball_mini, R.drawable.start_8,
                            R.drawable.pool8, matchType.SET_MATCH));

            gameInfoMap.put(resouces.getString(R.string.game_9ball),
                    new GameInfo(resouces.getString(R.string.game_9ball), R.drawable.game_9ball, R.drawable.logo_9ball, R.drawable.logo_9ball_mini, R.drawable.start_9,
                            R.drawable.pool9, matchType.SET_MATCH));

            gameInfoMap.put(resouces.getString(R.string.game_10ball),
                    new GameInfo(resouces.getString(R.string.game_10ball), R.drawable.game_10ball, R.drawable.logo_10ball, R.drawable.logo_10ball_mini, R.drawable.start_10,
                            R.drawable.pool10, matchType.SET_MATCH));

            gameInfoMap.put(resouces.getString(R.string.game_14_1),
                    new GameInfo(resouces.getString(R.string.game_14_1), R.drawable.game_straight, R.drawable.logo_14_1, R.drawable.logo_14_1_mini, R.drawable.start_14,
                            R.drawable.panda_14, matchType.STRAIGHT));

            gameInfoMap.put(resouces.getString(R.string.game_rotation),
                    new GameInfo(resouces.getString(R.string.game_rotation), R.drawable.game_rotation, R.drawable.logo_rotation, R.drawable.logo_rotation_mini,
                            R.drawable.start_15,
                            R.drawable.pool15, matchType.ROTATION));

            gameInfoMap.put(resouces.getString(R.string.game_1pocket),
                    new GameInfo(resouces.getString(R.string.game_1pocket), R.drawable.game_1pocket, R.drawable.logo_1pocket, R.drawable.logo_1pocket_mini, R.drawable.start_1,
                            R.drawable.panda_1, matchType.TAKE_BALLS));

            gameInfoMap.put(resouces.getString(R.string.game_bank),
                    new GameInfo(resouces.getString(R.string.game_bank), R.drawable.game_bank, R.drawable.logo_bank, R.drawable.logo_bank_mini, R.drawable.start_5,
                            R.drawable.panda_1, matchType.TAKE_BALLS));

            gameInfoMap.put(resouces.getString(R.string.game_apa9),
                    new GameInfo(resouces.getString(R.string.game_apa9), R.drawable.game_apa9, R.drawable.logo_jpa9, R.drawable.logo_jpa9_mini, R.drawable.start_9,
                            R.drawable.panda_9, matchType.APA9));

            gameInfoMap.put(resouces.getString(R.string.game_bowlliard),
                    new GameInfo(resouces.getString(R.string.game_bowlliard), R.drawable.game_bowlliard, R.drawable.logo_bowlliard, R.drawable.logo_bowlliard_mini,
                            R.drawable.start_cue, R.drawable.panda_10, matchType.BOWLLIARD));

            gameInfoMap.put(resouces.getString(R.string.game_3carom),
                    new GameInfo(resouces.getString(R.string.game_3carom), R.drawable.game_carom, R.drawable.logo_carom, R.drawable.logo_carom_mini,
                            R.drawable.start_cue, R.drawable.panda_10, matchType.CAROM));

            gameInfoMap.put(resouces.getString(R.string.game_japan),
                    new GameInfo(resouces.getString(R.string.game_japan), R.drawable.game_japan, R.drawable.logo_japan, R.drawable.logo_japan_mini,
                            R.drawable.start_9, R.drawable.panda_10, matchType.JAPAN));
        }
        return GameInfoDao.instance;
    }

    public void setResouces(Resources resouces) {
        this.resouces = resouces;
    }

    /**
     * ゲーム情報の取得
     */
    public GameInfo getGameInfo(String gameKind) {
        return gameInfoMap.get(gameKind);
    }

    /**
     * ゲーム情報一覧の生成
     *
     * @return 検索結果
     */
    public GameInfo[] getGameInfoArray() {
        GameInfo[] ret = new GameInfo[gameInfoMap.size()];

        int i = 0;
        for (GameInfo info : gameInfoMap.values()) {
            ret[i] = info;
            i++;
        }
        return ret;
    }
}
