package jp.maruka.komachi.db.access;

import java.util.HashMap;
import java.util.Map;

import jp.maruka.komachi.R;
import android.content.res.Resources;
import android.graphics.Color;

public class ThemeColorDao {

    /** ゲーム種別 */
    private enum colorIdList {
        NO1(R.drawable.bg_yellow, R.drawable.soft_yellow, R.drawable.progress_yellow, R.drawable.button_bg_yellow, Color.parseColor("#88FFFF00")),
        NO2(R.drawable.bg_blue, R.drawable.soft_blue, R.drawable.progress_blue, R.drawable.button_bg_blue, Color.parseColor("#880000FF")),
        NO3(R.drawable.bg_red, R.drawable.soft_red, R.drawable.progress_red, R.drawable.button_bg_red, Color.parseColor("#88FF0000")),
        NO4(R.drawable.bg_purple, R.drawable.soft_purple, R.drawable.progress_purple, R.drawable.button_bg_purple, Color.parseColor("#889400D3")),
        NO5(R.drawable.bg_orange, R.drawable.soft_orange, R.drawable.progress_orange, R.drawable.button_bg_orange, Color.parseColor("#88FF4500")),
        NO6(R.drawable.bg_green, R.drawable.soft_green, R.drawable.progress_green, R.drawable.button_bg_green, Color.parseColor("#883CB371")),
        NO7(R.drawable.bg_brown, R.drawable.soft_brown, R.drawable.progress_brown, R.drawable.button_bg_brown, Color.parseColor("#88D2691E")),
        NO8(R.drawable.bg_black, R.drawable.soft_black, R.drawable.progress_black, R.drawable.button_bg_black, Color.parseColor("#88888888"));

        private final int bgHard;
        private final int bgSoft;
        private final int bgProgress;
        private final int bgButton;
        private final int halfColor;

        private colorIdList(int bgHard, int bgSoft, int bgProgress, int bgButton, int halfColor) {
            this.bgHard = bgHard;
            this.bgSoft = bgSoft;
            this.bgProgress = bgProgress;
            this.bgButton = bgButton;
            this.halfColor = halfColor;
        }

        public int getBgHard() {
            return bgHard;
        }

        public int getBgSoft() {
            return bgSoft;
        }

        public int getBgProgress() {
            return bgProgress;
        }

        public int getBgButton() {
            return bgButton;
        }

        public int getHalfColor() {
            return halfColor;
        }

    }

    /** カラー対応 */
    private Map<String, colorIdList> colorMap = null;

    /** シングルトン */
    private static final ThemeColorDao instance = new ThemeColorDao();

    private ThemeColorDao() {
    };

    public static ThemeColorDao getInstance(Resources resouces) {

        if (instance.getColorMap() == null) {
            Map<String, colorIdList> colorMap = new HashMap<String, colorIdList>();
            colorMap.put(resouces.getString(R.string.color1), colorIdList.NO1);
            colorMap.put(resouces.getString(R.string.color2), colorIdList.NO2);
            colorMap.put(resouces.getString(R.string.color3), colorIdList.NO3);
            colorMap.put(resouces.getString(R.string.color4), colorIdList.NO4);
            colorMap.put(resouces.getString(R.string.color5), colorIdList.NO5);
            colorMap.put(resouces.getString(R.string.color6), colorIdList.NO6);
            colorMap.put(resouces.getString(R.string.color7), colorIdList.NO7);
            colorMap.put(resouces.getString(R.string.color8), colorIdList.NO8);

            instance.setColorMap(colorMap);
        }
        return ThemeColorDao.instance;
    }

    public Map<String, colorIdList> getColorMap() {
        return colorMap;
    }

    public void setColorMap(Map<String, colorIdList> colorMap) {
        this.colorMap = colorMap;
    }

    public int getBackDrawableId(String theme) {
        return colorMap.get(theme).getBgHard();
    }

    public int getSoftDrawableId(String theme) {
        return colorMap.get(theme).getBgSoft();
    }

    public int getButtonDrawableId(String theme) {
        return colorMap.get(theme).getBgButton();
    }

    public int getProgressDrawableId(String theme) {
        return colorMap.get(theme).getBgProgress();
    }

    public int getSoftColorId(String theme) {
        return colorMap.get(theme).getHalfColor();
    }
}
