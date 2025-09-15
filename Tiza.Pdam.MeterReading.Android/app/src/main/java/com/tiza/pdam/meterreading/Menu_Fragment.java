package com.tiza.pdam.meterreading;

import com.tiza.pdam.meterreading.common.AccountHelper;
import com.tiza.pdam.meterreading.common.Layout_Helper;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;

public class Menu_Fragment extends Fragment {

    private Layout_Helper Ly;
    private LinearLayout MenuDownload, MenuBacameter, Menu_Setting, MenuLaporan,
            Menu_Upload, Menu_Progress, Menu_Peta, Menu_Logout;
    private AccountHelper account;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_menu, container, false);
        // Get SlidingMenu from MainActivity
        MainActivity mainActivity = (MainActivity) getActivity();
        SlidingMenu slidingMenu = mainActivity.getSlidingMenu();

        Ly = new Layout_Helper(getActivity(), slidingMenu);
        MenuDownload = (LinearLayout) view.findViewById(R.id.menu_download);
        MenuBacameter = (LinearLayout) view.findViewById(R.id.menu_bm);
        Menu_Setting = (LinearLayout) view.findViewById(R.id.menu_setting);
        Menu_Upload = (LinearLayout) view.findViewById(R.id.menu_upload);
        Menu_Progress = (LinearLayout) view.findViewById(R.id.menu_progress);
        Menu_Peta = (LinearLayout) view.findViewById(R.id.menu_peta);
        Menu_Logout = (LinearLayout) view.findViewById(R.id.menu_logout);
        MenuLaporan = (LinearLayout) view.findViewById(R.id.menu_laporan);

        account = new AccountHelper(getActivity());

        configureAksiMenu();
        return view;
    }

    private void configureAksiMenu() {
        MenuLaporan.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Menu_Laporan newFragment = new Menu_Laporan();
                Ly.switchContent(newFragment, "Menu_Laporan");
            }
        });

        Menu_Logout.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                account.showRemoveAccount();
            }
        });

        Menu_Peta.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(getActivity(), Map_Activity.class);
                getActivity().startActivity(i);
            }
        });

        Menu_Upload.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Menu_Upload newFragment = new Menu_Upload();
                Ly.switchContent(newFragment, "Menu_Upload");
            }
        });

        MenuDownload.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Menu_Download newFragment = new Menu_Download();
                Ly.switchContent(newFragment, "Menu_Download");
            }
        });

        MenuBacameter.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Menu_Bacameter newFragment = new Menu_Bacameter();
                Ly.switchContent(newFragment, "Menu_Bacameter");
            }
        });

        Menu_Setting.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(getActivity(), Setting_Activity.class);
                getActivity().startActivity(i);
            }
        });

        Menu_Progress.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Menu_Progress newFragment = new Menu_Progress();
                Ly.switchContent(newFragment, "Menu_Progress");
            }
        });

    }
}
