package jp.maruka.komachi.game.data;

public class SetMatchInfo extends MatchInfo {

    private static final long serialVersionUID = -3395630595344943608L;

    private static final String NOT_YET = "-";
    private static final String A_GOT = "A";
    private static final String B_GOT = "B";

    // プロパティ
    private String gameHistory[];

    public SetMatchInfo(int raceTo) {
        super(raceTo);
        gameHistory = new String[raceTo * 2];

        init();
    }

    public void init() {

        super.init();

        for (int i = 0; i < gameHistory.length; i++) {
            gameHistory[i] = NOT_YET;
        }
    }

    public Integer getSetCount_A() {
        return getCount(A_GOT);
    }

    public Integer getSetCount_B() {
        return getCount(B_GOT);
    }

    private Integer getCount(String a_or_b) {
        Integer count = 0;
        for (int i = 0; i < gameHistory.length; i++) {
            if (gameHistory[i].equals(NOT_YET)) {
                break;
            }
            if (gameHistory[i].equals(a_or_b)) {
                count++;
            }
        }
        return count;
    }

    @Override
    public Integer getTotalPoint_A() {
        return getSetCount_A();
    }

    @Override
    public Integer getTotalPoint_B() {
        return getSetCount_B();
    }

    public void setCountToA() {
        setCount(A_GOT);
    }

    public void setCountToB() {
        setCount(B_GOT);
    }

    private void setCount(String a_or_b) {
        for (int i = 0; i < gameHistory.length; i++) {
            if (gameHistory[i].equals(NOT_YET)) {
                gameHistory[i] = a_or_b;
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
        return gameHistory[gameNo].equals(a_or_b);
    }

    @Override
    public boolean isGameSet() {
        return winsA() || winsB();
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
        for (int i = 0; i < gameHistory.length; i++) {
            if (gameHistory[i].equals(NOT_YET)) {
                if (i > 0) {
                    gameHistory[i - 1] = NOT_YET;
                }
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
}