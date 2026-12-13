package jp.maruka.komachi.game.data;

import java.io.Serializable;

public class BowlliardInfo extends MatchInfo {

    private static final long serialVersionUID = 6704198484617215950L;

    public static int strikeNum = 10;
    public static int maxInning = 9;
    public static String scoreDisplayNo = "No";
    public static String scoreDisplayLast = "Last";
    public static String scoreDisplayAll = "All";
    public static final String STRIKE = "X";
    public static final String SPARE = "/";

    // プロパティ
    private BowlliardFrameData[] frameArray = new BowlliardFrameData[10];
    private Integer[] inningScore = new Integer[10];
    private int inning;
    private boolean finished;
    private String scoreDisplay;

    public BowlliardInfo() {
        // 初期化
        init();
    }

    public void init() {

        super.init();

        for (int i = 0; i < inningScore.length; i++) {
            inningScore[i] = -1;
            frameArray[i] = new BowlliardFrameData();
            frameArray[i].setFrameNumber(i);
        }

        inning = 0;
        finished = false;
    }

    @Override
    public boolean isGameSet() {
        return finished;
    }

    @Override
    public boolean winsA() {
        return false;
    }

    @Override
    public boolean winsB() {
        return false;
    }

    @Override
    public Integer getTotalPoint_A() {
        return isGameSet() ? inningScore[maxInning] : 0;
    }

    @Override
    public Integer getTotalPoint_B() {
        return 0;
    }

    /**
     * スコアをセット セットされたタイミングで全体スコアを更新
     *
     * @param scoreStr
     */
    public void setScore(int score) {

        // ゲーム終了確認
        if (finished) {
            throw new NumberFormatException();
        }

        // スコア追加
        frameArray[inning].setPoint(score);
        if (frameArray[inning].isFilled() && inning < maxInning) {
            inning++;
        }

        // 全体スコア計算
        calcScore();
    }

    /**
     * ストライク、またはスペアの場合のスコアセット
     */
    public void setBonus() {
        setScore(frameArray[inning].getRest());
    }

    public String getInning() {
        return String.valueOf(inning);
    }

    public String getScore1st(int inning) {
        return frameArray[inning].getPoint1st() == -1 ? "" : frameArray[inning].getPoint1st() == 0 ? "G"
                : frameArray[inning].isStrike() ? STRIKE
                        : String.valueOf(frameArray[inning].getPoint1st());
    }

    public String getScore2nd(int inning) {
        return frameArray[inning].getPoint2nd() == -1 ? "" : frameArray[inning].getPoint2nd() == 0 ? "-"
                : frameArray[inning].getPoint1st() == strikeNum && frameArray[inning].getPoint2nd() == strikeNum ? STRIKE
                        : frameArray[inning].getPoint1st() == strikeNum ? String.valueOf(frameArray[inning].getPoint2nd())
                                : frameArray[inning].getPoint1st() + frameArray[inning].getPoint2nd() == strikeNum ? SPARE
                                        : String.valueOf(frameArray[inning].getPoint2nd());
    }

    public String getScore3rd(int inning) {
        return frameArray[inning].getPoint3rd() == -1 ? "" : frameArray[inning].getPoint3rd() == 0 ? "-"
                : (getScore2nd(inning).equals(SPARE) || getScore2nd(inning).equals(STRIKE)) && frameArray[inning].getPoint3rd() == strikeNum ? STRIKE
                        : getScore2nd(inning).equals(SPARE) || getScore2nd(inning).equals(STRIKE) ? String.valueOf(frameArray[inning].getPoint3rd())
                                : frameArray[inning].getPoint2nd() + frameArray[inning].getPoint3rd() == strikeNum ? SPARE
                                        : String.valueOf(frameArray[inning].getPoint3rd());
    }

    /**
     * ストライク可能か
     *
     * @return
     */
    public boolean isStrikeAble() {
        return frameArray[inning].getPoint1st() == -1 ||
                (inning == maxInning && frameArray[inning].getPoint1st() == strikeNum && frameArray[inning].getPoint2nd() == -1) ||
                (inning == maxInning && frameArray[inning].getPoint2nd() == strikeNum && frameArray[inning].getPoint3rd() == -1) ||
                (inning == maxInning && frameArray[inning].getPoint1st() + frameArray[inning].getPoint2nd() == strikeNum && frameArray[inning].getPoint3rd() == -1);
    }

    public String getScore(int inning) {
        return inningScore[inning] == -1 ? "" : inningScore[inning].toString();
    }

    public String getScoreDisplay() {
        return scoreDisplay;
    }

    public void setScoreDisplay(String scoreDisplay) {
        this.scoreDisplay = scoreDisplay;
    }

    @Override
    public boolean isTurn_A() {
        return true;
    }

    /**
     * そのイニングの残り球（台上の球）
     *
     * @return
     */
    public int getRestPoint() {
        return frameArray[inning].getRest();
    }

    /**
     * スコア計算
     */
    private void calcScore() {

        // １～９フレ
        for (int i = 0; i < maxInning; i++) {

            // 計算済なら飛ばす
            if (inningScore[i] > -1) {
                continue;
            }

            // フレームが終了していなかったらそれ以上計算しない
            if (!frameArray[i].isFilled()) {
                break;
            }

            // ボーナスポイントチェック
            int bonusPoint = 0;
            if (frameArray[i].isStrike() || frameArray[i].isSpare()) {
                // 次の１投目を取得
                int nextPoint1st = frameArray[i + 1].getPoint1st();
                if (nextPoint1st == -1) {
                    // 未確定
                    break;
                }

                // 次の２投目を取得
                int nextPoint2nd = 0;
                if (frameArray[i].isStrike()) {

                    if (i == 8) {
                        // ９フレは必ず１０フレの２投目
                        nextPoint2nd = frameArray[i + 1].getPoint2nd();
                    } else {
                        // 次のフレームがストライクの場合は次の次のフレームの１投目
                        nextPoint2nd = frameArray[i + 1].isStrike() ? frameArray[i + 2].getPoint1st() : frameArray[i + 1].getPoint2nd();
                    }

                    if (nextPoint2nd == -1) {
                        // 未確定
                        break;
                    }
                }

                bonusPoint = nextPoint1st + nextPoint2nd;
            }

            // 直前スコア
            int preScore = 0;
            if (i > 0) {
                preScore = inningScore[i - 1];
            }

            inningScore[i] = preScore + frameArray[i].getPointSum() + bonusPoint;
        }

        // １０フレ
        if (frameArray[maxInning].isFilled()) {
            inningScore[maxInning] = inningScore[8] + frameArray[maxInning].getPointSum();
            finished = true;
        }
    }

    /**
     * ひとつ前の状態に戻る（最新のスコアをクリアする）
     */
    public void undo() {

        // スコアの削除
        if (frameArray[inning].getPoint1st() == -1) { // １投目の状態から戻る場合
            if (inning == 0) {
                // １フレーム１投目は何もしない
            } else {
                // その他の場合は１フレーム前に戻す
                inning--;
                if (frameArray[inning].isStrike()) {
                    frameArray[inning].setPoint1st(-1);
                } else {
                    frameArray[inning].setPoint2nd(-1);
                }
            }

        } else if (frameArray[inning].getPoint2nd() == -1) { // ２投目の状態から戻る場合
            frameArray[inning].setPoint1st(-1);

        } else if (inning == maxInning && !finished && frameArray[inning].getPoint3rd() == -1) { // ３投目の状態から戻る場合
            frameArray[inning].setPoint2nd(-1);

        } else if (inning == maxInning && finished) { // 終了の状態から戻る場合
            // 終了フラグは必ずfalse
            finished = false;
            if (frameArray[inning].getPoint3rd() != -1) {
                frameArray[inning].setPoint3rd(-1);
            } else {
                frameArray[inning].setPoint2nd(-1);
            }
        }

        // 全体スコア再計算
        for (int i = 0; i < inningScore.length; i++) {
            inningScore[i] = -1;
        }
        calcScore();
    }

    protected String getGameResultMessage() {
        StringBuilder sb = new StringBuilder();

        sb.append(" ");
        sb.append(playerInfo_A.getName());
        sb.append(" ");

        if (isGameSet()) {
            sb.append("finished Bowlliard ");
            sb.append(" and scored " + getScore(maxInning));
        } else {
            sb.append("is playing Bowlliard ");
        }

        return sb.toString();
    }

    public String toBowladonText() {
        StringBuilder sb = new StringBuilder();

        sb.append("@heybowla ");

        for (int i = 0; i <= maxInning; i++) {
            sb.append(frameArray[i].getPoint1st().toString() + " ");
            sb.append(frameArray[i].getPoint2nd() == -1 ? "" : frameArray[i].getPoint2nd().toString() + " ");
            sb.append(frameArray[i].getPoint3rd() == -1 ? "" : frameArray[i].getPoint3rd().toString() + " ");
        }

        sb.append("*");
        sb.append((locationInfo.getName().length() > 0 ? " at " + locationInfo.getName() : ""));
        sb.append(" ");
        sb.append("(" + startDate + " - " + endDate + ")");

        return sb.toString();
    }

    /**
     * フレーム毎の情報を管理するクラス
     */
    public class BowlliardFrameData implements Serializable {
        private static final long serialVersionUID = 360816883814566096L;
        private int frameNumber;
        private Integer point1st;
        private Integer point2nd;
        private Integer point3rd;

        public BowlliardFrameData() {
            this.frameNumber = -1;
            this.point1st = -1;
            this.point2nd = -1;
            this.point3rd = -1;
        }

        public void setFrameNumber(int frameNumber) {
            this.frameNumber = frameNumber;
        }

        public Integer getPoint1st() {
            return point1st;
        }

        public Integer getPoint2nd() {
            return point2nd;
        }

        public Integer getPoint3rd() {
            return point3rd;
        }

        public int getFrameNumber() {
            return frameNumber;
        }

        public void setPoint1st(Integer point1st) {
            this.point1st = point1st;
        }

        public void setPoint2nd(Integer point2nd) {
            this.point2nd = point2nd;
        }

        public void setPoint3rd(Integer point3rd) {
            this.point3rd = point3rd;
        }

        public Integer getPointSum() {

            int sum = 0;

            if (frameNumber < BowlliardInfo.maxInning) {
                // 1～9フレ
                if (point1st == -1) {
                    sum = 0;
                } else if (point1st == BowlliardInfo.strikeNum) {
                    sum = BowlliardInfo.strikeNum;
                } else if (point2nd == -1) {
                    sum = point1st;
                } else {
                    sum = point1st + point2nd;
                }
            } else {
                // 10フレ
                if (point1st == -1) {
                    sum = 0;
                } else if (point2nd == -1) {
                    sum = point1st;
                } else if (!(point1st == BowlliardInfo.strikeNum) && !(point1st + point2nd == BowlliardInfo.strikeNum)) {
                    sum = point1st + point2nd;
                } else if (point3rd == -1) {
                    sum = point1st + point2nd;
                } else {
                    sum = point1st + point2nd + point3rd;
                }
            }

            return sum;
        }

        public Integer getRest() {

            int rest = 0;

            if (frameNumber < BowlliardInfo.maxInning) {
                // 1～9フレ
                if (point1st == -1) {
                    rest = BowlliardInfo.strikeNum;
                } else {
                    rest = BowlliardInfo.strikeNum - point1st;
                }
            } else {
                // 10フレ
                if (point1st == -1) {
                    rest = BowlliardInfo.strikeNum;
                } else if (point2nd == -1) {
                    rest = point1st == BowlliardInfo.strikeNum ? BowlliardInfo.strikeNum : BowlliardInfo.strikeNum - point1st;
                } else if (point3rd == -1) {
                    rest = ((point1st == BowlliardInfo.strikeNum) && (point2nd == BowlliardInfo.strikeNum)) ? BowlliardInfo.strikeNum :
                            (point1st + point2nd == BowlliardInfo.strikeNum) ? BowlliardInfo.strikeNum :
                                    ((point1st == BowlliardInfo.strikeNum) && point2nd < BowlliardInfo.strikeNum) ? BowlliardInfo.strikeNum - point2nd :
                                            0;
                }
            }

            return rest;
        }

        protected void setPoint(Integer point) {

            if (point < 0 || point > BowlliardInfo.strikeNum) {
                throw new NumberFormatException();
            }

            if (frameNumber < BowlliardInfo.maxInning) {
                // 1～9フレ
                if (point1st == -1) {
                    point1st = point;
                } else if (point2nd == -1 && (point1st + point <= BowlliardInfo.strikeNum)) {
                    point2nd = point;
                } else {
                    throw new NumberFormatException();
                }
            } else {
                // 10フレ
                if (point1st == -1) {
                    point1st = point;
                } else if (point2nd == -1 && ((point1st == BowlliardInfo.strikeNum) || (point1st + point <= BowlliardInfo.strikeNum))) {
                    point2nd = point;
                } else if (point3rd == -1) {
                    if ((point1st == BowlliardInfo.strikeNum) || (point1st + point2nd == BowlliardInfo.strikeNum) || (point2nd == BowlliardInfo.strikeNum)) {
                        point3rd = point;
                    } else if ((point1st == BowlliardInfo.strikeNum) && (point2nd + point <= BowlliardInfo.strikeNum)) {
                        point3rd = point;
                    }

                } else {
                    throw new NumberFormatException();
                }
            }
        }

        public boolean isStrike() {
            return point1st == BowlliardInfo.strikeNum;
        }

        public boolean isSpare() {
            return frameNumber < BowlliardInfo.maxInning && point1st < BowlliardInfo.strikeNum && point1st + point2nd == BowlliardInfo.strikeNum;
        }

        public boolean isFilled() {
            boolean ret = false;

            if (frameNumber < 9) {
                // 1～9フレ
                ret = point2nd > -1 || point1st == BowlliardInfo.strikeNum;
            } else {
                // 10フレ
                ret = point3rd > -1 || (point2nd > -1 && point1st + point2nd < BowlliardInfo.strikeNum);
            }
            return ret;
        }
    }
}