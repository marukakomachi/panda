package jp.maruka.komachi;

import jp.maruka.komachi.db.access.GameInfoDao;
import jp.maruka.komachi.db.access.HistoryInfoDao;
import jp.maruka.komachi.db.access.LocationInfoDao;
import jp.maruka.komachi.db.access.PlayerInfoDao;
import jp.maruka.komachi.db.access.ThemeColorDao;
import jp.maruka.komachi.sound.SoundEffect;
import jp.maruka.komachi.sound.SoundEffectManager;
import jp.maruka.komachi.view.util.WindowInsetsHelper;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup;
import androidx.preference.PreferenceManager;

public class PandaActivity extends Activity {

    /** テーマ */
    protected static boolean isBlackTheme = false;
    protected static String themeColor;
    protected static SharedPreferences sharedPreferences;

    /** データアクセス */
    protected static PlayerInfoDao playerDao;
    protected static LocationInfoDao locationDao;
    protected static GameInfoDao gameDao;
    protected static HistoryInfoDao historyDao;
    protected static ThemeColorDao colorDao;

    /** 音 */
    protected SoundEffect se_click01;
    protected SoundEffect se_click02;
    protected SoundEffect se_click03;
    protected SoundEffect se_click04;
    protected SoundEffect se_point01;
    protected SoundEffect se_point02;
    protected SoundEffect se_point03;
    protected SoundEffect se_human01;
    protected SoundEffect se_human02;

    protected SoundEffect se_end;
    protected SoundEffect se_start;
    protected SoundEffect se_select01;
    protected SoundEffect se_error;

    /** レイアウト用 */
    protected final int FP = ViewGroup.LayoutParams.MATCH_PARENT;
    protected final int WC = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Object backInvokedCallback;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {

        // ボリュームボタン制御
        setVolumeControlStream(AudioManager.STREAM_MUSIC);

        // データアクセス準備
        playerDao = new PlayerInfoDao(this);
        locationDao = new LocationInfoDao(this);
        gameDao = GameInfoDao.getInstance(getResources());
        historyDao = new HistoryInfoDao(this);
        colorDao = ThemeColorDao.getInstance(getResources());

        // 設定読み込み
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        themeColor = sharedPreferences.getString(getString(R.string.config_theme_color), getString(R.string.color6));
        // 日本語、英語で落ちる暫定対処
        if (themeColor.equals("１番")) {
            themeColor = getString(R.string.color1);
        } else if (themeColor.equals("２番")) {
            themeColor = getString(R.string.color2);
        } else if (themeColor.equals("３番")) {
            themeColor = getString(R.string.color3);
        } else if (themeColor.equals("４番")) {
            themeColor = getString(R.string.color4);
        } else if (themeColor.equals("５番")) {
            themeColor = getString(R.string.color5);
        } else if (themeColor.equals("６番")) {
            themeColor = getString(R.string.color6);
        } else if (themeColor.equals("７番")) {
            themeColor = getString(R.string.color7);
        } else if (themeColor.equals("８番")) {
            themeColor = getString(R.string.color8);
        }

        // 音
        SoundEffectManager soundManager = SoundEffectManager.getInstance(this);
        se_click01 = soundManager.get(SoundEffectManager.Sound.CLICK01);
        se_click02 = soundManager.get(SoundEffectManager.Sound.CLICK02);
        se_click03 = soundManager.get(SoundEffectManager.Sound.CLICK03);
        se_click04 = soundManager.get(SoundEffectManager.Sound.CLICK04);
        se_point01 = soundManager.get(SoundEffectManager.Sound.POINT01);
        se_point02 = soundManager.get(SoundEffectManager.Sound.POINT02);
        se_point03 = soundManager.get(SoundEffectManager.Sound.POINT03);
        se_human01 = soundManager.get(SoundEffectManager.Sound.HUMAN01);
        se_human02 = soundManager.get(SoundEffectManager.Sound.HUMAN02);
        se_end = soundManager.get(SoundEffectManager.Sound.END);
        se_start = soundManager.get(SoundEffectManager.Sound.START);
        se_select01 = soundManager.get(SoundEffectManager.Sound.SELECT01);
        se_error = soundManager.get(SoundEffectManager.Sound.ERROR);

        super.onCreate(savedInstanceState);
    }

    @Override
    public void onContentChanged() {
        super.onContentChanged();
        WindowInsetsHelper.applyWindowInsets(this, usesNotebookBackground(), usesLightSystemBars());
    }

    protected boolean usesNotebookBackground() {
        return true;
    }

    protected boolean usesLightSystemBars() {
        return false;
    }

    @Override
    protected void onStart() {
        super.onStart();
        updateBackCallbackRegistration();
    }

    @Override
    protected void onDestroy() {
        unregisterBackCallback();
        super.onDestroy();
    }

    protected boolean shouldInterceptBack() {
        return false;
    }

    protected void onHandleBack() {
    }

    protected final void updateBackCallbackRegistration() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (shouldInterceptBack()) {
            if (backInvokedCallback == null) {
                backInvokedCallback = Api33BackCompat.register(this, this::onHandleBack);
            }
        } else {
            unregisterBackCallback();
        }
    }

    private void unregisterBackCallback() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backInvokedCallback != null) {
            Api33BackCompat.unregister(this, backInvokedCallback);
            backInvokedCallback = null;
        }
    }

    // Fallback for API 24-32; API 33+ dispatches back via OnBackInvokedCallback.
    @SuppressWarnings("deprecation")
    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU && shouldInterceptBack()) {
            onHandleBack();
            return;
        }
        super.onBackPressed();
    }

    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Api33BackCompat {
        static Object register(Activity activity, final Runnable action) {
            android.window.OnBackInvokedCallback callback = action::run;
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            return callback;
        }

        static void unregister(Activity activity, Object callback) {
            if (callback instanceof android.window.OnBackInvokedCallback) {
                activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (android.window.OnBackInvokedCallback) callback);
            }
        }
    }
}