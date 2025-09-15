package com.tiza.pdam.meterreading;

import java.text.NumberFormat;
import java.util.List;

import com.tiza.pdam.meterreading.common.AccountHelper;
import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.Data_Bacaan;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.Layout_Helper;
import com.tiza.pdam.meterreading.common.PrintingHelper;
import com.tiza.pdam.meterreading.common.Rekening;
import com.tiza.pdam.meterreading.common.RekeningHelper;
import com.tiza.pdam.meterreading.common.SettingHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;

public class Menu_Summary extends Fragment {

    private TextView txtIdlgn, txtNama, txtStand, txtTglBaca, txtKoordinat, txtIdgol, txtTagihan;
    private ImageButton btnPrevSummary;
    private Button btnSimpan, btnBatal;
    private Data_Bacaan bc;
    private Spinner spinCatatan;
    private Db_Helper db;
    private Layout_Helper layout_Helper;
    private CameraHelper cam;
    private ImageView imgStMeter, imgStRumah;
    private TextView txtFtMeter, txtFtRumah;
    private Rekening Rek;
    private SettingHelper setting;
    private PrintingHelper printing;
    private AccountHelper account;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_summary, container, false);
        txtIdlgn = (TextView) view.findViewById(R.id.txtIdlgn);
        txtTagihan = (TextView) view.findViewById(R.id.txtTagihan);
        txtNama = (TextView) view.findViewById(R.id.txtNama);
        txtStand = (TextView) view.findViewById(R.id.txtStand);
        txtTglBaca = (TextView) view.findViewById(R.id.txtTglBaca);
        txtKoordinat = (TextView) view.findViewById(R.id.txtKoordinat);
        txtIdgol = (TextView) view.findViewById(R.id.txtIdgol);
        imgStMeter = (ImageView) view.findViewById(R.id.imgStMeter);
        imgStRumah = (ImageView) view.findViewById(R.id.imgStRumah);
        txtFtMeter = (TextView) view.findViewById(R.id.txtFtMeter);
        setUnderlineText("Foto Meter", txtFtMeter);
        txtFtRumah = (TextView) view.findViewById(R.id.txtFtRumah);
        setUnderlineText("Foto Rumah", txtFtRumah);

        btnSimpan = (Button) view.findViewById(R.id.btnSimpan);
        btnBatal = (Button) view.findViewById(R.id.btnBatal);
        spinCatatan = (Spinner) view.findViewById(R.id.spinCatatan);

        MainActivity mainActivity = (MainActivity) getActivity();
        SlidingMenu slidingMenu = mainActivity.getSlidingMenu();
        layout_Helper = new Layout_Helper(getActivity(), slidingMenu);
        db = new Db_Helper(getActivity());
        cam = new CameraHelper(getActivity());
        setting = new SettingHelper(getActivity());
        printing = new PrintingHelper(getActivity());
        account = new AccountHelper(getActivity());

        btnSimpan.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                proses_simpan();
            }

        });

        txtFtMeter.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                DialogHelper.showFotoDialog(getActivity(), bc.getIdlgn(), bc.getKode(), bc.getBlTh(), "M", bc.getPm());
            }

        });

        txtFtRumah.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                DialogHelper.showFotoDialog(getActivity(), bc.getIdlgn(), bc.getKode(), bc.getBlTh(), "R", bc.getPm());
            }

        });

        btnBatal.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {;
                Menu_Bacameter newFragment = new Menu_Bacameter();
                layout_Helper.popBackStack(newFragment, "Menu_Bacameter");
            }

        });

        btnPrevSummary = (ImageButton) view.findViewById(R.id.btnPrevSummary1);
        btnPrevSummary.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {;
                getActivity().onBackPressed();
            }

        });
        return view;
    }

    private void setUnderlineText(String Text, TextView txtView) {
        String udata = Text;
        SpannableString content = new SpannableString(udata);
        content.setSpan(new UnderlineSpan(), 0, udata.length(), 0);
        txtView.setText(content);
    }

    private void setInfoPel(String Idlgn) {
        try {
            db.open();
            Cursor plg = db.getSingleCustomer(Idlgn);
            if (plg.getCount() > 0) {
                plg.moveToFirst();
                txtNama.setText(": " + plg.getString(plg.getColumnIndexOrThrow("NAMA")));
                txtIdgol.setText(": " + plg.getString(plg.getColumnIndexOrThrow("IDGOL")));
                if (cam.isImageExist(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh())) {
                    Drawable DrawCheck = getResources().getDrawable(R.drawable.check_icon1);
                    imgStMeter.setImageDrawable(DrawCheck);
                } else {
                    imgStMeter.setImageResource(android.R.drawable.ic_delete);
                }

                if (cam.isImageExist(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh())) {
                    Drawable DrawCheck = getResources().getDrawable(R.drawable.check_icon1);
                    imgStRumah.setImageDrawable(DrawCheck);
                } else {
                    imgStRumah.setImageResource(android.R.drawable.ic_delete);
                }
            }
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
        } finally {
            db.close();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        bc = new Data_Bacaan(getActivity());
        txtIdlgn.setText(": " + bc.getIdlgn());
        setInfoPel(bc.getIdlgn());
        //txtStand.setText(": " +bc.getStand());
        txtTglBaca.setText(": " + DialogHelper.getNowDateTime());
        txtKoordinat.setText(": " + bc.getKoordinat());
        setSpinnerCatatan();
        ProsesTarif(false);
    }

    private void setSpinnerCatatan() {
        try {
            db.open();
            List<String> lables = db.getListCatatan();
            ArrayAdapter<String> adpNotes = new ArrayAdapter<String>(getActivity(),
                    android.R.layout.simple_spinner_item, lables);
            adpNotes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinCatatan.setAdapter(adpNotes);
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
        } finally {
            db.close();
        }
    }

    private void ProsesTarif(boolean prosesSimpan) {
        try {
            db.open();
            String Idgol = "";
            int isRetri = 0;
            int status = 0;
            int Tgk = 0;
            double Pakai = 0;
            Cursor plg = db.getSingleCustRek(bc.getIdlgn());
            if (plg.getCount() > 0) {
                plg.moveToFirst();
                Pakai = (int) Double.parseDouble(bc.getStand()) - (int) plg.getDouble(plg.getColumnIndex("STAND1"));
                Idgol = plg.getString(plg.getColumnIndex("IDGOL"));
                isRetri = plg.getInt(plg.getColumnIndex("RETRI"));
                Tgk = plg.getInt(plg.getColumnIndex("TGK"));
                status = plg.getInt(plg.getColumnIndex("AKTIF"));
                int ST = plg.getInt(plg.getColumnIndex("ST"));

                Cursor trf = db.getKomponenTarif(Idgol);
                if (trf.getCount() > 0) {
                    trf.moveToFirst();
                    int Retri = trf.getInt(4);
                    if (isRetri <= 0) {
                        Retri = 0;
                    }
                    // for boyolali only
                    Cursor cPemeliharaan = db.getPemeliharaan(bc.getIdlgn());
                    cPemeliharaan.moveToFirst();
                    int nPemeliharaan = cPemeliharaan.getInt(cPemeliharaan.getColumnIndex("PEMELIHARAAN"));
                    // end boyolali only
                    Rek = RekeningHelper.getRpRekening(bc.getIdlgn(), (int) Pakai, Idgol, trf.getInt(0), trf.getInt(1), trf.getInt(2), trf.getInt(3), trf.getInt(4), Retri, Tgk, nPemeliharaan, status);
                    if (prosesSimpan) {
                        if (setting.getisPrintOtomatis()) {
                            String RekString = RekeningHelper.getStringRekening(Rek, getActivity());
                            //printing.openKoneksiPrinter();
                            printing.Printing(RekString);
                        }
                    } else {
                        NumberFormat nf = NumberFormat.getInstance();
                        txtStand.setText(": " + Integer.parseInt(bc.getStand()) + " - " + plg.getInt(plg.getColumnIndex("STAND1")) + " (" + String.valueOf((int) Pakai) + " m3)");
                        setUnderlineText("Rp. " + nf.format(Rek.getTotal()), txtTagihan);
                        txtTagihan.setOnClickListener(new OnClickListener() {

                            @Override
                            public void onClick(View arg0) {
                                // TODO Auto-generated method stub
                                DialogHelper.showRekDialog(getActivity(), Rek);
                            }

                        });
                    }
                }
            }
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR_TARIF", ex.toString(), getActivity());
        } finally {
            db.close();
            if (prosesSimpan) {
                Menu_Bacameter newFragment = new Menu_Bacameter();
                layout_Helper.popBackStack(newFragment, "Menu_Bacameter");
                account.RequestManualSync();
            }
        }
    }

    private void proses_simpan() {
        try {
            db.open();
            String KdBaca = spinCatatan.getSelectedItem().toString().split("-")[0];
            db.updateHasilBaca(bc.getIdlgn(), DialogHelper.getNowDateTime(), bc.getStand(), KdBaca, bc.getKoordinat(), bc.getPm());
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
        } finally {
            Toast.makeText(getActivity(), "Hasil Baca Updated.", Toast.LENGTH_SHORT).show();
            ProsesTarif(true);

        }
    }
}
