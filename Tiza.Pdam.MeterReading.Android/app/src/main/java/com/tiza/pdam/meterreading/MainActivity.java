package com.tiza.pdam.meterreading;

import com.actionbarsherlock.view.MenuItem;
import com.jeremyfeinstein.slidingmenu.lib.app.SlidingFragmentActivity;
import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.Data_Bacaan;
import com.tiza.pdam.meterreading.common.Layout_Helper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.Fragment;

public class MainActivity extends SlidingFragmentActivity {

	private Layout_Helper layout_Helper;
	public Fragment currentFragment;
	private CameraHelper cam;
	private SettingHelper settingHelper;
	private Data_Bacaan bc;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		setTheme(R.style.Theme_Sherlock_Light_DarkActionBar);
		super.onCreate(savedInstanceState);
		setContentView(R.layout.frame_main);
		
		layout_Helper = new Layout_Helper(this);
		cam = new CameraHelper(this);
		settingHelper = new SettingHelper(this);
		bc = new Data_Bacaan(this);
		layout_Helper.configureSlideMenu();
	}
	
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
		case android.R.id.home:
			getSlidingMenu().toggle();
			return true;
		}
		return super.onOptionsItemSelected(item);
	}
	
	//Kode 1 : Untuk Memanggil List Customer di Menu_Bacameter (Sudah dipindah onActivityResult di Menu Bacameter)
	//Kode 2 : Untuk Memanggil Menu_Meter dari Menu_Bacameter (Take Picture)
	//Kode 3 : Untuk Memanggil Menu_Rumah dari Menu_Meter (Take Picture)
	//Kode 4 : Untuk Memanggil Ulang Camera untuk Foto Meter
	//Kode 5 : Untuk Memanggil Ulang Camera untuk Foto Rumah
	//Kode 6 : Untuk Memanggil Pencarian dari menu progress (Sudah dipindah onActivityResult di Menu Progress)
	//Kode 7 : Menghandle hasil scan barcode (Sudah dipindah onActivityResult di Menu Bacameter)
	@Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data)
    {
		super.onActivityResult(requestCode, resultCode, data);
//		switch(requestCode){
//
//		case 2:
//			if (resultCode == RESULT_OK) {
//				if(settingHelper.isCompressFoto()){
//					String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn()+"-"+bc.getKode()+"-"+bc.getBlTh()+"-M.jpg";
//		        	cam.doCompressFoto(cFileAddress, 2, null);
//				}else{
//					Menu_Meter newFragment = new Menu_Meter();
//					layout_Helper.switchContentWithBackStack(newFragment, "Menu_Meter");
//				}
//			}
//			break;
//		case 3:
//			if (resultCode == RESULT_OK) {
//				if(settingHelper.isCompressFoto()){
//					String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn()+"-"+bc.getKode()+"-"+bc.getBlTh()+"-R.jpg";
//		        	cam.doCompressFoto(cFileAddress, 3, null);
//				}else{
//					Menu_Rumah newFragment = new Menu_Rumah();
//					layout_Helper.switchContentWithBackStack(newFragment, "Menu_Rumah");
//				}
//			}
//			break;
//		case 4:
//			if (resultCode == RESULT_OK) {
//				if(settingHelper.isCompressFoto()){
//					String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn()+"-"+bc.getKode()+"-"+bc.getBlTh()+"-M.jpg";
//		        	cam.doCompressFoto(cFileAddress, 4, currentFragment);
//				}else{
//					((Menu_Meter)currentFragment).showFotoUlang();
//				}
//			}
//			break;
//		case 5:
//			if (resultCode == RESULT_OK) {
//				if(settingHelper.isCompressFoto()){
//					String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn()+"-"+bc.getKode()+"-"+bc.getBlTh()+"-R.jpg";
//		        	cam.doCompressFoto(cFileAddress, 5, currentFragment);
//				}else{
//					((Menu_Rumah)currentFragment).showFotoUlang();
//				}
//			}
//			break;
//		}
    }
}
