package jp.maruka.komachi.game.data;

import java.io.Serializable;

public class Apa9Info extends MatchInfo {

    private static final long serialVersionUID = -4458030811452412734L;

    public static final String DEFALUT_SK = "5";
    public static final String DEFALT_INNING_NUM = "40";
    private static final int SAFETY_NUMBER = -11;
    private static final String NO_SCORE = "";
    private static final String ZERO = "-";
    private static final String SAFETY = "S";

    // プロパティ
    private InningScore[] score_A;
    private InningScore[] score_B;
    private boolean[] ballVisibility = new boolean[9];

    public Apa9Info(int maxInning) {
        this.maxInning = maxInning;

        // 引き分け時を考慮してmaxInning+1の配列を準備
        score_A = new InningScore[maxInning + 1];
        score_B = new InningScore[maxInning + 1];

        init();
    }

    public void init() {

        super.init();

        preGame = true;
        this.inning = 0;
        for (int i = 0; i <= maxInning; i++) {
            score_A[i] = new InningScore();
            score_B[i] = new InningScore();
        }
        for (int i = 0; i < ballVisibility.length; i++) {
            ballVisibility[i] = true;
        }
        score_A[0].startScoring();
    }

    public boolean isTurn_A() {
        return score_B[this.inning].isNoScore();
    }

    /**
     * ターン交代
     */
    public void shiftPlayer() {
        if (isTurn_A()) {
            score_B[this.inning].startScoring();
        } else {
            inning++;
            if (maxInning > inning) {
                score_A[this.inning].startScoring();
            }
        }
    }

    /**
     * スコアセット
     *
     * @return
     */
    public void setBall(int ballNumber) {

        if (ballNumber != 9) {
            if (isTurn_A()) {
                score_A[this.inning].setBall(ballNumber);
            } else {
                score_B[this.inning].setBall(ballNumber);
            }
            ballVisibility[ballNumber - 1] = false;

        } else {
            if (isTurn_A()) {
                score_A[this.inning].set9Ball(getRestBalls());
            } else {
                score_B[this.inning].set9Ball(getRestBalls());
            }
            for (int i = 0; i < ballVisibility.length; i++) {
                ballVisibility[i] = true;
            }
        }
    }

    /**
     * セーフティセット
     *
     * @return
     */
    public void setSafety() {
        if (isTurn_A()) {
            score_A[this.inning].setSafety();
        } else {
            score_B[this.inning].setSafety();
        }
    }

    /**
     * デッドボールセット
     *
     * @return
     */
    public void setDeadBall(int ballNumber) {

        if (ballNumber != 9) {
            if (isTurn_A()) {
                score_A[this.inning].setDeadBall(ballNumber);
            } else {
                score_B[this.inning].setDeadBall(ballNumber);
            }
            ballVisibility[ballNumber - 1] = false;
        }
    }

    private int[] getRestBalls() {
        int[] ret = new int[8];
        for (int i = 0; i < 8; i++) {
            int ballNumber = i + 1;
            if (isBallVisible(ballNumber)) {
                ret[i] = ballNumber;
            }
        }
        return ret;
    }

    public Integer getDeadBallCount() {
        Integer ret = 0;
        for (int i = 0; i < maxInning && !score_A[i].isNoScore(); i++) {
            ret += score_A[i].getDeadCount();
            ret += score_B[i].getDeadCount();
        }
        return ret;
    }

    public String getInningPoint_A(int inning) {
        InningScore score = score_A[inning];
        return score.toString();
    }

    public String getInningPoint_B(int inning) {
        InningScore score = score_B[inning];
        return score.toString();
    }

    public InningScore[] getAllScore_A() {
        return score_A;
    }

    public InningScore[] getAllScore_B() {
        return score_B;
    }

    /**
     * inningまでの合計得点
     *
     * @param inning
     * @return
     */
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
        for (int i = 0; i < maxInning && !score_A[i].isNoScore(); i++) {
            ret += score_A[i].getPoint();
        }
        return ret;
    }

    @Override
    public Integer getTotalPoint_B() {
        Integer ret = 0;
        for (int i = 0; i < maxInning && !score_B[i].isNoScore(); i++) {
            ret += score_B[i].getPoint();
        }
        return ret;
    }

    public boolean isBallVisible(int ballNumber) {
        return ballVisibility[ballNumber - 1];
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
        // 戻すボール
        char[] backBalls = null;
        if (isTurn_A() && this.inning == 0 && score_A[this.inning].lastIndex == 0) {
            // 初期状態なので何もしない
        } else {
            if (isTurn_A()) {
                backBalls = score_A[this.inning].undo();
                if (score_A[this.inning].isNoScore()) {
                    inning--;
                    if (score_B[inning].isSafety()) {
                        score_B[inning].undo();
                    }
                }
            } else {
                backBalls = score_B[this.inning].undo();
                if (score_B[inning].isNoScore() && score_A[inning].isSafety()) {
                    score_A[inning].undo();
                }
            }
        }
        backToTable(backBalls);
    }

    /**
     * 引数に従って各ボールの状態を変更する
     *
     * @param backBalls
     */
    private void backToTable(char[] backBalls) {
        if (backBalls != null && backBalls.length > 0) {
            if (backBalls[8] == 1) {
                for (int i = 0; i < backBalls.length; i++) {
                    ballVisibility[i] = false;
                }
            }
            for (int i = 0; i < backBalls.length; i++) {
                if (backBalls[i] == 1) {
                    ballVisibility[i] = true;
                } else if (backBalls[i] == 2) {
                    ballVisibility[i] = false;
                }
            }
        }
    }

    /**
     * デッドボール加算中であるか
     *
     * @return
     */
    public boolean isTurnDead() {
        boolean ret;
        if (isTurn_A()) {
            ret = score_A[this.inning].hasDeadBall();
        } else {
            ret = score_B[this.inning].hasDeadBall();
        }
        return ret;
    }

    protected String getGameResultMessage() {
        StringBuilder sb = new StringBuilder();

        sb.append("(sk" + playerInfo_A.getSkl() + ")" + playerInfo_A.getName());
        sb.append(" ");
        sb.append(winsA() ? "W" : getTotalPoint_A());

        sb.append("-");

        sb.append(winsB() ? "W" : getTotalPoint_B());
        sb.append(" ");
        sb.append(playerInfo_B.getName() + "(sk" + playerInfo_B.getSkl() + ")");

        return sb.toString();
    }

    /**
     * 1イニングのスコア
     */
    public class InningScore implements Serializable {
        private static final long serialVersionUID = -5452544039524500984L;
        // ショット回数の最大値　Sk9が１イニングで取り切っても9*7+5 = 68が最大
        private static final int maxShotCount = 69;
        // NoScore
        private static final int noScoreNum = -10;
        // ショットの配列
        // 考え方：
        // 4 を入れた -> 4
        // 4 をデッドボール -> -4
        // 9 を入れて4がデッドボール -> 9 + 00001000x2 = 9 + 8 = 17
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
         * 9ボールは2点、セーフティは0点、その他は1点
         *
         * @return
         */
        public int getPoint() {
            int ret = 0;
            if (lastIndex > 0) {
                for (int i = 0; i <= lastIndex; i++) {
                    if (is9ball(shots[i])) {
                        ret += 2;
                    } else if (isPoint(shots[i])) {
                        ret += 1;
                    }
                }
            }
            return ret;
        }

        private boolean is9ball(int shot) {
            return shot >= 9;
        }

        private boolean isPoint(int shot) {
            return shot > 0;
        }

        private boolean isDead(int shot) {
            return shot != noScoreNum && shot != SAFETY_NUMBER && shot < 0;
        }

        private boolean isSafety(int shot) {
            return shot == SAFETY_NUMBER;
        }

        public boolean isSafety() {
            return shots[lastIndex] == SAFETY_NUMBER;
        }

        /**
         * 9ボールのデッドボールは全て加算
         *
         * @return
         */
        int getDeadCount() {
            int ret = 0;
            if (lastIndex > 0) {
                for (int i = 0; i <= lastIndex; i++) {
                    if (is9ball(shots[i])) {
                        int deads = shots[i] - 9;
                        for (int j = 0; j < 8; j++) {
                            if (((deads >> j) & 1) == 1) {
                                ret += 1;
                            }
                        }
                    } else if (isDead(shots[i])) {
                        ret += 1;
                    }
                }
            }
            return ret;
        }

        void setBall(int ballNumber) {
            lastIndex++;
            if (isNormalBall(ballNumber)) {
                shots[lastIndex] = ballNumber;
            }
        }

        void setSafety() {
            lastIndex++;
            shots[lastIndex] = SAFETY_NUMBER;
        }

        void setDeadBall(int ballNumber) {
            lastIndex++;
            if (isNormalBall(ballNumber)) {
                shots[lastIndex] = -ballNumber;
            }
        }

        private boolean isNormalBall(int ballNumber) {
            return ballNumber > 0 || ballNumber < 9;
        }

        void set9Ball(int[] deadBalls) {
            int shot = 9;
            if (deadBalls != null && deadBalls.length > 0) {
                for (int ballNumber : deadBalls) {
                    if (ballNumber > 0) {
                        shot += (1 << (ballNumber - 1));
                    }
                }
            }
            lastIndex++;
            shots[lastIndex] = shot;
        }

        public boolean isNoScore() {
            return shots[0] == noScoreNum;
        }

        boolean hasDeadBall() {
            return shots[lastIndex] != noScoreNum && !isSafety() && shots[lastIndex] < 0;
        }

        /**
         * undoメソッド
         *
         * @return ボールの状態配列(0:そのまま、1:表示、2:非表示)
         */
        char[] undo() {

            char[] ret = { 0, 0, 0, 0, 0, 0, 0, 0, 0 };

            int shot = shots[lastIndex];

            if (shot == 0) {
                shots[lastIndex] = noScoreNum;
            } else if (0 < shot && shot < 10) {
                // 通常得点
                ret[shot - 1] = 1;
            } else if (noScoreNum < shot && shot < 0) {
                // デッドボール
                ret[-shot - 1] = 1;
            } else if (noScoreNum != shot && SAFETY_NUMBER != shot) {
                // デッド有りの9ボール
                ret[8] = 1;
                int deads = shot - 9;
                for (int i = 0; i < 8; i++) {
                    if (((deads >> i) & 1) == 1) {
                        ret[i] = 1;
                    } else {
                        ret[i] = 2;
                    }
                }
            }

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
                    if (isSafety(shots[lastIndex])) {
                        ret = SAFETY;
                    } else {
                        ret = ZERO;
                    }
                } else {
                    ret = String.valueOf(point);
                    if (isSafety(shots[lastIndex])) {
                        ret += SAFETY;
                    }
                }
            }
            return ret;
        }
    }
}