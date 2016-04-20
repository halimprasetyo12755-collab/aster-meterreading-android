package com.tiza.pdam.meterreading;

import com.actionbarsherlock.app.SherlockFragmentActivity;
import com.actionbarsherlock.view.ActionMode;
import com.actionbarsherlock.view.Menu;
import com.actionbarsherlock.view.MenuItem;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMap.OnInfoWindowClickListener;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.drawable.GradientDrawable;
import android.widget.Toast;

public class Map_Activity extends SherlockFragmentActivity implements android.location.LocationListener {
    
	protected LocationManager locationManager;
	protected LocationListener locationListener;
	private GoogleMap mMap;
	private String IdlgnTuju = "";
	private double LatTuju;
	private double LonTuju;
	
	private Db_Helper dbHelp;
	private Marker MyLocationMarker;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		setTheme(R.style.Theme_Sherlock_Light_DarkActionBar);
		super.onCreate(savedInstanceState);
		setTitle("Peta Baca Meter");
		
		GradientDrawable bg = (GradientDrawable)getResources().getDrawable(R.drawable.actionbar_gradient);
        getSupportActionBar().setBackgroundDrawable(bg);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
		setContentView(R.layout.layout_map_);
		setUpMapIfNeeded();
				
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		
		locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
		
		Intent intent = getIntent();
		if(intent.getStringExtra("IdlgnPeta")!=null){
			IdlgnTuju = intent.getStringExtra("IdlgnPeta");
		}
		
		dbHelp = new Db_Helper(this);
		dbHelp.open();
		Cursor c = dbHelp.getListCustForMap();
		dbHelp.close();
		
		if(c!=null){
			mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
			
			mMap.addMarker(new MarkerOptions().position(new LatLng(-0.4174531,116.9916071)).title("PDAM Tirta Mahakam").snippet("Koordinat Referensi")
					.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
			mMap.setOnInfoWindowClickListener(new OnInfoWindowClickListener(){

				public void onInfoWindowClick(Marker marker) {
					// TODO Auto-generated method stub
					String lat = Double.toString(marker.getPosition().latitude);
					String lon = Double.toString(marker.getPosition().longitude);
					
					AnActionModeForMap actionMode = new AnActionModeForMap();
					actionMode.set_lat(lat);
					actionMode.set_lon(lon);
					actionMode.set_title(marker.getTitle());
					
					startActionMode(actionMode);
				}
				
			});
			new GetAsyncAddMarker().execute(c);
		}
		
	}
	
	public boolean onCreateOptionsMenu(Menu menu) {

        menu.add("Location")
            .setIcon(android.R.drawable.ic_menu_mylocation)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);

        return true;
    }
	
	private void setUpMapIfNeeded() {
	    // Do a null check to confirm that we have not already instantiated the map.
	    if (mMap == null) {
	        mMap = ((SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.the_map)).getMap();
	        // Check if we were successful in obtaining the map.
	        if (mMap != null) {
	            // The Map is verified. It is now safe to manipulate the map.

	        }
	    }
	}
	
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
		case android.R.id.home:
			this.finish();
			return true;
		}
		
		if(item.getTitle().equals("Location")){
			if(MyLocationMarker != null){
				MyLocationMarker.remove();
			}
			MyLocationMarker = null;
			boolean isGPSEnabled = locationManager
                    .isProviderEnabled(LocationManager.GPS_PROVIDER);
 
            // getting network status
			boolean isNetworkEnabled = locationManager
                    .isProviderEnabled(LocationManager.NETWORK_PROVIDER);
			if (!isGPSEnabled && !isNetworkEnabled) {
				showSettingsAlert();
            } else {
            	if (isNetworkEnabled && !isGPSEnabled){

                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, this);
            	}
            	if (isGPSEnabled && isNetworkEnabled) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, this);
            	}
            	if (isGPSEnabled && !isNetworkEnabled) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, this);
            	}
            }
			return true;
		}
		return super.onOptionsItemSelected(item);
	}
	
	public void showSettingsAlert(){
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
      
        // Setting Dialog Title
        alertDialog.setTitle("GPS is settings");
  
        // Setting Dialog Message
        alertDialog.setMessage("GPS is not enabled. Do you want to go to settings menu?");
  
        // On pressing Settings button
        alertDialog.setPositiveButton("Settings", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog,int which) {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                startActivity(intent);
            }
        });
  
        // on pressing cancel button
        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
            dialog.cancel();
            }
        });
  
        // Showing Alert Message
        alertDialog.show();
    }
	
	private class GetAsyncAddMarker extends AsyncTask<Cursor, Void, String> {

		@Override
		protected void onPreExecute()
		{
			
		}
		
		@Override
		protected String doInBackground(Cursor... params) {			
			Cursor data = params[0];
			data.moveToFirst();
			String latlon;
			String idlgn;
			String nama;
			int nRead;
			int nTrans;
	        while (data.isAfterLast() == false) {  
	        	try{
	        		latlon = data.getString(data.getColumnIndexOrThrow("LATLON"));
		        	idlgn = data.getString(data.getColumnIndexOrThrow("IDLGN"));
		        	nama = data.getString(data.getColumnIndexOrThrow("NAMA"));
		        	nRead = data.getInt(data.getColumnIndexOrThrow("IS_READ"));
		        	nTrans = data.getInt(data.getColumnIndexOrThrow("IS_TRANSFER"));
		        	if(latlon.length()>0){
		        		String[] split = latlon.split(",");
		        		addMarker(Double.parseDouble(split[0]), Double.parseDouble(split[1]), idlgn, nama, nRead, nTrans);
		        	}
	        	}catch(Exception ex){
	        		
	        	}
	        	data.moveToNext();
	        }
	        data.close();
	        return "OK";
		}
		
		@Override
        protected void onPostExecute(String result) {
			runOnUiThread(new Runnable() {
                public void run() { 
					if(IdlgnTuju.length() > 0){
						if(LatTuju != 0 && LonTuju != 0){
							getLocationIdlgnTuju(LatTuju,LonTuju);
						}else{
							DialogHelper.ShowDialog("NO_KOORDINAT", IdlgnTuju + " Tidak punya koordinat.", Map_Activity.this);
						}
					}
                }
			});
		}		
	}
	
	private void addMarker(final double x, final double y, final String title, final String nama, int Read, int Trans){
		BitmapDescriptor colorMarker = null;
		if(Read==0 && Trans==0) colorMarker = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED);
		if(Read==1 && Trans==0) colorMarker = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE);
		if(Read==1 && Trans==1) colorMarker = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN);
		if(Read==0 && Trans==1) colorMarker = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET);
		final BitmapDescriptor colorFinal = colorMarker;
		runOnUiThread(new Runnable() {
            public void run() { 
            	if(title.equals(IdlgnTuju)){
            		mMap.addMarker(new MarkerOptions().position(new LatLng(x, y)).title(title).snippet(nama)
            			.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));
            		LatTuju = x;
            		LonTuju = y;
            	}else{
            		mMap.addMarker(new MarkerOptions().position(new LatLng(x, y)).title(title).snippet(nama)
            			.icon(colorFinal));
            	}
            }
		});
	}
	
	private final class AnActionModeForMap implements ActionMode.Callback {
		
		private String lat;
		public void set_lat(String lat){
			this.lat = lat;
		}
		private String lon;
		public void set_lon(String lon){
			this.lon = lon;
		}
		
		private String title;
		public void set_title(String title){
			this.title = title;
		}
		public boolean onCreateActionMode(ActionMode mode,
				Menu menu) {
			menu.add("Map")
	        	.setIcon(android.R.drawable.ic_menu_mapmode)
	            .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
			menu.add("Preview")
				.setIcon(android.R.drawable.ic_menu_edit)
	        	.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
			menu.add("Info")
				.setIcon(android.R.drawable.ic_menu_gallery)
	        	.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
			return true;
		}

		public boolean onPrepareActionMode(ActionMode mode,
				Menu menu) {
			// TODO Auto-generated method stub
			return false;
		}

		public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
			if(item.getTitle().equals("Map")){
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="+lat+", "+lon));
				startActivity(intent);
			}
			if(item.getTitle().equals("Preview")){
				Toast.makeText(Map_Activity.this, "Preview", Toast.LENGTH_LONG).show();
			}
			if(item.getTitle().equals("Info")){
				DialogHelper.showPilihFotoMap(Map_Activity.this, title);
			}
			mode.finish();
			return false;
		}

		public void onDestroyActionMode(ActionMode mode) {
			// TODO Auto-generated method stub
			
		}
    }
	
	@Override
    public void onPause() {
        super.onPause();
    }
	
	@Override
    public void onStart() {
        super.onStart();
    }
	
	@Override
    public void onResume() {
        super.onResume();
    }
		
	public void getLocation(double lat, double lon) {
        //Location currentLocation = mLocationClient.getLastLocation();
        //Toast.makeText(this, LocationUtils.getLatLng(this, currentLocation), Toast.LENGTH_SHORT).show();
        //mLatLng.setText(LocationUtils.getLatLng(this, currentLocation));
        
		if(MyLocationMarker == null){
			MyLocationMarker = mMap.addMarker(new MarkerOptions().position(new LatLng(lat, lon)).title("My Location").snippet("Koordinat Referensi")
				.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
		}
        LatLng latLng = new LatLng(lat, lon);
        CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(latLng, 15);
        mMap.animateCamera(cameraUpdate);
    }
	
	public void getLocationIdlgnTuju(double lat, double lon) {
        //Location currentLocation = mLocationClient.getLastLocation();
        //Toast.makeText(this, LocationUtils.getLatLng(this, currentLocation), Toast.LENGTH_SHORT).show();
        //mLatLng.setText(LocationUtils.getLatLng(this, currentLocation));
        
        LatLng latLng = new LatLng(lat, lon);
        CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(latLng, 15);
        mMap.animateCamera(cameraUpdate);
    }

	public void onLocationChanged(Location latlong) {
		// TODO Auto-generated method stub
		getLocation(latlong.getLatitude(), latlong.getLongitude());
	}

	public void onProviderDisabled(String arg0) {
		// TODO Auto-generated method stub
		
	}

	public void onProviderEnabled(String arg0) {
		// TODO Auto-generated method stub
		Toast.makeText(this, "Mulai Mencari Lokasi", Toast.LENGTH_SHORT).show();
	}

	public void onStatusChanged(String arg0, int arg1, Bundle arg2) {
		// TODO Auto-generated method stub
		
	}

}
