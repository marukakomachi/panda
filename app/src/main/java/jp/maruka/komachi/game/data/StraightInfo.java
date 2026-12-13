package jp.maruka.komachi.game.data;

import java.io.Serializable;

public class StraightInfo extends MatchInfo {

    private static final long serialVersionUID = 6514734754158667974L;

    public static final String DEFALT_POINT = "80";
    public static final String DEFALT_INNING_NUM = "20";

    private static final String NO_SCORE = "";
    private static final String ZERO = "-";
    private static final String SAFETY = "S";
    private static final int RACK_POINT = 14;

    // 台上の球数
    private int onTable;

    // プロパティ
    private InningScore[] allScore_A;
    private InningScore[] allScore_B;

    public StraightInfo(int maxInning) {
        this.maxInning = maxInning;
        init();
    }

    public void init() {

        super.init();

        preGame = true;

        this.allScore_A = new InningScore[maxInning + 1];
        this.allScore_B = new InningScore[maxInning + 1];

        // 初期化
        for (int i = 0; i < maxInning + 1; i++) {
            allScore_A[i] = new InningScore();
            allScore_B[i] = new InningScore();
        }
        inning = 0;

        // ブレイクの設定
        allScore_A[0].start();
        allScore_A[0].setNewBreak();
    }

    public boolean isPreGame() {
        return preGame;
    }

    public void setPreGame(boolean preGame) {
        this.preGame = preGame;
    }

    public void nextInning() {
        inning++;
    }

    public void backInning() {
        inning--;
    }

    public InningScore[] getAllScore_A() {
        return allScore_A;
    }

    public InningScore[] getAllScore_B() {
        return allScore_B;
    }

    /**
     * inningのスコア文字列を取得
     *
     * @param inning
     * @return
     */
    public String getInningScoreA(int inning) {
        InningScore score = allScore_A[inning];
        return score.toString();
    }

    public String getInningScoreB(int inning) {
        InningScore score = allScore_B[inning];
        return score.toString();
    }

    /**
     * inningまでの合計得点
     *
     * @param inning
     * @return
     */
    public String getScoreTotalA(int inning) {
        return getScoreTotal(allScore_A, inning);
    }

    public String getScoreTotalB(int inning) {
        return getScoreTotal(allScore_B, inning);
    }

    /**
     * inningまでの合計得点。ただし、そのイニングに到達してない場合は空文字を返す。（=表示しない）
     *
     * @param scoreList
     * @param inning
     * @return
     */
    private String getScoreTotal(InningScore[] scoreList, int inning) {
        String retStr = NO_SCORE;

        if (inning < getMaxInning() && !scoreList[inning].isNoScore()) {
            int point = 0;
            for (int i = 0; i <= inning; i++) {
                point += scoreList[i].scorePoint();
            }
            retStr = String.valueOf(point);
        }

        return retStr;
    }

    /**
     * 全体のトータルを取得
     */
    @Override
    public Integer getTotalPoint_A() {
        int ret = 0;
        String scoreStr = getScoreTotalA(getInningNo());
        if (scoreStr.equals(NO_SCORE)) {
            if (getInningNo() == 0) {
                ret = 0;
            } else {
                ret = Integer.parseInt(getScoreTotalA(getInningNo() - 1));
            }
        } else {
            ret = Integer.parseInt(scoreStr);
        }
        return ret;
    }

    @Override
    public Integer getTotalPoint_B() {
        int ret = 0;
        String scoreStr = getScoreTotalB(getInningNo());
        if (scoreStr.equals(NO_SCORE)) {
            if (getInningNo() == 0) {
                ret = 0;
            } else {
                ret = Integer.parseInt(getScoreTotalB(getInningNo() - 1));
            }
        } else {
            ret = Integer.parseInt(scoreStr);
        }
        return ret;
    }

    /**
     * スコア履歴
     *
     * @return
     */
    public String getScoreHistory() {

        String retStr = new String();

        onTable = RACK_POINT;
        InningScore[] scoreListA = allScore_A;
        InningScore[] scoreListB = allScore_B;

        for (int i = 0; i < getMaxInning(); i++) {
            if (scoreListA[i].isNoScore()) {
                break;
            }
            retStr += toScoreHistory(scoreListA[i]);

            if (scoreListB[i].isNoScore()) {
                break;
            }
            retStr += toScoreHistory(scoreListB[i]);
        }

        return retStr;
    }

    /**
     * スコア文字列をスコア履歴に変換する
     *
     * @return
     */
    private String toScoreHistory(InningScore score) {
        String retStr = new String();

        int point = score.pocketCount();
        int rackSum = 0;

        // ラックまたぎ
        while (point >= onTable) {
            retStr += "+" + (onTable + rackSum) + " ";
            point -= onTable;
            rackSum += onTable;
            if (point == 0) {
                // ラックまたぎのブレイク失敗
                retStr += "x" + " ";
            }
            onTable = RACK_POINT;
        }

        if (point == 0) {
            if (score.isNewBreak()) {
                onTable = RACK_POINT;
            }
        } else {
            retStr += "-" + (point + RACK_POINT - onTable) + " ";
            onTable -= point;
        }
        return retStr;
    }

    /**
     * 台上の球数
     *
     * @return
     */
    public String getOnTableCount() {
        return String.valueOf(onTable + 1);
    }

    /**
     * 状態確認系メソッド
     */
    @Override
    public boolean isGameSet() {
        return getPlayerInfo_A().getGoalPoint() <= getTotalPoint_A() ||
                getPlayerInfo_B().getGoalPoint() <= getTotalPoint_B() ||
                getMaxInning() <= getInningNo();
    }

    public boolean isPocketable() {
        InningScore lastScore = getCurrentInningScore();
        return !lastScore.isFoul() && !lastScore.isSafety();
    }

    public boolean isNewBreak() {
        InningScore lastScoreInfo = getCurrentInningScore();
        return lastScoreInfo.isNewBreak();
    }

    public boolean isFoul() {
        InningScore lastScoreInfo = getCurrentInningScore();
        return lastScoreInfo.isFoul();
    }

    @Override
    public boolean winsA() {
        return getPlayerInfo_A().getGoalPoint() <= getTotalPoint_A();
    }

    @Override
    public boolean winsB() {
        return getPlayerInfo_B().getGoalPoint() <= getTotalPoint_B();
    }

    /**
     * スコアをひとつ前の状態に戻す。
     */
    @Override
    public void undo() {

        // 最後のスコアを取得
        InningScore lastScore = getCurrentInningScore();

        if (isTurn_A() && inning == 0 && lastScore.isNewBreak()) {
            // ブレイクセーフティは初期状態なので何もしない
        } else {
            if (isTurn_A()) {
                allScore_A[inning].undo();
                if (allScore_A[inning].isNoScore()) {
                    backInning();
                }
            } else {
                allScore_B[inning].undo();
            }
        }
    }

    /**
     * 一人目のターンであるか
     *
     * @return
     */
    @Override
    public boolean isTurn_A() {
        return allScore_B[inning].isNoScore();
    }

    /**
     * ターン交代
     */
    public void shiftPlayer() {
        if (isTurn_A()) {
            allScore_B[inning].start();
        } else {
            nextInning();
            allScore_A[inning].start();
        }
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
     * スコア設定系メソッド
     */
    public void setPocket() {
        if (!isGameSet()) {
            getCurrentInningScore().setPocket();
        }
    }

    public void setFoul() {
        if (!isGameSet()) {
            getCurrentInningScore().setFoul();
        }
    }

    public void set3Foul() {
        if (!isGameSet()) {
            getCurrentInningScore().set3Foul();
        }
    }

    public void setIllegalBreak() {
        if (!isGameSet()) {
            getCurrentInningScore().setIllegalBreak();
        }
    }

    public boolean isThreeFoul() {

        boolean oneFoul = false;
        boolean twoFoul = false;
        InningScore[] scoreList = isTurn_A() ? allScore_A : allScore_B;

        for (int i = 0; i < inning; i++) {

            // 2ファールチェック
            if (scoreList[i].isFoul()) {

                if (twoFoul && scoreList[i].pocketCount() == 0) {
                    // 3ファールの場合は一旦クリア
                    twoFoul = false;
                    oneFoul = false;
                } else if (oneFoul && scoreList[i].pocketCount() == 0) {
                    twoFoul = true;
                } else {
                    oneFoul = true;
                    twoFoul = false;
                }
            } else {
                oneFoul = false;
                twoFoul = false;
            }
        }

        return twoFoul && scoreList[inning].pocketCount() == 0;
    }

    public void setSafety() {
        if (!isGameSet()) {
            getCurrentInningScore().setSafety();
        }
    }

    public void setNewBreak() {
        if (!isGameSet()) {
            getCurrentInningScore().setNewBreak();
        }
    }

    private InningScore getCurrentInningScore() {

        InningScore ret = null;

        if (isTurn_A()) {
            ret = allScore_A[inning];
        } else {
            ret = allScore_B[inning];
        }

        return ret;
    }

    /**
     * イニングのスコア管理用クラス<BR>
     *
     * pocketとfoulを加算していく。<BR>
     * safetyと初球ブレイク（組み直しも含む）はフラグを立てる。<BR>
     * 組み直しの際は、LOSTボールを加算する。<BR>
     */
    public class InningScore implements Serializable {

        private static final long serialVersionUID = 7995776150683171684L;

        private int pocket;
        private boolean safety;
        private int foul;
        private boolean newBreak;
        private int lost;

        public InningScore() {
            init();
        }

        public void init() {
            pocket = -1;
            safety = false;
            foul = 0;
            newBreak = false;
            lost = 0;
        }

        public void start() {
            init();
            pocket = 0;
        }

        /**
         * スコアの未入力判定
         */
        public boolean isZero() {
            return !safety && pocket == 0 && foul == 0;
        }

        /**
         * スコアの未使用判定<BR>
         * ポケットを負の値にすることで０ポイントとの区別を付ける
         */
        public boolean isNoScore() {
            return pocket < 0;
        }

        /**
         * ポケットは加算していく
         */
        public void setPocket() {
            pocket++;
        }

        /**
         * ファール３パターン
         */
        public void setFoul() {
            foul = 1;
        }

        public void set3Foul() {
            foul = 16;
        }

        public void setIllegalBreak() {
            foul = 2;
        }

        /**
         * 3ファールの再ラックによって失われたボール
         */
        public void setLost(int lost) {
            this.lost = lost;
        }

        /**
         * セーフティ
         */
        public void setSafety() {
            safety = true;
        }

        /**
         * 初球ブレイク
         */
        public void setNewBreak() {
            newBreak = true;
        }

        /**
         * スコアの出力系メソッド
         */
        public int scorePoint() {
            return pocket - foul;
        }

        public int pocketCount() {
            return pocket;
        }

        public boolean isSafety() {
            return safety;
        }

        public boolean isFoul() {
            return foul == 1 || foul == 2;
        }

        public boolean isNewBreak() {
            return newBreak && foul == 0 && pocket == 0 && !safety;
        }

        public void undo() {
            // ポケット → セーフティ → ファールの順番で入力される前提
            if (lost > 0) {
                lost = 0; // 3ファールの残り玉は一度にもとに戻す
                foul = 0;
            } else if (foul > 0) {
                foul = 0;
            } else if (safety) {
                safety = false;
            } else if (pocket >= 0) {
                pocket--;
            } else if (newBreak) {
                newBreak = false;
            }
        }

        /**
         * スコア文字列の作成<BR>
         * 3S-1 のように、ポイント、セーフティ、ファールの順番で繋げる
         */
        public String toString() {

            String retStr = "";
            if (pocket > 0) {
                retStr += pocket;
            }
            if (safety) {
                retStr += SAFETY;
            }
            if (foul > 0) {
                retStr += ("-" + foul);
            }
            if (retStr.equals("") && pocket == 0) {
                retStr = ZERO;
            }
            return retStr;
        }
    }
}