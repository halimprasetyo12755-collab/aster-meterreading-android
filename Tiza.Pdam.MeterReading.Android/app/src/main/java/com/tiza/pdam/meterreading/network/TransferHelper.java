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

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import com.jeremyfeinstein.slidingmenu.lib.app.SlidingFragmentActivity;
import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.DeviceInfo;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import com.tiza.pdam.meterreading.common.DeviceInfo;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothClass;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Environment;
import android.view.DragEvent;

public class TransferHelper {

    private Context context;
    private SettingHelper settingHelper;
    private String IpAddr, Port;
    private String IpFtp, PortFtp, UserFtp, PwdFtp, WebFolder;

    private Db_Helper db;
    private ProgressDialog pd;

    public TransferHelper(Context context) {
        this.context = context;
        this.settingHelper = new SettingHelper(context);
        this.db = new Db_Helper(context);
    }

    private void showProgress(int max) {
        pd = new ProgressDialog(context);
        pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        pd.setMessage("Uploading...");
        pd.setCancelable(true);
        pd.setMax(max);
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

    public void startUploadSync(final int JmlData, final Cursor cur) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage("Pilih jalur komunikasi data?")
                .setPositiveButton("Internet", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        doUploadSync(JmlData, cur, true);
                    }
                })
                .setNegativeButton("Local", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        doUploadSync(JmlData, cur, false);
                    }
                });
        builder.create();
        builder.show();
    }

    public void doUploadSync(final int JmlData, final Cursor cur, final boolean isInternet) {
        new AsyncTask<String, Integer, String[]>() {

            @Override
            protected void onPreExecute() {
                showProgress(JmlData);
            }

            @Override
            protected String[] doInBackground(String... params) {
                return doSyncBulk(cur, isInternet, true);
            }

            @Override
            protected void onPostExecute(String[] msg) {
                pd.dismiss();
                DialogHelper.ShowDialog("PESAN_UPLOAD", msg[1], context);
            }
        }.execute(null, null, null);
    }

    private void setPesanDialog(final String Pesan) {
        ((SlidingFragmentActivity) context).runOnUiThread(new Runnable() {
            public void run() {
                pd.setMessage(Pesan);
            }
        });
    }

    private void setProgressDialog(final int progress) {
        ((SlidingFragmentActivity) context).runOnUiThread(new Runnable() {
            public void run() {
                pd.setProgress(progress);
            }
        });
    }

    public String[] doSyncBulk(Cursor c, boolean isInternet, boolean Progress) {
        DeviceInfo di = new DeviceInfo(this.context);
        setNetworkSetting(isInternet);
        String[] val = new String[2];
        int JmlData = 0;
        int JmlMeter = 0;
        int JmlRumah = 0;
        int Jml = 1;
        String deviceName = "Unknown";
        try {
            deviceName = di.getDeviceName();
        } catch (Exception ex) {
            // do nothing
        }

        String deviceImei = "Unknown";
        try {
            deviceImei = di.getDeviceImei();
        } catch (Exception ex) {
            // do nothing
        }

        String devicePhoneNo = "Unknown";
        try {
            devicePhoneNo = di.getDevicePhoneNo();
        } catch (Exception ex) {
            // do nothing
        }

        if (c != null) {
            boolean Dt = false, Mtr = false, Rmh = false;;
            c.moveToFirst();
            while (c.isAfterLast() == false) {

                String Idlgn = c.getString(0);
                String Stand = c.getString(1);
                String BlTh = c.getString(2);
                String Pm = c.getString(3);
                String KdCtt = c.getString(4);
                String TgCtt = c.getString(5);
                String Koord = c.getString(6);
                String[] Coord = Koord.split(",");
                String Koord_x;
                String Koord_y;

                if (Coord.length > 1) {
                    Koord_x = Coord[0];
                    Koord_y = Coord[1];

                } else {
                    Koord_x = "";
                    Koord_y = "";
                }
                String St = c.getString(7);
                String KodeRead = DialogHelper.getKodeString(Integer.parseInt(St));
                String cRbm = c.getString(8);
                String Stand2 = c.getString(9);

                if (Progress) {
                    setPesanDialog("Uploading Data... (" + Idlgn + ")");
                }
                String[] PesanJson = this.doUploadHasilBaca(Idlgn, BlTh, Stand, KdCtt, Pm, TgCtt, Koord_x, Koord_y, St, cRbm, deviceName, deviceImei, devicePhoneNo, Stand2);

                if (PesanJson[0] == "1") {
                    try {
                        JSONArray arrJson = new JSONArray(PesanJson[1]);
                        JSONObject json = arrJson.getJSONObject(0);
                        int StData = json.getInt("st");
                        //String Ket = json.getString("ket");

                        if (StData > 0) {
                            JmlData += 1;
                            Dt = true;
                            insertLog(Idlgn, DialogHelper.getNowDateTime(), "Data berhasil dikirim.", "DATA");

                            //Sending Foto Meter Bacaan
                            String dirUtama = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama;
                            String FileMeter = Idlgn + "-" + KodeRead + "-" + BlTh + "-M.jpg";
                            File cFileMtr = new File(dirUtama + "/" + FileMeter);
                            if (cFileMtr.isFile()) {
                                if (Progress) {
                                    setPesanDialog("Uploading Foto Meter... (" + Idlgn + ")");
                                }
                                if (settingHelper.getIsUseFTP()) {
                                    String[] FtpMeter = FTPHelper.sentFTPFile(Idlgn, false, BlTh, cFileMtr, UserFtp, PwdFtp, IpFtp, Integer.parseInt(PortFtp));
                                    if (FtpMeter[0] == "1") {
                                        JmlMeter += 1;
                                        Mtr = true;
                                    }
                                    insertLog(Idlgn, DialogHelper.getNowDateTime(), FtpMeter[1], "METER");
                                } else {
                                    String[] psnMeter = sentImageviaWeb(cFileMtr);
                                    if (psnMeter[0] == "1") {
                                        JmlMeter += 1;
                                        Mtr = true;
                                    }
                                    insertLog(Idlgn, DialogHelper.getNowDateTime(), psnMeter[1], "METER");
                                }
                            } else {
                                Mtr = true;
                                insertLog(Idlgn, DialogHelper.getNowDateTime(), "Foto meter tidak ada.", "METER");
                            }

                            //Sending Foto Rumah Bacaan
                            String FileRumah = Idlgn + "-" + KodeRead + "-" + BlTh + "-R.jpg";
                            File cFileRmh = new File(dirUtama + "/" + FileRumah);
                            if (cFileRmh.isFile()) {
                                if (Progress) {
                                    setPesanDialog("Uploading Foto Rumah... (" + Idlgn + ")");
                                }
                                if (settingHelper.getIsUseFTP()) {
                                    String[] FtpRumah = FTPHelper.sentFTPFile(Idlgn, true, BlTh, cFileRmh, UserFtp, PwdFtp, IpFtp, Integer.parseInt(PortFtp));
                                    if (FtpRumah[0] == "1") {
                                        JmlRumah += 1;
                                        Rmh = true;
                                    }
                                    insertLog(Idlgn, DialogHelper.getNowDateTime(), FtpRumah[1], "RUMAH");
                                } else {
                                    String[] psnRumah = sentImageviaWeb(cFileRmh);
                                    if (psnRumah[0] == "1") {
                                        JmlRumah += 1;
                                        Rmh = true;
                                    }
                                    insertLog(Idlgn, DialogHelper.getNowDateTime(), psnRumah[1], "RUMAH");
                                }
                            } else {
                                Rmh = true;
                                insertLog(Idlgn, DialogHelper.getNowDateTime(), "Foto rumah tidak ada.", "RUMAH");
                            }
                        }

                        if (Dt == true && Mtr == true && Rmh == true) {
                            updateTransState(Idlgn);
                        }
                    } catch (Exception ex) {
                        insertLog(Idlgn, DialogHelper.getNowDateTime(), ex.toString(), "ERROR");
                    }
                }
                if (Progress) {
                    setProgressDialog(Jml);
                }
                c.moveToNext();
                Jml++;
            }

        }

        if (JmlData == 0 && JmlMeter == 0 && JmlRumah == 0) {
            val[1] = "Nothing";
        } else {
            val[1] = String.valueOf(JmlData) + " Data Uploaded. \n";
            val[1] = val[1] + String.valueOf(JmlMeter) + " Foto Meter Uploaded. \n";
            val[1] = val[1] + String.valueOf(JmlRumah) + " Foto Rumah Uploaded. \n";
        }
        return val;
    }

    private void insertLog(String IDLGN, String Tgl, String Ket, String Jns) {
        db.open();
        db.InsertLog(IDLGN, Tgl, Ket, Jns);
        db.close();
    }

    private void updateTransState(String Idlgn) {
        db.open();
        db.updateStTransfer(Idlgn);
        db.close();
    }

    private String[] sentImageviaWeb(File sentFile) {
        String[] val = new String[2];
        try {
            OkHttpClient client = new OkHttpClient();
            MultipartBody.Builder builder = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM);
            RequestBody requestBody = builder.addFormDataPart("uploadedfile", sentFile.getName(), RequestBody.create(MediaType.parse("image/*"), sentFile)).build();
            Request request = new Request.Builder()
                    .url("http://" + IpAddr + ":" + Port + "/" + WebFolder + "/upload_foto.php")
                    .post(requestBody)
                    .build();
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                val[0] = "1";
                val[1] = "Pengiriman dari foto via Web Sukses.";
            } else {
                val[0] = "0";
                val[1] = "Pengiriman dari foto via Web Gagal: " + response.message();
            }
        } catch (Exception ex) {
            val[0] = "0";
            val[1] = ex.toString();
        }
        return val;
    }

    private String[] doUploadHasilBaca(String Idlgn, String Blth, String Stand,
            String KdCtt, String Pm, String TglCtt, String Posx, String Posy, String st, String cRbm, String deviceName,
            String deviceImei, String devicePhoneNo, String stand2) {
        String[] val = new String[2];
        InputStream is = null;
        try {
            URL url = new URL("http://" + IpAddr + ":" + Port + "/" + WebFolder + "/upload_hasil_baca.php");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setReadTimeout(60 * 1000); //60 Detik
            conn.setConnectTimeout(60 * 1000); //60 Detik
            conn.setRequestMethod("POST");
            conn.setDoInput(true);
            conn.setDoOutput(true);

            List<String> params = new ArrayList<>();
            params.add("idlgn=" + URLEncoder.encode(Idlgn, "UTF-8"));
            params.add("blth=" + URLEncoder.encode(Blth, "UTF-8"));
            params.add("stand=" + URLEncoder.encode(Stand, "UTF-8"));
            params.add("kdctt=" + URLEncoder.encode(KdCtt, "UTF-8"));
            params.add("pm=" + URLEncoder.encode(Pm, "UTF-8"));
            params.add("tglctt=" + URLEncoder.encode(TglCtt, "UTF-8"));
            params.add("posx=" + URLEncoder.encode(Posx, "UTF-8"));
            params.add("posy=" + URLEncoder.encode(Posy, "UTF-8"));
            params.add("st=" + URLEncoder.encode(st, "UTF-8"));
            params.add("crbm=" + URLEncoder.encode(cRbm, "UTF-8"));
            params.add("dname=" + URLEncoder.encode(deviceName, "UTF-8"));
            params.add("dimei=" + URLEncoder.encode(deviceImei, "UTF-8"));
            params.add("dphoneno=" + URLEncoder.encode(devicePhoneNo, "UTF-8"));
            params.add("stand2=" + URLEncoder.encode(stand2, "UTF-8"));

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
            val[0] = "1";
            val[1] = stringBuffer.toString();
        } catch (Exception ex) {
            val[0] = "0";
            val[1] = ex.toString();
        } finally {

        }
        return val;
    }

    // The getQuery method is no longer needed after refactoring doUploadHasilBaca
    // private String getQuery(List<NameValuePair> params) throws UnsupportedEncodingException
    // {
    //     StringBuilder result = new StringBuilder();
    //     boolean first = true;
    //
    //     for (NameValuePair pair : params)
    //     {
    //         if (first)
    //             first = false;
    //         else
    //             result.append("&");
    //
    //         result.append(URLEncoder.encode(pair.getName(), "UTF-8"));
    //         result.append("=");
    //         result.append(URLEncoder.encode(pair.getValue(), "UTF-8"));
    //     }
    //     return result.toString();
    // }
}
