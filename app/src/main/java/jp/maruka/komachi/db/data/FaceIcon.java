package jp.maruka.komachi.db.data;

import java.util.ArrayList;
import java.util.List;

import jp.maruka.komachi.R;

public class FaceIcon {

    /** ゲーム種別 */
    public enum faceType {
        MAN(R.drawable.face_man_normal,
                R.drawable.face_man_smile,
                R.drawable.face_man_crying,
                R.drawable.face_man_fine,
                R.drawable.face_man_sleep,
                R.drawable.face_man_normal_mini),
        PANDA(R.drawable.face_panda_normal,
                R.drawable.face_panda_smile,
                R.drawable.face_panda_crying,
                R.drawable.face_panda_fine,
                R.drawable.face_panda_sleep,
                R.drawable.face_panda_normal_mini),
        WRESTLER(R.drawable.face_wrestler_normal,
                R.drawable.face_wrestler_smile,
                R.drawable.face_wrestler_crying,
                R.drawable.face_wrestler_fine,
                R.drawable.face_wrestler_sleep,
                R.drawable.face_wrestler_normal_mini),
        SKULL(R.drawable.face_skull_normal,
                R.drawable.face_skull_smile,
                R.drawable.face_skull_crying,
                R.drawable.face_skull_fine,
                R.drawable.face_skull_sleep,
                R.drawable.face_skull_normal_mini),
        ALIEN(R.drawable.face_alien_normal,
                R.drawable.face_alien_smile,
                R.drawable.face_alien_crying,
                R.drawable.face_alien_fine,
                R.drawable.face_alien_sleep,
                R.drawable.face_alien_normal_mini),
        PANDA_GIRL(R.drawable.face_panda_girl_normal,
                R.drawable.face_panda_girl_smile,
                R.drawable.face_panda_girl_crying,
                R.drawable.face_panda_girl_fine,
                R.drawable.face_panda_girl_sleep,
                R.drawable.face_panda_girl_normal_mini),
        EIGHT(R.drawable.face_eight_normal,
                R.drawable.face_eight_smile,
                R.drawable.face_eight_crying,
                R.drawable.face_eight_fine,
                R.drawable.face_eight_sleep,
                R.drawable.face_eight_normal_mini),
        KOKESHI(R.drawable.face_kokeshi_normal,
                R.drawable.face_kokeshi_smile,
                R.drawable.face_kokeshi_crying,
                R.drawable.face_kokeshi_fine,
                R.drawable.face_kokeshi_sleep,
                R.drawable.face_kokeshi_normal_mini),
        GRANDPA(R.drawable.face_grandpa_normal,
                R.drawable.face_grandpa_smile,
                R.drawable.face_grandpa_crying,
                R.drawable.face_grandpa_fine,
                R.drawable.face_grandpa_sleep,
                R.drawable.face_grandpa_normal_mini);

        private final int normalId;
        private final int smailId;
        private final int cryingId;
        private final int fineId;
        private final int sleepId;
        private final int miniId;

        private faceType(int normalId, int smailId, int cryingId, int fineId, int sleepId, int miniId) {
            this.normalId = normalId;
            this.smailId = smailId;
            this.cryingId = cryingId;
            this.fineId = fineId;
            this.sleepId = sleepId;
            this.miniId = miniId;
        }

        public int getNormalId() {
            return normalId;
        }

        public int getSmailId() {
            return smailId;
        }

        public int getCryingId() {
            return cryingId;
        }

        public int getFineId() {
            return fineId;
        }

        public int getSleepId() {
            return sleepId;
        }

        public int getMiniId() {
            return miniId;
        }
    }

    public static List<Integer> getMiniFaceList() {
        List<Integer> retList = new ArrayList<Integer>();
        for (faceType face : faceType.values()) {
            retList.add(face.getMiniId());
        }
        return retList;
    }

    public static faceType getFaceType(int index) {
        faceType ret = null;
        faceType[] faceList = faceType.values();
        for (int i = 0; i < faceList.length; i++) {
            if (i == index) {
                ret = faceList[i];
            }
        }
        return ret;
    }
}
