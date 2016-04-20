package com.tiza.pdam.meterreading.common;

import java.io.IOException;
import java.io.OutputStreamWriter;
import com.jeremyfeinstein.slidingmenu.lib.app.SlidingFragmentActivity;
import com.tiza.pdam.meterreading.Splash_Activity;
import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AccountManagerCallback;
import android.accounts.AccountManagerFuture;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.widget.Toast;

public class AccountHelper {

	private final String AUTHORITY = "com.tiza.pdam.meterreading.provider";
	private final String ACCOUNT_TYPE = "com.tiza.pdam.meterreading.sync";
	private static final long SYNC_FREQUENCY = 10 * 60;
	private Context context;
	
	public AccountHelper(Context context){
		this.context = context;
	}
	
	public String getKodePmByAccount(){
		AccountManager accountManager =
                (AccountManager) context.getSystemService(Context.ACCOUNT_SERVICE);
		Account[] account = accountManager.getAccountsByType(ACCOUNT_TYPE);
		Account CurrentAccount = account[0];
		String KdPm = CurrentAccount.name;
		return KdPm;
	}
	
	public void showRemoveAccount(){
		AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage("Logout Pembaca Meter?")
        .setPositiveButton("Keluar", new DialogInterface.OnClickListener() {
           public void onClick(DialogInterface dialog, int id) {
        	   RemoveAccount();
           }
        })
        .setNegativeButton("Batal", new DialogInterface.OnClickListener() {
           public void onClick(DialogInterface dialog, int id) {
               // User cancelled the dialog
           }
        });
        AlertDialog dialog = builder.create();
	    dialog.show();
	}
	
	private void RemoveAccount(){
		AccountManager accountManager =
                (AccountManager) context.getSystemService(Context.ACCOUNT_SERVICE);
		Account[] account = accountManager.getAccountsByType(ACCOUNT_TYPE);
		Account CurrentAccount = account[0];
		accountManager.removeAccount(CurrentAccount, new  AccountManagerCallback<Boolean> (){

			public void run(AccountManagerFuture<Boolean> arg0) {
				// TODO Auto-generated method stub
				Intent intent = new Intent(context, Splash_Activity.class);
				context.startActivity(intent);
				((SlidingFragmentActivity)context).finish();
			}
		}, null);
	}
	
	public Account CreateSyncAccount(Context context, String Username, String Password) {
        Account newAccount = new Account(
        		Username, ACCOUNT_TYPE);
        AccountManager accountManager = (AccountManager) context.getSystemService(Context.ACCOUNT_SERVICE);
        if (accountManager.addAccountExplicitly(newAccount, Password, null)) {
        	ContentResolver.setIsSyncable(newAccount, AUTHORITY, 1);
            ContentResolver.setSyncAutomatically(newAccount, AUTHORITY, true);
            ContentResolver.addPeriodicSync(
            		newAccount, AUTHORITY, new Bundle(),SYNC_FREQUENCY);
        } else {

        }
		return newAccount;
    }
	
	public void setPeriodicSync(int Sync_Freq){
		AccountManager accountManager =
                (AccountManager) context.getSystemService(Context.ACCOUNT_SERVICE);
		Account[] account = accountManager.getAccountsByType(ACCOUNT_TYPE);
		Account CurrentAccount = account[0];
		ContentResolver.removePeriodicSync(CurrentAccount, AUTHORITY, new Bundle());
		ContentResolver.addPeriodicSync(
				CurrentAccount, AUTHORITY, new Bundle(),Sync_Freq * 60);
		
		//List<PeriodicSync> periodik = ContentResolver.getPeriodicSyncs(CurrentAccount, AUTHORITY);
		Toast.makeText(context, "Sync Interval Changed.", Toast.LENGTH_SHORT).show();
	}
	
	public String getMyPhoneImei(){
		TelephonyManager mTelephonyMgr;
	    mTelephonyMgr = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE); 
	    String phoneImei = mTelephonyMgr.getDeviceId();
	    return phoneImei;
	}
	
	public int cekAccount(){
		AccountManager accountManager =
                (AccountManager) context.getSystemService(Context.ACCOUNT_SERVICE);
		Account[] account = accountManager.getAccountsByType(ACCOUNT_TYPE);
		return account.length;
	}
	
	public int checkrootcommand(String string) {
	    // TODO Auto-generated method stub
	    Process exec;
	    try {

	        exec = Runtime.getRuntime().exec(new String[]{"su","-c"});

	        final OutputStreamWriter out = new OutputStreamWriter(exec.getOutputStream());
	        out.write("exit");
	        out.flush();
	        return 0; // returns zero when the command is executed successfully
	    } catch (IOException e) {
	        // TODO Auto-generated catch block
	        e.printStackTrace();
	    }  
	    return 1; //returns one when the command execution fails
	}
	
	public void RequestManualSync(){
		Bundle settingsBundle = new Bundle();
        settingsBundle.putBoolean(
                ContentResolver.SYNC_EXTRAS_MANUAL, true);
        settingsBundle.putBoolean(
                ContentResolver.SYNC_EXTRAS_EXPEDITED, true);
        
        AccountManager accountManager =
                (AccountManager) context.getSystemService(Context.ACCOUNT_SERVICE);
		Account[] account = accountManager.getAccountsByType(ACCOUNT_TYPE);
		Account CurrentAccount = account[0];
		
		ContentResolver.requestSync(CurrentAccount, AUTHORITY, settingsBundle);
	}
}
