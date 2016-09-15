package com.tiza.pdam.meterreading.common;

import java.text.NumberFormat;

import com.tiza.pdam.meterreading.database.Db_Helper;
import android.content.Context;
import android.database.Cursor;

public class RekeningHelper {

	public static Rekening getRpRekening(String Idlgn, int nPakai, String idgol,int nTrp1, int nTrp2, int nTrp3,int nTrp4,
			int nByadm, int nBersih, int Tgk, int nPemeliharaan, int status){
		Rekening rek = new Rekening();
		rek.setIdlgn(Idlgn);
		int nPakai2,nLevel1,nPakai3,nLevel2,nLevel3,nLevel4=0,nPakai4 = 0;
		int nTarif1,nTarif2,nTarif3,nTarif4;
		int nHarga = 0, nMaterai = 0, nTotal = 0, nLimbah = 0;
		int nGrand = 0;

        if(nPakai>10){
			nLevel1=10;
			nPakai2=nPakai-10;
		}else{
			nLevel1=nPakai;
			nPakai2=0;
		}
		
		if(nPakai2>10){
			nLevel2=10;
			nPakai3=nPakai2-10;
		}else{
			nLevel2=nPakai2;
			nPakai3=0;
		}

// check if idGol = 1 (Sosial Umum) it will produce account calculation

		if(idgol.equals("1")) {
			if(nPakai3>10){
				nLevel3=50;
				nPakai4=nPakai3-50;
			}else{
				nLevel3=nPakai3;
				nPakai4=0;
			}
		}
		else
		{
			if(nPakai3>10){
				nLevel3=10;
				nPakai4=nPakai3-10;
			}else{
				nLevel3=nPakai3;
				nPakai4=0;
			}
		}


/*
		if(nPakai3>10){
			nLevel3=10;
			nPakai4=nPakai3-10;
		}else{
			nLevel3=nPakai3;
			nPakai4=0;
		}
*/


		if(nPakai4>0){
			nLevel4=nPakai4;
		}

/*
        if(nPakai>10){
            nLevel1=10;
            nPakai2=nPakai-10;
        }else{
            nLevel1=nPakai;
            nPakai2=0;
        }
*/
/*        if(nPakai2>10){
            nLevel2=10;
            nPakai3=nPakai2-10;
        }else{
            nLevel2=nPakai2;
            nPakai3=0;
        }
*/
/*        nLevel2 = 0;
        if(nPakai2>0){
            nLevel2=nPakai2;
        }
*/




		rek.setTgk(Tgk);
		nTarif1 = nLevel1*nTrp1;
		rek.setTrp1(nTarif1);
		nTarif2 = nLevel2*nTrp2;
		rek.setTrp2(nTarif2);
		nTarif3 = nLevel3*nTrp3;
		rek.setTrp3(nTarif3);
		nTarif4 = nLevel4*nTrp4;
		rek.setTrp4(nTarif4);
		nHarga = nTarif1+nTarif2+nTarif3+nTarif4;
		
		rek.setHarga(nHarga);
		rek.setAdm(nByadm);
//		rek.setLimbah(nLimbah);
		rek.setRetri(nBersih);
		
//		nTotal = nByadm + nLimbah + nBersih + nHarga;
        nTotal = nByadm + nBersih + nHarga + nPemeliharaan;
/*
		if(nTotal >=250000 && nTotal<=1000000){
			nMaterai = 3000;
		}
		if(nTotal > 1000000){
			nMaterai = 6000;
		}
*/
        nMaterai = 0;
		rek.setMaterai(nMaterai);
		nGrand = nTotal + nMaterai;
		rek.setTotal(nGrand);
		return rek;
	}
	
	public static String getStringRekening(Rekening Rek, Context context){
		Db_Helper db = new Db_Helper(context);
		String msg = "";
		try{
			db.open();
			String Idlgn = Rek.getIdlgn();
			Cursor cursor = db.getSingleCustRek(Idlgn);
			if(cursor.getCount()>0){
				cursor.moveToFirst();
				String Th = cursor.getString(1).trim().substring(0, 4);
				String Bl = cursor.getString(1).trim().substring(4, 6);
				
				String BlThPakai = NamaBulan(Integer.parseInt(Bl)) + " " + Th;
				String BlThBayar = GantiBlTh(Bl,Th,1); //1 Bulan Maju
				String BlThLalu = GantiBlTh(Bl,Th,-1); //1 Bulan Mundur

				String StLalu = cursor.getString(2);
				String StKini = cursor.getString(3);
				String Pakai = String.valueOf(Double.parseDouble(StKini)-Double.parseDouble(StLalu));
				String TglBaca = cursor.getString(4);
				String KdPm = cursor.getString(6);
				String NamaPm = cursor.getString(7);
				String Catatan = cursor.getString(5);
				
				NumberFormat nf = NumberFormat.getInstance();
				//String Total = nf.format(Rek.getTotal() + Rek.getTgk());
				String Rp = nf.format(Rek.getTotal());
				String Tgk = nf.format(Rek.getTgk());
				
				msg = "\n\nPemberitahuan \nPencatatan Meter Air \n";
		        msg += "PUDAM BOYOLALI \nKAB BOYOLALI \n\n";
		        msg += "Pemakaian Air : \n"+BlThPakai+" \n";
		        msg += "Pembayaran Rekening : \n"+BlThBayar+" \n\n";
		        msg += "Nomor Kontrak : "+Idlgn+" \n";
		        msg += "Stand Meter \n"+BlThLalu+" : "+StLalu+" M3\n";
		        msg += "Stand Meter \n"+BlThPakai+" : "+StKini+" M3\n";
		        msg += "Pemakaian : "+Pakai+" M3 \n";
		        msg += "Tanggal Pembacaan : "+TglBaca+"\n\n";
		        
		        if(Rek.getTgk() > 0){
		        	msg += "Prakiraan Pembayaran \nRekening Bulan "+BlThBayar+": \nRp. "+Rp+" + Tunggakan : \nRp. "+Tgk+" \n";
		        }else{
		        	msg += "Prakiraan Pembayaran \nRekening Bulan "+BlThBayar+": \nRp. "+Rp+" \n";
		        }
		        msg += "Petugas : "+KdPm+"-"+NamaPm+"\n";
		        msg += "Kode Catatan : "+Catatan+"\n\n";
		        msg += "UNTUK INFORMASI, KELUHAN, PENGADUAN, GANGGUAN, LAPOR ANGKA " +
		        		"HUBUNGI CUSTOMER SERVICE PDAM KUTAI KARTANEGARA \n";
		        msg += "0511-3252541 \n\n\n\n";
			}
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR_REK", ex.toString(), context);
		}finally{
			db.close();
		}
		
		
        return msg;
	}
	
	private static String GantiBlTh(String Bl, String Th, int i){
		int Bln = Integer.parseInt(Bl)+i;
		int Thn = Integer.parseInt(Th);
		if(Bln > 12){
			Thn = Thn + 1;
			Bln = 1;
		}
		String NmBln =  NamaBulan(Bln);
		String StrThn = String.valueOf(Thn);
		return NmBln + " " + StrThn;
	}
	
	private static String NamaBulan(int nBln){
		String NmBulan = "";
		switch(nBln){
			case 1:
				NmBulan = "Januari";
				break;
			case 2:
				NmBulan = "Februari";
				break;
			case 3:
				NmBulan = "Maret";
				break;
			case 4:
				NmBulan = "April";
				break;
			case 5:
				NmBulan = "Mei";
				break;
			case 6:
				NmBulan = "Juni";
				break;
			case 7:
				NmBulan = "Juli";
				break;
			case 8:
				NmBulan = "Agustus";
				break;
			case 9:
				NmBulan = "September";
				break;
			case 10:
				NmBulan = "Oktober";
				break;
			case 11:
				NmBulan = "Nopember";
				break;
			case 12:
				NmBulan = "Desember";
				break;
			
		}
		return NmBulan;
	}
}
