package com.tiza.pdam.meterreading;

import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.preference.PreferenceManager;
import com.actionbarsherlock.app.SherlockPreferenceActivity;
import com.tiza.pdam.meterreading.common.AccountHelper;

public class Setting_Activity extends SherlockPreferenceActivity implements OnSharedPreferenceChangeListener {

	private AccountHelper account;
	@SuppressWarnings("deprecation")
	@Override
    public void onCreate(Bundle savedInstanceState) {
		setTheme(R.style.Theme_Sherlock_Light_DarkActionBar);
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preferences);
        PreferenceManager.setDefaultValues(this, R.xml.preferences, false);
        //setDefaultSetting();
        
        GradientDrawable bg = (GradientDrawable) getResources().getDrawable(R.drawable.actionbar_gradient);
        getSupportActionBar().setBackgroundDrawable(bg);
        
        account = new AccountHelper(this);
        this.setTitle("Konfigurasi");
    }
	
//	private void setDefaultSetting(){
//		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
//		prefs.edit().putBoolean("pref_key_compress", prefs.getBoolean("pref_key_compress", true)).commit();
//	}
	
	@Override
	public void onStart(){
		super.onStart();
	}
	
	public void onSharedPreferenceChanged(SharedPreferences sharedPreferences,
        String key) {
		if(key.equals("pref_key_interval")){
			account.setPeriodicSync(Integer.parseInt(sharedPreferences.getString(key, "5")));
		}
    }
	
	@SuppressWarnings("deprecation")
	@Override
	protected void onResume() {
	    super.onResume();
	    getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
	}

	@SuppressWarnings("deprecation")
	@Override
	protected void onPause() {
	    super.onPause();
	    getPreferenceScreen().getSharedPreferences()
	            .unregisterOnSharedPreferenceChangeListener(this);
	}
}
