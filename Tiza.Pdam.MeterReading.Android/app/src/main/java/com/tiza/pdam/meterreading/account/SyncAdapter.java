package com.tiza.pdam.meterreading.account;

import com.tiza.pdam.meterreading.common.SettingHelper;
import com.tiza.pdam.meterreading.database.Db_Helper;
import com.tiza.pdam.meterreading.Splash_Activity;
import com.tiza.pdam.meterreading.network.TransferHelper;
import android.accounts.Account;
import android.annotation.SuppressLint;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.AbstractThreadedSyncAdapter;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SyncResult;
import android.database.Cursor;
import android.os.Bundle;
import android.support.v4.app.NotificationCompat;
import android.support.v4.app.TaskStackBuilder;

public class SyncAdapter extends AbstractThreadedSyncAdapter {

	Db_Helper db;
	Cursor c = null;
	ContentResolver mContentResolver;
	
	private TransferHelper trans;
	private SettingHelper setting;

	Context Mycontext;
    public SyncAdapter(Context context, boolean autoInitialize) {
        super(context, autoInitialize);
        db = new Db_Helper(context);
        mContentResolver = context.getContentResolver();
        Mycontext = context;
        trans = new TransferHelper(context);
        setting = new SettingHelper(context);
    }

    @SuppressLint("NewApi")
	public SyncAdapter(
            Context context,
            boolean autoInitialize,
            boolean allowParallelSyncs) {
        super(context, autoInitialize, allowParallelSyncs);
        mContentResolver = context.getContentResolver();
    }
    
	@Override
	public void onPerformSync(Account account, Bundle extras, String authority,
			ContentProviderClient provider, SyncResult syncResult) {
		
		if(setting.getisSyncOtomatis()){
			try{
				db.open();
				String[] val = trans.doSyncBulk(db.getCustForTransfer("WHERE IS_READ=1 AND IS_TRANSFER=0"), true, false);
				if(!val[1].equals("Nothing")){
					showNotification(val[1]);
				}
			}catch(Exception ex){
				showNotification(ex.toString());
			}finally{
				db.close();
				//showNotification("Uploading data to server done.");
			}
		}
	}
	
	private void showNotification(String content){
		NotificationCompat.Builder mBuilder =
		        new NotificationCompat.Builder(Mycontext)
		        .setSmallIcon(android.R.drawable.ic_dialog_info)
		        .setContentTitle("Sinkronisasi State")
		        .setContentText(content);
		Intent resultIntent = new Intent(Mycontext, Splash_Activity.class);
		TaskStackBuilder stackBuilder = TaskStackBuilder.create(Mycontext);
		stackBuilder.addParentStack(Splash_Activity.class);
		// Adds the Intent that starts the Activity to the top of the stack
		stackBuilder.addNextIntent(resultIntent);
		PendingIntent resultPendingIntent =
		        stackBuilder.getPendingIntent(
		            0,
		            PendingIntent.FLAG_UPDATE_CURRENT
		        );
		mBuilder.setContentIntent(resultPendingIntent);
		NotificationManager mNotificationManager =
		    (NotificationManager) Mycontext.getSystemService(Context.NOTIFICATION_SERVICE);
		mNotificationManager.notify(100, mBuilder.build());
	}
}
