package com.tiza.pdam.meterreading;

import java.text.NumberFormat;
import org.json.JSONException;
import org.json.JSONObject;
import com.tiza.pdam.meterreading.common.AccountHelper;
import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.Data_Bacaan;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.Layout_Helper;
import com.tiza.pdam.meterreading.common.Rekening;
import com.tiza.pdam.meterreading.common.RekeningHelper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import com.tiza.pdam.meterreading.network.NetworkHelper;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Environment;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;

public class Menu_Bacameter extends Fragment {

    private Integer intStandLama;
    private Db_Helper db;
    private EditText edIdlgn;
    private TextView txtNama, txtAlamat, txtIdgol, txtNoMeter, txtBlokRbm;
    private TextView txtTglBeban, txtKiniLalu, txtCtt, txtPakai, txtTglBaca;
    private TextView txtTagihan, txtTgk, txtMeter, txtRumah;
    private TextView txtPmSebelum, txtCttSebelum, txtKetTrans, txtSt;
    private ImageView imgStMeter, imgStRumah;
    private ImageButton btnBarcode, btnListCust, btnNext1;
    private Data_Bacaan bc;
    private AccountHelper accHelper;
    private Layout_Helper layoutHelper;
    private SettingHelper settingHelper;
    private CameraHelper cam;
    private NetworkHelper network;
    private AlertDialog thisDialog;
    private Rekening Rek;
    private String TglBeban = "";

    private String dgtPlgn;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_bacameter, container, false);
        DefinisiControl(view);
        db = new Db_Helper(getActivity());
        bc = new Data_Bacaan(getActivity());
        accHelper = new AccountHelper(getActivity());
        // Get SlidingMenu from MainActivity
        MainActivity mainActivity = (MainActivity) getActivity();
        SlidingMenu slidingMenu = mainActivity.getSlidingMenu();

        layoutHelper = new Layout_Helper(getActivity(), slidingMenu);
        cam = new CameraHelper(getActivity());
        network = new NetworkHelper(getActivity(), this);
        settingHelper = new SettingHelper(getActivity());
        bc.EmptyData();
        configureBtnAction();

        searchByBundle();
        return view;
    }

    private void DefinisiControl(View view) {
        btnBarcode = (ImageButton) view.findViewById(R.id.btnBarcode);
        btnListCust = (ImageButton) view.findViewById(R.id.btnListCust);
        btnNext1 = (ImageButton) view.findViewById(R.id.btnNext1);
        imgStMeter = (ImageView) view.findViewById(R.id.imgStMeter);
        imgStRumah = (ImageView) view.findViewById(R.id.imgStRumah);
        edIdlgn = (EditText) view.findViewById(R.id.edIdlgn);
        txtNama = (TextView) view.findViewById(R.id.txtNama);
        txtAlamat = (TextView) view.findViewById(R.id.txtAlamat);
        txtIdgol = (TextView) view.findViewById(R.id.txtIdgol);
        txtNoMeter = (TextView) view.findViewById(R.id.txtNoMeter);
        txtBlokRbm = (TextView) view.findViewById(R.id.txtBlokRbm);
        txtTglBeban = (TextView) view.findViewById(R.id.txtTglBeban);
        txtKiniLalu = (TextView) view.findViewById(R.id.txtKiniLalu);
        txtMeter = (TextView) view.findViewById(R.id.txtMeter);
        setUnderlineText("Foto Meter", txtMeter);
        txtRumah = (TextView) view.findViewById(R.id.txtRumah);
        setUnderlineText("Foto Rumah", txtRumah);

        txtCtt = (TextView) view.findViewById(R.id.txtCtt);
        txtPakai = (TextView) view.findViewById(R.id.txtPakai);
        txtTglBaca = (TextView) view.findViewById(R.id.txtTglBaca);
        txtTagihan = (TextView) view.findViewById(R.id.txtTagihan);
        setUnderlineText("Rp. -", txtTagihan);

        txtTgk = (TextView) view.findViewById(R.id.txtTgk);
        txtPmSebelum = (TextView) view.findViewById(R.id.txtPmSebelum);
        txtCttSebelum = (TextView) view.findViewById(R.id.txtCttSebelum);
        txtKetTrans = (TextView) view.findViewById(R.id.txtKetTrans1);
        txtSt = (TextView) view.findViewById(R.id.txtSt);
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    private void searchByBundle() {
        Bundle args = getArguments();
        if (args != null) {
            String Arg = args.getString("IDLGN");
            //Toast.makeText(getActivity(), "onStart Execute", Toast.LENGTH_LONG).show();
            edIdlgn.setText(Arg);
            searchCustomer();
        }
    }

    private AlertDialog TampilPilihanMore() {
        Builder builder = new Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();
        View vw = inflater.inflate(R.layout.layout_action_more, null);
        Button btnTambah = (Button) vw.findViewById(R.id.btnTambah);
        btnTambah.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                thisDialog.dismiss();
                TambahPelanggan();
            }

        });

        Button btnBarcode = (Button) vw.findViewById(R.id.btnBarcode);
        btnBarcode.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                thisDialog.dismiss();
                Intent intentBarcode = new Intent("com.google.zxing.client.android.SCAN");
                intentBarcode.putExtra("com.google.zxing.client.android.SCAN.SCAN_MODE", "QR_CODE_MODE");
                startActivityForResult(intentBarcode, 7);
            }

        });
        Button btnNoMeter = (Button) vw.findViewById(R.id.btnNoMeter);
        btnNoMeter.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                thisDialog.dismiss();
                cariNoMeter();
            }

        });
        Button btnPeta = (Button) vw.findViewById(R.id.btnPeta);
        btnPeta.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                thisDialog.dismiss();
                Intent intent = new Intent(getActivity(), Map_Activity.class);
                intent.putExtra("IdlgnPeta", edIdlgn.getText().toString());
                startActivity(intent);
            }

        });
        Button btnFtRumah = (Button) vw.findViewById(R.id.btnFtRumah);
        btnFtRumah.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                thisDialog.dismiss();
                DialogHelper.showPilihFoto(getActivity(), bc.getIdlgn());
            }

        });

        builder.setView(vw);
        return builder.create();
    }

    private void configureBtnAction() {

        btnBarcode.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                thisDialog = TampilPilihanMore();
                thisDialog.show();
            }

        });

        btnListCust.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                showListCustomer();
            }

        });

        btnNext1.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {

                if (edIdlgn.getText().length() > 0) {

                    if (edIdlgn.getText().length() < settingHelper.getDigitPelanggan()) {
                        DialogHelper.ShowDialog("ERROR_IDLGN", "No Pelanggan Tidak Valid", getActivity());
                    } else {
                        String[] cekSetup = cekSetup();
                        if (cekSetup[0] == "0") {
                            DialogHelper.ShowDialog("ERROR_SETUP", cekSetup[1], getActivity());
                        } else {
                            String TglNow = DialogHelper.getyyyymmdd();
                            String KdJenis = txtSt.getText().toString().split(":")[1].trim();

                            //Toast.makeText(getActivity(), KdJenis, Toast.LENGTH_LONG).show();
                            if (!KdJenis.equals("CU")) {
                                if (TglNow.equals(TglBeban)) {
                                    StartUrutanBaca();
                                } else {
                                    StartUrutanBaca();
                                    //DialogHelper.ShowDialog("ERROR_TGLBACA", "Pelanggan hanya dapat dibaca pada tanggal " + DialogHelper.flipTgl(TglBeban), getActivity());
                                }
                            } else {
                                StartUrutanBaca();
                            }

                        }
                    }
                } else {
                    DialogHelper.ShowDialog("ERROR_IDLGN", "No Pelanggan Masih Kosong", getActivity());
                }
            }
        });

        txtMeter.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                DialogHelper.showFotoDialog(getActivity(), edIdlgn.getText().toString(), bc.getKode(), bc.getBlTh(), "M", bc.getPm());
            }

        });

        txtRumah.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                DialogHelper.showFotoDialog(getActivity(), edIdlgn.getText().toString(), bc.getKode(), bc.getBlTh(), "R", bc.getPm());
            }

        });

        txtTagihan.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                DialogHelper.showRekDialog(getActivity(), Rek);
            }

        });

        txtKetTrans.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                DialogHelper.showLogDialog(getActivity(), edIdlgn.getText().toString());
            }

        });

        edIdlgn.addTextChangedListener(textWatcher);
    }

    private void StartUrutanBaca() {
        switch (settingHelper.getUrutanBaca()) {
            case 1:
                if (cam.isFotoMeterWajib == 1) {
                    if (cam.isImageExist(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh())) {
                        switchToMenuMeter();
                    } else {
                        cam.TakePictureViaFragment(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh(), 4, this);
                    }
                }
                break;
            case 2:
                if (settingHelper.getIsRumahOptional() == false) {
                    if (cam.isImageExist(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh())) {
                        switchToMenuRumah();
                    } else {
                        cam.TakePictureViaFragment(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh(), 8, this);
                    }
                }
                break;
        }
    }

    private String[] cekSetup() {
        String[] val = new String[2];
        try {
            db.open();
            int tarif = db.getCountTarif();
            int catatan = db.getCountCatatan();
            if (tarif <= 0 || catatan <= 0) {
                val[0] = "0";
                if (tarif <= 0) {
                    val[1] = "Setup tarif belum di download.";
                }
                if (catatan <= 0) {
                    val[1] = "Setup catatan belum di download.";
                }
            } else {
                val[0] = "1";
                val[1] = "";
            }
        } catch (Exception ex) {
            val[0] = "0";
            val[1] = ex.toString();
        } finally {
            db.close();
        }
        return val;
    }

    private void setUnderlineText(String Text, TextView txtView) {
        String udata = Text;
        SpannableString content = new SpannableString(udata);
        content.setSpan(new UnderlineSpan(), 0, udata.length(), 0);
        txtView.setText(content);
    }

    private void showListCustomer() {
        Intent i = new Intent(getActivity(), Menu_List_Customer.class);
        i.putExtra("FILTER", "WHERE 1=1");
        startActivityForResult(i, 1);
    }

    private TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void afterTextChanged(Editable arg0) {
            // TODO Auto-generated method stub

        }

        @Override
        public void beforeTextChanged(CharSequence arg0, int arg1, int arg2,
                int arg3) {
            // TODO Auto-generated method stub

        }

        @Override
        public void onTextChanged(CharSequence arg0, int arg1, int arg2,
                int arg3) {
            // TODO Auto-generated method stub
            if (edIdlgn.length() >= settingHelper.getDigitPelanggan()) {
                searchCustomer();
            }

        }
    };

    public void setCustomerSearch(String Idlgn) {
        //Toast.makeText(getActivity(), "OK "+Idlgn, Toast.LENGTH_LONG).show();
        edIdlgn.setText(Idlgn);
        searchCustomer();
    }

    private void EmptyInfo() {
        edIdlgn.setText("");
        txtNama.setText(": -");
        txtAlamat.setText(": -");
        txtIdgol.setText(": ");
        txtNoMeter.setText(": ");
        txtBlokRbm.setText(": ");
        txtTglBeban.setText(": ");
        txtKiniLalu.setText(": Kini : -, Lalu : -");
        txtCtt.setText(": -");
        txtPakai.setText(": - m3");
        txtTglBaca.setText(": -");
        txtTagihan.setText("Rp. - ");
        txtTgk.setText(": Rp. -");
        txtPmSebelum.setText(": -");
        txtCttSebelum.setText(": -");
        txtKetTrans.setText("-");
        txtSt.setText(": -");
        imgStMeter.setImageResource(android.R.drawable.ic_delete);
        imgStRumah.setImageResource(android.R.drawable.ic_delete);
        bc.EmptyData();
    }

    private void searchCustomer() {
        try {
            db.open();
            Cursor plg = db.getSingleCustomer(edIdlgn.getText().toString());
            if (plg.getCount() > 0) {
                plg.moveToFirst();

                String CStat = "Un";
                switch (plg.getInt(plg.getColumnIndexOrThrow("AKTIF"))) {
                    case 1:
                        CStat = "Br";
                        break;
                    case 2:
                        CStat = "Ak";
                        break;
                    case 3:
                        CStat = "TS";
                        break;
                    case 4:
                        CStat = "TP";
                        break;
                    case 5:
                        CStat = "Bk";
                        break;
                }

                txtNama.setText(": " + plg.getString(plg.getColumnIndexOrThrow("NAMA")) + "(" + CStat + ")");
                txtAlamat.setText(": " + plg.getString(plg.getColumnIndexOrThrow("ALAMAT")));
                txtIdgol.setText(": " + plg.getString(plg.getColumnIndexOrThrow("IDGOL")));
                txtNoMeter.setText(": " + plg.getString(plg.getColumnIndexOrThrow("NO_METER")));
                txtBlokRbm.setText(": " + plg.getString(plg.getColumnIndexOrThrow("BLOK")) + "/" + plg.getString(plg.getColumnIndexOrThrow("RBM")));
                txtTglBeban.setText(": " + plg.getString(plg.getColumnIndexOrThrow("TGL_BEBAN")));

                String s1 = plg.getString(plg.getColumnIndexOrThrow("IS_READ"));
//				txtTgk.setText(": "+plg.getString(plg.getColumnIndexOrThrow("IS_READ")));i
                double m3 = 0;
                if (s1.equals("1")) {
                    txtKiniLalu.setText(": Kini : " + plg.getString(plg.getColumnIndexOrThrow("STAND_BACA")) + ", Lalu : " + plg.getString(plg.getColumnIndexOrThrow("STAND1")));
                    m3 = (int) plg.getDouble(plg.getColumnIndexOrThrow("STAND_BACA")) - (int) plg.getDouble(plg.getColumnIndexOrThrow("STAND1"));
                    txtPakai.setText(": " + String.valueOf((int) m3) + " m3");
                } else {
                    txtKiniLalu.setText(": Kini : - , Lalu : ");
                    txtPakai.setText(": 0 m3");
                }

                // selipkan nilai utk mendapatkan stand lama
                intStandLama = Integer.parseInt(plg.getString(plg.getColumnIndexOrThrow("STAND1")));

                txtCtt.setText(": " + plg.getString(plg.getColumnIndexOrThrow("KD_BACA")));
                txtTglBaca.setText(": " + plg.getString(plg.getColumnIndexOrThrow("TGL_BACA")));
                //txtTagihan.setText("Rp. - ");
                TglBeban = plg.getString(plg.getColumnIndexOrThrow("TGL_BEBAN"));
                setUnderlineText("Rp. - ", txtTagihan);

                txtTgk.setText(": " + plg.getString(plg.getColumnIndexOrThrow("TGK")));
                txtPmSebelum.setText(": " + plg.getString(plg.getColumnIndexOrThrow("PM")));
                txtCttSebelum.setText(": " + plg.getString(plg.getColumnIndexOrThrow("KD_CU")));

                int isread = plg.getInt(plg.getColumnIndexOrThrow("IS_READ"));
                int istrans = plg.getInt(plg.getColumnIndexOrThrow("IS_TRANSFER"));
                String TglTrans = plg.getString(plg.getColumnIndexOrThrow("TGL_TRANSFER"));

                String Ket = "";
                if (isread > 0) {
                    if (istrans > 0) {
                        Ket = "Transfered, " + TglTrans;
                        btnNext1.setEnabled(false);
                    } else {
                        Ket = "Belum Transfer";
                        btnNext1.setEnabled(true);
                    }
                } else {
                    Ket = "-";
                    btnNext1.setEnabled(true);
                }
                setUnderlineText(Ket, txtKetTrans);

                String KodeStr = DialogHelper.getKodeString(plg.getInt(plg.getColumnIndexOrThrow("ST")));
                txtSt.setText(": " + KodeStr);

                if (isread > 0) {
                    HitungTarif(m3, plg.getInt(plg.getColumnIndexOrThrow("RETRI")),
                            plg.getString(plg.getColumnIndexOrThrow("IDGOL")), db,
                            plg.getInt(plg.getColumnIndexOrThrow("TGK")),
                            plg.getInt(plg.getColumnIndexOrThrow("AKTIF")));
                }

                bc.setIdlgn(edIdlgn.getText().toString());
                bc.setBlTh(plg.getString(plg.getColumnIndexOrThrow("BLTH")));
                bc.setKode(KodeStr);
                bc.setPm(accHelper.getKodePmByAccount());
                bc.setStand(plg.getString(plg.getColumnIndexOrThrow("STAND_BACA")));
                bc.setKoordinat(plg.getString(plg.getColumnIndexOrThrow("KOORD_BACA")));

                if (cam.isImageExist(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh())) {
                    Drawable DrawCheck = ContextCompat.getDrawable(getActivity(), R.drawable.check_icon1);
                    imgStMeter.setImageDrawable(DrawCheck);
                } else {
                    imgStMeter.setImageResource(android.R.drawable.ic_delete);
                }

                if (cam.isImageExist(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh())) {
                    Drawable DrawCheck = ContextCompat.getDrawable(getActivity(), R.drawable.check_icon1);
                    imgStRumah.setImageDrawable(DrawCheck);
                } else {
                    imgStRumah.setImageResource(android.R.drawable.ic_delete);
                }
            } else {
                DialogHelper.ShowDialog("Not Found", "Pelanggan Tidak Ditemukan", getActivity());
                EmptyInfo();
            }
        } catch (Exception ex) {
            DialogHelper.ShowDialog("Error", ex.toString(), getActivity());
        } finally {
            db.close();
            InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(
                    Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(edIdlgn.getWindowToken(), 0);
        }
    }

    private void HitungTarif(double Pakai, int isRetri, String Idgol, Db_Helper db, int Tgk, int status) {
        Cursor trf = db.getKomponenTarif(Idgol);
        Cursor cPemeliharaan = db.getPemeliharaan(edIdlgn.getText().toString());
        cPemeliharaan.moveToFirst();
        int nPemeliharaan = cPemeliharaan.getInt(cPemeliharaan.getColumnIndexOrThrow("PEMELIHARAAN"));
        if (trf.moveToFirst()) {
            int Retri = trf.getInt(4);
            if (isRetri <= 0) {
                Retri = 0;
            }
            Rek = RekeningHelper.getRpRekening(edIdlgn.getText().toString(), (int) Pakai, Idgol, trf.getInt(0), trf.getInt(1), trf.getInt(2), trf.getInt(3), trf.getInt(4), Retri, Tgk, nPemeliharaan, status);
            NumberFormat nf = NumberFormat.getInstance();
            setUnderlineText("Rp. " + nf.format(Rek.getTotal()), txtTagihan);
        }
    }

    private void cariNoMeter() {
        Builder builder = new Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();

        View viewDialog = inflater.inflate(R.layout.layout_dialog_cari_meter, null);
        final EditText NoMeter = (EditText) viewDialog.findViewById(R.id.txtNoMeter);
        final CheckBox cekServer = (CheckBox) viewDialog.findViewById(R.id.cekServer);
        builder.setView(viewDialog)
                .setPositiveButton("Cari", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {

                        if (cekServer.isChecked()) {
                            network.StartdownloadData("infopel.php?jns=2&kode=" + NoMeter.getText().toString(), 4, false);
                        } else {
                            try {
                                db.open();
                                String IdByMeter = db.getIdlgnByNoMeter(NoMeter.getText().toString());
                                if (IdByMeter.length() > 0) {
                                    edIdlgn.setText(IdByMeter);
                                    searchCustomer();
                                } else {
                                    DialogHelper.ShowDialog("NOT_FOUND", "Tidak ada pelanggan dgn No Meter " + NoMeter.getText().toString(), getActivity());
                                }
                            } catch (Exception ex) {
                                DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
                            } finally {
                                db.close();
                            }
                        }
                    }
                })
                .setNegativeButton("Batal", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {

                    }
                });
        builder.create().show();
    }

    private void TambahPelanggan() {
        Builder builder = new Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();
        View vw = inflater.inflate(R.layout.layout_tambah, null);
        final EditText edIdlgn = (EditText) vw.findViewById(R.id.edIdlgn);
        builder.setView(vw).setView(vw)
                .setPositiveButton("PROSES", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        NetworkHelper network = new NetworkHelper(getActivity(), Menu_Bacameter.this);
                        network.StartdownloadData("infopel.php?jns=1&kode=" + edIdlgn.getText().toString(), 5, false);
                    }
                });
        builder.create();
        builder.show();
    }

    public void showTambahPelanggan(String Json) {
        try {
            JSONObject c = new JSONObject(Json);
            int pesan = c.getInt("pesan");
            if (pesan > 0) {
                final String Idlgn = c.getString("idlgn");
                final String Nama = c.getString("nama");
                final String Alamat = c.getString("alamat");
                final String Idgol = c.getString("idgol");
                final String Aktif = c.getString("aktif");
                final String Blok = c.getString("stray");
                final String Rbm = c.getString("Rbm");
                final String PmRbm = c.getString("PmRbm");
                final String Nomor_ma = c.getString("nomor_ma");
                final String Stand1 = c.getString("stand1");
                final String Koord = c.getString("koord");
                final String Limbah = c.getString("Limbah");
                final String Retri = c.getString("Retri");
                final String Tgk = c.getString("Tgk");

                Builder builder1 = new Builder(getActivity());
                builder1.setTitle("PESAN");
                builder1.setMessage("Pelanggan " + Idlgn + " Masuk RBM " + Rbm + " dan Dibaca oleh " + PmRbm + ", Apakah mau dilanjutkan?");
                builder1.setCancelable(true);
                builder1.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        db.open();
                        db.InsertCustomer(Idlgn, Nama, Alamat, Idgol, Nomor_ma, Blok,
                                "999Z", DialogHelper.getmmyyyNow(), DialogHelper.getyyyymmdd(),
                                Koord, Stand1, "0", "0", PmRbm, Retri, Limbah, Tgk, "", 1, Aktif);

                        db.close();
                        DialogHelper.ShowDialog("PESAN", "Pelanggan " + Idlgn + " sudah ditambah ke data hp.", getActivity());
                        edIdlgn.setText(Idlgn);
                        searchCustomer();
                    }
                });
                builder1.setNegativeButton("Batal", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });
                AlertDialog dialog = builder1.create();
                dialog.show();
            } else {
                String Ket = c.getString("keterangan");
                DialogHelper.ShowDialog("ERROR_JSON", Ket, getActivity());
            }
        } catch (JSONException ex) {
            DialogHelper.ShowDialog("ERROR_JSON", ex.toString(), getActivity());
        }
    }

    public void showHasilMeter(String Json) {
        try {
            JSONObject c = new JSONObject(Json);
            int pesan = c.getInt("pesan");
            if (pesan > 0) {
                String Idlgn = c.getString("idlgn");
                String Nomor_ma = c.getString("nomor_ma");

                db.open();
                String MaLocal = db.getNoMeterByIdlgn(Idlgn);
                if (MaLocal.length() > 0) {
                    db.updateNoMeter(Idlgn, Nomor_ma);
                    DialogHelper.ShowDialog("UPDATE_PELANGGAN", "Pelanggan '" + Idlgn + "' nomor ma di update dari '" + MaLocal + "' menjadi '" + Nomor_ma + "'", getActivity());

                    edIdlgn.setText(Idlgn);
                    searchCustomer();
                } else {
                    DialogHelper.ShowDialog("NOT_FOUND", "Pelanggan '" + Idlgn + "' tidak ditemukan di data hp anda.", getActivity());
                }
                db.close();
            } else {
                String Kode = c.getString("kode");
                DialogHelper.ShowDialog("NOT_FOUND", "No Meter '" + Kode + "' tidak ditemukan di server Simpadu.", getActivity());
            }
        } catch (JSONException ex) {
            DialogHelper.ShowDialog("ERROR_JSON", ex.toString(), getActivity());
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case 1:
                if (data != null) {
                    //Toast.makeText(getActivity(), "onActivityResult Execute", Toast.LENGTH_LONG).show();
                    String Idlgn = data.getStringExtra("IDLGN");
                    setCustomerSearch(Idlgn);
                }
                break;
            case 4:
                //Toast.makeText(getActivity(), "OK", Toast.LENGTH_LONG).show();
                if (resultCode == Activity.RESULT_OK) {
                    if (settingHelper.isCompressFoto()) {
                        String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn() + "-" + bc.getKode() + "-" + bc.getBlTh() + "-M.jpg";
                        cam.doCompressFoto(cFileAddress, 4, this);
                    } else {
                        switchToMenuMeter();
                    }
                }
                break;
            case 7:
                if (resultCode == Activity.RESULT_OK) {
                    String Idlgn = data.getStringExtra("SCAN_RESULT");
                    setCustomerSearch(Idlgn);
                }
                break;
            case 8:
                if (settingHelper.isCompressFoto()) {
                    String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn() + "-" + bc.getKode() + "-" + bc.getBlTh() + "-R.jpg";
                    cam.doCompressFoto(cFileAddress, 8, this);
                } else {
                    switchToMenuRumah();
                }
                break;
        }

    }

    public void switchToMenuMeter() {
        Menu_Meter newFragment = new Menu_Meter();
        Bundle args = new Bundle();
        args.putInt("standLama", intStandLama);
        newFragment.setArguments(args);
        layoutHelper.switchContentWithBackStack(newFragment, "Menu_Meter");
    }

    public void switchToMenuRumah() {
        Menu_Rumah_N newFragment = new Menu_Rumah_N();
        layoutHelper.switchContentWithBackStack(newFragment, "Menu_Rumah_N");
    }

}
