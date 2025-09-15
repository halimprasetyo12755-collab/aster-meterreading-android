package com.tiza.pdam.meterreading;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.preference.PreferenceManager;

import androidx.appcompat.app.AppCompatActivity;
import com.tiza.pdam.meterreading.common.AccountHelper;

public class Splash_Activity extends AppCompatActivity {

    private static final Set<String> ListImeiBolehRoot = new HashSet<String>(Arrays.asList(
            new String[]{"353328051066999", "860365025747938", "860365025747946"}));
    private AccountHelper accHelper;
    public static String FolderUtama = "MeterReader";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_splash);
        accHelper = new AccountHelper(this);

        PreferenceManager.setDefaultValues(this, R.xml.preferences, false);
    }

    @Override
    public void onStart() {
        super.onStart();

        File dirUtama = new File(Environment.getExternalStorageDirectory() + "/" + FolderUtama + "/DataBase");
        if (!dirUtama.isDirectory()) {
            dirUtama.mkdirs();
        }
        cekAccount();
        /*
		if(ListImeiBolehRoot.contains(accHelper.getMyPhoneImei())){
			cekAccount();
		}else{
			cekRoot();
		}
         */
    }

    private void cekAccount() {
        if (accHelper.cekAccount() > 0) {
            Intent intent = new Intent(Splash_Activity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Intent intent = new Intent(Splash_Activity.this, Login_Activity.class);
            startActivity(intent);
            finish();
        }
    }

    private void cekRoot() {
        new AsyncTask<String, Integer, Integer>() {
            @Override
            protected Integer doInBackground(String... params) {
                return accHelper.checkrootcommand("");
            }

            @Override
            protected void onPostExecute(Integer msg) {
                if (msg == 0) {
                    Builder builder = new Builder(Splash_Activity.this);
                    builder.setMessage("Perangkat Anda Tidak Boleh Di Root");
                    builder.setCancelable(true);
                    builder.setPositiveButton("Exit", new DialogInterface.OnClickListener() {

                        public void onClick(DialogInterface dialog, int which) {
                            // TODO Auto-generated method stub
                            Splash_Activity.this.finish();
                        }

                    });
                    AlertDialog dialog = builder.create();
                    dialog.show();
                } else {
                    cekAccount();
                }
            }
        }.execute(null, null, null);
    }
}
