package com.tiza.pdam.meterreading.network;

import java.io.File;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import android.app.ProgressDialog;
import android.content.Context;
import android.database.sqlite.SQLiteStatement;
import android.os.AsyncTask;
import android.support.v4.app.Fragment;

public class SqlliteHelper {

	private Context context;
	private ProgressDialog pd;
	public Fragment fragment;
	private Db_Helper db;
	public String data;
	private int count;
	
	public SqlliteHelper(Context context, Fragment fragment){
		this.context = context;
		this.fragment = fragment;
		this.db = new Db_Helper(context);
	}
	
	public void StartSimpanData(String JSONData, boolean delBacaan){
		setJmlData(JSONData);
		if(delBacaan){
			startDelBacaan(JSONData);
		}else{
			StartSyncDataPelanggan(JSONData);
		}
	}
	
	private void startDelBacaan(final String JSONData){
		new AsyncTask<String, Integer, String[]>() {
	    	
			@Override
	        protected void onProgressUpdate(Integer... progress) {
					
	        }
			
	    	@Override
			protected void onPreExecute()
			{
	    		//showProgressNormal("Loading","Menghapus data...!");
			}
	    	
	        @Override
	        protected String[] doInBackground(String... params) {
	        	String[] val = new String[2];
	        	try{
	    			db.open();
	    			db.delAllBacaan();
	    			//DeleteRecursive(new File(Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama));
	    			val[0] = "1";
	    			val[1] = "Hapus data bacaan dan foto berhasil";
	    		}catch(Exception ex){
	    			val[0] = "0";
	    			val[1] = ex.toString();
	    		}finally{
	    			db.close();
	    		}
	        	return val;
	        }

	        @Override
	        protected void onPostExecute(String[] msg) {
	        	//pd.dismiss();
	        	if(msg[0]=="1"){
	        		StartSyncDataPelanggan(JSONData);
	        	}else{
	        		DialogHelper.ShowDialog("ERROR_DELETE", msg[1], context);
	        	}
	        }
	    }.execute(null, null, null);		
	}
	
	void DeleteRecursive(File dir)
	{
	    if (dir.isDirectory())
	    {
	        String[] children = dir.list();
	        for (int i = 0; i < children.length; i++)
	        {
	            File temp = new File(dir, children[i]);
	            if (temp.isDirectory())
	            {
	                DeleteRecursive(temp);
	            }
	            else
	            {
	                boolean b = temp.delete();
	                if (b == false)
	                {
	                }
	            }
	        }
	    }
	    dir.delete();
	}
	
	private void setJmlData(String Json){
		try {
			JSONArray JSON = new JSONArray(Json);
			count = JSON.length();
		} catch (JSONException e) {
			count = 0;
		}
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
	        	int jml = 0;
	        	try {
	        		db.open();
// for boyolali only
		        	SQLiteStatement Ins = db.db.compileStatement("INSERT OR IGNORE INTO CUSTOMER (IDLGN,NAMA,ALAMAT,IDGOL," +
							"NO_METER,BLOK,RBM,BLTH,TGL_BEBAN,LATLON,STAND1,STAND2,STAND3,ST," +
							"IS_TRANSFER,PM,PEMELIHARAAN,LIMBAH,TGK,KD_CU,AKTIF,IS_READ) " +
							"VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
// end for boyolali
//		        	SQLiteStatement Ins = db.db.compileStatement("INSERT OR IGNORE INTO CUSTOMER (IDLGN,NAMA,ALAMAT,IDGOL," +
//							"NO_METER,BLOK,RBM,BLTH,TGL_BEBAN,LATLON,STAND1,STAND2,STAND3,ST," +
//							"IS_TRANSFER,PM,RETRI,LIMBAH,TGK,KD_CU,AKTIF,IS_READ) " +
//							"VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
		        	db.db.beginTransaction();
	        		
					JSONArray json_array = new JSONArray(JSONData);
					if(json_array.length() > 0){
						for (int i = 0; i< json_array.length(); i++)
						{
							JSONObject c = json_array.getJSONObject(i);
							Ins.bindString(1,c.getString("idlgn"));							
							Ins.bindString(2,c.getString("nama"));
							Ins.bindString(3,c.getString("alamat"));
							Ins.bindString(4,c.getString("idgol"));
							Ins.bindString(6,c.getString("blok"));
							Ins.bindString(21,c.getString("aktif"));
							Ins.bindString(11,c.getString("Stand1"));
							Ins.bindString(12,c.getString("Stand2"));
							Ins.bindString(13,c.getString("Stand3"));
							Ins.bindString(10,c.getString("Place_x") + "," + c.getString("Place_y"));
							Ins.bindString(16,c.getString("Pm"));
							Ins.bindString(7,c.getString("Rbm"));							
							Ins.bindString(8,DialogHelper.getmmyyyNow());
							Ins.bindString(5,c.getString("nomor_ma"));
							Ins.bindString(9,c.getString("Tgl_Rbm"));
							Ins.bindLong(14,c.getInt("Cek_U")+1);
							Ins.bindLong(15,0);
							Ins.bindString(20,c.getString("Kd_CU"));
							Ins.bindLong(17,c.getInt("Retri"));
							Ins.bindLong(18,c.getInt("Limbah"));
							Ins.bindLong(19,c.getInt("Tgk"));
							Ins.bindLong(22,0);
							if(Ins.executeInsert() != -1){ 
			                	jml++;
			                }
							publishProgress(i);
						}
					}
					
					db.db.setTransactionSuccessful();
					db.db.endTransaction();
					db.close();
					
					val[0] = "1";
					val[1] = String.valueOf(jml)+" Data Tersimpan";
				} catch (Exception e) {
					val[0] = "0";
					val[1] = e.toString();
				}
	        	return val;
	        }

	        @Override
	        protected void onPostExecute(String[] msg) {
	        	pd.dismiss();
	        	//Toast.makeText(context, msg[1], Toast.LENGTH_LONG).show();
	        	DialogHelper.ShowDialog("Pesan", msg[1], context);
	        }
	    }.execute(null, null, null);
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
