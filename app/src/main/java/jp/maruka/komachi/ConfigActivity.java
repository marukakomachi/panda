package jp.maruka.komachi;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import jp.maruka.komachi.view.util.WindowInsetsHelper;

public class ConfigActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        PreferenceManager.setDefaultValues(this, R.xml.config, true);
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        boolean isBlackTheme = sharedPreferences.getString(
                getString(R.string.config_base_color),
                getString(R.string.base_color_black)
        ).equals(getString(R.string.base_color_black));
        setTheme(isBlackTheme ? R.style.game_theme_black : R.style.game_theme_light);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.config_main);
        WindowInsetsHelper.applyWindowInsets(this, false, !isBlackTheme);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.config_container, new ConfigFragment())
                    .commit();
        }
    }

    public static class ConfigFragment extends PreferenceFragmentCompat
            implements Preference.OnPreferenceChangeListener {

        private ListPreference baseColor;
        private ListPreference themeColor;

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.config, rootKey);

            SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireContext());

            baseColor = findPreference(getString(R.string.config_base_color));
            if (baseColor != null) {
                baseColor.setOnPreferenceChangeListener(this);
                baseColor.setSummary(sharedPreferences.getString(getString(R.string.config_base_color), "-"));
            }

            themeColor = findPreference(getString(R.string.config_theme_color));
            if (themeColor != null) {
                themeColor.setOnPreferenceChangeListener(this);
                themeColor.setSummary(sharedPreferences.getString(getString(R.string.config_theme_color), "-"));
            }
        }

        @Override
        public boolean onPreferenceChange(@NonNull Preference pref, Object value) {
            if (pref == baseColor || pref == themeColor) {
                pref.setSummary((String) value);
            }
            return true;
        }
    }
}
