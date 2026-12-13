package jp.maruka.komachi.game.calc;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jp.maruka.komachi.game.data.StraightInfo;
import jp.maruka.komachi.game.data.StraightInfo.InningScore;

public class StraightScoreAnalyzer {

    StraightInfo info;

    private StraightScoreAnalyzer() {
        // invisible
    }

    public StraightScoreAnalyzer(StraightInfo info) {
        this();
        this.info = info;
    }

    /**
     * イニング取得
     *
     * @return
     */
    public int getInning() {
        return info.getInningNo();
    }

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
            if (score.scorePoint() > ret) {
                ret = score.scorePoint();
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

    public boolean isFirstBreak() {
        return info.isNewBreak() && info.isTurn_A() && info.getInningNo() == 0;
    }
}
