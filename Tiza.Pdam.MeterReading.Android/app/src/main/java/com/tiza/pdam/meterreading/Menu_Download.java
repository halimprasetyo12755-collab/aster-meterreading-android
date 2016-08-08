package com.tiza.pdam.meterreading;

import com.tiza.pdam.meterreading.common.AccountHelper;
import com.tiza.pdam.meterreading.common.DatePickerFragment;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import com.tiza.pdam.meterreading.network.NetworkHelper;
import android.app.AlertDialog;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.List;

public class Menu_Download extends Fragment {

	//Jenis Network
	//1 = Data Beban Bacaan
	//2 = Data Setup Tarif
	//3 = Data Setup Catatan
 
	private ImageButton btnDatePicker;
	private EditText edTxtDate;
	private Button btnDownloadBeban,btnDownloadMaster;
	private NetworkHelper networkHelp;
	private AccountHelper account;
	private CheckBox checkBoxDel;
	private Spinner spinnerKrit;
	private Spinner spinnerZona;
	@Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, 
        Bundle savedInstanceState) {
		View view = inflater.inflate(R.layout.layout_download, container, false);
		btnDatePicker = (ImageButton)view.findViewById(R.id.btnDatePicker);
		edTxtDate = (EditText)view.findViewById(R.id.edtxtDate);
		btnDownloadBeban = (Button)view.findViewById(R.id.buttonDownload);
		btnDownloadMaster = (Button)view.findViewById(R.id.buttonMaster);
		checkBoxDel = (CheckBox)view.findViewById(R.id.checkBoxDel);
		spinnerKrit = (Spinner) view.findViewById(R.id.spinnerKrit);
		spinnerZona = (Spinner) view.findViewById(R.id.spinnerZona);
		networkHelp = new NetworkHelper(getActivity(),this);
		account = new AccountHelper(getActivity());
		
		edTxtDate.setText(DialogHelper.getddmmyy());
		loadSpinnerData();
		configureBtnAction();
		return view;
	}

	private void loadSpinnerData() {
		// database handler

		try{
			Db_Helper db = new Db_Helper(getActivity());
			db.open();

			// Spinner Drop down elements
			List<String> lables = db.getAllLabels();

			// Creating adapter for spinner
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),
					android.R.layout.simple_spinner_item, lables);

			// Drop down layout style - list view with radio button
			dataAdapter
					.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

			// attaching data adapter to spinner
			spinnerZona.setAdapter(dataAdapter);
			db.close();
		}
		catch (Exception ex)
		{
			String S = ex.getMessage();
		}
	}



	private void configureBtnAction(){
		btnDatePicker.setOnClickListener(new OnClickListener(){
			@Override
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				DatePickerFragment newFragment = new DatePickerFragment();
			    newFragment.show(getActivity().getSupportFragmentManager(), "datePicker");
			    newFragment.valToSet = edTxtDate;
			}
			
		});
		
		btnDownloadBeban.setOnClickListener(new OnClickListener(){
			@Override
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				String Pil = "1";

				if (spinnerZona.getCount() == 0){
					showHasilDownload("Tidak ada zona terpilih");
				}
				else
				{
					String zona = spinnerZona.getSelectedItem().toString();
					//DialogHelper.ShowDialog("TES","download_beban_baca.php?pm="+account.getKodePmByAccount()+"&pil="+Pil+"&tgl="+DialogHelper.getyyyymmdd(), getActivity());
					networkHelp.StartdownloadData("download_beban_baca.php?pm="+zona+"&pil="+Pil+"&tgl="+DialogHelper.flipTgl(edTxtDate.getText().toString()),1,checkBoxDel.isChecked());
//				networkHelp.StartdownloadData("download_beban_baca.php?pm="+Pil+"&tgl="+DialogHelper.flipTgl(edTxtDate.getText().toString()),1,checkBoxDel.isChecked());
				}

			}
			
		});
		
		btnDownloadMaster.setOnClickListener(new OnClickListener(){
			@Override
			public void onClick(View arg0) {
				AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
			    LayoutInflater inflater = getActivity().getLayoutInflater();
			    View vw = inflater.inflate(R.layout.layout_download_setup, null);
			    Button btnDownload = (Button) vw.findViewById(R.id.btnDownloadMaster);
			    final Spinner spinSetup = (Spinner)vw.findViewById(R.id.spinSetup);
			    btnDownload.setOnClickListener(new OnClickListener(){

					@Override
					public void onClick(View arg0) {
						NetworkHelper networkHelpSetup = new NetworkHelper(getActivity(),Menu_Download.this);
						// TODO Auto-generated method stub
						String AddressCatatan = "download_kodecatat.php";
						String AddressTarif = "download_segment.php";
						switch(spinSetup.getSelectedItemPosition() + 1){
						case 1:
							networkHelpSetup.StartdownloadData(AddressTarif,2,false);
							break;
						case 2:
							networkHelpSetup.StartdownloadData(AddressCatatan,3,false);
							break;
						}
					}
			    	
			    });
			    builder.setView(vw);    
			    builder.create();
			    builder.show();
			}	
		});
	}
	
	public void showHasilDownload(String pesan){
		Toast.makeText(getActivity(), pesan, Toast.LENGTH_LONG).show();
	}
}
