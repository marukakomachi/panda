package jp.maruka.komachi.db.data;

import jp.maruka.komachi.db.SqlHelper;
import jp.maruka.komachi.game.data.MatchInfo;

public class HistoryInfo extends EntryInfo {

    private static final long serialVersionUID = 6742904225717102101L;

    public static final String TABLE_NAME = "history";

    // 結果識別
    public static final String RESULT_A_WON = "A";
    public static final String RESULT_B_WON = "B";
    public static final String RESULT_DRAW = "D";
    public static final String RESULT_NOT_YET = "Y";

    // カラム名
    public static final String COLUMN_GAME = "game";
    public static final String COLUMN_START = "start";
    public static final String COLUMN_END = "end";
    public static final String COLUMN_PLAYER_A = "player_A";
    public static final String COLUMN_POINT_A = "point_A";
    public static final String COLUMN_PLAYER_B = "player_B";
    public static final String COLUMN_POINT_B = "point_B";
    public static final String COLUMN_INNING = "inning";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_RESULT = "result";
    public static final String COLUMN_STATE = "state";

    // プロパティ
    private String game;
    private String start;
    private String end;
    private Long playerId_A;
    private int point_A;
    private Long playerId_B;
    private int point_B;
    private int inning;
    private Long locationId;
    private String result;
    private byte[] state;

    public HistoryInfo() {
        super();
    }

    public HistoryInfo(MatchInfo gameInfo) {
        this.id = gameInfo.getHistoryId();
        this.game = gameInfo.getGameKind();
        this.start = gameInfo.getStartDate();
        this.end = gameInfo.getEndDate();
        this.playerId_A = gameInfo.getPlayerInfo_A().getId();
        this.point_A = gameInfo.getTotalPoint_A();
        this.playerId_B = gameInfo.getPlayerInfo_B().getId();
        this.point_B = gameInfo.getTotalPoint_B();
        this.inning = gameInfo.getInningNo();
        this.locationId = gameInfo.getLocationInfo().getId();
        this.result = gameInfo.isGameSet()
                ? gameInfo.winsA() ? RESULT_A_WON
                        : gameInfo.winsB() ? RESULT_B_WON
                                : RESULT_DRAW : RESULT_NOT_YET;
        this.state = SqlHelper.serializeObject(gameInfo);
    }

    @Override
    public String getName() {
        // 固定値
        return "Game History";
    }

    public String getGame() {
        return game;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public String getStart() {
        return start;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public String getEnd() {
        return end;
    }

    public void setEnd(String end) {
        this.end = end;
    }

    public Long getPlayerId_A() {
        return playerId_A;
    }

    public void setPlayerId_A(Long playerId_A) {
        this.playerId_A = playerId_A;
    }

    public int getPoint_A() {
        return point_A;
    }

    public void setPoint_A(int point_A) {
        this.point_A = point_A;
    }

    public Long getPlayerId_B() {
        return playerId_B;
    }

    public void setPlayerId_B(Long playerId_B) {
        this.playerId_B = playerId_B;
    }

    public int getPoint_B() {
        return point_B;
    }

    public void setPoint_B(int point_B) {
        this.point_B = point_B;
    }

    public int getInning() {
        return inning;
    }

    public void setInning(int inning) {
        this.inning = inning;
    }

    public Long getLocationId() {
        return locationId;
    }

    public void setLocationId(Long locationId) {
        this.locationId = locationId;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public byte[] getState() {
        return state;
    }

    public void setState(byte[] state) {
        this.state = state;
    }
}
