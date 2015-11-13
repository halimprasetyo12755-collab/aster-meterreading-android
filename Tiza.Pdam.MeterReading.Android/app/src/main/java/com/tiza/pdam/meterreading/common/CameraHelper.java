package com.tiza.pdam.meterreading.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import com.tiza.pdam.meterreading.MainActivity;
import com.tiza.pdam.meterreading.Menu_Bacameter;
import com.tiza.pdam.meterreading.Menu_Laporan;
import com.tiza.pdam.meterreading.Menu_Meter;
import com.tiza.pdam.meterreading.Menu_Meter_N;
import com.tiza.pdam.meterreading.Menu_Rumah;
import com.tiza.pdam.meterreading.Menu_Rumah_N;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.support.v4.app.Fragment;
import android.widget.ImageView;

public class CameraHelper {

	public int isFotoRumahWajib = 0; //Digantikan dengan Setting
	public int isFotoMeterWajib = 1;
	public static String FolderUtama = "MeterReader";
	private ProgressDialog pd;
	private SettingHelper settingHelper;
	//private Layout_Helper layout_Helper;
	
	private Context context;
	public CameraHelper(Context context){
		this.context = context;
		this.settingHelper = new SettingHelper(context);
		//this.layout_Helper = new Layout_Helper(context);
	}
	
	public void TakePicture(String Idlgn,String Pm,String RmhMtr, String Jns, String BlTh, int Kode){
		try{
			if(Idlgn.length() > 0){
				File dirUtama = new File(Environment.getExternalStorageDirectory() + "/" + FolderUtama);
				if(!dirUtama.isDirectory()) dirUtama.mkdirs();
				String NmFile = Idlgn+"-"+Jns+"-"+BlTh+"-"+RmhMtr+".jpg";
				
				Intent iTakePicture = new Intent("android.media.action.IMAGE_CAPTURE");
				iTakePicture.putExtra("output", Uri.fromFile(new File(dirUtama+"/"+NmFile)));
				((MainActivity)context).startActivityForResult(iTakePicture, Kode);
			}else{
				DialogHelper.ShowDialog("ERROR", "No Pelanggan Masih Kosong.", context);
			}
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR", ex.toString(), context);
		}finally{
			
		}
	}
	
	public void TakePictureViaFragment(String Idlgn,String Pm,String RmhMtr, String Jns, String BlTh, int Kode, Fragment fragment){
		try{
			if(Idlgn.length() > 0){
				File dirUtama = new File(Environment.getExternalStorageDirectory() + "/" + FolderUtama);
				if(!dirUtama.isDirectory()) dirUtama.mkdirs();
				String NmFile = Idlgn+"-"+Jns+"-"+BlTh+"-"+RmhMtr+".jpg";
				
				Intent iTakePicture = new Intent("android.media.action.IMAGE_CAPTURE");
				iTakePicture.putExtra("output", Uri.fromFile(new File(dirUtama+"/"+NmFile)));
				fragment.startActivityForResult(iTakePicture, Kode);
			}else{
				DialogHelper.ShowDialog("ERROR", "No Pelanggan Masih Kosong.", context);
			}
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR", ex.toString(), context);
		}finally{
			
		}
	}
	
	public void TakePictureForLaporan(String Idlgn, String BlTh, String KodeFoto, int Kode, Fragment fragment){
		try{
			if(Idlgn.length() > 0){
				File dirUtama = new File(Environment.getExternalStorageDirectory() + "/" + FolderUtama);
				if(!dirUtama.isDirectory()) dirUtama.mkdirs();
				File subDir = new File(Environment.getExternalStorageDirectory() + "/" + FolderUtama + "/Laporan");
				if(!subDir.isDirectory()) subDir.mkdirs();
				String NmFile = Idlgn+"-"+KodeFoto+"-"+BlTh+".jpg";
				
				Intent iTakePicture = new Intent("android.media.action.IMAGE_CAPTURE");
				iTakePicture.putExtra("output", Uri.fromFile(new File(subDir+"/"+NmFile)));
				fragment.startActivityForResult(iTakePicture, Kode);
			}else{
				DialogHelper.ShowDialog("ERROR", "No Pelanggan Masih Kosong.", context);
			}
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR", ex.toString(), context);
		}finally{
			
		}
	}
	
	public boolean isImageExist(String Idlgn,String Pm,String RmhMtr, String Jns, String BlTh){
		String dirUtama = Environment.getExternalStorageDirectory() + "/" + FolderUtama;
		String NmFile = Idlgn+"-"+Jns+"-"+BlTh+"-"+RmhMtr+".jpg";
		File cFile = new File(dirUtama+"/"+NmFile);
		if(cFile.isFile()){
			return true;
		}else{
			return false;
		}
	}
	
	public void showPicture(final String Idlgn,String Pm,final String RmhMtr, final String Jns, final String BlTh, final ImageView imgView){
		new AsyncTask<String, Void, Bitmap>() {
	    	
	        @Override
	        protected Bitmap doInBackground(String... params) {
	        	String cFileAddress = Environment.getExternalStorageDirectory() + "/" + FolderUtama + "/" + Idlgn+"-"+Jns+"-"+BlTh+"-"+RmhMtr+".jpg";
	        	File imgFile = new File(cFileAddress);
	    		if (imgFile.exists()) {
	    			Bitmap myBitmap = compressBitmap(imgFile.getAbsolutePath());
	    			return myBitmap;
	    		}else{
	    			return null;
	    		}
	        }

	        @Override
	        protected void onPostExecute(Bitmap msg) {
	        	if(msg != null){
	        		imgView.setImageBitmap(msg);
	        	}
	        }
	    }.execute(null, null, null);
	}
	
	public void showPictureLap(final String NmFile, final ImageView imgView){
		new AsyncTask<String, Void, Bitmap>() {
	    	
	        @Override
	        protected Bitmap doInBackground(String... params) {
	        	//String cFileAddress = Environment.getExternalStorageDirectory() + "/" + FolderUtama + "/" + NmFile;
	        	File imgFile = new File(NmFile);
	    		if (imgFile.exists()) {
	    			Bitmap myBitmap = compressBitmap(imgFile.getAbsolutePath());
	    			return myBitmap;
	    		}else{
	    			return null;
	    		}
	        }

	        @Override
	        protected void onPostExecute(Bitmap msg) {
	        	if(msg != null){
	        		imgView.setImageBitmap(msg);
	        	}
	        }
	    }.execute(null, null, null);
	}
	
	private void showProgressCompress() {
		pd = new ProgressDialog(context);
        pd.setTitle("Compress Foto");
        pd.setMessage("Compressing Foto...");
        pd.setCancelable(false);
        pd.setIndeterminate(true);
        pd.show();
	}
	
	private Bitmap compressBitmap(String imgPath){
		int targetWidth = 320;
		int targetHeight = 240;
		BitmapFactory.Options bmpOptions = new BitmapFactory.Options();
		bmpOptions.inJustDecodeBounds = true;
		BitmapFactory.decodeFile(imgPath, bmpOptions);
		int currHeight = bmpOptions.outHeight;
		int currWidth = bmpOptions.outWidth;
		
		int sampleSize = 1;
		if (currHeight>targetHeight || currWidth>targetWidth)
		{
		    if (currWidth>currHeight)
		        sampleSize = Math.round((float)currHeight/(float)targetHeight);
		    else
		        sampleSize = Math.round((float)currWidth/(float)targetWidth);
		}
		bmpOptions.inSampleSize = sampleSize;
		bmpOptions.inJustDecodeBounds = false;
		return BitmapFactory.decodeFile(imgPath, bmpOptions);
	}
	
	public void doCompressFoto(final String cFile, final int Kode, final Fragment currentFragment){
		new AsyncTask<String, Void, String[]>() {
	    	
	    	@Override
			protected void onPreExecute()
			{
	    		showProgressCompress();
			}
	    	
	        @Override
	        protected String[] doInBackground(String... params) {
	        	String[] compress = compressBitmapToFile(cFile, Integer.parseInt(settingHelper.getPanjangFoto()), Integer.parseInt(settingHelper.getTinggiFoto()));
	            return compress;
	        }

	        @Override
	        protected void onPostExecute(String[] msg) {
	        	pd.dismiss();
	        	
	        	if(msg[0]=="0"){
	        		DialogHelper.ShowDialog("ERROR_COMPRESS", msg[1], context);
	        	}else{
	        		switch(Kode){
		        	case 4:
		        		((Menu_Bacameter)currentFragment).switchToMenuMeter();
		        		break;
		        	case 5:
		        		((Menu_Meter)currentFragment).showFotoUlang();
		        		break;
	        		case 6:
	        			((Menu_Meter)currentFragment).switchToFotoRumah();
	        			break;
	        		case 7:
	        			((Menu_Rumah)currentFragment).showFotoUlang();
	        			break;
	        		case 8:
	        			((Menu_Bacameter)currentFragment).switchToMenuRumah();
	        			break;
	        		case 9:
	        			((Menu_Rumah_N)currentFragment).switchToMenuMeter();
	        			break;
	        		case 10:
	        			((Menu_Rumah_N)currentFragment).showFotoUlang();
	        			break;
	        		case 11:
	        			((Menu_Meter_N)currentFragment).showFotoUlang();
	        			break;
	        		case 12:
	        			((Menu_Laporan)currentFragment).showFotoUlang();
	        			break;
	        		}
	        	}
	        }
	    }.execute(null, null, null);
	}
	
	private String[] compressBitmapToFile(String imgPath, int Width, int Height){
		String[] val = new String[2];
		try
		{
		    int inWidth = 0;
		    int inHeight = 0;

		    InputStream in = new FileInputStream(imgPath);

		    BitmapFactory.Options options = new BitmapFactory.Options();
		    options.inJustDecodeBounds = true;
		    BitmapFactory.decodeStream(in, null, options);
		    in.close();
		    in = null;

		    inWidth = options.outWidth;
		    inHeight = options.outHeight;
		    
		    in = new FileInputStream(imgPath);
		    options = new BitmapFactory.Options();
		    options.inSampleSize = Math.max(inWidth/Width, inHeight/Height);
		    Bitmap roughBitmap = BitmapFactory.decodeStream(in, null, options);
		    Matrix m = new Matrix();
		    RectF inRect = new RectF(0, 0, roughBitmap.getWidth(), roughBitmap.getHeight());
		    RectF outRect = new RectF(0, 0, Width, Height);
		    m.setRectToRect(inRect, outRect, Matrix.ScaleToFit.CENTER);
		    float[] values = new float[9];
		    m.getValues(values);
		    Bitmap resizedBitmap = Bitmap.createScaledBitmap(roughBitmap, (int) (roughBitmap.getWidth() * values[0]), (int) (roughBitmap.getHeight() * values[4]), true);
		    
		    FileOutputStream out = new FileOutputStream(imgPath);
	        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, Integer.parseInt(settingHelper.getKualitasFoto()), out);
	        
	        val[0] = "1";
	        val[1] = "Compress Foto Sukses.";
	        return val;
		}
		catch (Exception ex)
		{
			val[0] = "0";
	        val[1] = ex.toString();
			return val;
		}
	}
	
}
