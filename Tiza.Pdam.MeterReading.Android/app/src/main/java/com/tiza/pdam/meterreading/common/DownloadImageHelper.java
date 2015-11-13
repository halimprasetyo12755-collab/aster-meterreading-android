package com.tiza.pdam.meterreading.common;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import com.tiza.pdam.meterreading.network.FTPHelper;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Environment;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

public class DownloadImageHelper {
	
	public Context context;
	private SettingHelper setting;
	private int Jenis;
	public DownloadImageHelper(Context context){
		this.context = context;
		this.setting = new SettingHelper(context);
	}

	public void startDownloadImage(ImageView imgView, ProgressBar PgImg, String Idlgn, String Blth, int Jns, TextView txtPesan){
		switch(Jns){
		case 0:
			this.Jenis = Jns;
			new DownloadImageTaskWeb(imgView,PgImg,txtPesan).execute(Idlgn);
			break;
		case 1:
			this.Jenis = Jns;
			new DowloadImgPlg(imgView,PgImg,txtPesan).execute(Idlgn,Blth);
			break;
		case 2:
			this.Jenis = Jns;
			new DowloadImgPlg(imgView,PgImg,txtPesan).execute(Idlgn,Blth);
			break;
		}
	}
	private class DowloadImgPlg extends AsyncTask<String, Void, String[]> {
		
	    ProgressBar Pg;
	    ImageView imgPlg;
	    TextView txtPesan;
	    
	    public DowloadImgPlg(ImageView imgPelanggan, ProgressBar Pg, TextView txtPesan) {
	        this.Pg = Pg;
	        this.imgPlg = imgPelanggan;
	        this.txtPesan = txtPesan;
	        
	        this.Pg.setVisibility(View.VISIBLE);
	        this.imgPlg.setVisibility(View.GONE);
	    }

	    protected String[] doInBackground(String... urls) {
	    	String[] Pesan = new String[2];
	    	File FileLocal = null;
	    	try{
	    		String KdFoto = "";
	    		switch(Jenis){
	    		case 1:
	    			KdFoto = "BM";
	    			break;
	    		case 2:
	    			KdFoto = "CU";
	    			break;
	    		}
	    		String Idlgn = urls[0];
		    	String BlTh = urls[1];
		    	FileLocal =  new File(Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/Tmp/Pm/"+Idlgn+"-"+BlTh+".jpg");
		    	if(FileLocal.isFile()){
		    		Pesan[0] = "1";
		    		Pesan[1] = FileLocal.getAbsolutePath();
		    	}else{
			    	String FolderDS = "0"+Idlgn.substring(0, 1);
		    		String[] FTPPesan = FTPHelper.getFileFTP("pelayanan/"+BlTh+"/rumah/"+FolderDS+"/"+Idlgn+"-"+KdFoto+"-"+BlTh+"-R.jpg", FileLocal,
		    				setting.getUsernameFTP(),setting.getPasswordFTP(),setting.getIpPublicFTP(),Integer.parseInt(setting.getPortPublicFTP()));
		    		
		    		Pesan[0] = FTPPesan[0];
		    		Pesan[1] = FTPPesan[1];
		    	}
	    	}catch(Exception ex){
	    		Pesan[0] = "0";
	    		Pesan[1] = ex.toString();
	    	}
	    	
	    	if(Pesan[0]=="0") FileLocal.delete();

    		return Pesan;
	    }

	    protected void onPostExecute(String[] result) {
	    	if(result[0]=="1"){
	    		try{
		    		Bitmap bitmap = compressBitmap(result[1]);
		    		imgPlg.setImageBitmap(bitmap);
		    		Pg.setVisibility(View.GONE);
			    	imgPlg.setVisibility(View.VISIBLE);
		    	}catch(Exception ex){
		    		Pg.setVisibility(View.GONE);
			    	imgPlg.setVisibility(View.GONE);
			    	txtPesan.setText(ex.toString());
		    	}
	    	}else{
	    		Pg.setVisibility(View.GONE);
		    	imgPlg.setVisibility(View.GONE);
	    		txtPesan.setText(result[1]);
	    	}
	    }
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
	
	private class DownloadImageTaskWeb extends AsyncTask<String, Void, Bitmap> {
	    ImageView bmImage;
	    ProgressBar Pg;
	    TextView txtPesan;

	    public DownloadImageTaskWeb(ImageView bmImage, ProgressBar Pg, TextView txtPesan) {
	        this.bmImage = bmImage;
	        this.Pg = Pg;
	        this.txtPesan = txtPesan;
	        
	        this.bmImage.setVisibility(View.GONE);
	        this.Pg.setVisibility(View.VISIBLE);
	    }

	    protected Bitmap doInBackground(String... urls) {
	        Bitmap mIcon11 = null;
	        try {
	        	String Idlgn = urls[0];
	        	File f = new File(Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/Tmp/Gtech/"+Idlgn+".jpg");
	        	if(!f.isFile()){
		            InputStream in = new java.net.URL("http://222.124.154.163:8732/web/bacameter/"+Idlgn+".jpg").openStream();
		            mIcon11 = BitmapFactory.decodeStream(in);
	
		            f.createNewFile();
	
		            ByteArrayOutputStream bos = new ByteArrayOutputStream();
		            mIcon11.compress(CompressFormat.PNG,0, bos);
		            byte[] bitmapdata = bos.toByteArray();
	
		            FileOutputStream fos = new FileOutputStream(f);
		            fos.write(bitmapdata);
		            fos.close();
	        	}else{
	        		mIcon11 = BitmapFactory.decodeFile(f.getAbsolutePath());
	        	}
	        } catch (Exception ex) {
	            
	        }
	        return mIcon11;
	    }

	    protected void onPostExecute(Bitmap result) {
	    	if(result != null){
		    	bmImage.setVisibility(View.VISIBLE);
		        Pg.setVisibility(View.GONE);
		        bmImage.setImageBitmap(result);
	    	}else{
	    		Pg.setVisibility(View.GONE);
	    		bmImage.setVisibility(View.GONE);
	    		txtPesan.setText("Cannot Retrive File.");
	    	}
	    }
	}
}
