package jp.maruka.komachi;

import jp.maruka.komachi.view.util.WindowInsetsHelper;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.Preference.OnPreferenceChangeListener;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.widget.Toast;

public class ConfigActivity extends PreferenceActivity implements OnPreferenceChangeListener {

    SharedPreferences sharedPreferences;
    private boolean isBlackTheme = true;

    private ListPreference baseColor;
    private ListPreference themeColor;

    private EditTextPreference defaultSetCount;
    private ListPreference scoreDisplay;

    @Override
    public void onCreate(Bundle savedInstanceState) {

        // 設定読み込み
        PreferenceManager.setDefaultValues(this, R.xml.config, true);
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        // テーマ
        isBlackTheme = sharedPreferences.getString(
                getString(R.string.config_base_color),
                getString(R.string.base_color_black)
        ).equals(getString(R.string.base_color_black));
        setTheme(isBlackTheme ? R.style.game_theme_black : R.style.game_theme_light);

        super.onCreate(savedInstanceState);

        // レイアウト
        setContentView(R.layout.config_main);

        // 項目読み込み
        addPreferencesFromResource(R.xml.config);

        // 各プリファレンスの準備
        preparePreference();
    }

    @Override
    public void onContentChanged() {
        super.onContentChanged();
        WindowInsetsHelper.applyWindowInsets(this, false, !isBlackTheme);
    }

    private void preparePreference() {

        // 設定読み込み
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        baseColor = (ListPreference) findPreference(getString(R.string.config_base_color));
        baseColor.setOnPreferenceChangeListener(this);
        baseColor.setSummary(sharedPreferences.getString(getString(R.string.config_base_color), "-"));

        themeColor = (ListPreference) findPreference(getString(R.string.config_theme_color));
        themeColor.setOnPreferenceChangeListener(this);
        themeColor.setSummary(sharedPreferences.getString(getString(R.string.config_theme_color), "-"));
    }

    // 設定値が変更されたときのリスナ
    @Override
    public boolean onPreferenceChange(Preference pref, Object value) {
        if (pref == baseColor) {
            baseColor.setSummary((String) value);
        } else if (pref == themeColor) {
            themeColor.setSummary((String) value);
        } else if (pref == defaultSetCount) {
            Integer newValue = parseInteger(value, 100);
            if (newValue < 0) {
                return false;
            }
            // サマリーに新しく設定された値を反映
            defaultSetCount.setSummary(newValue.toString());
            return true;
        } else if (pref == scoreDisplay) {
            scoreDisplay.setSummary((String) value);
        }
        return true;
    }

    private int parseInteger(Object value, int max) {

        int ret = 0;
        try {
            ret = Integer.parseInt((String) value);
            if (ret <= 0 || ret > max)
                throw (new NumberFormatException());
        } catch (NumberFormatException e) {
            // 入力された値が不正だった場合の処理
            Toast.makeText(this, R.string.alert_numcheck_error, Toast.LENGTH_LONG).show();
            return -1;
        }

        return ret;
    }
}
