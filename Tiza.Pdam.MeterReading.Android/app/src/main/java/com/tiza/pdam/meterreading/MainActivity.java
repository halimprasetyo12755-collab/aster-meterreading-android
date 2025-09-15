package com.tiza.pdam.meterreading;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.MenuItem;
// import com.jeremyfeinstein.slidingmenu.lib.app.SlidingFragmentActivity;
import com.tiza.pdam.meterreading.common.AccountHelper;
import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.Data_Bacaan;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.Layout_Helper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import com.tiza.pdam.meterreading.network.NetworkHelper;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager.NameNotFoundException;

import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;

public class MainActivity extends AppCompatActivity {

    private Layout_Helper layout_Helper;
    public Fragment currentFragment;
    private CameraHelper cam;
    private SettingHelper settingHelper;
    private Data_Bacaan bc;
    private Db_Helper db;
    private TextView txtBlmBaca, txtSdhBaca, txtSdhTrans, txtTotal;
    public static String AppVersion;

    private SlidingMenu menu;

    public SlidingMenu getSlidingMenu() {
        return menu;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.AppTheme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.frame_main);

        // Initialize SlidingMenu
        menu = new SlidingMenu(this);
        menu.setMode(SlidingMenu.LEFT);
        menu.setTouchModeAbove(SlidingMenu.TOUCHMODE_FULLSCREEN);
        menu.setShadowWidthRes(R.dimen.shadow_width);
        menu.setShadowDrawable(R.drawable.shadow);
        menu.setBehindOffsetRes(R.dimen.slidingmenu_offset);
        menu.setFadeDegree(0.35f);
        menu.attachToActivity(this, SlidingMenu.SLIDING_CONTENT);
        menu.setMenu(R.layout.frame_menu);

        // Set up the initial fragments
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.FrameUtama, new Main_Fragment())
                .commit();

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.FrameMenu, new Menu_Fragment())
                .commit();

        layout_Helper = new Layout_Helper(this, menu);
        cam = new CameraHelper(this);
        settingHelper = new SettingHelper(this);
        bc = new Data_Bacaan(this);
        // layout_Helper.configureSlideMenu(); // This is now handled manually
        PackageInfo pInfo = null;
        try {
            pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        } catch (NameNotFoundException e) {
            e.printStackTrace();
        }
        String version = pInfo.versionName;

        AppVersion = version;

    }

//	public View findViewById(LayoutInflater inflater, ViewGroup container,
//							 Bundle savedInstanceState) {
//		View view = inflater.inflate(R.layout.layout_main, container, false);
//		db = new Db_Helper(this);
//
//		configureControl(view);
//		return view;
//	}
//
//	private void configureControl(View view){
//		txtBlmBaca = (TextView) view.findViewById(R.id.htxtBlmBaca);
//		txtSdhBaca = (TextView) view.findViewById(R.id.htxtSdhBaca);
//		txtSdhTrans = (TextView) view.findViewById(R.id.htxtSdhTrans);
//		txtTotal = (TextView) view.findViewById(R.id.htxtTotal);
//
//
//	}
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                menu.toggle(); // Use the manually controlled SlidingMenu instance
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
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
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

//	private void setStatistik(int St){
//		int Blm =0,Baca = 0,Trans = 0,Tot = 0;
//		try{
//			db.open();
//
//
//
//				Blm = db.getJmlCust("WHERE IS_READ=0 AND ST=" + String.valueOf(St));
//				Baca = db.getJmlCust("WHERE IS_READ=1 AND IS_TRANSFER=0 AND ST=" + String.valueOf(St));
//				Trans = db.getJmlCust("WHERE IS_READ=1 AND IS_TRANSFER=1 AND ST=" + String.valueOf(St));
//				Tot = db.getJmlCust("WHERE ST=" + String.valueOf(St));
//
//
//			txtBlmBaca.setText(String.valueOf(Blm));
//			txtSdhBaca.setText(String.valueOf(Baca));
//			txtSdhTrans.setText(String.valueOf(Trans));
//			txtTotal.setText(String.valueOf(Tot));
//		}finally{
//			db.close();
//		}
//	}
}
