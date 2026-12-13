package jp.maruka.komachi.game.data;

import java.io.Serializable;

import jp.maruka.komachi.db.data.LocationInfo;
import jp.maruka.komachi.db.data.PlayerInfo;

public abstract class MatchInfo implements Serializable {

    private static final long serialVersionUID = -153413729289431470L;

    public static final String SCREEN_ON = "on";
    public static final String SCREEN_OFF = "off";

    // プロパティ
    Long historyId = -1L;
    String gameKind;
    String startDate;
    String endDate;
    String keepScreenOn;

    LocationInfo locationInfo;
    PlayerInfo playerInfo_A;
    PlayerInfo playerInfo_B;

    Integer raceTo;
    Integer maxInning = 0;
    Integer inning = -1;
    boolean preGame;

    public MatchInfo() {
    }

    public MatchInfo(int raceTo) {
        this.raceTo = raceTo;
    }

    public void init() {
        historyId = -1L;
        startDate = null;
        endDate = null;
    }

    public String getKeepScreenOn() {
        return keepScreenOn;
    }

    public void setKeepScreenOn(String keepScreenOn) {
        this.keepScreenOn = keepScreenOn;
    }

    public Long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public String getGameKind() {
        return gameKind;
    }

    public void setGameKind(String gameKind) {
        this.gameKind = gameKind;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public void setLocationInfo(LocationInfo locationInfo) {
        this.locationInfo = locationInfo;
    }

    public LocationInfo getLocationInfo() {
        return locationInfo;
    }

    public PlayerInfo getPlayerInfo_A() {
        return playerInfo_A;
    }

    public void setPlayerInfo_A(PlayerInfo playerInfo_A) {
        this.playerInfo_A = playerInfo_A;
    }

    public PlayerInfo getPlayerInfo_B() {
        return playerInfo_B;
    }

    public void setPlayerInfo_B(PlayerInfo playerInfo_B) {
        this.playerInfo_B = playerInfo_B;
    }

    public Integer getRaceTo() {
        return raceTo;
    }

    public Integer getMaxInning() {
        return maxInning;
    }

    public Integer getInningNo() {
        return inning;
    }

    public boolean isPreGame() {
        return preGame;
    }

    public void setPreGame(boolean preGame) {
        this.preGame = preGame;
    }

    public void switchOrder() {
        PlayerInfo tmp = playerInfo_A;
        playerInfo_A = playerInfo_B;
        playerInfo_B = tmp;
    }

    public abstract boolean isGameSet();

    public abstract boolean winsA();

    public abstract boolean winsB();

    public abstract boolean isTurn_A();

    public abstract Integer getTotalPoint_A();

    public abstract Integer getTotalPoint_B();

    public abstract void undo();

    public String toMessageText() {
        StringBuilder sb = new StringBuilder();

        sb.append(gameKind);
        sb.append(" ");

        sb.append(getGameResultMessage());

        sb.append(" ");
        sb.append((locationInfo.getId() > 0 ? " at " + locationInfo.getName() : ""));
        sb.append(" ");
        sb.append("(" + startDate + " -");
        if (isGameSet()) {
            sb.append(" " + endDate);
        }
        sb.append(")");

        return sb.toString();
    }

    protected abstract String getGameResultMessage();
}