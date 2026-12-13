package jp.maruka.komachi.db.data;

public class PlayerInfo extends EntryInfo {

    private static final long serialVersionUID = -1965408941519810250L;

    public static final String TABLE_NAME = "player";

    public static final String COLUMN_FACE = "face";

    private Integer plusWin;
    private Integer goalPoint;
    private Integer skl;
    private int faceTypeIndex;

    public Integer getPlusWin() {
        return plusWin;
    }

    public void setPlusWin(Integer plusWin) {
        this.plusWin = plusWin;
    }

    public Integer getGoalPoint() {
        return goalPoint;
    }

    public void setGoalPoint(Integer goalPoint) {
        this.goalPoint = goalPoint;
    }

    public Integer getSkl() {
        return skl;
    }

    public void setSkl(Integer skl) {
        this.skl = skl;
    }

    public int getFaceType() {
        return faceTypeIndex;
    }

    public void setFaceType(int index) {
        this.faceTypeIndex = index;
    }
}
