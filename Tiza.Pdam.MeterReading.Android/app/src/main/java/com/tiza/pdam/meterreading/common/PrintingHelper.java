package com.tiza.pdam.meterreading.common;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;

public class PrintingHelper {

	private BluetoothAdapter mBluetoothAdapter;
	private BluetoothSocket mmSocket;
	private BluetoothDevice mmDevice;
	private OutputStream mmOutputStream;
	private volatile boolean stopWorker;
	private Context context;
	private SettingHelper setting;
	
	public boolean getStopWorker(){
		return stopWorker;
	}
	
	public PrintingHelper(Context context) {
		this.context = context;
		this.setting = new SettingHelper(context);
		//this.stopWorker = true;
	}
	
	public void Printing(String Message){
		if(mmSocket == null){
			String[] find = findBluetooth();
			if(find[0]=="1"){
				String[] open = openBluetooth();
				if(open[0]=="1"){
					print_bt(Message);
				}else{
					DialogHelper.ShowDialog("ERROR_OPEN_BT", open[1], context);
				}
			}else{
				DialogHelper.ShowDialog("ERROR_FIND_BT", find[1], context);
			}
		}else{
			OutputStream opstream = null;
			try {
				opstream = mmSocket.getOutputStream();
			} catch (IOException e) { 
				DialogHelper.ShowDialog("ERROR_SOCKET", e.toString(), context);
			}
			mmOutputStream = opstream;
			print_bt(Message);
		}
	}
	
	public void sendData(String msg){
		try {
			byte[] format = { 27, 33, 0 };
	        format[2] = ((byte)(0x1 | format[2]));
	        mmOutputStream.write(format);
	        mmOutputStream.write(msg.getBytes(),0,msg.getBytes().length);
        } catch (Exception ex) {
            DialogHelper.ShowDialog("ERROR_PRINTING", ex.toString(), context);
        }
	}
	
	private void print_bt(String msg) {
		try {
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			
			mmOutputStream = mmSocket.getOutputStream();

			byte[] format = { 27, 33, 0 };
	        format[2] = ((byte)(0x1 | format[2]));
	        mmOutputStream.write(format);
	        mmOutputStream.write(msg.getBytes(),0,msg.getBytes().length);
			mmOutputStream.flush();
			mmSocket.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}
	
	private String[] openBluetooth(){
		String[] message = new String[2];

		try{
			UUID uuid = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");
	        mmSocket = mmDevice.createRfcommSocketToServiceRecord(uuid);
            mmSocket.connect();
		}catch(IOException ex){
			try {
				mmSocket.close();
			} catch (IOException e) {

			}
			mmSocket = null;
		}
		
		try{
            mmOutputStream = mmSocket.getOutputStream();
            //mmInputStream = mmSocket.getInputStream();

            //beginListenForData();

            message[0] = "1";
            message[1] = "Bluetooth Ready";
		}catch(Exception ex){
        	message[0] = "0";
            message[1] = ex.toString();
		}

        return message;
    }
	
	private String[] findBluetooth(){
		String[] message = new String[2];
		try {
            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

            if (mBluetoothAdapter == null) {
            	message[0] = "0";
            	message[1] = "No bluetooth adapter available";
            }

            if (!mBluetoothAdapter.isEnabled()) {
            	message[0] = "0";
            	message[1] = "Bluetooh handphone anda belum dihidupkan.";
            }

            Set<BluetoothDevice> pairedDevices = mBluetoothAdapter
                    .getBondedDevices();
            if (pairedDevices.size() > 0) {
                for (BluetoothDevice device : pairedDevices) {

                    if (device.getName().equals(setting.getNamaPrinter())) {
                        mmDevice = device;

                        message[0] = "1";
                    	message[1] = "Printer Device Found";
                        break;
                    }else{
                    	message[0] = "0";
                    	message[1] = "Printer Device Not Found";
                    }
                }
            }
        } catch (Exception ex) {
        	message[0] = "0";
        	message[1] = ex.toString();
        }
		return message;
	}
	
}
