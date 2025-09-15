package com.tiza.pdam.meterreading.common;

import java.io.File;
import java.text.NumberFormat;
import java.util.Calendar;

import com.jeremyfeinstein.slidingmenu.lib.app.SlidingFragmentActivity;
import com.tiza.pdam.meterreading.database.Db_Helper;
import com.tiza.pdam.meterreading.R;

import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Environment;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

public class DialogHelper {

    public static void ShowDialog(String Title, String Pesan, Context context) {
        Builder builder1 = new Builder(context);
        builder1.setTitle(Title);
        builder1.setMessage(Pesan);
        builder1.setCancelable(true);
        builder1.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        AlertDialog dialog = builder1.create();
        dialog.show();
    }

    public static void showPilihFoto(final Context context, final String Idlgn) {
        Builder builder = new Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View vw = inflater.inflate(R.layout.layout_pilih_foto, null);
        final LinearLayout blthLayout = (LinearLayout) vw.findViewById(R.id.blthLayout);
        final Spinner spinJenis = (Spinner) vw.findViewById(R.id.spinJenis);

        spinJenis.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                    int pos, long arg3) {
                // TODO Auto-generated method stub
                switch (pos) {
                    case 0:
                        blthLayout.setVisibility(View.GONE);
                        break;
                    case 1:
                        blthLayout.setVisibility(View.VISIBLE);
                        break;
                    case 2:
                        blthLayout.setVisibility(View.VISIBLE);
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }

        });
        final Spinner spinBulan = (Spinner) vw.findViewById(R.id.spinBulan);
        final EditText edTahun = (EditText) vw.findViewById(R.id.edTahun);
        edTahun.setText(getYear());

        builder.setView(vw)
                .setPositiveButton("PROSES", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        createFolderTmp();
                        String BlTh = getTahunBulan(spinBulan.getSelectedItemPosition() + 1, edTahun.getText().toString());
                        showDownloadFotoDialog(context, Idlgn, BlTh, spinJenis.getSelectedItemPosition());
                    }
                });
        builder.create();
        builder.show();
    }

    public static void showPilihFotoMap(final Context context, final String Idlgn) {
        Builder builder = new Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View vw = inflater.inflate(R.layout.layout_pilih_foto, null);
        final LinearLayout blthLayout = (LinearLayout) vw.findViewById(R.id.blthLayout);
        final Spinner spinJenis = (Spinner) vw.findViewById(R.id.spinJenis);

        spinJenis.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                    int pos, long arg3) {
                // TODO Auto-generated method stub
                switch (pos) {
                    case 0:
                        blthLayout.setVisibility(View.GONE);
                        break;
                    case 1:
                        blthLayout.setVisibility(View.VISIBLE);
                        break;
                    case 2:
                        blthLayout.setVisibility(View.VISIBLE);
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }

        });
        final Spinner spinBulan = (Spinner) vw.findViewById(R.id.spinBulan);
        final EditText edTahun = (EditText) vw.findViewById(R.id.edTahun);
        edTahun.setText(getYear());

        builder.setView(vw)
                .setPositiveButton("PROSES", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        createFolderTmp();
                        String BlTh = getTahunBulan(spinBulan.getSelectedItemPosition() + 1, edTahun.getText().toString());
                        showDownloadFotoDialogMap(context, Idlgn, BlTh, spinJenis.getSelectedItemPosition());
                    }
                });
        builder.create();
        builder.show();
    }

    private static void createFolderTmp() {
        File cFolder = new File(Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama);
        if (!cFolder.isDirectory()) {
            cFolder.mkdir();
        }

        File cFolder1 = new File(Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/Tmp");
        if (!cFolder1.isDirectory()) {
            cFolder1.mkdir();
        }

        File cFolderGTech = new File(Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/Tmp/Gtech");
        if (!cFolderGTech.isDirectory()) {
            cFolderGTech.mkdir();
        }

        File cFolderPm = new File(Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/Tmp/Pm");
        if (!cFolderPm.isDirectory()) {
            cFolderPm.mkdir();
        }
    }

    public static String getTahunBulan(int Bln, String Thn) {
        String Bl = "";
        if (Bln > 9) {
            Bl = String.valueOf(Bln);
        } else {
            Bl = "0" + String.valueOf(Bln);
        }
        return Thn + Bl;
    }

    public static void showDownloadFotoDialogMap(Context context, String Idlgn, String BlTh, int Jns) {
        Builder builder = new Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View vw = inflater.inflate(R.layout.layout_download_foto, null);
        ImageView img = (ImageView) vw.findViewById(R.id.imgFotoDialog);
        ProgressBar progress = (ProgressBar) vw.findViewById(R.id.progressImage);
        TextView txtPesan = (TextView) vw.findViewById(R.id.txtPesan);
        img.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);

        builder.setView(vw)
                .setPositiveButton("CLOSE", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        // sign in the user ...
                    }
                });
        builder.create();
        builder.show();

        DownloadImageHelper downHelper = new DownloadImageHelper(context);
        downHelper.startDownloadImage(img, progress, Idlgn, BlTh, Jns, txtPesan);
    }

    public static void showDownloadFotoDialog(Context context, String Idlgn, String BlTh, int Jns) {
        Builder builder = new Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View vw = inflater.inflate(R.layout.layout_download_foto, null);
        ImageView img = (ImageView) vw.findViewById(R.id.imgFotoDialog);
        ProgressBar progress = (ProgressBar) vw.findViewById(R.id.progressImage);
        TextView txtPesan = (TextView) vw.findViewById(R.id.txtPesan);
        img.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);

        builder.setView(vw)
                .setPositiveButton("CLOSE", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        // sign in the user ...
                    }
                });
        builder.create();
        builder.show();

        DownloadImageHelper downHelper = new DownloadImageHelper(context);
        downHelper.startDownloadImage(img, progress, Idlgn, BlTh, Jns, txtPesan);
    }

    public static void showFotoDialog(Context context, String Idlgn, String Kode, String BlTh, String Jns, String Pm) {
        Builder builder = new Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View vw = inflater.inflate(R.layout.layout_dialog_foto, null);
        ImageView img = (ImageView) vw.findViewById(R.id.imgFotoDialog);

        builder.setView(vw)
                .setPositiveButton("CLOSE", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        // sign in the user ...
                    }
                });
        builder.create();
        builder.show();

        CameraHelper cam = new CameraHelper(context);
        cam.showPicture(Idlgn, Pm, Jns, Kode, BlTh, img);
    }

    public static void showLogDialog(Context context, String Idlgn) {
        Builder builder = new Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View vw = inflater.inflate(R.layout.layout_log, null);
        TextView logData = (TextView) vw.findViewById(R.id.txtLogData);

        builder.setView(vw)
                .setPositiveButton("CLOSE", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        // sign in the user ...
                    }
                });
        builder.create();
        builder.show();

        String textLog = "";
        Db_Helper db = new Db_Helper(context);
        try {
            db.open();
            Cursor cur = db.getLogIdlgn(Idlgn);
            if (cur != null) {
                cur.moveToFirst();
                while (cur.isAfterLast() == false) {
                    textLog += cur.getString(3) + ":" + cur.getString(1) + ", " + cur.getString(2) + "\n\n";
                    cur.moveToNext();
                }
            }
            logData.setText(textLog);
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR", ex.toString(), context);
            logData.setText(ex.toString());
        } finally {
            db.close();
        }
    }

    public static void showRekDialog(final Context context, final Rekening Rek) {
        Builder builder = new Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View vw = inflater.inflate(R.layout.layout_rekening, null);

        TextView txtLvl1 = (TextView) vw.findViewById(R.id.txtLvl1);
        TextView txtLvl2 = (TextView) vw.findViewById(R.id.txtLvl2);
        TextView txtLvl3 = (TextView) vw.findViewById(R.id.txtLvl3);
        TextView txtLvl4 = (TextView) vw.findViewById(R.id.txtLvl4);
        TextView txtAdm = (TextView) vw.findViewById(R.id.txtAdm);
        TextView txtRetri = (TextView) vw.findViewById(R.id.txtRetri);
        TextView txtMaterai = (TextView) vw.findViewById(R.id.txtMaterai);
        TextView txtLimbah = (TextView) vw.findViewById(R.id.txtLimbah);
        TextView txtTagih = (TextView) vw.findViewById(R.id.txtTagih);
        TextView txtTgk = (TextView) vw.findViewById(R.id.txtTgk);
        TextView txtTotal = (TextView) vw.findViewById(R.id.txtTotal);

        builder.setView(vw)
                .setPositiveButton("CETAK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        String RekString = RekeningHelper.getStringRekening(Rek, context);
                        PrintingHelper printing = new PrintingHelper(context);
                        printing.Printing(RekString);
                    }
                }).setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int id) {
                // sign in the user ...
            }
        });
        builder.create();
        builder.show();

        if (Rek != null) {
            NumberFormat nf = NumberFormat.getInstance();
            txtLvl1.setText("Rp. " + nf.format(Rek.getTrp1()));
            txtLvl2.setText("Rp. " + nf.format(Rek.getTrp2()));
            txtLvl3.setText("Rp. " + nf.format(Rek.getTrp3()));
            txtLvl4.setText("Rp. " + nf.format(Rek.getTrp4()));
            txtAdm.setText("Rp. " + nf.format(Rek.getAdm()));
            txtRetri.setText("Rp. " + nf.format(Rek.getRetri()));
            txtMaterai.setText("Rp. " + nf.format(Rek.getMaterai()));
            txtLimbah.setText("Rp. " + nf.format(Rek.getLimbah()));
            txtTagih.setText("Rp. " + nf.format(Rek.getTotal()));
            txtTgk.setText("Rp. " + nf.format(Rek.getTgk()));
            txtTotal.setText("Rp. " + nf.format(Rek.getTotal() + Rek.getTgk()));
        }

    }

    public static String getYear() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        return String.valueOf(year);
    }

    public static String flipTgl(String Tgl) {
        String day = Tgl.split("-")[0];
        String month = Tgl.split("-")[1];
        String year = Tgl.split("-")[2];
        return year + "-" + month + "-" + day;
    }

    public static String getyyyymmdd() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH) + 1;
        int day = c.get(Calendar.DAY_OF_MONTH);
        String dd = "";
        String mm = "";
        String yy = String.valueOf(year);
        if (day > 9) {
            dd = String.valueOf(day);
        } else {
            dd = "0" + String.valueOf(day);
        }
        if (month > 9) {
            mm = String.valueOf(month);
        } else {
            mm = "0" + String.valueOf(month);
        }
        return yy + "-" + mm + "-" + dd;
    }

    public static String getddmmyy() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH) + 1;
        int day = c.get(Calendar.DAY_OF_MONTH);
        String dd = "";
        String mm = "";
        String yy = String.valueOf(year);
        if (day > 9) {
            dd = String.valueOf(day);
        } else {
            dd = "0" + String.valueOf(day);
        }
        if (month > 9) {
            mm = String.valueOf(month);
        } else {
            mm = "0" + String.valueOf(month);
        }
        return dd + "-" + mm + "-" + yy;
    }

    public static String getmmyyyNow() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH) + 1;

        String mm = "";
        String yy = String.valueOf(year);
        if (month > 9) {
            mm = String.valueOf(month);
        } else {
            mm = "0" + String.valueOf(month);
        }
        return yy + mm;
    }

    public static String getNowDateTime() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH) + 1;
        int day = c.get(Calendar.DAY_OF_MONTH);
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);
        int second = c.get(Calendar.SECOND);

        String dd = "";
        String mm = "";
        String hh = "";
        String mn = "";
        String ss = "";

        String yy = String.valueOf(year);
        if (day > 9) {
            dd = String.valueOf(day);
        } else {
            dd = "0" + String.valueOf(day);
        }
        if (month > 9) {
            mm = String.valueOf(month);
        } else {
            mm = "0" + String.valueOf(month);
        }
        if (hour > 9) {
            hh = String.valueOf(hour);
        } else {
            hh = "0" + String.valueOf(hour);
        }
        if (minute > 9) {
            mn = String.valueOf(minute);
        } else {
            mn = "0" + String.valueOf(minute);
        }
        if (second > 9) {
            ss = String.valueOf(second);
        } else {
            ss = "0" + String.valueOf(second);
        }
        //return dd+"-"+mm+"-"+yy+" "+hh+":"+mn+":"+ss;
        return yy + "-" + mm + "-" + dd + " " + hh + ":" + mn + ":" + ss;
    }

    public static String getKodeString(int Kode) {
        String cKode = "";
        switch (Kode) {
            case 1:
                cKode = "BM";
                break;
            case 2:
                cKode = "CU";
                break;
            case 3:
                cKode = "BM";
                break;
        }
        return cKode;
    }

    public static void showSettingsAlert(final Context context) {
        Builder alertDialog = new Builder(context);
        alertDialog.setTitle("GPS is settings");
        alertDialog.setMessage("GPS is not enabled. Do you want to go to settings menu?");
        alertDialog.setPositiveButton("Settings", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                context.startActivity(intent);
            }
        });
        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        alertDialog.show();
    }
}
