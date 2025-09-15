package com.tiza.pdam.meterreading;

import com.tiza.pdam.meterreading.common.AccountHelper;
import com.tiza.pdam.meterreading.common.DeviceInfo;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import android.database.Cursor;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class Main_Fragment extends Fragment {

    private TextView txtKdPm, txtNmPm, txtDevice, txtVersion;
    private AccountHelper accHelper;
    private Db_Helper db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_main, container, false);
        txtKdPm = (TextView) view.findViewById(R.id.txtKdPm);
        txtNmPm = (TextView) view.findViewById(R.id.txtNmPm);
        txtDevice = (TextView) view.findViewById(R.id.txtDevice);
        txtVersion = (TextView) view.findViewById(R.id.txtVersion);
        accHelper = new AccountHelper(getActivity());
        db = new Db_Helper(getActivity());

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();

        try {
            db.open();
            Cursor pm = db.getSinglePm();
            if (pm.getCount() > 0) {
                pm.moveToFirst();
                txtNmPm.setText(pm.getString(pm.getColumnIndexOrThrow("NM_REKANAN")));
                txtKdPm.setText(pm.getString(pm.getColumnIndexOrThrow("NAMA")));
            }
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
        } finally {
            db.close();
        }
        DeviceInfo di = new DeviceInfo(getActivity());

        try {
            txtDevice.setText(di.getDeviceName());
        } catch (Exception ex) {
            // do nothing
            txtDevice.setText("????");
        }

        txtVersion.setText(MainActivity.AppVersion);

    }
}
