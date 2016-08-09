package com.tiza.pdam.meterreading;

import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.Data_Bacaan;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.Layout_Helper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.location.GpsSatellite;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

public class Menu_Rumah extends Fragment implements LocationListener {

	private ImageView imgRmh;
	private ImageButton btnPrevRumah,bntNextRumah;
	private EditText edtKoordinat;
	private TextView txtLog;
	private Layout_Helper layout_Helper;
	private Data_Bacaan bc;
	private Button btnFotoRumahUlang,btnKoord;
	private CameraHelper cam;
	private SettingHelper settingHelper;	
	protected LocationManager locationManager;
	protected LocationListener locationListener;
	private TextView txtSatellite;
	
	@Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, 
        Bundle savedInstanceState) {
		View view = inflater.inflate(R.layout.layout_rumah, container, false);	
		getActivity().setTitle("Input Data Rumah");
		imgRmh = (ImageView)view.findViewById(R.id.imgRumah);
		edtKoordinat = (EditText)view.findViewById(R.id.edtKoordinat);
		bntNextRumah = (ImageButton)view.findViewById(R.id.bntNextRumah);
		btnFotoRumahUlang = (Button)view.findViewById(R.id.btnFotoRumahUlang);
		btnKoord = (Button)view.findViewById(R.id.btnKoord);
		txtLog = (TextView)view.findViewById(R.id.txtLog);
		settingHelper = new SettingHelper(getActivity());
		if (settingHelper.getKoordinatePerlu())
		{
			btnKoord.setOnClickListener(new OnClickListener(){

				@Override
				public void onClick(View arg0) {
					startGetLocation();
				}

			});
		}
		txtSatellite = (TextView)view.findViewById(R.id.txtSatellite);
		
		btnFotoRumahUlang.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View arg0) {
				//setCurrentFragment();
				//cam.TakePicture(bc.getIdlgn(), "A051", "R", bc.getKode(), bc.getBlTh(), 5);
				cam.TakePictureViaFragment(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh(), 7, Menu_Rumah.this);
			}
			
		});
		
		layout_Helper = new Layout_Helper(getActivity());
		bntNextRumah.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View arg0) {
				if (settingHelper.getKoordinatePerlu()) {
					if (edtKoordinat.getText().length() > 0) {
						if (!settingHelper.getIsRumahOptional()) {
							if (!cam.isImageExist(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh())) {
								DialogHelper.ShowDialog("ERROR_FOTO", "Foto Rumah Belum Diambil!", getActivity());
							} else {
								switchToSummary();
							}
						} else {
							switchToSummary();
						}
					} else {
						DialogHelper.ShowDialog("ERROR_KOORDINAT", "Koordinat Belum Didapat!", getActivity());
					}
				}
				else
				{
					if (!settingHelper.getIsRumahOptional()) {
						if (!cam.isImageExist(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh())) {
							DialogHelper.ShowDialog("ERROR_FOTO", "Foto Rumah Belum Diambil!", getActivity());
						} else {
							switchToSummary();
						}
					} else {
						switchToSummary();
					}
				}
			}
			
		});
		
		btnPrevRumah = (ImageButton)view.findViewById(R.id.btnPrevRumah);
		btnPrevRumah.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View arg0) {;
				getActivity().onBackPressed(); 
			}
			
		});
		if (settingHelper.getKoordinatePerlu())
		{
			locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
		}
		return view;
	}
	
	private void switchToSummary(){
		bc.setKoordinat(edtKoordinat.getText().toString());
		Menu_Summary newFragment = new Menu_Summary();
		layout_Helper.switchContentWithBackStack(newFragment, "Menu_Summary");
	}

	private int getNumberOfSatellites(){
		int satellites = 0;
		int satellitesInFix = 0;
		int timetofix = locationManager.getGpsStatus(null).getTimeToFirstFix();
		for (GpsSatellite sat : locationManager.getGpsStatus(null).getSatellites()) {
			if(sat.usedInFix()) {
				satellitesInFix++;
			}
			satellites++;
		}
		return satellites;
	}

	private void startGetLocation(){
		//Toast.makeText(getActivity(), "Mulai Mencari Koordinat", Toast.LENGTH_SHORT).show();

		txtLog.setText("Mulai Mencari Koordinat...!");
		boolean isGPSEnabled = locationManager
                .isProviderEnabled(LocationManager.GPS_PROVIDER);

        // getting network status
		boolean isNetworkEnabled = locationManager
                .isProviderEnabled(LocationManager.NETWORK_PROVIDER);
		if (!isGPSEnabled && !isNetworkEnabled) {
			DialogHelper.showSettingsAlert(getActivity());
        } else {
        	if (isNetworkEnabled && !isGPSEnabled){
        		
        		if(settingHelper.getConfKoordinat() == 1){
        			locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, Menu_Rumah.this);
        		}else{
        			Location location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        			if(location != null){
        				setLastKnowKoordinat(location.getLatitude(), location.getLongitude());
        			}else{
        				DialogHelper.ShowDialog("ERROR_KOORDINAT", "Koordinat Belum Dipancing,  Tidak bisa menggunakan Mode FAST", getActivity());
        			}
        		}
        	}
        	if (isGPSEnabled && isNetworkEnabled) {
        		if(settingHelper.getConfKoordinat() == 1){
        			locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, Menu_Rumah.this);
        		}else{
        			Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        			if(location != null){
        				setLastKnowKoordinat(location.getLatitude(), location.getLongitude());
        			}else{
        				DialogHelper.ShowDialog("ERROR_KOORDINAT", "Koordinat Belum Dipancing,  Tidak bisa menggunakan Mode FAST", getActivity());
        			}
        		}
                
        	}
        	if (isGPSEnabled && !isNetworkEnabled) {
        		if(settingHelper.getConfKoordinat() == 1){
        			locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, Menu_Rumah.this);
        		}else{
        			Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        			if(location != null){
        				setLastKnowKoordinat(location.getLatitude(), location.getLongitude());
        			}else{
        				DialogHelper.ShowDialog("ERROR_KOORDINAT", "Koordinat Belum Dipancing,  Tidak bisa menggunakan Mode FAST", getActivity());
        			}
        		}
        	}
			txtSatellite.setText("Jumlah Satelit : " + ((Integer) getNumberOfSatellites()).toString());

		}
	}
	
//	private void setCurrentFragment(){
//		((MainActivity)getActivity()).currentFragment = this;
//	}
//	
	public void showFotoUlang(){
		cam.showPicture(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh(), imgRmh);
	}
	
	@Override
    public void onStart() {
        super.onStart();
    	bc = new Data_Bacaan(getActivity());
    	cam = new CameraHelper(getActivity());
		if (settingHelper.getKoordinatePerlu())
		{
			if(bc.getKoordinat().length()>0){
				edtKoordinat.setText(bc.getKoordinat());
			}else{
				startGetLocation();
			}

		}
    	cam.showPicture(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh(), imgRmh);
	}

	@Override
	public void onLocationChanged(Location latlong) {
		// TODO Auto-generated method stub
		edtKoordinat.setText(Double.toString(latlong.getLatitude()) + "," + Double.toString(latlong.getLongitude()));
		locationManager.removeUpdates(Menu_Rumah.this);
		txtLog.setText("");
	}

	@Override
	public void onProviderDisabled(String arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onProviderEnabled(String arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onStatusChanged(String arg0, int arg1, Bundle arg2) {
		// TODO Auto-generated method stub
		
	}
	
	private void setLastKnowKoordinat(double lat, double lon){
		edtKoordinat.setText(Double.toString(lat) + "," + Double.toString(lon));
		txtLog.setText("");
	}
	
	public void onActivityResult(int requestCode, int resultCode, Intent data)
    {
		super.onActivityResult(requestCode, resultCode, data);
		switch(requestCode){
		case 7:
			if(resultCode == Activity.RESULT_OK){
				if(settingHelper.isCompressFoto()){
					String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn()+"-"+bc.getKode()+"-"+bc.getBlTh()+"-R.jpg";
		        	cam.doCompressFoto(cFileAddress, 7, this);
				}else{
					showFotoUlang();
				}
			}
			break;
		}
    }
	
}
