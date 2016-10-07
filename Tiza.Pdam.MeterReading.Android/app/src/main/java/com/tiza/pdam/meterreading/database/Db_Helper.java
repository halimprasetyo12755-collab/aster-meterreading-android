package com.tiza.pdam.meterreading.database;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import com.tiza.pdam.meterreading.common.DialogHelper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Environment;

public class Db_Helper {

	private static final String DATABASE_NAME = "meter_reader.db";
	private static final int DATABASE_VERSION = 1;
	public SQLiteDatabase db;
	private final Context context;
	public static String FolderUtama = "MeterReader";
	
	public DatabaseHelper DbHelper;
	
	public static class DatabaseHelper extends SQLiteOpenHelper {
		public DatabaseHelper(Context context) {
			super(context, Environment.getExternalStorageDirectory() + "/" + FolderUtama + "/DataBase/" +DATABASE_NAME, null, DATABASE_VERSION);
		}

		@Override
		public void onCreate(SQLiteDatabase db) {
			// TODO Auto-generated method stub
			db.execSQL(Db_Table_Definiton.CREATE_TABLE_USER);	
			db.execSQL(Db_Table_Definiton.CREATE_TABLE_CATATAN);	
			db.execSQL(Db_Table_Definiton.CREATE_TABLE_TARIF);		
			//db.execSQL(Db_Table_Definiton.CREATE_TABLE_SETTING);
			db.execSQL(Db_Table_Definiton.CREATE_TABLE_LOG_TRANSFER);
			db.execSQL(Db_Table_Definiton.CREATE_TABLE_PELANGGAN);
			db.execSQL(Db_Table_Definiton.Create_Table_zona_by_PM);
		}

		@Override
		public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
			// TODO Auto-generated method stub
			db.execSQL("DROP TABLE IF EXISTS USER");
			db.execSQL("DROP TABLE IF EXISTS CATATAN");
			db.execSQL("DROP TABLE IF EXISTS TARIF");
			//db.execSQL("DROP TABLE IF EXISTS SETTING");
			db.execSQL("DROP TABLE IF EXISTS LOG_TRANSFER");
			db.execSQL("DROP TABLE IF EXISTS CUSTOMER");
			db.execSQL("DROP TABLE IF EXISTS ZONA");
			onCreate(db);
		}
	}
	
	public Db_Helper(Context context)
	{
		this.context = context;
	}
	
	public Db_Helper open() throws SQLException
	{
		DbHelper = new DatabaseHelper(context);
		db = DbHelper.getWritableDatabase();	
		return this;
	}
	
	public int getCountTarif(){
		Cursor cursor = db.rawQuery("SELECT KODE FROM TARIF", null);
		return cursor.getCount();
	}
	
	public int getCountCatatan(){
		Cursor cursor = db.rawQuery("SELECT KODE FROM CATATAN", null);
		return cursor.getCount();
	}
	
	public String getIdlgnByNoMeter(String NO_METER){
		Cursor cursor = db.rawQuery("SELECT IDLGN FROM CUSTOMER WHERE NO_METER='"+NO_METER+"'", null);
		if(cursor.moveToFirst()){
			return cursor.getString(0);
		}else{
			return "";
		}
	}
	
	public String getNoMeterByIdlgn(String IDLGN){
		Cursor cursor = db.rawQuery("SELECT NO_METER FROM CUSTOMER WHERE IDLGN='"+IDLGN+"'", null);
		if(cursor.moveToFirst()){
			return cursor.getString(0);
		}else{
			return "";
		}
	}
	
	public void updateNoMeter(String Idlgn, String Nomor_ma){
		db.execSQL("UPDATE CUSTOMER SET NO_METER='"+Nomor_ma+"' WHERE IDLGN='"+Idlgn+"'");
	}
	
	public void close()
	{
		if(db.isOpen()) DbHelper.close();
	}
	
	public Cursor getListCustForMap() {
		Cursor c = db.rawQuery("SELECT IDLGN,NAMA,ALAMAT,LATLON,IS_READ,IS_TRANSFER FROM CUSTOMER WHERE LATLON IS NOT NULL", new String[] {});
		if (c.moveToFirst()) {
			return c;
		} else {
			return null;
		}
	}
	
	public List<String> getListCatatan(){
        List<String> labels = new ArrayList<String>();
        
        Cursor cursor = db.rawQuery("select KODE,NAMA from CATATAN", null);
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0)+"-"+cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return labels;
    }
	
	public List<String> getListRbm(){
		List<String> labels = new ArrayList<String>();
        
        Cursor cursor = db.rawQuery("select RBM,TGL_BEBAN FROM CUSTOMER WHERE ST=1 GROUP BY RBM,TGL_BEBAN", null);
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0)+" - Tgl Baca "+cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return labels;
	}
	
	public List<String> getListBlokCU(){
		List<String> labels = new ArrayList<String>();
        
        Cursor cursor = db.rawQuery("select BLOK,TGL_BEBAN FROM CUSTOMER WHERE ST=2 GROUP BY BLOK,TGL_BEBAN", null);
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0)+" - Tgl Baca "+cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return labels;
	}

	// for boyolali only
	public Cursor getPemeliharaan(String idlgn)
	{
		return db.rawQuery("SELECT IDLGN,PEMELIHARAAN FROM CUSTOMER WHERE IDLGN='"+idlgn+"'", null);
	}

	public Cursor getKomponenTarif(String Idgol){
		return db.rawQuery("SELECT TRP1,TRP2,TRP3,TRP4,BTETAP,BLAIN FROM TARIF WHERE KODE='"+Idgol+"'", null);
	}
	
	public void InsertLog(String IDLGN,String Tgl,String Ket,String Jns){
		db.execSQL("INSERT INTO LOG_TRANSFER VALUES ('"+IDLGN+"','"+Tgl+"','"+Ket+"','"+Jns+"')");
	}
	
	public Cursor getLogIdlgn(String IDLGN){
		return db.rawQuery("SELECT * FROM LOG_TRANSFER WHERE IDLGN='"+IDLGN+"' ORDER BY TGL DESC", null);
	}
	
	public Cursor getSinglePm(){
		return db.rawQuery("SELECT * FROM USER", null);
	}
	
	public Cursor getCustomerList(String Filter){
		return db.rawQuery("SELECT IDLGN AS _id, IDLGN, NAMA, IS_READ, IS_TRANSFER FROM CUSTOMER " + Filter, null);
	}
	
	public void updateStTransfer(String IDLGN){
		db.execSQL("UPDATE CUSTOMER SET IS_TRANSFER=1,TGL_TRANSFER='"+DialogHelper.getNowDateTime()+"' WHERE IDLGN='"+IDLGN+"'");
	}
	
	public Cursor getCustForTransfer(String Filter){
		return db.rawQuery("SELECT IDLGN,STAND_BACA,BLTH,PM_BACA,KD_BACA,TGL_BACA,KOORD_BACA,ST,RBM,STAND1 FROM CUSTOMER " + Filter, null);
	}
	
	public int getJmlCust(String Filter){
		Cursor cur = db.rawQuery("SELECT COUNT(*)JML FROM CUSTOMER " + Filter, null);
		if(cur != null){
			cur.moveToFirst();
			return cur.getInt(cur.getColumnIndexOrThrow("JML"));
		}else{
			return 0;
		}
	}

	public Cursor getBlokCount(String filter)
	{
			Cursor cur = db.rawQuery("SELECT SUBSTR(IDLGN,1,4) AS _id, COUNT(*) AS JUMLAH ,IS_READ,IS_TRANSFER FROM CUSTOMER " + filter + " GROUP BY SUBSTR(IDLGN,1,4),IS_READ,IS_TRANSFER",null);
			return cur;
	}

	public Cursor getSingleCustomer(String IDLGN){
		return db.rawQuery("SELECT * FROM CUSTOMER WHERE IDLGN='"+IDLGN+"'", null);
	}
	
	public Cursor getSingleCustShort(String IDLGN){
		return db.rawQuery("SELECT IDLGN,NAMA,ALAMAT,IDGOL FROM CUSTOMER WHERE IDLGN='"+IDLGN+"'", null);
	}
	
	public Cursor getSingleCustRek(String IDLGN){
		return db.rawQuery("SELECT IDLGN,BLTH,STAND1,STAND_BACA,TGL_BACA," +
				"(SELECT NAMA FROM CATATAN WHERE KODE=KD_BACA)CATATAN,PM_BACA," +
				"(SELECT NAMA FROM USER WHERE KODE_PM=PM_BACA)NAMA_PM,IDGOL,RETRI,TGK, ST, AKTIF FROM CUSTOMER " +
				"WHERE IDLGN='"+IDLGN+"'", null);
	}

	public long InsertCustomer(String IDLGN,String NAMA,String ALAMAT,String IDGOL,
			String NO_METER,String BLOK,String RBM,String BLTH,String TGL_BEBAN,
			String LATLON,String STAND1,String STAND2,String STAND3,String PM,
			String RETRI,String LIMBAH,String TGK,String KD_CU,int ST,String AKTIF) {

		ContentValues cv = new ContentValues();
		cv.put("IDLGN", IDLGN);
		cv.put("NAMA", NAMA);
		cv.put("ALAMAT", ALAMAT);
		cv.put("IDGOL", IDGOL);
		cv.put("NO_METER", NO_METER);
		cv.put("BLOK", BLOK);
		cv.put("RBM", RBM);
		cv.put("BLTH", BLTH);
		cv.put("TGL_BEBAN", TGL_BEBAN);
		cv.put("LATLON", LATLON);
		cv.put("STAND1", STAND1);
		cv.put("STAND2", STAND2);
		cv.put("STAND3", STAND3);
		cv.put("PM", PM);
        // for boyolali only
		cv.put("PEMELIHARAAN", RETRI);
//		cv.put("RETRI", RETRI);
		// end for boyolali only
		cv.put("LIMBAH", LIMBAH);
		cv.put("TGK", TGK);
		cv.put("KD_CU", KD_CU);
		cv.put("ST", ST);
		cv.put("AKTIF", AKTIF);
		cv.put("IS_TRANSFER", 0);
		cv.put("IS_READ", 0);
		
		return db.insert("CUSTOMER", null, cv);
	}
	
	public void emptyTarif(){
		db.execSQL("DELETE FROM TARIF");
	}
	
	public long insertTarif(String KODE,String NAMA,int BB1, int BA1, int TRP1,
			int BB2, int BA2, int TRP2,int BB3, int BA3, int TRP3,
			int BB4, int BA4, int TRP4,
			int BTETAP,int BLAIN){
		
		ContentValues cv = new ContentValues();
		cv.put("KODE", KODE);
		cv.put("NAMA", NAMA);
		cv.put("BB1", BB1);
		cv.put("BA1", BA1);
		cv.put("TRP1", TRP1);
		cv.put("BB2", BB2);
		cv.put("BA2", BA2);
		cv.put("TRP2", TRP2);
		cv.put("BB3", BB3);
		cv.put("BA3", BA3);
		cv.put("TRP3", TRP3);
		cv.put("BB4", BB4);
		cv.put("BA4", BA4);
		cv.put("TRP4", TRP4);
		cv.put("BTETAP", BTETAP);
		cv.put("BLAIN", BLAIN);
		return db.insert("TARIF", null, cv);
	}
	
	public void delAllBacaan(){
		db.execSQL("DELETE FROM CUSTOMER");
	}
	
	public void emptyCatatan(){
		db.execSQL("DELETE FROM CATATAN");
	}

	public void insertZona(String zona){
		db.execSQL("INSERT INTO ZONA VALUES ('" + zona + "')");

	}

	public void deleteZona(){
		db.execSQL("DELETE FROM ZONA");

	}

	public List<String> getAllLabels(){
		List<String> labels = new ArrayList<String>();

		// Select All Query
		Cursor cursor = db.rawQuery("SELECT KDZONA FROM ZONA", null);

		// looping through all rows and adding to list
		if (cursor.moveToFirst()) {
			do {
				labels.add(cursor.getString(0));
			} while (cursor.moveToNext());
		}

		// closing connection
		cursor.close();
		db.close();

		// returning lables
		return labels;
	}

	public List<String> getDownZona(){
		List<String> labels = new ArrayList<String>();
		labels.add("Semua Blok");
		// Select All Query
		Cursor cursor = db.rawQuery("SELECT DISTINCT(SUBSTR(IDLGN,1,4)) ZONA FROM CUSTOMER", null);

		// looping through all rows and adding to list
		if (cursor.moveToFirst()) {
			do {
				labels.add(cursor.getString(0));
			} while (cursor.moveToNext());
		}

		// closing connection
		cursor.close();
		db.close();

		// returning lables
		return labels;
	}
	
	public void insertPm(String Username,String Nama,String KodePm,String KodeRkn, String NmRkn){
		db.execSQL("DELETE FROM USER");
		db.execSQL("INSERT INTO USER VALUES ('"+Username+"','"+Nama+"','"+KodePm+"','"+KodeRkn+"','"+NmRkn+"')");
	}
	
	public long insertCatatan(String KODE,String NAMA, String KET){
		
		ContentValues cv = new ContentValues();
		cv.put("KODE", KODE);
		cv.put("NAMA", NAMA);
		cv.put("KET", KET);
		return db.insert("CATATAN", null, cv);
	}
	
	public void updateHasilBaca(String IDLGN,String TGL_BACA,String STAND_BACA,String KD_BACA, String KOORD_BACA, String PM_BACA){
		db.execSQL("UPDATE CUSTOMER SET TGL_BACA='"+TGL_BACA+"',STAND_BACA='"+STAND_BACA+"',KD_BACA='"+KD_BACA+"',KOORD_BACA='"+KOORD_BACA+"',PM_BACA='"+PM_BACA+"',IS_READ=1 WHERE IDLGN='"+IDLGN+"'");
	}
	
}
