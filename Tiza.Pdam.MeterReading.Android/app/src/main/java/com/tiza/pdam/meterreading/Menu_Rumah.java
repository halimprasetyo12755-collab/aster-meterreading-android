package com.tiza.pdam.meterreading;

import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.Data_Bacaan;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.Layout_Helper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.os.Environment;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

public class Menu_Rumah extends Fragment {

    private ImageView imgRmh;
    private ImageButton btnPrevRumah, bntNextRumah;
    private EditText edtKoordinat;
    private TextView txtLog;
    private Layout_Helper layout_Helper;
    private Data_Bacaan bc;
    private Button btnFotoRumahUlang, btnKoord;
    private CameraHelper cam;
    private SettingHelper settingHelper;
    // protected LocationManager locationManager;
    // protected LocationListener locationListener;
    // private TextView txtSatellite; // Removed

    // Fused Location Provider
    private FusedLocationProviderClient fusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_rumah, container, false);
        getActivity().setTitle("Input Data Rumah");
        imgRmh = (ImageView) view.findViewById(R.id.imgRumah);
        edtKoordinat = (EditText) view.findViewById(R.id.edtKoordinat);
        bntNextRumah = (ImageButton) view.findViewById(R.id.bntNextRumah);
        btnFotoRumahUlang = (Button) view.findViewById(R.id.btnFotoRumahUlang);
        btnKoord = (Button) view.findViewById(R.id.btnKoord);
        txtLog = (TextView) view.findViewById(R.id.txtLog);
        settingHelper = new SettingHelper(getActivity());
        if (settingHelper.getKoordinatePerlu()) {
            btnKoord.setOnClickListener(new OnClickListener() {

                @Override
                public void onClick(View arg0) {
                    startGetLocation();
                }

            });
        }
        // txtSatellite = (TextView)view.findViewById(R.id.txtSatellite); // Removed

        btnFotoRumahUlang.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                //setCurrentFragment();
                //cam.TakePicture(bc.getIdlgn(), "A051", "R", bc.getKode(), bc.getBlTh(), 5);
                cam.TakePictureViaFragment(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh(), 7, Menu_Rumah.this);
            }

        });

        bc = new Data_Bacaan(getActivity());
        MainActivity mainActivity = (MainActivity) getActivity();
        SlidingMenu slidingMenu = mainActivity.getSlidingMenu();
        layout_Helper = new Layout_Helper(getActivity(), slidingMenu);
        bntNextRumah.setOnClickListener(new OnClickListener() {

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
                } else {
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

        btnPrevRumah = (ImageButton) view.findViewById(R.id.btnPrevRumah);
        btnPrevRumah.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {;
                getActivity().onBackPressed();
            }

        });
        // if (settingHelper.getKoordinatePerlu())
        // {
        // 	locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
        // }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());
        createLocationRequest();
        createLocationCallback();
        return view;
    }

    private void switchToSummary() {
        bc.setKoordinat(edtKoordinat.getText().toString());
        Menu_Summary newFragment = new Menu_Summary();
        layout_Helper.switchContentWithBackStack(newFragment, "Menu_Summary");
    }

    // private int getNumberOfSatellites(){
    // 	int satellites = 0;
    // 	int satellitesInFix = 0;
    // 	int timetofix = locationManager.getGpsStatus(null).getTimeToFirstFix();
    // 	for (GpsSatellite sat : locationManager.getGpsStatus(null).getSatellites()) {
    // 		if(sat.usedInFix()) {
    // 			satellitesInFix++;
    // 		}
    // 		satellites++;
    // 	}
    // 	return satellites;
    // }
    private void startGetLocation() {
        //Toast.makeText(getActivity(), "Mulai Mencari Koordinat", Toast.LENGTH_SHORT).show();

        txtLog.setText("Mulai Mencari Koordinat...!");

        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        } else {
            // Request permission
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

//	private void setCurrentFragment(){
//		((MainActivity)getActivity()).currentFragment = this;
//	}
//	
    public void showFotoUlang() {
        cam.showPicture(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh(), imgRmh);
    }

    @Override
    public void onStart() {
        super.onStart();
        bc = new Data_Bacaan(getActivity());
        cam = new CameraHelper(getActivity());
        if (settingHelper.getKoordinatePerlu()) {
            if (bc.getKoordinat().length() > 0) {
                edtKoordinat.setText(bc.getKoordinat());
            } else {
                startGetLocation();
            }

        }
        cam.showPicture(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh(), imgRmh);
    }

//    @Override
//    public void onLocationResult(@NonNull LocationResult locationResult) {
//        if (locationResult == null) {
//            return;
//        }
//        for (Location location : locationResult.getLocations()) {
//            setLastKnowKoordinat(location.getLatitude(), location.getLongitude());
//        }
//    }

    // @Override
    // public void onLocationChanged(Location latlong) {
    // 	// TODO Auto-generated method stub
    // 	edtKoordinat.setText(Double.toString(latlong.getLatitude()) + "," + Double.toString(latlong.getLongitude()));
    // 	// locationManager.removeUpdates(Menu_Rumah.this);
    // 	fusedLocationClient.removeLocationUpdates(locationCallback);
    // 	txtLog.setText("");
    // }
    // @Override
    // public void onProviderDisabled(String arg0) {
    // 	// TODO Auto-generated method stub
    // 	
    // }
    // @Override
    // public void onProviderEnabled(String arg0) {
    // 	// TODO Auto-generated method stub
    // 	
    // }
    // @Override
    // public void onStatusChanged(String arg0, int arg1, Bundle arg2) {
    // 	// TODO Auto-generated method stub
    // 	
    // }
    private void setLastKnowKoordinat(double lat, double lon) {
        edtKoordinat.setText(Double.toString(lat) + "," + Double.toString(lon));
        txtLog.setText("");
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case 7:
                if (resultCode == Activity.RESULT_OK) {
                    if (settingHelper.isCompressFoto()) {
                        String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn() + "-" + bc.getKode() + "-" + bc.getBlTh() + "-R.jpg";
                        cam.doCompressFoto(cFileAddress, 7, this);
                    } else {
                        showFotoUlang();
                    }
                }
                break;
        }
    }

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, request location updates
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
                }
            } else {
                // Permission denied, handle accordingly (e.g., show a message)
                DialogHelper.ShowDialog("Location", "Location permission denied", getActivity());
            }
        }
    }

    private void createLocationRequest() {
        locationRequest = LocationRequest.create();
        locationRequest.setInterval(10000); // 10 seconds
        locationRequest.setFastestInterval(5000); // 5 seconds
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
    }

    private void createLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    setLastKnowKoordinat(location.getLatitude(), location.getLongitude());
                }
            }
        };
    }
}
