package com.tiza.pdam.meterreading;

import java.io.File;
import com.tiza.pdam.meterreading.common.AccountHelper;
import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import com.tiza.pdam.meterreading.network.TransferLaporan;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

public class Menu_Laporan extends Fragment implements LocationListener {

	private TextView txtpelapor,txtFileFoto;
	private EditText edIdlgn,edKoord,edCatatan;
	private Spinner spinKrit;
	private ImageView imgLaporan;
	private ImageButton btnSimpan,btnFoto,btnKoord;
	private SettingHelper settingHelper;
	private Db_Helper db;
	private AccountHelper accHelper;
	private CameraHelper cam;
	private TransferLaporan transLap;
	
	protected LocationManager locationManager;
	protected LocationListener locationListener;
	
	@Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, 
        Bundle savedInstanceState) {
		View view = inflater.inflate(R.layout.layout_laporan, container, false);
		txtpelapor = (TextView)view.findViewById(R.id.txtpelapor);
		txtFileFoto = (TextView)view.findViewById(R.id.txtFileFoto);
		edIdlgn = (EditText)view.findViewById(R.id.edIdlgn);
		edKoord = (EditText)view.findViewById(R.id.edKoord);
		spinKrit = (Spinner)view.findViewById(R.id.spinKrit);
		edCatatan = (EditText)view.findViewById(R.id.edCatatan);
		imgLaporan = (ImageView)view.findViewById(R.id.imgLaporan);
		btnSimpan = (ImageButton)view.findViewById(R.id.btnSimpan);
		btnFoto = (ImageButton)view.findViewById(R.id.btnFoto);
		btnKoord = (ImageButton)view.findViewById(R.id.btnKoord);
		settingAction();
		
		settingHelper = new SettingHelper(getActivity());
		accHelper = new AccountHelper(getActivity());
		db = new Db_Helper(getActivity());
		cam = new CameraHelper(getActivity());
		transLap = new TransferLaporan(getActivity(),this);
		
		locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
		return view;
	}
	
	public void KosongLap(){
		txtFileFoto.setText(null);
		edIdlgn.setText(null);
		edCatatan.setText(null);
		imgLaporan.setImageBitmap(null);
	}
	
	@Override
    public void onStart() {
        super.onStart();
        startGetLocation();
        String KodePm = accHelper.getKodePmByAccount();
		try{
			db.open();
			Cursor pm = db.getSinglePm();
			if(pm.getCount()>0){
				pm.moveToFirst();
				txtpelapor.setText("Pelapor : " + KodePm + " - " + pm.getString(pm.getColumnIndex("NAMA")));
			}
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
		}finally{
			db.close();
		}
	}
	
	
	public void onActivityResult(int requestCode, int resultCode, Intent data)
    {
		super.onActivityResult(requestCode, resultCode, data);
		switch(requestCode){
		case 12:
			if(resultCode == Activity.RESULT_OK){
				String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/Laporan/" + txtFileFoto.getText().toString();
				if(settingHelper.isCompressFoto()){				
					File cekFile = new File(cFileAddress);
					if(cekFile.isFile()){
						cam.doCompressFoto(cFileAddress, 12, this);
					}
				}else{
					cam.showPictureLap(cFileAddress, imgLaporan);
				}
			}
			break;
		}
    }
	
	public void showFotoUlang(){
		String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/Laporan/" + txtFileFoto.getText().toString();
		cam.showPictureLap(cFileAddress, imgLaporan);
	}
	
	private void settingAction(){
		btnSimpan.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				
				if(txtFileFoto.length() > 0){
					String KodeFoto = spinKrit.getSelectedItem().toString().split("-")[0].trim();
					String KdLap = txtpelapor.getText().toString().split(":")[1];
					
					transLap.setKritLaporan(KodeFoto);
					transLap.setNoDS(edIdlgn.getText().toString());
					transLap.setKoordinat(edKoord.getText().toString());
					transLap.setCatatan(edCatatan.getText().toString());
					transLap.setKdPelapor(KdLap.split("-")[0].trim());
					transLap.setNmFoto(txtFileFoto.getText().toString());
					transLap.startUpload();
				}else{
					DialogHelper.ShowDialog("PESAN_SIMPAN", "Foto belum diambil!", getActivity());
				}
			}
			
		});
		
		btnFoto.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				String KodeFoto = spinKrit.getSelectedItem().toString().split("-")[0].trim();
				txtFileFoto.setText(edIdlgn.getText().toString()+"-"+KodeFoto+"-"+DialogHelper.getmmyyyNow()+".jpg");
				cam.TakePictureForLaporan(edIdlgn.getText().toString(), DialogHelper.getmmyyyNow(), KodeFoto, 12, Menu_Laporan.this);
			}
			
		});
		btnKoord.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				startGetLocation();
			}
		});
	}

	@Override
	public void onLocationChanged(Location latlong) {
		// TODO Auto-generated method stub
		edKoord.setText(Double.toString(latlong.getLatitude()) + "," + Double.toString(latlong.getLongitude()));
		locationManager.removeUpdates(Menu_Laporan.this);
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
		edKoord.setText(Double.toString(lat) + "," + Double.toString(lon));
	}
	
	private void startGetLocation(){
		//Toast.makeText(getActivity(), "Mulai Mencari Koordinat", Toast.LENGTH_SHORT).show();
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
        			locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, Menu_Laporan.this);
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
        			locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, Menu_Laporan.this);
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
        			locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, Menu_Laporan.this);
        		}else{
        			Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        			if(location != null){
        				setLastKnowKoordinat(location.getLatitude(), location.getLongitude());
        			}else{
        				DialogHelper.ShowDialog("ERROR_KOORDINAT", "Koordinat Belum Dipancing,  Tidak bisa menggunakan Mode FAST", getActivity());
        			}
        		}
        	}
        }
	}
	
	
}
