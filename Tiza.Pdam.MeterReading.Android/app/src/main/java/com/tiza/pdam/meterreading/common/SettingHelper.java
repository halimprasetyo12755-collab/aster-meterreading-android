package com.tiza.pdam.meterreading.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class SettingHelper {

	private SharedPreferences sharedPref;

	public int getUrutanBaca() {
		return Integer.parseInt(sharedPref.getString("pref_key_urut_baca", "1"));
	}

	public boolean getKoordinatePerlu(){
		return sharedPref.getBoolean("pref_key_activate_gps", true);
	}

	public boolean getisPrintOtomatis() {
		return sharedPref.getBoolean("pref_key_print_otomatis", true);
	}
	
	public boolean getisSyncOtomatis() {
		return sharedPref.getBoolean("pref_key_sync_otomatis", false);
	}
	
	public String getUsernameFTP() {
		return sharedPref.getString("pref_key_username_ftp", "");
	}

	public String getPasswordFTP() {
		return sharedPref.getString("pref_key_password_ftp", "");
	}
	
	public String getPortLocalFTP() {
		return sharedPref.getString("pref_key_port_ip_local_ftp", "");
	}

	public String getIpLocalFTP() {
		return sharedPref.getString("pref_key_ip_local_ftp", "");
	}

	public String getPortPublicFTP() {
		return sharedPref.getString("pref_key_port_ip_internet_ftp", "");
	}

	public String getIpPublicFTP() {
		return sharedPref.getString("pref_key_ip_internet_ftp", "");
	}
	
	public boolean getIsUseFTP() {
		return sharedPref.getBoolean("pref_key_use_ftp", false);
	}
	
	public String getKualitasFoto() {
		return sharedPref.getString("pref_key_quality_foto", "");
	}
	
	public String getNamaPrinter() {
		return sharedPref.getString("pref_key_printer", "");
	}
	
	public String getPortLocal() {
		return sharedPref.getString("pref_key_port_ip_local", "");
	}

	public String getIpLocal() {
		return sharedPref.getString("pref_key_ip_local", "");
	}

	public String getWebFolder() { return sharedPref.getString("pref_key_web_folder",""); }

	public String getPortPublic() {
		return sharedPref.getString("pref_key_port_ip_internet", "");
	}

	public String getIpPublic() {
		return sharedPref.getString("pref_key_ip_internet", "");
	}
	
	public String getTinggiFoto() {
		return sharedPref.getString("pref_key_tinggi_foto", "");
	}

	public String getPanjangFoto() {
		return sharedPref.getString("pref_key_panjang_foto", "");
	}
	
	public boolean isCompressFoto() {
		return sharedPref.getBoolean("pref_key_compress", false);
	}
	
	public boolean getIsRumahOptional() {
		return sharedPref.getBoolean("pref_key_foto_rumah", false);
	}

	public Integer getDigitPelanggan() {
		return Integer.parseInt(sharedPref.getString("pref_digit_pelanggan", "8"));
	}
	
	public int getConfKoordinat() {
		return Integer.parseInt(sharedPref.getString("pref_key_koordinat", "1"));
	}
	
	public String getLokasiFoto() {
		return sharedPref.getString("pref_key_lokasi_foto", "");
	}

	public SettingHelper(Context context){
		sharedPref = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
	}
}
