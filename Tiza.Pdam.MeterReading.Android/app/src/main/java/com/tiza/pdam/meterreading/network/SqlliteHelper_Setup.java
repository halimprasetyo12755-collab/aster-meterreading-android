package com.tiza.pdam.meterreading.network;

import org.json.JSONArray;
import org.json.JSONObject;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.support.v4.app.Fragment;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;

public class SqlliteHelper_Setup {

	private Context context;
	private ProgressDialog pd;
	public Fragment fragment;
	private Db_Helper db;
	public String data;
	private int count;
	private int Jns;
	
	public SqlliteHelper_Setup(Context context, Fragment fragment){
		this.context = context;
		this.fragment = fragment;
		this.db = new Db_Helper(context);
		this.count = 0;
	}
	
	public void StartSimpanData(String JSONData,int Jns){
		this.Jns = Jns;
		StartSyncDataPelanggan(JSONData);
	}
	
	private void StartSyncDataPelanggan(final String JSONData){
		new AsyncTask<String, Integer, String[]>() {
	    	
			@Override
	        protected void onProgressUpdate(Integer... progress) {
				pd.setProgress((int) (progress[0]));	
	        }
			
	    	@Override
			protected void onPreExecute()
			{
	    		showProgress("Loading","Loading...!");
			}
	    	
	        @Override
	        protected String[] doInBackground(String... params) {
	        	String[] val = new String[2];
	        	try {
	        		String PesanSimpan = "";
	        		switch(Jns){
	        		case 2:
	        			PesanSimpan = SimpanTarif(JSONData);
	        			break;
	        		case 3:
	        			PesanSimpan = SimpanCatatan(JSONData);
	        			break;
	        		}
					val[0] = "1";
					val[1] = PesanSimpan;
				} catch (Exception e) {
					val[0] = "0";
					val[1] = e.toString();
				}
	        	return val;
	        }

	        @Override
	        protected void onPostExecute(String[] msg) {
	        	pd.dismiss();
	        	DialogHelper.ShowDialog("Pesan", msg[1], context);
	        }
	    }.execute(null, null, null);
	}
	
	private String SimpanTarif(String JSONData){
		String Pesan = "";
		try {
			db.open();
			db.emptyTarif();
			JSONArray json_array = new JSONArray(JSONData);
			if(json_array.length() > 0){
				for (int i = 0; i< json_array.length(); i++)
				{
					JSONObject c = json_array.getJSONObject(i);
					String KODE = c.getString("kode");
					String NAMA = c.getString("ket");
					int BB1 = c.getInt("bb1");
					int BA1 = c.getInt("ba1");
					int TRP1 = c.getInt("trp1");
					int BB2 = c.getInt("bb2");
					int BA2 = c.getInt("ba2");
					int TRP2 = c.getInt("trp2");
					int BB3 = c.getInt("bb3");
					int BA3 = c.getInt("ba3");
					int TRP3 = c.getInt("trp3");
					int BB4 = c.getInt("bb4");
					int BA4 = c.getInt("ba4");
					int TRP4 = c.getInt("trp4");
					int BTETAP = c.getInt("btetap");
					int BLAIN = c.getInt("blain");
					db.insertTarif(KODE, NAMA, BB1, BA1, TRP1, BB2, BA2, TRP2, BB3, BA3, TRP3, BB4,BA4,TRP4,BTETAP, BLAIN);
				}
			}
			db.close();
			Pesan = "Setup Tarif Berhasil Disimpan.";
		} catch (Exception e) {
			Pesan = "Setup Tarif Gagal Disimpan," + e.toString();
		}
		return Pesan;
	}
	
	private String SimpanCatatan(String JSONData){
		String Pesan = "";
		try {
			db.open();
			db.emptyCatatan();
			JSONArray json_array = new JSONArray(JSONData);
			if(json_array.length() > 0){
				for (int i = 0; i< json_array.length(); i++)
				{
					JSONObject c = json_array.getJSONObject(i);
					String KODE = c.getString("kode");
					String NAMA = c.getString("ket");
					String KET = c.getString("ket");
					db.insertCatatan(KODE, NAMA, KET);
				}
			}
			db.close();
			Pesan = "Setup Catatan Berhasil Disimpan.";
		} catch (Exception e) {
			Pesan = "Setup Catatan Gagal Disimpan," + e.toString();
		}
		return Pesan;
	}
	
	private void showProgress(String Title, String Message) {
		pd = new ProgressDialog(context);
		pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
		pd.setMessage(Message);
		pd.setCancelable(false);
		pd.setMax(count);
		pd.show();
	}
}
