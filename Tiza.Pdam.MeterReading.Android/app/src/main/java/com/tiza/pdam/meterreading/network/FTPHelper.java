package com.tiza.pdam.meterreading.network;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import java.io.IOException;

import com.tiza.pdam.meterreading.common.DialogHelper;

public class FTPHelper {

	//private static String cFolderFTP = "bacaan";
	private static String cFolderFTP = "bacameter";

	public static boolean makeDirectories(FTPClient ftpClient, String dirPath)
			throws IOException {
		String[] pathElements = dirPath.split("/");
		if (pathElements != null && pathElements.length > 0) {
			for (String singleDir : pathElements) {
				boolean existed = ftpClient.changeWorkingDirectory(singleDir);
				if (!existed) {
					boolean created = ftpClient.makeDirectory(singleDir);
					if (created) {
						System.out.println("CREATED directory: " + singleDir);
						ftpClient.changeWorkingDirectory(singleDir);
					} else {
						System.out.println("COULD NOT create directory: " + singleDir);
						return false;
					}
				}
			}
		}
		return true;
	}


/*
	public static String[] sentFTPFile(String Idlgn, boolean isRumah, String BlTh, File cFile, final String username, final String password, String serverAddress, int serverPort){
		String val[] = new String[2];
		String Path = cFile.getAbsolutePath();
		String NmFile = cFile.getName();		




		String cFolderIdlgn = "";
		if(isRumah){
			cFolderIdlgn = cFolderFTP + "/" + BlTh + "/" + "/rumah/" + "0"+Idlgn.substring(0,1);
		}else{
			cFolderIdlgn = cFolderFTP + "/" + BlTh + "/"  + "0"+Idlgn.substring(0,1);
		}
		
		//cFolderIdlgn = "bacaan";
		
		FTPClient mFTPClient = new FTPClient();  
		try {
			mFTPClient.connect(serverAddress, serverPort);
			if(!mFTPClient.login(username, password)){
				val[0] = "0";
	     	   	val[1] = "Login failed, cek Username dan Password FTP";
			}
			
			if (FTPReply.isPositiveCompletion(mFTPClient.getReplyCode())) {  
	           mFTPClient.setFileType(FTP.BINARY_FILE_TYPE);  
	           mFTPClient.enterLocalPassiveMode();  
	           if(!mFTPClient.changeWorkingDirectory(cFolderIdlgn)){
	        	   val[0] = "0";
		     	   val[1] = "Folder " + cFolderIdlgn + " Tidak bisa di akses.";
	           } else {
	           
				   FileInputStream srcFileStream = new FileInputStream(Path);

				   if(!mFTPClient.storeFile(NmFile, srcFileStream)){
					   val[0] = "0";
					   val[1] = "Gagal Store File "+NmFile+" ke FTP";
				   }else{
					   val[0] = "1";
					   val[1] = "Foto berhasil di kirim";
				   }
				   srcFileStream.close();
			   }

		    }  
			mFTPClient.logout();  
		    mFTPClient.disconnect();  
		} catch (Exception ex) {
			val[0] = "0";
			val[1] = ex.toString();
		}
		return val;
	}
*/

	public static String[] sentFTPFile(String Idlgn, boolean isRumah, String BlTh, File cFile, final String username, final String password, String serverAddress, int serverPort){
		String val[] = new String[2];
		String Path = cFile.getAbsolutePath();
		String NmFile = cFile.getName();

		String cFolderIdlgn = "";
		if(isRumah){
			cFolderIdlgn = cFolderFTP + "/" + BlTh + "/" + "rumah/" + "0"+Idlgn.substring(0,1);
		}else{
			cFolderIdlgn = cFolderFTP + "/" + BlTh + "/"  + "0"+Idlgn.substring(0,1);
		}

		//cFolderIdlgn = "bacaan";

		FTPClient mFTPClient = new FTPClient();
		try {
			mFTPClient.connect(serverAddress, serverPort);
			if(!mFTPClient.login(username, password)){
				val[0] = "0";
				val[1] = "Login failed, cek Username dan Password FTP";
			}

			if (FTPReply.isPositiveCompletion(mFTPClient.getReplyCode())) {
				mFTPClient.setFileType(FTP.BINARY_FILE_TYPE);
				mFTPClient.enterLocalPassiveMode();

				if(!mFTPClient.changeWorkingDirectory(cFolderIdlgn)) {

					boolean created = makeDirectories(mFTPClient, "/" + cFolderIdlgn);


					if (created) {


						FileInputStream srcFileStream = new FileInputStream(Path);

						if (!mFTPClient.storeFile(NmFile, srcFileStream)) {
							val[0] = "0";
							val[1] = "Gagal Store File " + NmFile + " ke FTP";
						} else {
							val[0] = "1";
							val[1] = "Foto berhasil di kirim";
						}
						srcFileStream.close();



					} else {
						val[0] = "0";
						val[1] = "Gagal Buat Folder " + cFolderIdlgn;
					}

				} else {

					FileInputStream srcFileStream = new FileInputStream(Path);

					if (!mFTPClient.storeFile(NmFile, srcFileStream)) {
						val[0] = "0";
						val[1] = "Gagal Store File " + NmFile + " ke FTP";
					} else {
						val[0] = "1";
						val[1] = "Foto berhasil di kirim";
					}
					srcFileStream.close();
				}

			}
			mFTPClient.logout();
			mFTPClient.disconnect();
		} catch (Exception ex) {
			val[0] = "0";
			val[1] = ex.toString();
		}
		return val;
	}


	public static String[] sentFTPFileLap(File cFile, final String username, final String password, String serverAddress, int serverPort){
		String val[] = new String[2];
		String Path = cFile.getAbsolutePath();
		String NmFile = cFile.getName();		
		
		String cFolderIdlgn = "";
		cFolderIdlgn = cFolderFTP + "/" + DialogHelper.getmmyyyNow() + "/" + "laporan/";

		FTPClient mFTPClient = new FTPClient();  
		try {
			mFTPClient.connect(serverAddress, serverPort);
			if(!mFTPClient.login(username, password)){
				val[0] = "0";
	     	   	val[1] = "Login failed, cek Username dan Password FTP";
			}
			
			if (FTPReply.isPositiveCompletion(mFTPClient.getReplyCode())) {  
	           mFTPClient.setFileType(FTP.BINARY_FILE_TYPE);  
	           mFTPClient.enterLocalPassiveMode();

				if(!mFTPClient.changeWorkingDirectory(cFolderIdlgn)) {

					boolean created = makeDirectories(mFTPClient, "/" + cFolderIdlgn);


					if (created) {


						FileInputStream srcFileStream = new FileInputStream(Path);

						if (!mFTPClient.storeFile(NmFile, srcFileStream)) {
							val[0] = "0";
							val[1] = "Gagal Store File " + NmFile + " ke FTP";
						} else {
							val[0] = "1";
							val[1] = "Foto berhasil di kirim";
						}
						srcFileStream.close();



					} else {
						val[0] = "0";
						val[1] = "Gagal Buat Folder " + cFolderIdlgn;
					}

				} else {

					FileInputStream srcFileStream = new FileInputStream(Path);

					if (!mFTPClient.storeFile(NmFile, srcFileStream)) {
						val[0] = "0";
						val[1] = "Gagal Store File " + NmFile + " ke FTP";
					} else {
						val[0] = "1";
						val[1] = "Foto berhasil di kirim";
					}
					srcFileStream.close();
				}

		    }  
			mFTPClient.logout();  
		    mFTPClient.disconnect();  
		} catch (Exception ex) {
			val[0] = "0";
			val[1] = ex.toString();
		}
		return val;
	}
	
	public static String[] isLoginValid(String username, String password, String serverAddress, int serverPort){
		String[] val = new String[2];
		FTPClient mFTPClient = new FTPClient();  
		
		try {
			mFTPClient.connect(serverAddress, serverPort);
			mFTPClient.login(username, password); 
			mFTPClient.logout();  
		    mFTPClient.disconnect();  
		    val[0] = "1";
		    val[1] = "Login Valid.";
		} catch (Exception ex) {
			val[0] = "0";
			val[1] = ex.toString();
		} 
		return val;
	}
	
	public static String[] getFileFTP(String FileAddress, File FileLocal, final String username, final String password, String serverAddress, int serverPort){

		String[] Pesan = new String[2];
		FTPClient mFTPClient = new FTPClient();  
		OutputStream outputStream = null;  
		try {
			mFTPClient.connect(serverAddress, serverPort);
			if(!mFTPClient.login(username, password)){
				Pesan[0] = "0";
	        	Pesan[1] = "Login failed, cek Username dan Password FTP";
			}
			
			mFTPClient.enterLocalPassiveMode();  
	        outputStream = new BufferedOutputStream(new FileOutputStream(  
	    		   FileLocal));  
	        mFTPClient.setFileType(FTP.BINARY_FILE_TYPE); 
	
	        if(mFTPClient.retrieveFile(FileAddress, outputStream)){
	        	Pesan[0] = "1";
	        	Pesan[1] = FileLocal.getAbsolutePath();
	        }else{
	        	Pesan[0] = "0";
	        	Pesan[1] = "Failed Retrive File.";
	        }
			
		} catch (Exception ex) {
			Pesan[0] = "0";
        	Pesan[1] = ex.toString();
		}finally {  
			try {
				mFTPClient.logout();
				mFTPClient.disconnect(); 
	            outputStream.close();  
			} catch (Exception ex) {
				Pesan[0] = "0";
	        	Pesan[1] = ex.toString();  
			}
		}   
		return Pesan;
	}
}
