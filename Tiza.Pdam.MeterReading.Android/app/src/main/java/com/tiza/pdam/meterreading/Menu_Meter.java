package com.tiza.pdam.meterreading;

import com.tiza.pdam.meterreading.common.CameraHelper;
import com.tiza.pdam.meterreading.common.Data_Bacaan;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.Layout_Helper;
import com.tiza.pdam.meterreading.common.SettingHelper;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.os.Environment;
import androidx.fragment.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;

import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;

public class Menu_Meter extends Fragment {

    private ImageView imgMeter;
    private EditText edtStandMtr;
    private ImageButton btnNextMeter1, btnPrevMeter1;
    private Button btnFotoUlang1;
    private Data_Bacaan bc;
    private Layout_Helper layout_Helper;
    private CameraHelper cam;
    private SettingHelper settingHelper;
    private Integer intStandLamaFromx;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_meter, container, false);
        getActivity().setTitle("Input Data Meter");

        intStandLamaFromx = getArguments().getInt("standLama");
        settingHelper = new SettingHelper(getActivity());
        imgMeter = (ImageView) view.findViewById(R.id.imgMeter);
        edtStandMtr = (EditText) view.findViewById(R.id.edtStandMtr);
        btnNextMeter1 = (ImageButton) view.findViewById(R.id.btnNextMeter);
        btnFotoUlang1 = (Button) view.findViewById(R.id.btnFotoUlang1);
        btnFotoUlang1.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                //setCurrentFragment();
                //cam.TakePicture(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh(), 4);
                cam.TakePictureViaFragment(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh(), 5, Menu_Meter.this);
            }

        });

        bc = new Data_Bacaan(getActivity());
        MainActivity mainActivity = (MainActivity) getActivity();
        SlidingMenu slidingMenu = mainActivity.getSlidingMenu();
        layout_Helper = new Layout_Helper(getActivity(), slidingMenu);
        btnNextMeter1.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                if (edtStandMtr.getText().length() <= 0) {
                    DialogHelper.ShowDialog("ERROR_STAND", "Stand Meter Tidak Boleh Kosong!", getActivity());
                } else {
                    if (!cam.isImageExist(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh())) {
                        DialogHelper.ShowDialog("ERROR_FOTO", "Foto Meter Belum Diambil!", getActivity());
                    } else {
                        if (cam.isImageExist(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh())) {
                            switchToFotoRumah();
                        } else {
                            if (!settingHelper.getIsRumahOptional()) {
                                bc.setStand(edtStandMtr.getText().toString());
                                //cam.TakePicture(bc.getIdlgn(), bc.getPm(), "R", "BM", DialogHelper.getmmyyyNow(), 3);
                                cam.TakePictureViaFragment(bc.getIdlgn(), bc.getPm(), "R", bc.getKode(), bc.getBlTh(), 6, Menu_Meter.this);
                            } else {
                                int iStand = intStandLamaFromx;
                                int iTemp = Integer.parseInt(edtStandMtr.getText().toString());
                                if (iTemp < iStand) {
                                    DialogHelper.ShowDialog("ERROR_STAND", "Angka meter tidak boleh lebih kecil dari stand lalu !", getActivity());
                                    switchToFotoRumah();
                                } else {
                                    switchToFotoRumah();
                                }
                            }
                        }
                    }
                }
            }
        });

        btnPrevMeter1 = (ImageButton) view.findViewById(R.id.btnPrevMeter);
        btnPrevMeter1.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {;
                getActivity().onBackPressed();
            }

        });
        return view;
    }

    private TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {

        }

        @Override
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {

        }

        @Override
        public void afterTextChanged(Editable editable) {

        }
    };

    public void switchToFotoRumah() {
        bc.setStand(edtStandMtr.getText().toString());
        Menu_Rumah newFragment = new Menu_Rumah();
        layout_Helper.switchContentWithBackStack(newFragment, "Menu_Rumah");
    }

    public void showFotoUlang() {
        cam.showPicture(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh(), imgMeter);
    }

    @Override
    public void onStart() {
        super.onStart();
        cam = new CameraHelper(getActivity());
        bc = new Data_Bacaan(getActivity());
        if (bc.getStand().length() > 0) {
            edtStandMtr.setText(bc.getStand());
        }

        cam.showPicture(bc.getIdlgn(), bc.getPm(), "M", bc.getKode(), bc.getBlTh(), imgMeter);
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case 5:
                if (resultCode == Activity.RESULT_OK) {
                    if (settingHelper.isCompressFoto()) {
                        String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn() + "-" + bc.getKode() + "-" + bc.getBlTh() + "-M.jpg";
                        cam.doCompressFoto(cFileAddress, 5, this);
                    } else {
                        showFotoUlang();
                    }
                }
                break;
            case 6:
                if (resultCode == Activity.RESULT_OK) {
                    if (settingHelper.isCompressFoto()) {
                        String cFileAddress = Environment.getExternalStorageDirectory() + "/" + CameraHelper.FolderUtama + "/" + bc.getIdlgn() + "-" + bc.getKode() + "-" + bc.getBlTh() + "-R.jpg";
                        cam.doCompressFoto(cFileAddress, 6, this);
                    } else {
                        switchToFotoRumah();
                    }
                }
                break;
        }
    }
}
