package com.tiza.pdam.meterreading;

import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.core.content.ContextCompat;
import com.tiza.pdam.meterreading.common.AccountHelper;

public class Setting_Activity extends AppCompatActivity {

    private AccountHelper account;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.AppTheme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.settings_container, new SettingsFragment())
                    .commit();
        }

        if (getSupportActionBar() != null) {
            GradientDrawable bg = (GradientDrawable) ContextCompat.getDrawable(this, R.drawable.actionbar_gradient);
            getSupportActionBar().setBackgroundDrawable(bg);
        }

        account = new AccountHelper(this);
        this.setTitle("Konfigurasi");
    }

    // The onStart, onResume, onPause, and onSharedPreferenceChanged methods will be moved to SettingsFragment
    // or removed if no longer needed.
    public static class SettingsFragment extends PreferenceFragmentCompat implements OnSharedPreferenceChangeListener {

        private AccountHelper account;

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferences, rootKey);
            // Removed deprecated PreferenceManager.setDefaultValues as setPreferencesFromResource handles defaults from XML
            // PreferenceManager.setDefaultValues(requireContext(), R.xml.preferences, false);

            account = new AccountHelper(requireContext());
        }

        @Override
        public void onResume() {
            super.onResume();
            getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
        }

        @Override
        public void onPause() {
            super.onPause();
            getPreferenceScreen().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
        }

        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
            if (key.equals("pref_key_interval")) {
                account.setPeriodicSync(Integer.parseInt(sharedPreferences.getString(key, "5")));
            }
        }
    }
}
