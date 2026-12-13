package jp.maruka.komachi.game.data;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CaromInfo extends MatchInfo {

    private static final long serialVersionUID = -6660987902740152422L;

    public static final int PLAYER_COUNT = 2;
    public static final int INDEX_A = 0;
    public static final int INDEX_B = 1;

    private static final int notScoreing = -1;

    public static final String DEFALT_POINT = "20";
    public static final String DEFALT_INNING_NUM = "25";
    private static final String NO_SCORE = "";
    private static final String ZERO = "-";

    // プロパティ
    private Integer[][] score;

    public CaromInfo(int maxInning) {
        this.maxInning = maxInning;

        // 引き分け時を考慮してmaxInning+1の配列を準備
        score = new Integer[PLAYER_COUNT][maxInning + 1];

        init();
    }

    public void init() {

        super.init();

        preGame = true;
        this.inning = 0;
        for (int i = 0; i <= maxInning; i++) {
            for (int j = 0; j < PLAYER_COUNT; j++) {
                score[j][i] = Integer.valueOf(notScoreing);
            }
        }

        score[INDEX_A][this.inning] = 0;
    }

    public boolean isTurn_A() {
        return score[INDEX_B][this.inning].equals(notScoreing);
    }

    /**
     * ターン交代
     */
    public void shiftPlayer() {
        if (isTurn_A()) {
            score[INDEX_B][this.inning] = 0;
        } else {
            inning++;
            if (maxInning > inning) {
                score[INDEX_A][this.inning] = 0;
            }
        }
    }

    /**
     * スコアセット
     *
     * @return
     */
    public void setBall() {
        if (isTurn_A()) {
            score[INDEX_A][this.inning]++;
        } else {
            score[INDEX_B][this.inning]++;
        }
    }

    /**
     * inningの得点
     *
     * @param inning
     * @return
     */
    public String getInningPoint(int playerIndex, int inning) {
        String retStr = NO_SCORE;
        if (score[playerIndex][inning] == 0) {
            retStr = ZERO;
        } else if (score[playerIndex][inning] > 0) {
            retStr = score[playerIndex][inning].toString();
        }
        return retStr;
    }

    /**
     * inningまでの合計得点
     *
     * @param inning
     * @return
     */
    public String getTotalPoint(int playerIndex, int inning) {
        String retStr = NO_SCORE;

        if (inning < getMaxInning() && !score[playerIndex][inning].equals(notScoreing) && score[playerIndex][inning] > 0) {
            int point = 0;
            for (int i = 0; i <= inning; i++) {
                point += score[playerIndex][i];
            }
            retStr = String.valueOf(point);
        }

        return retStr;
    }

    @Override
    public Integer getTotalPoint_A() {
        Integer ret = 0;
        for (int i = 0; i < maxInning && !score[INDEX_A][i].equals(notScoreing); i++) {
            ret += score[INDEX_A][i];
        }
        return ret;
    }

    @Override
    public Integer getTotalPoint_B() {
        Integer ret = 0;
        for (int i = 0; i < maxInning && !score[INDEX_B][i].equals(notScoreing); i++) {
            ret += score[INDEX_B][i];
        }
        return ret;
    }

    /**
     * プレイヤーのイニングを取得する<BR>
     * 後手の最初のイニングは-1を返す
     */
    public int getInning(int playerIndex) {
        int ret = getInningNo();

        if (playerIndex == INDEX_A && ret >= getMaxInning()) {
            ret--;
        } else if (playerIndex == INDEX_B && isTurn_A()) {
            ret--;
        }
        return ret;
    }

    /**
     * プレイヤーのアベレージを取得する
     */
    public String getAverage(int playerIndex) {
        String ret = "-";

        if (getInning(playerIndex) >= 0) {
            BigDecimal total = new BigDecimal(getTotalPoint(playerIndex));
            BigDecimal inning = new BigDecimal(getInning(playerIndex) + 1);
            BigDecimal retVal = total.divide(inning, 3, RoundingMode.HALF_UP);
            ret = String.valueOf(retVal);
        }
        return ret;
    }

    /**
     * プレイヤーのハイランを取得する
     */
    public String getHighRun(int playerIndex) {
        String ret = "-";

        if (getInning(playerIndex) >= 0) {
            int retVal = 0;

            for (Integer inningScore : score[playerIndex]) {
                if (inningScore.equals(notScoreing)) {
                    break;
                }
                if (retVal < inningScore) {
                    retVal = inningScore;
                }
            }
            ret = String.valueOf(retVal);
        }
        return ret;
    }

    /**
     * プレイヤーの合計得点
     */
    public String getTotalPoint(int playerIndex) {
        String retStr = "-";

        int inning = getInning(playerIndex);
        if (inning >= 0) {
            if (inning >= getMaxInning()) {
                inning--;
            }
            int point = 0;
            for (int i = 0; i <= inning; i++) {
                point += score[playerIndex][i];
            }
            retStr = String.valueOf(point);
        }

        return retStr;
    }

    public boolean winsA() {
        return getTotalPoint_A() >= playerInfo_A.getGoalPoint();
    }

    public boolean winsB() {
        return getTotalPoint_B() >= playerInfo_B.getGoalPoint();
    }

    public boolean isGameSet() {
        return winsA() || winsB() || this.inning >= maxInning;
    }

    public void undo() {
        if (isTurn_A() && this.inning == 0 && score[INDEX_A][this.inning] == 0) {
            // 初期状態なので何もしない
        } else {
            if (isTurn_A()) {
                score[INDEX_A][this.inning]--;
                if (score[INDEX_A][this.inning].equals(notScoreing)) {
                    inning--;
                }
            } else {
                score[INDEX_B][this.inning]--;
            }
        }
    }

    protected String getGameResultMessage() {
        StringBuilder sb = new StringBuilder();

        if (getPlayerInfo_A().getGoalPoint() >= getPlayerInfo_B().getGoalPoint()) {
            raceTo = getPlayerInfo_A().getGoalPoint();
        } else {
            raceTo = getPlayerInfo_B().getGoalPoint();
        }

        sb.append(" [" + "Race to " + raceTo + "] ");

        sb.append(playerInfo_A.getName());
        sb.append(" ");
        sb.append(!winsA() ? getTotalPoint_A().toString() : "W");
        sb.append(playerInfo_A.getPlusWin() > 0 ? "(+" + playerInfo_A.getPlusWin() + ")" : "");

        sb.append("-");

        sb.append(!winsB() ? getTotalPoint_B().toString() : "W");
        sb.append(playerInfo_B.getPlusWin() > 0 ? "(+" + playerInfo_B.getPlusWin() + ")" : "");
        sb.append(" ");
        sb.append(playerInfo_B.getName());

        return sb.toString();
    }
}