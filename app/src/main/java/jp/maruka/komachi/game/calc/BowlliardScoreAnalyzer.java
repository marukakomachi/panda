package jp.maruka.komachi.game.calc;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import jp.maruka.komachi.game.data.BowlliardInfo;

public class BowlliardScoreAnalyzer {

    int strikeCount = 0;
    int spareCount = 0;
    List<Integer> shoot = new ArrayList<Integer>();
    BowlliardInfo score;

    public BowlliardScoreAnalyzer() {
        init();
    }

    private void init() {
        strikeCount = 0;
        spareCount = 0;
        shoot = new ArrayList<Integer>();
    }

    public void setScoreInfo(BowlliardInfo score) {
        init();
        this.score = score;
    }

    public void analyze() {
        int shootPoint = 0;
        for (int i = 0; i <= BowlliardInfo.maxInning; i++) {

            if (score.getScore1st(i).equals("")) {
                break;
            } else if (score.getScore1st(i).equals(BowlliardInfo.STRIKE)) {
                strikeCount++;
                shootPoint += BowlliardInfo.strikeNum;
            } else if (score.getScore1st(i).equals("G")) {
                shoot.add(shootPoint);
                shootPoint = 0;
            } else {
                shootPoint += Integer.valueOf(score.getScore1st(i));
                shoot.add(shootPoint);
                shootPoint = 0;
            }

            if (score.getScore2nd(i).equals("")) {
                // ストライクを考慮してcontinue
                continue;
            } else if (score.getScore2nd(i).equals(BowlliardInfo.SPARE)) {
                spareCount++;
                String firstScore = score.getScore1st(i);
                shootPoint += BowlliardInfo.strikeNum - (!firstScore.endsWith("G") ? Integer.valueOf(firstScore) : 0);
            } else if (score.getScore2nd(i).equals(BowlliardInfo.STRIKE)) {
                strikeCount++;
                shootPoint += BowlliardInfo.strikeNum;
            } else if (score.getScore2nd(i).equals("")) {
                // ignore
            } else if (score.getScore2nd(i).equals("-")) {
                shoot.add(shootPoint);
                shootPoint = 0;
            } else {
                shootPoint += Integer.valueOf(score.getScore2nd(i));
                shoot.add(shootPoint);
                shootPoint = 0;
            }

            if (i == BowlliardInfo.maxInning) {

                if (score.getScore3rd(i).equals(BowlliardInfo.SPARE)) {
                    spareCount++;
                    shootPoint += BowlliardInfo.strikeNum - Integer.valueOf(score.getScore2nd(i));
                } else if (score.getScore3rd(i).equals(BowlliardInfo.STRIKE)) {
                    strikeCount++;
                    shootPoint += BowlliardInfo.strikeNum;
                } else if (score.getScore3rd(i).equals("")) {
                    // ignore
                } else if (score.getScore3rd(i).equals("-")) {
                    shoot.add(shootPoint);
                    shootPoint = 0;
                } else {
                    shootPoint += Integer.valueOf(score.getScore3rd(i));
                    shoot.add(shootPoint);
                    shootPoint = 0;
                }
                if (shootPoint > 0) {
                    shoot.add(shootPoint);
                }
            }
        }
    }

    public String getStrikeCount() {
        return String.valueOf(strikeCount);
    }

    public String getSpareCount() {
        return String.valueOf(spareCount);
    }

    public String getShootCount() {
        return String.valueOf(calcShootCount());
    }

    private int calcShootCount() {
        int shootCount = 0;
        for (Integer count : shoot) {
            shootCount += count;
        }

        return shootCount;
    }

    public String getMissCount() {
        return String.valueOf(calcMissCount());
    }

    private int calcMissCount() {
        return shoot.size();
    }

    public String getTotalShoot() {
        return String.valueOf(calcShootCount() + calcMissCount());
    }

    public String getShootRate() {

        BigDecimal rate;

        int totalShootNum = calcMissCount() + calcShootCount();
        if (totalShootNum > 0) {
            BigDecimal totalShoot = new BigDecimal(totalShootNum);
            BigDecimal shootCount = new BigDecimal(calcShootCount());
            rate = shootCount.divide(totalShoot, 3, RoundingMode.HALF_UP);
            rate = rate.multiply(new BigDecimal(100));
        } else {
            rate = new BigDecimal(0);
        }

        return String.valueOf(rate);
    }

    public String getHighRun() {

        int max = 0;

        for (Integer shootPoint : shoot) {
            if (shootPoint > max) {
                max = shootPoint;
            }
        }

        return String.valueOf(max);
    }
}
