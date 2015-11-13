package com.tiza.pdam.meterreading;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;

public class Menu_Testing extends Fragment {

	private Button btnTesPrint;
	private Button btnTesFtp;
	
	@Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, 
        Bundle savedInstanceState) {
		View view = inflater.inflate(R.layout.layout_tesmode, container, false);
		btnTesPrint = (Button)view.findViewById(R.id.btnTesPrint);
		btnTesPrint.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
			}
			
		});
		btnTesFtp = (Button)view.findViewById(R.id.btnTesFtp);
		btnTesFtp.setOnClickListener(new OnClickListener(){

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
			}
			
		});
		return view;
	}
}
