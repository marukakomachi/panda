package jp.maruka.komachi.game.data;

import java.io.Serializable;

import jp.maruka.komachi.R;
import jp.maruka.komachi.db.data.PlayerInfo;

/**
 * 5-9情報は多人数を想定しているので、基本的にMatchInfoのメソッドは使わない
 */
public class JapanInfo extends MatchInfo {

    private static final long serialVersionUID = -2121192713800865938L;

    /** 点玉種別(ballKind) */
    private static final String BALL_NONE = "none";
    private static final String BALL_SINGLE1 = "single1";
    private static final String BALL_SINGLE2 = "single2";
    private static final String BALL_DOUBLE1 = "double1";
    private static final String BALL_DOUBLE2 = "double2";
    /** その他スコア管理用 */
    private static final String RACK_RUNOUT = "runout";
    private static final String RACK_HALFCUT = "halfcut";
    private static final String RACK_NORMAL = "normal";

    /** 最大マス数 */
    private int maxRack = 10;

    /** 現在のラック番号 */
    private int rackIndex;

    /** プレイヤーリスト */
    private PlayerInfo[] players;

    /** スコアリスト */
    private RackScore[] rackScores;

    /** 前回までのスコアトータル */
    private JapanScore[] preScores;

    /** 順番 idの並びで管理する */
    private Long[] playerOrder;

    /** 順番の履歴確認用 */
    private String beforeOrder;

    /** ラック間であるか */
    private boolean rackInterim;

    /** 前のゲームまでのゲーム数 */
    private int preRackCount = 0;

    /** 前のゲームまでのボーナス数 */
    private int preBonusCount = 0;

    /** ゲーム終了判定 */
    private boolean gameEnd = false;

    /** 過去スコア管理用クラス */
    class JapanScore implements Serializable {
        private static final long serialVersionUID = -8686459185557767287L;
        private int preTotalPoint = 0;
        private int single1 = 0;
        private int single2 = 0;
        private int double1 = 0;
        private int double2 = 0;
        private int runout = 0;
        private int halfcut = 0;

        private void add(JapanScore score) {
            this.single1 += score.single1;
            this.single2 += score.single2;
            this.double1 += score.double1;
            this.double2 += score.double2;
            this.runout += score.runout;
            this.halfcut += score.halfcut;
        }
    }

    private static final int JAPAN_SCORE_COUNT = 6;

    /**
     * コンストラクタ
     *
     * @param players
     * @param maxRack
     */
    public JapanInfo(PlayerInfo[] players, int maxRack) {

        this.maxRack = maxRack;
        this.players = players;
        this.playerOrder = new Long[players.length];
        this.preScores = new JapanScore[players.length];
        for (int i = 0; i < players.length; i++) {
            playerOrder[i] = players[i].getId();
            preScores[i] = new JapanScore();
        }
        init();

        preGame = true;
        rackInterim = false;
    }

    public void init() {
        super.init();

        // ラック番号の初期化
        this.rackIndex = 0;

        // スコアの初期化
        this.rackScores = new RackScore[maxRack];
        for (int i = 0; i < maxRack; i++) {
            rackScores[i] = new RackScore();
        }

        // ボーナス数の初期化
        rackScores[0].setBonusCount(preBonusCount);
    }

    /**
     * 順番からプレイヤーリストのインデックスへの変換<BR>
     * 例えば順番が２番目の人はプレイヤーリストの何番目か
     *
     * @param orderIndex
     * @return
     */
    private int toPlayerListIndex(int orderIndex) {
        int index;
        for (index = 0; index < players.length; index++) {
            if (playerOrder[orderIndex].equals(players[index].getId())) {
                break;
            }
        }
        return index;
    }

    /**
     * 得点の設定用メソッドたち
     *
     * @param playerIndex
     * @return
     */
    public boolean setSingle1(int orderIndex) {
        return setBall(orderIndex, BALL_SINGLE1);
    }

    public boolean setSingle2(int orderIndex) {
        return setBall(orderIndex, BALL_SINGLE2);
    }

    public boolean setDouble1(int orderIndex) {
        return setBall(orderIndex, BALL_DOUBLE1);
    }

    public boolean setDouble2(int orderIndex) {
        return setBall(orderIndex, BALL_DOUBLE2);
    }

    private boolean setBall(int orderIndex, String ballKind) {
        return rackIndex < maxRack && rackScores[rackIndex].setPoint(playerOrder[orderIndex], ballKind);
    }

    /**
     * 得点の取得用メソッドたち
     *
     * @param orderIndex
     * @param rackCount
     * @return
     */
    // 前回までの合計
    public String getPreScoreString(int orderIndex) {
        String ret = new String("-");
        int point = preScores[toPlayerListIndex(orderIndex)].preTotalPoint;
        if (point > 0) {
            ret = String.valueOf(point);
        } else if (point < 0) {
            ret = "△" + (-point);
        }
        return ret;
    }

    // ラックでの点玉の合計
    public String getRackScoreString(int orderIndex, int rackCount) {
        String ret = new String("");
        int point = rackScores[rackCount].getBallPoint(playerOrder[orderIndex]);
        int bonus = 1;
        if (point != 0) {
            ret = String.valueOf(point);
        }

        bonus = (int) Math.pow(2, rackScores[rackCount].getBonusCount());
        if (isRunOut(orderIndex, rackCount)) {
            bonus *= 2;
        }
        if (bonus > 1) {
            ret += " x" + bonus;
        }

        return ret;
    }

    public int getRackScoreColorId(int orderIndex, int rackCount) {
        int ret = R.color.Black;
        if (isRunOut(orderIndex, rackCount)) {
            ret = R.color.Red;
        } else if (isHalfCut(orderIndex, rackCount)) {
            ret = R.color.Blue;
        }
        return ret;
    }

    // マスワリか
    public boolean isRunOut(int orderIndex, int rackCount) {
        return rackScores[rackCount].isRunOut(playerOrder[orderIndex]);
    }

    // 半減か
    public boolean isHalfCut(int orderIndex, int rackCount) {
        return rackScores[rackCount].isHalfCut(playerOrder[orderIndex]);
    }

    // ラックまでのスコアの合計
    public String getTotalScoreString(int orderIndex, int rackCount) {
        String ret = new String("-");

        if (rackScores[rackCount].isWGame()) {
            ret = "w";
        } else {
            int point = getTotalScore(orderIndex, rackCount);
            if (point > 0) {
                ret = String.valueOf(point);
            } else if (point < 0) {
                ret = "△" + (-point);
            }
        }
        return ret;
    }

    private int getTotalScore(int orderIndex, int rackCount) {
        int ret = preScores[toPlayerListIndex(orderIndex)].preTotalPoint;
        for (int i = 0; i <= rackCount; i++) {
            ret += rackScores[i].getTotal(playerOrder[orderIndex]);
        }
        return ret;
    }

    /**
     * 状態取得用メソッド
     */
    public int getMaxRackCount() {
        return maxRack;
    }

    public int getRackIndex() {
        return rackIndex;
    }

    public int getPreRackCount() {
        return preRackCount;
    }

    public int getPlayerCount() {
        return players.length;
    }

    public PlayerInfo getPlayerInfo(int orderIndex) {
        return players[toPlayerListIndex(orderIndex)];
    }

    public boolean isRackInterim() {
        return rackInterim;
    }

    public void setRackInterim(boolean rackInterim) {
        this.rackInterim = rackInterim;
    }

    public boolean isRunoutPossible() {
        return rackIndex < maxRack && rackScores[rackIndex].isRunoutPossible();
    }

    public int getScoreKindCount() {
        return JAPAN_SCORE_COUNT;
    }

    /**
     * プレイヤーのJapanScore情報を配列で取得 JapanActivityのpointIconIdsと関係するのでよろしくない
     */
    public int[] getPlayerScores(int orderIndex) {
        // 現時点のスコアを計算
        JapanScore totalScore = new JapanScore();
        totalScore.add(preScores[toPlayerListIndex(orderIndex)]);
        for (int i = 0; i <= rackIndex; i++) {
            if (i >= maxRack) {
                break;
            }
            totalScore.add(rackScores[i].getJapanScore(playerOrder[orderIndex]));
        }

        int[] ret = { totalScore.single1, totalScore.single2,
                totalScore.double1, totalScore.double2,
                totalScore.runout, totalScore.halfcut };

        return ret;
    }

    public int[] getPlayerScores(int orderIndex, int rackCount) {
        // ラックのスコアを計算
        JapanScore rackScore = new JapanScore();
        rackScore.add(rackScores[rackCount].getJapanScore(playerOrder[orderIndex]));

        int[] ret = { rackScore.single1, rackScore.single2,
                rackScore.double1, rackScore.double2,
                rackScore.runout, rackScore.halfcut };

        return ret;
    }

    /**
     * ラックの切り替え
     */
    private void nextRackCommon() {
        if (currentRackIsEvenScore()) {
            rackScores[rackIndex].setWGame();
            if (rackIndex + 1 < maxRack) {
                rackScores[rackIndex + 1].setBonusCount(rackScores[rackIndex].getBonusCount() + 1);
            }
        }
        rackInterim = false;
        rackIndex++;
    }

    public void nextRackNormal() {
        rackScores[rackIndex].setNormal();
        nextRackCommon();
    }

    public void nextRackRunOut() {
        rackScores[rackIndex].setRunOut();
        nextRackCommon();
    }

    public void nextRackHalfCut() {
        rackScores[rackIndex].setHalfCut();
        nextRackCommon();
    }

    private boolean currentRackIsEvenScore() {
        boolean ret = true;
        int prePlayerPoint = rackScores[rackIndex].getBallPoint(players[0].getId());
        for (int i = 1; i < players.length; i++) {
            int playerPoint = rackScores[rackIndex].getBallPoint(players[i].getId());
            if (prePlayerPoint != playerPoint) {
                ret = false;
            }
        }
        return ret;
    }

    /**
     * データの切り替え
     */
    public void setNewRacks() {

        // 全ラックのスコアをJapanScoreに保存
        for (int i = 0; i < players.length; i++) {
            preScores[toPlayerListIndex(i)].preTotalPoint = Integer.valueOf(getTotalScore(i, maxRack - 1));
            for (int j = 0; j < maxRack; j++) {
                preScores[toPlayerListIndex(i)].add(rackScores[j].getJapanScore(players[toPlayerListIndex(i)].getId()));
            }
        }

        // ラック数のインクリメント
        preRackCount += maxRack;

        // wゲームの考慮
        preBonusCount = rackScores[maxRack - 1].isWGame() ? rackScores[maxRack - 1].getBonusCount() + 1 : 0;

        // データの初期化
        init();
    }

    /**
     * 9ボールが入力されたか
     */
    public boolean currentRackHas9ball() {
        return rackScores[rackIndex].has9Ball();
    }

    /**
     * 順番交代
     */
    public void shuffle() {
        // 現在の順番を保存
        beforeOrder = getOrderString();

        if (players.length == 3) {
            // ３人の場合は反転するだけ
            reverseOrder();
        } else if (players.length > 3) {
            shuffleOrder();
        }
    }

    /**
     * 順番をランダム変える<BR>
     * 違う順番になるまで繰り返す
     */
    private void shuffleOrder() {
        for (int i = playerOrder.length - 1; i > 0; i--) {
            int t = (int) (Math.random() * i); // 0～i-1の中から適当に選ぶ

            // 選ばれた値と交換する
            Long tmp = playerOrder[i];
            playerOrder[i] = playerOrder[t];
            playerOrder[t] = tmp;
        }

        if (isSameOrder()) {
            shuffleOrder();
        }
    }

    private boolean isSameOrder() {
        String checkStr = beforeOrder + "," + beforeOrder;
        return checkStr.contains(getOrderString());
    }

    private void reverseOrder() {
        Long tmp = playerOrder[0];
        playerOrder[0] = playerOrder[playerOrder.length - 1];
        playerOrder[playerOrder.length - 1] = tmp;
    }

    private String getOrderString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < playerOrder.length; i++) {
            sb.append(playerOrder[i].toString());
            if (i < playerOrder.length - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

    @Override
    public void undo() {
        if (rackIndex >= maxRack) {
            rackIndex = maxRack - 1;
        }
        if (!rackScores[rackIndex].undo()) {
            if (rackIndex > 0) {
                rackIndex--;
                // ラック終了状態をクリア
                rackScores[rackIndex].undo();
            }
        }
    }

    @Override
    protected String getGameResultMessage() {
        StringBuilder sb = new StringBuilder();

        sb.append(" [" + "Rack " + (rackIndex + 1) + "] ");
        for (int i = 0; i < players.length; i++) {
            sb.append(players[i].getName() + " " + getTotalScoreString(i, rackIndex) + " ");
        }
        return sb.toString();
    }

    @Override
    public boolean isGameSet() {
        return gameEnd;
    }

    public void setGameEnd() {
        this.gameEnd = true;
    }

    public boolean isMaxRack() {
        return rackIndex >= maxRack;
    }

    /**
     * 以降、特に意味を持たないメソッド
     */

    @Override
    public boolean winsA() {
        return true;
    }

    @Override
    public boolean winsB() {
        return true;
    }

    @Override
    public boolean isTurn_A() {
        return false;
    }

    @Override
    public Integer getTotalPoint_A() {
        return 0;
    }

    @Override
    public Integer getTotalPoint_B() {
        return 0;
    }

    /**
     * 1ラックあたりのスコア管理クラス<BR>
     * 全プレイヤー分を一元管理することでundoに対応する
     */
    class RackScore implements Serializable {

        private static final long serialVersionUID = -8999603466958969718L;

        private int bonusCount = 0;
        private int pointIndex = 0;
        private boolean isWGame = false;

        // １マスに取得できる点玉の数
        // 無限にあるが、普通に考えて10個が限界→余裕を持って20個
        private int maxPointCount = 20;

        /**
         * IDと点玉をセットで管理する<BR>
         * Serializableに対応するために泣く泣く二つの配列
         */
        private Long[] ids = new Long[maxPointCount];
        private String[] points = new String[maxPointCount];

        /**
         * コンストラクタ
         */
        public RackScore() {
            for (int i = 0; i < maxPointCount; i++) {
                ids[i] = -1L;
                points[i] = BALL_NONE;
            }
        }

        public void setBonusCount(int bonusCount) {
            this.bonusCount = bonusCount;
        }

        public int getBonusCount() {
            return this.bonusCount;
        }

        /**
         * ポイントをセット
         *
         * @return 成功したらtrue
         */
        public boolean setPoint(Long id, String pointKind) {
            boolean ret = false;
            if (pointIndex > 0 && (points[pointIndex - 1].equals(RACK_RUNOUT) || points[pointIndex - 1].equals(RACK_HALFCUT))) {
                // マスワリor半減が入力されている場合はそれ以上入力禁止
                ret = false;
            } else if (pointIndex < maxPointCount) {
                ids[pointIndex] = id;
                points[pointIndex] = pointKind;
                ret = true;
                pointIndex++;
            }
            return ret;
        }

        private void setRackEnd(String type) {
            if (pointIndex > 0) {
                ids[pointIndex] = ids[pointIndex - 1];
                points[pointIndex] = type;
                pointIndex++;
            }
        }

        private void setNormal() {
            setRackEnd(RACK_NORMAL);
        }

        private void setRunOut() {
            setRackEnd(RACK_RUNOUT);
        }

        private void setHalfCut() {
            setRackEnd(RACK_HALFCUT);
        }

        private void setWGame() {
            isWGame = true;
        }

        /**
         * マスワリであるか
         */
        public boolean isRunOut() {
            return pointIndex > 0 && points[pointIndex - 1].equals(RACK_RUNOUT);
        }

        /**
         * Wであるか
         */
        public boolean isWGame() {
            return isWGame;
        }

        /**
         * idのユーザがマスワリであるか
         */
        public boolean isRunOut(Long id) {
            return pointIndex > 0 && ids[pointIndex - 1].equals(id) && points[pointIndex - 1].equals(RACK_RUNOUT);
        }

        /**
         * idのユーザが半減であるか
         */
        public boolean isHalfCut(Long id) {
            return pointIndex > 0 && ids[pointIndex - 1].equals(id) && points[pointIndex - 1].equals(RACK_HALFCUT);
        }

        /**
         * UNDO
         *
         * @return 成功したらtrue
         */
        public boolean undo() {
            boolean ret = false;
            if (rackInterim) {
                rackInterim = false;
                ret = true;
            } else if (pointIndex > 0) {
                isWGame = false;
                pointIndex--;
                ids[pointIndex] = -1L;
                points[pointIndex] = BALL_NONE;
                ret = true;
            } else if (bonusCount > 0) {
                bonusCount = 0;
            }

            return ret;
        }

        /**
         * 点玉の取り消し
         */
        public void remove(Long id, int index) {
            int count = -1;
            for (int i = 0; i < maxPointCount - 1; i++) {
                if (ids[i].equals(id)) {
                    count++;
                    if (count == index) {
                        ids[i] = ids[i + 1];
                        points[i] = points[i + 1];
                    }
                }
            }
            ids[maxPointCount - 1] = -1L;
            points[maxPointCount - 1] = BALL_NONE;
            pointIndex--;
        }

        /**
         * 点球の合計
         *
         * @return
         */
        public Integer getBallPoint(Long id) {
            Integer ret = Integer.valueOf(0);
            for (int i = 0; i < pointIndex; i++) {
                if (ids[i].equals(id)) {
                    if (points[i].equals(RACK_HALFCUT)) {
                        // 半減の場合は直前の得点が自身の９番であるという前提でマイナスする
                        ret -= (toPoint(points[i - 1]) / 2);
                    } else if (points[i].equals(RACK_RUNOUT)) {
                        // マスワリはignore
                    } else {
                        ret += toPoint(points[i]);
                    }
                }
            }
            return ret;
        }

        private int toPoint(String ballKind) {
            int ret = 0;

            if (ballKind.equals(BALL_SINGLE1)) {
                ret = 1;
            } else if (ballKind.equals(BALL_SINGLE2) || ballKind.equals(BALL_DOUBLE1)) {
                ret = 2;
            } else if (ballKind.equals(BALL_DOUBLE2)) {
                ret = 4;
            }
            return ret;
        }

        /**
         * ラックの集計得点
         */
        public Integer getTotal(Long id) {
            Integer ret = Integer.valueOf(0);

            for (PlayerInfo player : players) {
                if (player.getId().equals(id)) {
                    // 自身の得点 * 残りの人数分をプラス
                    ret += getBallPoint(player.getId()) * (players.length - 1);
                } else {
                    // 他人の得点をマイナス
                    ret -= getBallPoint(player.getId());
                }
            }

            // マスワリチェック
            ret = isRunOut() ? ret * 2 : ret;

            // Wマスチェック
            ret *= (int) Math.pow(2, bonusCount);

            return ret;
        }

        /**
         * プレイヤー別の成績
         */
        public JapanScore getJapanScore(Long id) {
            JapanScore ret = new JapanScore();
            for (int i = 0; i < maxPointCount; i++) {
                if (ids[i].equals(-1L) && points[i].equals(BALL_NONE)) {
                    break;
                }

                if (ids[i].equals(id)) {
                    if (points[i].equals(BALL_SINGLE1)) {
                        ret.single1++;
                    } else if (points[i].equals(BALL_SINGLE2)) {
                        ret.single2++;
                    } else if (points[i].equals(BALL_DOUBLE1)) {
                        ret.double1++;
                    } else if (points[i].equals(BALL_DOUBLE2)) {
                        ret.double2++;
                    } else if (points[i].equals(RACK_RUNOUT)) {
                        ret.runout = 1;
                    } else if (points[i].equals(RACK_HALFCUT)) {
                        ret.halfcut = 1;
                    }
                }
            }
            return ret;
        }

        /**
         * 9番が最後に入力されたかどうか
         */
        public boolean has9Ball() {
            boolean ret = false;
            if (pointIndex > 0 && (points[pointIndex - 1].equals(BALL_DOUBLE1) || points[pointIndex - 1].equals(BALL_DOUBLE2))) {
                ret = true;
            }
            return ret;
        }

        /**
         * マスワリの可能性があるか
         */
        public boolean isRunoutPossible() {
            boolean ret = true;
            if (pointIndex > 0) {
                Long preId = ids[0];
                for (int i = 0; i < pointIndex; i++) {
                    if (!preId.equals(ids[i])) {
                        ret = false;
                        break;
                    }
                    preId = ids[i];
                }
            }
            return ret;
        }
    }
}