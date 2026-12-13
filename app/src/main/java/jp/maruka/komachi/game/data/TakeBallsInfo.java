package jp.maruka.komachi.game.data;

import java.io.Serializable;

public class TakeBallsInfo extends MatchInfo {

    private static final long serialVersionUID = 3349989716005877905L;

    private static final String NOT_YET = "-";
    private static final String A_GOT = "A";
    private static final String B_GOT = "B";

    // プロパティ
    private Score scores[];

    public TakeBallsInfo(int raceTo) {
        super(raceTo);
        scores = new Score[raceTo * 2];

        init();
    }

    public void init() {

        super.init();

        for (int i = 0; i < scores.length; i++) {
            scores[i] = new Score();
        }
    }

    public Integer getSetCount_A() {
        return getSetCount(A_GOT);
    }

    public Integer getSetCount_B() {
        return getSetCount(B_GOT);
    }

    @Override
    public Integer getTotalPoint_A() {
        return getSetCount_A();
    }

    @Override
    public Integer getTotalPoint_B() {
        return getSetCount_B();
    }

    private Integer getSetCount(String a_or_b) {
        Integer count = 0;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i].status().equals(NOT_YET)) {
                break;
            }
            if (scores[i].status().equals(a_or_b)) {
                count++;
            }
        }
        return count;
    }

    public Integer getBallCount_A() {
        Integer ret = 0;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i].status().equals(NOT_YET)) {
                ret = scores[i].getBalls_A();
                break;
            }
        }
        return ret;
    }

    public Integer getBallCount_B() {
        Integer ret = 0;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i].status().equals(NOT_YET)) {
                ret = scores[i].getBalls_B();
                break;
            }
        }
        return ret;
    }

    public void setBallToA() {
        for (int i = 0; i < scores.length; i++) {
            if (scores[i].status().equals(NOT_YET)) {
                scores[i].setBall_A();
                break;
            }
        }
    }

    public void setBallToB() {
        for (int i = 0; i < scores.length; i++) {
            if (scores[i].status().equals(NOT_YET)) {
                scores[i].setBall_B();
                break;
            }
        }
    }

    public void setFoulToA() {
        for (int i = 0; i < scores.length; i++) {
            if (scores[i].status().equals(NOT_YET)) {
                scores[i].setFoul_A();
                break;
            }
        }
    }

    public void setFoulToB() {
        for (int i = 0; i < scores.length; i++) {
            if (scores[i].status().equals(NOT_YET)) {
                scores[i].setFoul_B();
                break;
            }
        }
    }

    public boolean gameGotA(int gameNo) {
        return gameGot(gameNo, A_GOT);
    }

    public boolean gameGotB(int gameNo) {
        return gameGot(gameNo, B_GOT);
    }

    private boolean gameGot(int gameNo, String a_or_b) {
        return scores[gameNo].status().equals(a_or_b);
    }

    @Override
    public boolean isGameSet() {
        return getSetCount_A() + playerInfo_A.getPlusWin() >= getRaceTo() ||
                getSetCount_B() + playerInfo_B.getPlusWin() >= getRaceTo();
    }

    @Override
    public boolean winsA() {
        return getSetCount_A() + playerInfo_A.getPlusWin() >= getRaceTo();
    }

    @Override
    public boolean winsB() {
        return getSetCount_B() + playerInfo_B.getPlusWin() >= getRaceTo();
    }

    @Override
    public boolean isTurn_A() {
        return false;
    }

    @Override
    public void undo() {
        for (int i = scores.length - 1; i >= 0; i--) {
            if (!scores[i].isNoScore()) {
                scores[i].undo();
                break;
            }
        }
    }

    @Override
    protected String getGameResultMessage() {
        StringBuilder sb = new StringBuilder();

        sb.append(" [" + "Race to " + raceTo + "] ");

        sb.append(playerInfo_A.getName());
        sb.append(" ");
        sb.append(getSetCount_A() + playerInfo_A.getPlusWin() < raceTo ? getSetCount_A() : "W");
        sb.append(playerInfo_A.getPlusWin() > 0 ? "(+" + playerInfo_A.getPlusWin() + ")" : "");
        sb.append("-");

        sb.append(getSetCount_B() + playerInfo_B.getPlusWin() < raceTo ? getSetCount_B() : "W");
        sb.append(playerInfo_B.getPlusWin() > 0 ? "(+" + playerInfo_B.getPlusWin() + ")" : "");
        sb.append(" ");
        sb.append(playerInfo_B.getName());

        return sb.toString();
    }

    private class Score implements Serializable {

        private static final long serialVersionUID = 9187080186498695980L;

        private static final String noScore = "noScore";
        private static final String score_A = "score_A";
        private static final String score_B = "score_B";
        private static final String foul_A = "foul_A";
        private static final String foul_B = "foul_B";

        private static final int maxBalls = 8;
        // ショット回数の最大値　無限に可能だが現実的に100を最大とする
        private static final int maxShotCount = 100;

        // ボール取得履歴の配列
        private String[] balls = new String[maxShotCount];
        // 履歴の数（初期状態では0）
        private int lastIndex;

        Score() {
            lastIndex = 0;
            for (int i = 0; i < maxShotCount; i++) {
                balls[i] = noScore;
            }
        }

        int getBalls_A() {
            return getBalls(score_A, foul_A);
        }

        int getBalls_B() {
            return getBalls(score_B, foul_B);
        }

        private int getBalls(String targetPoint, String targetFoul) {
            int ret = 0;

            for (int i = 0; i < balls.length; i++) {
                if (balls[i].equals(noScore)) {
                    break;
                } else if (balls[i].equals(targetPoint)) {
                    ret++;
                } else if (balls[i].equals(targetFoul)) {
                    ret--;
                }
            }
            return ret;
        }

        void setBall_A() {
            setBalls(score_A);
        }

        void setBall_B() {
            setBalls(score_B);
        }

        void setFoul_A() {
            setBalls(foul_A);
        }

        void setFoul_B() {
            setBalls(foul_B);
        }

        private void setBalls(String ball) {
            balls[lastIndex] = ball;
            lastIndex++;
        }

        boolean isNoScore() {
            return balls[0].equals(noScore);
        }

        String status() {
            String ret = NOT_YET;
            if (getBalls_A() >= maxBalls) {
                ret = A_GOT;
            } else if (getBalls_B() >= maxBalls) {
                ret = B_GOT;
            }
            return ret;
        }

        /**
         * undoメソッド
         */
        void undo() {
            if (lastIndex > 0) {
                lastIndex--;
                balls[lastIndex] = noScore;
            }
        }
    }
}