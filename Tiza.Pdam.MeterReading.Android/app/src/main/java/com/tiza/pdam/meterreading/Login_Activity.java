package com.tiza.pdam.meterreading;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import org.json.JSONArray;
import org.json.JSONObject;
import android.accounts.Account;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.app.AlertDialog.Builder;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.tiza.pdam.meterreading.common.AccountHelper;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import android.view.Window;

public class Login_Activity extends AppCompatActivity {

    private EditText editTextUname;
    private TextView txtlVersion;
    private EditText editTextPwd;
    private Button buttonLogin;
    private String Koneksi = "internet";
    private ProgressDialog pd;
    private AccountHelper accHelper;

    @Override
    public void onStart() {
        super.onStart();
        PackageInfo pInfo = null;
        try {
            pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String version = pInfo.versionName;
        txtlVersion.setText(version);

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.AppTheme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_login);

        accHelper = new AccountHelper(this);
        //GradientDrawable bg = (GradientDrawable) getResources().getDrawable(R.drawable.actionbar_gradient);
        //getSupportActionBar().setBackgroundDrawable(bg);

        editTextUname = (EditText) this.findViewById(R.id.editTextKode);
        editTextPwd = (EditText) this.findViewById(R.id.editTextNama);
        buttonLogin = (Button) this.findViewById(R.id.buttonLogin);
        txtlVersion = (TextView) this.findViewById(R.id.txtlVersion);

        buttonLogin.setOnClickListener(new OnClickListener() {

            public void onClick(View arg0) {
                Builder pilih = new Builder(Login_Activity.this);
                pilih.setTitle("Pilihan Koneksi");
                pilih.setItems(new String[]{"Internet", "Local"}, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which) {
                            case 0:
                                Koneksi = "internet";
                                new GetAsyncCariUser().execute(editTextUname.getText().toString(), editTextPwd.getText().toString());
                                break;
                            case 1:
                                Koneksi = "lokal";
                                new GetAsyncCariUser().execute(editTextUname.getText().toString(), editTextPwd.getText().toString());
                                break;
                        }
                    }
                });
                AlertDialog dialog = pilih.create();
                dialog.show();
                new GetAsyncZonaPM().execute(editTextUname.getText().toString());

            }

        });
    }

    private String getPesan(String cjson) {
        try {
            JSONObject c = new JSONObject(cjson);
            String pesan = c.getString("pesan");
            if (pesan.equals("ok")) {
                return "ok";
            } else {
                return "gagal";
            }
        } catch (Exception ex) {
            return "gagal";
        }

    }

    private void showProgress() {
        pd = new ProgressDialog(this);
        pd.setTitle("Processing...");
        pd.setMessage("Checking User...");
        pd.setCancelable(false);
        pd.setIndeterminate(true);
        pd.show();
    }

    private String getKeterangan(String cjson) {
        try {
            JSONObject c = new JSONObject(cjson);
            String pesan = c.getString("keterangan");
            return pesan;
        } catch (Exception ex) {
            return "";
        }

    }

    private String getZonaPM(String kd_catat) throws IOException {
        InputStream is = null;
        String Ip_Address = "";
        if (Koneksi.equals("internet")) {
//			Ip_Address = "tiza-solution.ddns.net";
            //Ip_Address = "103.229.162.11";
            Ip_Address = "36.82.105.84";
        } else {
            Ip_Address = "192.168.1.3";
        }
        try {
            URL url = new URL("http://" + Ip_Address + ":6446/boyolali/download_zona_pm.php?pm=" + kd_catat);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setReadTimeout(60 * 1000); //60 Detik
            conn.setConnectTimeout(60 * 1000); //60 Detik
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
            return stringBuffer.toString();
        } catch (Exception ex) {
            return ex.getMessage();
        } finally {
            if (is != null) {
                is.close();
            }
        }
    }

    private String getUser(String username, String password) throws IOException {
        InputStream is = null;
        String Ip_Address = "";
        if (Koneksi.equals("internet")) {
//			Ip_Address = "tiza-solution.ddns.net";
            //Ip_Address = "103.229.162.11";
            Ip_Address = "36.82.105.84";
        } else {
            Ip_Address = "192.168.1.3";
        }
        try {
            URL url = new URL("http://" + Ip_Address + ":6446/boyolali/cek_user_pm.php?aksi=login&username=" + username + "&password=" + password);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setReadTimeout(60 * 1000); //60 Detik
            conn.setConnectTimeout(60 * 1000); //60 Detik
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
            return stringBuffer.toString();
        } finally {
            if (is != null) {
                is.close();
            }
        }
    }

    private void deletezona() {
        Db_Helper dbHelp = new Db_Helper(this);
        try {
            dbHelp.open();
            dbHelp.deleteZona();
            //dbHelp.InsertReader(Pm, Nama,Tipe);
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR", ex.toString(), this);
        }

    }

    private void doZona(String zona) {
        Db_Helper dbHelp = new Db_Helper(this);
        try {
            dbHelp.open();
            dbHelp.insertZona(zona);
            //dbHelp.InsertReader(Pm, Nama,Tipe);
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR", ex.toString(), this);
        }
    }

    private void doLogin(String Pm, String Nama, String Pwd, String Tipe, String rekanan) {
        //DeleteAll();
        Account acc = accHelper.CreateSyncAccount(Login_Activity.this, Pm, Pwd);
        if (acc != null) {
            Db_Helper dbHelp = new Db_Helper(this);
            try {
                dbHelp.open();
                dbHelp.insertPm(editTextUname.getText().toString(), Nama, Pm, "-", rekanan);
                //dbHelp.InsertReader(Pm, Nama,Tipe);
            } catch (Exception ex) {
                DialogHelper.ShowDialog("ERROR", ex.toString(), this);
            } finally {
                dbHelp.close();
                Intent intent = new Intent(Login_Activity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        }
    }

    private class GetAsyncZonaPM extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            showProgress();
        }

        @Override
        protected String doInBackground(String... params) {
            try {
                return getZonaPM(params[0]);
            } catch (IOException e) {
                return "Error";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            pd.dismiss();
            final String dataPackage = result;
//				String pesan = getPesan(dataPackage);
//				if(pesan.equals("ok")){
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        JSONArray c = new JSONArray(dataPackage);
                        deletezona();
                        for (int i = 0; i < c.length(); i++) {
                            JSONObject rec = c.getJSONObject(i);
                            final String s = rec.getString("zona");
                            doZona(s);
                        }
//							final String Kode = c.getString("zona");
//							doLogin(Kode,Nama,"",Admin,Rekanan);
                    } catch (Exception e) {
                        String s = e.getMessage();
                    }
                }
            });
            /*				}else{
					Builder builder = new Builder(Login_Activity.this);
					builder.setMessage(getKeterangan(dataPackage));
					builder.setCancelable(true);
					builder.setPositiveButton("OK", null);
					AlertDialog dialog = builder.create();
					dialog.show();
             */

        }

    }

    private class GetAsyncCariUser extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            showProgress();
        }

        @Override
        protected String doInBackground(String... params) {
            try {
                return getUser(params[0], params[1]);
            } catch (IOException e) {
                return "Error";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            pd.dismiss();
            if (result == "Error") {
                Builder builder = new Builder(Login_Activity.this);
                builder.setMessage("Server Tidak Merespon");
                builder.setCancelable(true);
                builder.setPositiveButton("OK", null);
                AlertDialog dialog = builder.create();
                dialog.show();
            } else {
                final String dataPackage = result;
                String pesan = getPesan(dataPackage);
                if (pesan.equals("ok")) {
                    runOnUiThread(new Runnable() {
                        public void run() {
                            try {
                                JSONObject c = new JSONObject(dataPackage);
                                final String Kode = c.getString("kode");
                                final String Nama = c.getString("nama");
                                final String Admin = c.getString("tipe");
                                final String Rekanan = c.getString("rkn");
                                doLogin(Kode, Nama, "", Admin, Rekanan);
                            } catch (Exception e) {
                                Toast.makeText(Login_Activity.this, e.toString(), Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                } else {
                    Builder builder = new Builder(Login_Activity.this);
                    builder.setMessage(getKeterangan(dataPackage));
                    builder.setCancelable(true);
                    builder.setPositiveButton("OK", null);
                    AlertDialog dialog = builder.create();
                    dialog.show();
                }
            }
        }
    }
}
