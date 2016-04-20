package com.tiza.pdam.meterreading.network;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import com.tiza.pdam.meterreading.Menu_Bacameter;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.support.v4.app.Fragment;

public class NetworkHelper {

	private Context context;
	private ProgressDialog pd;
	private Fragment fragment;
	public String data;
	public int KritDownload;
	private SettingHelper settingHelper;
	private String IpAddr,Port,WebFolder;

	private boolean delBacaan;
	
	public NetworkHelper(Context context, Fragment fragment){
		this.context = context;
		this.fragment = fragment;
		this.settingHelper = new SettingHelper(context);
	}
	
	public void StartdownloadData(String address, int KritDownload, boolean delBacaan){
		this.KritDownload = KritDownload;
		this.delBacaan = delBacaan;
		showPilihDialog1("Pilih jalur komunikasi data?", "Internet", "Local", address);
	}
	
	private void showPilihDialog1(String Title, String Pilih1, String Pilih2, final String Address){
		AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage(Title)
	       .setPositiveButton(Pilih1, new DialogInterface.OnClickListener() {
	           public void onClick(DialogInterface dialog, int id) {
	        	   IpAddr = settingHelper.getIpPublic();
	        	   Port = settingHelper.getPortPublic();
				   WebFolder = settingHelper.getWebFolder();
	        	   StartSyncData(Address);
	           }
	       })
	       .setNegativeButton(Pilih2, new DialogInterface.OnClickListener() {
	           public void onClick(DialogInterface dialog, int id) {
	        	   IpAddr = settingHelper.getIpLocal();
	        	   Port = settingHelper.getPortLocal();
				   WebFolder = settingHelper.getWebFolder();
	        	   StartSyncData(Address);
	           }
	       });
        builder.create();
        builder.show();
	}
	
	private void StartSyncData(final String address){
		new AsyncTask<String, Integer, String[]>() {
	    	
			@Override
	        protected void onProgressUpdate(Integer... progress) {
					
	        }
			
	    	@Override
			protected void onPreExecute()
			{
	    		showProgress("Loading","Loading...!");
			}
	    	
	        @Override
	        protected String[] doInBackground(String... params) {
				return getValueByAddress(address);
	        }

	        @Override
	        protected void onPostExecute(String[] msg) {
	        	pd.dismiss();
	        	if(msg[0]=="1"){
	        		SqlliteHelper sqlHelper = new SqlliteHelper(context,fragment);
	        		SqlliteHelper_Setup sqlHelper_Setup = new SqlliteHelper_Setup(context,fragment);
	        		switch(KritDownload){
	        		case 1:
			        	sqlHelper.StartSimpanData(msg[1],delBacaan);
			        	break;
	        		case 2:
	        			sqlHelper_Setup.StartSimpanData(msg[1],2);
	        			break;
	        		case 3:
	        			sqlHelper_Setup.StartSimpanData(msg[1],3);
	        			break;
	        		case 4:
	        			((Menu_Bacameter)fragment).showHasilMeter(msg[1]);
	        			break;
	        		case 5:
	        			((Menu_Bacameter)fragment).showTambahPelanggan(msg[1]);
	        			break;
	        		}	
	        	}else{
	        		DialogHelper.ShowDialog("ERROR", msg[1], context);
	        	}
	        }
	    }.execute(null, null, null);
	}
	
	private void showProgress(String Title, String Message) {
		pd = new ProgressDialog(context);
		pd.setTitle(Title);
		pd.setMessage(Message);
		pd.setCancelable(false);
		pd.setIndeterminate(true);
		pd.show();
	}
	
	private String[] getValueByAddress(String address) {
		String[] val = new String[2];
		InputStream is = null;
		try {	        
			URL url = new URL("http://"+IpAddr+":"+Port+"/"+WebFolder+"/"+address);
	        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
	        conn.setReadTimeout(60 * 3 * 1000); //60 Detik
	        conn.setConnectTimeout(60 * 3 * 1000); //60 Detik
	        conn.setRequestMethod("GET");
	        conn.setDoInput(true);
	        conn.connect();
	        is = conn.getInputStream();
	        
	        BufferedReader inputReader = new BufferedReader(new InputStreamReader(is));
	        String inputString;
    	    StringBuffer stringBuffer = new StringBuffer();                
    	    while ((inputString = inputReader.readLine()) != null) {
    	        stringBuffer.append(inputString);
    	    } 
    	    if (is != null) 
	        {
    	    	is.close();
	        } 
    	    val[0] = "1";
    	    val[1] = stringBuffer.toString();
    	    return val;
	    }
		catch(Exception ex){
			val[0] = "0";
    	    val[1] = ex.toString();
			return val;
		}
	}
}
