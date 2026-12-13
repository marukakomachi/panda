package jp.maruka.komachi.db.data;

import jp.maruka.komachi.db.access.GameInfoDao;

public class GameInfo extends EntryInfo {

    private static final long serialVersionUID = 6589870289546043553L;

    // プロパティ
    private int gameIconId;
    private int iconId;
    private int startIconId;
    private int logoId;
    private int logoMiniId;
    private GameInfoDao.matchType matchType;

    public GameInfo() {
        super();
    }

    public GameInfo(String name, int gameIconId, int logoId, int logoMiniId, int startIconId, int iconId, jp.maruka.komachi.db.access.GameInfoDao.matchType matchType) {
        super();
        this.name = name;
        this.gameIconId = gameIconId;
        this.logoId = logoId;
        this.logoMiniId = logoMiniId;
        this.iconId = iconId;
        this.startIconId = startIconId;
        this.matchType = matchType;
    }

    public int getGameIconId() {
        return gameIconId;
    }

    public int getLogoId() {
        return logoId;
    }

    public int getLogoMiniId() {
        return logoMiniId;
    }

    public int getStartIconId() {
        return startIconId;
    }

    public int getIconId() {
        return iconId;
    }

    public int getMaxPoint() {
        return matchType.getMaxPoint();
    }

    public Class<?> getConditionAcitivity() {
        return matchType.getConditionActivity();
    }

    public Class<?> getGameActivity() {
        return matchType.getGameActivity();
    }
}
