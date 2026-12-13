package jp.maruka.komachi.game.data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class RotationInfo extends MatchInfo {

    private static final long serialVersionUID = -5142770263675206259L;

    public static final String DEFALT_POINT = "61";
    public static final String DEFALT_INNING_NUM = "20";

    public static final int BALL_COUNT = 15;
    private static final int SAFETY_NUMBER = 16;
    private static final String ON_TABLE = "table";
    private static final String IN_POCKET = "pocket";

    private static final String NO_SCORE = "";
    private static final String ZERO = "-";
    private static final String SAFETY = "S";

    // プロパティ
    private Integer inning;
    private InningScore[] score_A;
    private InningScore[] score_B;
    private String[] rackInfoCurrent = new String[BALL_COUNT];

    public RotationInfo(int maxInning) {
        this.maxInning = maxInning;

        score_A = new InningScore[maxInning + 1];
        score_B = new InningScore[maxInning + 1];

        init();
    }

    public void init() {

        super.init();

        preGame = true;
        inning = 0;
        for (int i = 0; i < maxInning + 1; i++) {
            score_A[i] = new InningScore();
            score_B[i] = new InningScore();
        }
        allBallsOnTable();
        score_A[0].startScoring();
    }

    private void allBallsOnTable() {
        for (int i = 0; i < rackInfoCurrent.length; i++) {
            rackInfoCurrent[i] = ON_TABLE;
        }
    }

    public boolean isTurn_A() {
        return score_B[inning].isNoScore();
    }

    /**
     * ターン交代
     */
    public void shiftPlayer() {
        if (isTurn_A()) {
            score_B[inning].startScoring();
        } else {
            inning++;
            score_A[inning].startScoring();
        }
    }

    /**
     * スコアセット
     *
     * @return
     */
    public void setBall(int ballNumber) {

        if (isTurn_A()) {
            score_A[inning].setBall(ballNumber);
        } else {
            score_B[inning].setBall(ballNumber);
        }
        rackInfoCurrent[ballNumber - 1] = IN_POCKET;

        if (isRackOver()) {
            for (int i = 0; i < rackInfoCurrent.length; i++) {
                rackInfoCurrent[i] = ON_TABLE;
            }
        }
    }

    public boolean isRackOver() {
        boolean ret = true;
        for (int i = 0; i < rackInfoCurrent.length; i++) {
            if (rackInfoCurrent[i].equals(ON_TABLE)) {
                ret = false;
            }
        }
        return ret;
    }

    private boolean isRackFirst() {
        boolean ret = true;
        for (int i = 0; i < rackInfoCurrent.length; i++) {
            if (!rackInfoCurrent[i].equals(ON_TABLE)) {
                ret = false;
            }
        }
        return ret;
    }

    /**
     * セーフティセット
     *
     * @return
     */
    public void setSafety() {

        if (isTurn_A()) {
            score_A[inning].setSafety();
        } else {
            score_B[inning].setSafety();
        }
    }

    public String getInningPoint_A(int inningNo) {
        return score_A[inningNo].toString();
    }

    public String getInningPoint_B(int inningNo) {
        return score_B[inningNo].toString();
    }

    public String getTotalPoint_A(int inning) {
        return getTotalPoint(score_A, inning);
    }

    public String getTotalPoint_B(int inning) {
        return getTotalPoint(score_B, inning);
    }

    /**
     * inningまでの合計得点。ただし、そのイニングに到達してない場合は空文字を返す。（=表示しない）
     *
     * @param scoreList
     * @param inning
     * @return
     */
    private String getTotalPoint(InningScore[] scoreList, int inning) {
        String retStr = NO_SCORE;

        if (inning < getMaxInning() && !scoreList[inning].isNoScore()) {
            int point = 0;
            for (int i = 0; i <= inning; i++) {
                point += scoreList[i].getPoint();
            }
            retStr = String.valueOf(point);
        }

        return retStr;
    }

    @Override
    public Integer getTotalPoint_A() {
        Integer ret = 0;
        for (int i = 0; i <= inning; i++) {
            ret += score_A[i].getPoint();
        }
        return ret;
    }

    @Override
    public Integer getTotalPoint_B() {
        Integer ret = 0;
        for (int i = 0; i <= inning; i++) {
            ret += score_B[i].getPoint();
        }
        return ret;
    }

    public boolean isBallVisible(int ballNumber) {
        return rackInfoCurrent[ballNumber - 1].equals(ON_TABLE);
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

    public Integer getInningNo() {
        return inning;
    }

    private List<String[]> getRackInfoList() {
        List<String[]> rackInfoList = new ArrayList<String[]>();
        String[] rackInfo = createRackInfo();

        for (int i = 0; i <= inning; i++) {
            for (int ball : score_A[i].getBalls()) {
                if (ball == SAFETY_NUMBER)
                    break;
                if (!rackInfo[ball - 1].equals(ON_TABLE)) {
                    // 同じボールが出てきたら次のラックである
                    rackInfoList.add(rackInfo);
                    rackInfo = createRackInfo();
                }
                rackInfo[ball - 1] = IN_POCKET;
            }
            for (int ball : score_B[i].getBalls()) {
                if (ball == SAFETY_NUMBER)
                    break;
                if (!rackInfo[ball - 1].equals(ON_TABLE)) {
                    // 同じボールが出てきたら次のラックである
                    rackInfoList.add(rackInfo);
                    rackInfo = createRackInfo();
                }
                rackInfo[ball - 1] = IN_POCKET;
            }
        }
        rackInfoList.add(rackInfo);
        return rackInfoList;
    }

    private String[] createRackInfo() {
        String[] rackInfo = new String[BALL_COUNT];
        for (int i = 0; i < rackInfo.length; i++) {
            rackInfo[i] = ON_TABLE;
        }
        return rackInfo;
    }

    public void undo() {
        // 戻すボール
        int backBall = 0;
        if (isTurn_A() && inning == 0 && getTotalPoint_A() == 0 && !score_A[0].isSafety()) {
            // 初期状態なので何もしない
        } else {
            if (isTurn_A()) {
                backBall = score_A[inning].undo();
                if (score_A[inning].isNoScore()) {
                    inning--;
                    if (score_B[inning].isSafety()) {
                        score_B[inning].undo();
                    }
                }

            } else {
                backBall = score_B[inning].undo();
                if (score_B[inning].isNoScore() && score_A[inning].isSafety()) {
                    score_A[inning].undo();
                }
            }
        }

        if (backBall > 0) {
            if (isRackFirst()) {
                List<String[]> rackInfoList = getRackInfoList();
                rackInfoCurrent = rackInfoList.get(rackInfoList.size() - 1);
            } else {
                rackInfoCurrent[backBall - 1] = ON_TABLE;
            }
        }
    }

    /**
     * プレイヤーの成績を取得する(Total)<BR>
     * 15個の球取得数＋セーフティ回数の16個の情報を返す
     *
     * @param playerIndex
     * @return
     */
    public int[] getPlayerScores(int playerIndex) {
        int[] ret = new int[16]; // セーフティを考慮

        InningScore[] targetScore = playerIndex == 0 ? score_A : score_B;
        for (InningScore inningScore : targetScore) {
            if (inningScore.isNoScore()) {
                break;
            }

            for (int ballPoint : inningScore.getBalls()) {
                ret[ballPoint - 1]++;
            }
        }
        return ret;
    }

    /**
     * プレイヤーの成績を取得する(Inning)<BR>
     * 15個の球取得数＋セーフティ回数の16個の情報を返す
     *
     * @param playerIndex
     * @return
     */
    public int[] getPlayerScores(int playerIndex, int inningNo) {
        int[] ret = new int[16];

        InningScore inningScore = playerIndex == 0 ? score_A[inningNo] : score_B[inningNo];
        for (int ballPoint : inningScore.getBalls()) {
            ret[ballPoint - 1]++;
        }
        return ret;
    }

    /**
     * プレイヤーのハイランを取得する
     */
    public String getHighRun(int playerIndex) {
        int ret = 0;

        InningScore[] targetScore = playerIndex == 0 ? score_A : score_B;
        for (InningScore inningScore : targetScore) {
            if (inningScore.isNoScore()) {
                break;
            }
            if (ret < inningScore.getPoint()) {
                ret = inningScore.getPoint();
            }
        }
        return String.valueOf(ret);
    }

    /**
     * アベレージ取得
     *
     * @return
     */
    public String getAverage(int playerIndex) {
        return playerIndex == 0 ? getAverageA() : getAverageB();
    }

    private String getAverageA() {
        BigDecimal total = new BigDecimal(getTotalPoint_A());
        BigDecimal inning = new BigDecimal(getInningA() + 1);
        BigDecimal ret = total.divide(inning, 2, RoundingMode.HALF_UP);
        return String.valueOf(ret);
    }

    private String getAverageB() {
        BigDecimal total = new BigDecimal(getTotalPoint_B());
        BigDecimal inning = new BigDecimal(getInningB() + 1);
        BigDecimal ret = total.divide(inning, 2, RoundingMode.HALF_UP);
        return String.valueOf(ret);
    }

    /**
     * イニング取得
     *
     * @return
     */
    public int getInningA() {
        return getInningNo() < getMaxInning() ? getInningNo() : getMaxInning() - 1;
    }

    public int getInningB() {
        return isTurn_A() && getInningNo() > 0 ? getInningNo() - 1 : getInningNo();
    }

    @Override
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

    /**
     * 1イニングのスコア
     */
    private class InningScore implements Serializable {
        private static final long serialVersionUID = 6554668486189924102L;
        // ショット回数の最大値　999点を１イニングで取り切っても999 < 120 * 10 なので15*10を最大とする
        private static final int maxShotCount = 150;
        // NoScore
        private static final int noScoreNum = -1;
        // ショットの配列
        private int[] shots = new int[maxShotCount];
        // ショットの数（初期状態では0）
        private int lastIndex;

        InningScore() {
            lastIndex = 0;
            for (int i = 0; i < maxShotCount; i++) {
                shots[i] = noScoreNum;
            }
        }

        void startScoring() {
            shots[0] = 0;
        }

        /**
         * ボールの数字が得点<BR>
         * セーフティは16
         *
         * @return
         */
        int getPoint() {
            int ret = 0;
            if (lastIndex > 0) {
                for (int i = 0; i <= lastIndex; i++) {
                    if (shots[i] < SAFETY_NUMBER)
                        ret += shots[i];
                }
            }
            return ret;
        }

        void setBall(int ballNumber) {
            lastIndex++;
            shots[lastIndex] = ballNumber;
        }

        void setSafety() {
            lastIndex++;
            shots[lastIndex] = SAFETY_NUMBER;
        }

        boolean isSafety() {
            return shots[lastIndex] == SAFETY_NUMBER;
        }

        boolean isNoScore() {
            return shots[lastIndex] == noScoreNum;
        }

        /**
         * イニング中に取得したボールの番号をすべて返す
         *
         * @return
         */
        List<Integer> getBalls() {
            List<Integer> retList = new ArrayList<Integer>();
            for (int shot : shots) {
                if (shot == noScoreNum) {
                    break;
                } else if (shot > 0) {
                    retList.add(shot);
                }
            }
            return retList;
        }

        /**
         * undoメソッド
         *
         * @return 戻すボール
         */
        int undo() {
            int ret = shots[lastIndex];
            shots[lastIndex] = noScoreNum;
            if (lastIndex > 0) {
                lastIndex--;
            }
            return ret;
        }

        public String toString() {
            String ret;
            if (shots[0] == noScoreNum) {
                ret = NO_SCORE;
            } else {
                int point = getPoint();
                if (point == 0) {
                    if (shots[lastIndex] == SAFETY_NUMBER) {
                        ret = SAFETY;
                    } else {
                        ret = ZERO;
                    }
                } else {
                    ret = String.valueOf(point);
                    if (shots[lastIndex] == SAFETY_NUMBER) {
                        ret += SAFETY;
                    }
                }
            }
            return ret;
        }
    }
}