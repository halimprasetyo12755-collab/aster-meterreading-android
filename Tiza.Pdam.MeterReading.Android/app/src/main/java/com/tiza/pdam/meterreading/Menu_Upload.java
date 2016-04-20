package com.tiza.pdam.meterreading;

import java.util.List;
import com.tiza.pdam.meterreading.common.DialogHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import com.tiza.pdam.meterreading.network.TransferHelper;
import android.database.Cursor;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

public class Menu_Upload extends Fragment {

	private LinearLayout layoutRbm;
	private Spinner spinKrit,spinRbm;
	private TextView txtSudah,txtBelum,txtTotal;
	private Button btnUpload;
	private Db_Helper db;
	private TransferHelper trans;
	private CheckBox checkUpUlang;
	
	public View onCreateView(LayoutInflater inflater, ViewGroup container, 
			Bundle savedInstanceState) {
		View view = inflater.inflate(R.layout.layout_upload, container, false);
		db = new Db_Helper(getActivity());
		trans = new TransferHelper(getActivity());
		checkUpUlang = (CheckBox)view.findViewById(R.id.checkUpUlang);
		txtSudah = (TextView)view.findViewById(R.id.txtSudah);
		txtBelum = (TextView)view.findViewById(R.id.txtBelum);
		txtTotal = (TextView)view.findViewById(R.id.txtTotal);
		layoutRbm = (LinearLayout)view.findViewById(R.id.layoutRbm);
		btnUpload = (Button)view.findViewById(R.id.btnUpload);
		btnUpload.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				startUpload();
			}	
		});
		
		spinKrit = (Spinner)view.findViewById(R.id.spinKrit);
		spinKrit.setOnItemSelectedListener(new OnItemSelectedListener(){

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int pos, long arg3) {
				// TODO Auto-generated method stub
				switch(pos){
				case 0:
					setKrit1();
					break;
				case 1:
					setKritRbm();
					break;
				}
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
			
		});
		
		spinRbm = (Spinner)view.findViewById(R.id.spinRbm1);
		spinRbm.setOnItemSelectedListener(new OnItemSelectedListener(){

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int pos, long arg3) {
				// TODO Auto-generated method stub
				switch(spinKrit.getSelectedItemPosition()){
				case 0:
					setKrit1();
					break;
				case 1:
					setKritRbm();
					break;
				}
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
			
		});
		return view;
	}
	
	private void startUpload(){
		switch(spinKrit.getSelectedItemPosition()){
		case 0:
			if(checkUpUlang.isChecked()){
				doUpload("WHERE IS_READ=1");
			}else{
				doUpload("WHERE IS_READ=1 AND IS_TRANSFER=0");
			}
			break;
		case 1:
			String Rbm = spinRbm.getSelectedItem().toString().split("-")[0].trim();
			if(checkUpUlang.isChecked()){
				doUpload("WHERE IS_READ=1 AND RBM='"+Rbm+"'");
			}else{
				doUpload("WHERE IS_READ=1 AND IS_TRANSFER=0 AND RBM='"+Rbm+"'");
			}
			break;
		}
	}
	
	private void doUpload(String Kondisi){
		try{
			db.open();
			Cursor cur = db.getCustForTransfer(Kondisi);
			if(cur != null){
				trans.startUploadSync(cur.getCount(), cur);
			}
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
		}finally{
			db.close();
		}
	}
	
	@Override
	public void onStart(){
		super.onStart();
		setSpinnerRbm();
	}
	
	private void setKritRbm(){
		layoutRbm.setVisibility(View.VISIBLE);

		String Rbm = spinRbm.getSelectedItem().toString().split("-")[0].trim();
		try{
			db.open();
			int Blm = db.getJmlCust("WHERE IS_READ=1 AND IS_TRANSFER=0 AND RBM='"+Rbm+"'");
			int Sdh = db.getJmlCust("WHERE IS_READ=1 AND IS_TRANSFER=1 AND RBM='"+Rbm+"'");
			int Tot = Blm + Sdh;
			
			txtSudah.setText(String.valueOf(Sdh));
			txtBelum.setText(String.valueOf(Blm));
			txtTotal.setText(String.valueOf(Tot));
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
			
			txtSudah.setText("0");
			txtBelum.setText("0");
			txtTotal.setText("0");
		}finally{
			db.close();
		}
	}
	
	private void setKrit1(){
		layoutRbm.setVisibility(View.GONE);
		try{
			db.open();
			int Blm = db.getJmlCust("WHERE IS_READ=1 AND IS_TRANSFER=0");
			int Sdh = db.getJmlCust("WHERE IS_READ=1 AND IS_TRANSFER=1");
			int Tot = Blm + Sdh;
			
			txtSudah.setText(String.valueOf(Sdh));
			txtBelum.setText(String.valueOf(Blm));
			txtTotal.setText(String.valueOf(Tot));
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
			
			txtSudah.setText("0");
			txtBelum.setText("0");
			txtTotal.setText("0");
		}finally{
			db.close();
		}
	}
	
	private void setSpinnerRbm(){		
		try{
			db.open();
			List<String> lables = db.getListRbm();
			ArrayAdapter<String> adpNotes = new ArrayAdapter<String>(getActivity(),
	                android.R.layout.simple_spinner_item, lables);
			adpNotes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spinRbm.setAdapter(adpNotes);
		}catch(Exception ex){
			DialogHelper.ShowDialog("ERROR", ex.toString(), getActivity());
		}finally{
			db.close();
		}
	}
}
