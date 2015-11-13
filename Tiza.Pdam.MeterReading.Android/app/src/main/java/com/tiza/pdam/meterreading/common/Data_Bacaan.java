package com.tiza.pdam.meterreading.common;

import android.content.Context;
import android.content.SharedPreferences;

public class Data_Bacaan {

	private SharedPreferences sharedPref;
	
	public String getPm() {
		return sharedPref.getString("pm", "");
	}

	public void setPm(String pm) {
		SharedPreferences.Editor editor = sharedPref.edit();
		editor.putString("pm", pm);
		editor.commit();
	}

	public String getBlTh() {
		return sharedPref.getString("blth", "");
	}

	public void setBlTh(String blTh) {
		SharedPreferences.Editor editor = sharedPref.edit();
		editor.putString("blth", blTh);
		editor.commit();
	}

	public String getKode() {
		return sharedPref.getString("kode", "");
	}

	public void setKode(String kode) {
		SharedPreferences.Editor editor = sharedPref.edit();
		editor.putString("kode", kode);
		editor.commit();
	}

	public String getIdlgn() {
		return sharedPref.getString("idlgn", "");
	}
	
	public Data_Bacaan(Context context){
		sharedPref = context.getSharedPreferences("DataToPass", Context.MODE_PRIVATE);
	}
	
	public void setIdlgn(String idlgn) {
		SharedPreferences.Editor editor = sharedPref.edit();
		editor.putString("idlgn", idlgn);
		editor.commit();
	}
	
	public String getStand() {
		return sharedPref.getString("stand", "");
	}
	
	public void setStand(String stand) {
		SharedPreferences.Editor editor = sharedPref.edit();
		editor.putString("stand", stand);
		editor.commit();
	}
	
	public String getKoordinat() {
		return sharedPref.getString("koordinat", "");
	}
	
	public void setKoordinat(String koordinat) {
		SharedPreferences.Editor editor = sharedPref.edit();
		editor.putString("koordinat", koordinat);
		editor.commit();
	}
	
	public void EmptyData(){
		SharedPreferences.Editor editor = sharedPref.edit();
		editor.putString("idlgn", "");
		editor.putString("stand", "");
		editor.putString("koordinat", "");
		editor.putString("kode", "");
		editor.putString("blth", "");
		editor.putString("pm", "");	
		editor.commit();
	}
}
