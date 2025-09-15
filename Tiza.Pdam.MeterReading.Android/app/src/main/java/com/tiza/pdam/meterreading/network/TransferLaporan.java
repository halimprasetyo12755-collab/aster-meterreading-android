package com.tiza.pdam.meterreading.network;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import com.tiza.pdam.meterreading.Menu_Laporan;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Environment;
import androidx.fragment.app.Fragment;

public class TransferLaporan {

    private Context context;
    private SettingHelper settingHelper;
    private String IpAddr, Port;
    private String IpFtp, PortFtp, UserFtp, PwdFtp, WebFolder;
    private ProgressDialog pd;
    //private String WebFolder = "meter_read";
    private Fragment fragment;

    private String KritLaporan;
    private String NoDS;
    private String Koordinat;
    private String Catatan;
    private String KdPelapor;
    private String NmFoto;

    public String getNmFoto() {
        return NmFoto;
    }

    public void setNmFoto(String nmFoto) {
        NmFoto = nmFoto;
    }

    public String getKdPelapor() {
        return KdPelapor;
    }

    public void setKdPelapor(String kdPelapor) {
        KdPelapor = kdPelapor;
    }

    public String getCatatan() {
        return Catatan;
    }

    public void setCatatan(String catatan) {
        Catatan = catatan;
    }

    public String getKoordinat() {
        return Koordinat;
    }

    public void setKoordinat(String koordinat) {
        Koordinat = koordinat;
    }

    public String getKritLaporan() {
        return KritLaporan;
    }

    public void setKritLaporan(String kritLaporan) {
        KritLaporan = kritLaporan;
    }

    public String getNoDS() {
        return NoDS;
    }

    public void setNoDS(String noDS) {
        NoDS = noDS;
    }

    public TransferLaporan(Context context, Fragment fragment) {
        this.context = context;
        this.settingHelper = new SettingHelper(context);
        this.fragment = fragment;
    }

    private void showProgress() {
        pd = new ProgressDialog(context);
        pd.setTitle("Processing...");
        pd.setMessage("Uploading Data...");
        pd.setCancelable(true);
        pd.show();
    }

    private void setNetworkSetting(boolean isInternet) {
        UserFtp = settingHelper.getUsernameFTP();
        PwdFtp = settingHelper.getPasswordFTP();
        if (isInternet) {
            IpAddr = settingHelper.getIpPublic();
            Port = settingHelper.getPortPublic();
            IpFtp = settingHelper.getIpPublicFTP();
            PortFtp = settingHelper.getPortPublicFTP();
            WebFolder = settingHelper.getWebFolder();
        } else {
            IpAddr = settingHelper.getIpLocal();
            Port = settingHelper.getPortLocal();
            IpFtp = settingHelper.getIpLocalFTP();
            PortFtp = settingHelper.getPortLocalFTP();
            WebFolder = settingHelper.getWebFolder();
        }
    }

    public void startUpload() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage("Pilih jalur komunikasi data?")
                .setPositiveButton("Internet", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        setNetworkSetting(true);
                        doUpload();
                    }
                })
                .setNegativeButton("Local", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        setNetworkSetting(false);
                        doUpload();
                    }
                });
        builder.create();
        builder.show();
    }

    private void doUpload() {
        new AsyncTask<String, Integer, String[]>() {

            @Override
            protected void onPreExecute() {
                showProgress();
            }

            @Override
            protected String[] doInBackground(String... params) {
                String[] KirimData = KirimData();
                if (KirimData[0] == "1") {
                    File cFile = new File(Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/Laporan/" + NmFoto);
                    String[] FTPMsg = FTPHelper.sentFTPFileLap(cFile, UserFtp, PwdFtp, IpFtp, Integer.parseInt(PortFtp));
//	        		KirimData[1] = KirimData[1] + "FTP Message : " + FTPMsg[1];
                    KirimData[1] = "FTP Message : " + FTPMsg[1];
                }
                return KirimData;
            }

            @Override
            protected void onPostExecute(String[] msg) {
                pd.dismiss();
                DialogHelper.ShowDialog("PESAN_UPLOAD", msg[1], context);
                ((Menu_Laporan) fragment).KosongLap();
            }
        }.execute(null, null, null);
    }

    private String[] KirimData() {
        String[] Pesan = new String[2];
        InputStream is = null;
        try {
            URL url = new URL("http://" + IpAddr + ":" + Port + "/" + WebFolder + "/upload_lap_baca.php");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setReadTimeout(60 * 1000); //60 Detik
            conn.setConnectTimeout(60 * 1000); //60 Detik
            conn.setRequestMethod("POST");
            conn.setDoInput(true);
            conn.setDoOutput(true);

            List<String> params = new ArrayList<>();
            params.add("idlgn=" + URLEncoder.encode(NoDS, "UTF-8"));
            params.add("kode=" + URLEncoder.encode(KritLaporan, "UTF-8"));
            params.add("tgl=" + URLEncoder.encode(DialogHelper.getNowDateTime(), "UTF-8"));
            params.add("ket=" + URLEncoder.encode(Catatan, "UTF-8"));
            params.add("koord=" + URLEncoder.encode(Koordinat, "UTF-8"));
            params.add("pelapor=" + URLEncoder.encode(KdPelapor, "UTF-8"));
            params.add("nmfoto=" + URLEncoder.encode(NmFoto, "UTF-8"));

            OutputStream os = conn.getOutputStream();
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
            writer.write(String.join("&", params));
            writer.close();

            conn.connect();
            is = conn.getInputStream();

            BufferedReader inputReader = new BufferedReader(new InputStreamReader(is));
            String inputString;
            StringBuffer stringBuffer = new StringBuffer();
            while ((inputString = inputReader.readLine()) != null) {
                stringBuffer.append(inputString);
            }

            Pesan[0] = "1";
            Pesan[1] = stringBuffer.toString();
            return Pesan;
        } catch (Exception ex) {
            Pesan[0] = "0";
            Pesan[1] = ex.getMessage();
            return Pesan;
        }
    }

}
