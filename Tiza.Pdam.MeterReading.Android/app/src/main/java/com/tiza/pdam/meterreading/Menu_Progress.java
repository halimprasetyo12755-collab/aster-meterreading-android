package com.tiza.pdam.meterreading;

import java.util.List;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.common.Layout_Helper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.TextView;
import android.widget.Toast;

import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;

public class Menu_Progress extends Fragment {

    private Spinner spinKrit, spinRbm;
    private LinearLayout layoutRbm;
    private LinearLayout btnBlmBaca, btnSudahBaca, btnSudahTrans;
    private TextView txtBlmBaca, txtSdhBaca, txtSdhTrans, txtTotal;
    private Db_Helper db;
    private Layout_Helper layout_Helper;

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_progress, container, false);
        db = new Db_Helper(getActivity());

        MainActivity mainActivity = (MainActivity) getActivity();
        SlidingMenu slidingMenu = mainActivity.getSlidingMenu();
        layout_Helper = new Layout_Helper(getActivity(), slidingMenu);
        configureControl(view);
        return view;
    }

    private void configureControl(View view) {
        layoutRbm = (LinearLayout) view.findViewById(R.id.layoutRbm);
        btnBlmBaca = (LinearLayout) view.findViewById(R.id.btnBlmBaca);
        btnBlmBaca.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                showListPelanggan(0, 0);
            }

        });

        btnSudahBaca = (LinearLayout) view.findViewById(R.id.btnSudahBaca);
        btnSudahBaca.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                showListPelanggan(1, 0);
            }

        });
        btnSudahTrans = (LinearLayout) view.findViewById(R.id.btnSudahTrans);
        btnSudahTrans.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                showListPelanggan(1, 1);
            }

        });

        txtBlmBaca = (TextView) view.findViewById(R.id.txtBlmBaca);
        txtSdhBaca = (TextView) view.findViewById(R.id.txtSdhBaca);
        txtSdhTrans = (TextView) view.findViewById(R.id.txtSdhTrans);
        txtTotal = (TextView) view.findViewById(R.id.txtTotal);

        spinRbm = (Spinner) view.findViewById(R.id.spinRbm);
        //spinRbm.setEnabled(false);
        spinRbm.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                    int arg2, long arg3) {
                // TODO Auto-generated method stub

                setStatistik(spinKrit.getSelectedItemPosition() + 1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }

        });
        spinKrit = (Spinner) view.findViewById(R.id.spinKrit);
        spinKrit.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                    int pos, long arg3) {
                // TODO Auto-generated method stub
                switch (pos) {
                    case 0:
                        layoutRbm.setVisibility(View.VISIBLE);
                        setSpinnerRbm(1);
                        break;
                    case 1:
                        layoutRbm.setVisibility(View.VISIBLE);
                        setSpinnerRbm(2);
                        break;
                    case 2:
                        layoutRbm.setVisibility(View.GONE);
                        break;
                }
                setStatistik(pos + 1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();

    }

    private void showListPelanggan(int isread, int istrans) {
        try {
            String St = String.valueOf(spinKrit.getSelectedItemPosition() + 1);
            String StB = String.valueOf(spinRbm.getSelectedItemPosition());
            String Block = " dari Semua Blok";
            String Filter = "";

            if (Integer.parseInt(StB) == 0) {
                Filter = "WHERE IS_READ=" + String.valueOf(isread) + " AND IS_TRANSFER=" + String.valueOf(istrans) + " AND ST=" + St;
            } else {
                String cBlock = spinRbm.getSelectedItem().toString();
                Block = " dari Blok " + cBlock;
                Filter = "WHERE SUBSTR(IDLGN,1,4)='" + cBlock + "' AND IS_READ=" + String.valueOf(isread) + " AND IS_TRANSFER=" + String.valueOf(istrans) + " AND ST=" + St;
            }

            Intent intent = new Intent(getActivity(), Menu_List_Customer.class);
            intent.putExtra("BLOK", Block);
            intent.putExtra("FILTER", Filter);
            startActivityForResult(intent, 6);

        } catch (Exception ex) {
            String s = ex.getMessage();
        }
    }

    private void setSpinnerRbm(int Pil) {
        try {
            List<String> lables = null;
            db.open();

            lables = db.getDownZona();

            if (lables.size() > 0) {
                ArrayAdapter<String> adpNotes = new ArrayAdapter<String>(getActivity(),
                        android.R.layout.simple_spinner_item, lables);
                adpNotes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinRbm.setAdapter(adpNotes);
            }
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
        } finally {
            db.close();
        }
    }

    private void setStatistik(int St) {
        int Blm = 0, Baca = 0, Trans = 0, Tot = 0;
        try {
            db.open();

            if (spinRbm.getSelectedItemPosition() > 0) {
                String Blok = spinRbm.getSelectedItem().toString();

                Blm = db.getJmlCust("WHERE SUBSTR(IDLGN,1,4)='" + Blok + "' AND IS_READ=0 AND ST=" + String.valueOf(St));
                Baca = db.getJmlCust("WHERE SUBSTR(IDLGN,1,4)='" + Blok + "' AND IS_READ=1 AND IS_TRANSFER=0 AND ST=" + String.valueOf(St));
                Trans = db.getJmlCust("WHERE SUBSTR(IDLGN,1,4)='" + Blok + "' AND IS_READ=1 AND IS_TRANSFER=1 AND ST=" + String.valueOf(St));
                Tot = db.getJmlCust("WHERE SUBSTR(IDLGN,1,4)='" + Blok + "' AND ST=" + String.valueOf(St));
            } else {
                Blm = db.getJmlCust("WHERE IS_READ=0 AND ST=" + String.valueOf(St));
                Baca = db.getJmlCust("WHERE IS_READ=1 AND IS_TRANSFER=0 AND ST=" + String.valueOf(St));
                Trans = db.getJmlCust("WHERE IS_READ=1 AND IS_TRANSFER=1 AND ST=" + String.valueOf(St));
                Tot = db.getJmlCust("WHERE ST=" + String.valueOf(St));
            }

            txtBlmBaca.setText(String.valueOf(Blm));
            txtSdhBaca.setText(String.valueOf(Baca));
            txtSdhTrans.setText(String.valueOf(Trans));
            txtTotal.setText(String.valueOf(Tot));
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR1", ex.toString(), getActivity());
        } finally {
            db.close();
        }
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case 6:
                if (data != null) {
                    String Idlgn = data.getStringExtra("IDLGN");
                    Menu_Bacameter newFragment = new Menu_Bacameter();

                    Bundle args = new Bundle();
                    args.putString("IDLGN", Idlgn);
                    newFragment.setArguments(args);

                    layout_Helper.popBackStack(newFragment, "Menu_Bacameter");
                }
                break;
        }
    }
}
