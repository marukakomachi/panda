package jp.maruka.komachi.game.calc;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jp.maruka.komachi.game.data.Apa9Info;
import jp.maruka.komachi.game.data.Apa9Info.InningScore;

public class ApaScoreAnalyzer {

    Apa9Info info;

    private static final int maxTeamPoint = 20;
    private static final int winIndex = 9;

    private static final Integer[] sk1_score = { 2, 3, 4, 6, 7, 8, 10, 11, 13, 14 };
    private static final Integer[] sk2_score = { 3, 5, 7, 8, 10, 12, 14, 16, 18, 19 };
    private static final Integer[] sk3_score = { 4, 6, 9, 11, 14, 16, 19, 21, 24, 25 };
    private static final Integer[] sk4_score = { 5, 8, 11, 14, 18, 21, 24, 27, 30, 31 };
    private static final Integer[] sk5_score = { 6, 10, 14, 18, 22, 26, 29, 33, 37, 38 };
    private static final Integer[] sk6_score = { 8, 12, 17, 22, 27, 31, 36, 40, 45, 46 };
    private static final Integer[] sk7_score = { 10, 15, 21, 26, 32, 37, 43, 49, 54, 55 };
    private static final Integer[] sk8_score = { 13, 19, 26, 32, 39, 45, 52, 58, 64, 65 };
    private static final Integer[] sk9_score = { 17, 24, 31, 38, 46, 53, 60, 67, 74, 75 };
    private static final Integer[][] scoreData = {
            sk1_score
            , sk2_score
            , sk3_score
            , sk4_score
            , sk5_score
            , sk6_score
            , sk7_score
            , sk8_score
            , sk9_score };

    public void setCondition(Apa9Info info) {
        this.info = info;
    }

    public Integer getGoalPoint_A() {
        return scoreData[info.getPlayerInfo_A().getSkl() - 1][winIndex];
    }

    public Integer getGoalPoint_B() {
        return scoreData[info.getPlayerInfo_B().getSkl() - 1][winIndex];
    }

    public Integer getTeamPoint_A() {
        return info.winsA() ? maxTeamPoint - getTeamPoint_B() : calcTeamPoint(scoreData[info.getPlayerInfo_A().getSkl() - 1], info.getTotalPoint_A());
    }

    public Integer getTeamPoint_B() {
        return info.winsB() ? maxTeamPoint - getTeamPoint_A() : calcTeamPoint(scoreData[info.getPlayerInfo_B().getSkl() - 1], info.getTotalPoint_B());
    }

    private Integer calcTeamPoint(Integer[] scoreList, int point) {
        Integer ret = 0;

        for (int i = 0; i < scoreList.length; i++) {
            if (scoreList[i] >= point) {
                ret = i;
                break;
            }
        }

        return ret;
    }

    /**
     * イニング取得
     *
     * @return
     */
    public int getInningA() {
        return info.getInningNo() < info.getMaxInning() ? info.getInningNo() : info.getMaxInning() - 1;
    }

    public int getInningB() {
        return info.isTurn_A() && info.getInningNo() > 0 ? info.getInningNo() - 1 : info.getInningNo();
    }

    /**
     * アベレージ取得
     *
     * @return
     */
    public String getAverageA() {
        BigDecimal total = new BigDecimal(info.getTotalPoint_A());
        BigDecimal inning = new BigDecimal(getInningA() + 1);
        BigDecimal ret = total.divide(inning, 2, RoundingMode.HALF_UP);
        return String.valueOf(ret);
    }

    public String getAverageB() {
        BigDecimal total = new BigDecimal(info.getTotalPoint_B());
        BigDecimal inning = new BigDecimal(getInningB() + 1);
        BigDecimal ret = total.divide(inning, 2, RoundingMode.HALF_UP);
        return String.valueOf(ret);
    }

    /**
     * ハイラン取得
     *
     * @return
     */
    public String getHighrunA() {
        InningScore[] scoreList = info.getAllScore_A();
        return getHighrun(scoreList);
    }

    public String getHighrunB() {
        InningScore[] scoreList = info.getAllScore_B();
        return getHighrun(scoreList);
    }

    private String getHighrun(InningScore[] scoreList) {

        int ret = 0;
        for (InningScore score : scoreList) {
            if (score.isNoScore()) {
                break;
            }
            if (score.getPoint() > ret) {
                ret = score.getPoint();
            }
        }
        return String.valueOf(ret);
    }

    /**
     * セーフティ回数
     */
    public String getSafetyCountA() {
        InningScore[] scoreList = info.getAllScore_A();
        return getSafetyCount(scoreList);
    }

    public String getSafetyCountB() {
        InningScore[] scoreList = info.getAllScore_B();
        return getSafetyCount(scoreList);
    }

    private String getSafetyCount(InningScore[] scoreList) {
        int ret = 0;
        for (InningScore score : scoreList) {
            if (score.isNoScore()) {
                break;
            }
            if (score.isSafety()) {
                ret++;
            }
        }
        return String.valueOf(ret);
    }
}
