package com.tiza.pdam.meterreading.common;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import android.telephony.TelephonyManager;
import android.widget.Toast;

/**
 * Created by neutro on 8/8/16.
 * Updated by Sonyse on 8/9/16.
 */
public class DeviceInfo {
    /** Returns the consumer friendly device name */

    private TelephonyManager telephonyManager;

    public DeviceInfo(Context context){
        telephonyManager =(TelephonyManager)context.getSystemService(Context.TELEPHONY_SERVICE);
    }

    public  String getDeviceImei(){
        try {
            String imei = telephonyManager.getDeviceId();
            if (imei != null) {
                return capitalize(imei);
            } else {
                return "No Imei";
            }
        }
        catch(Exception ex)
        {
            return ex.getMessage();
        }



    }

    public String getDevicePhoneNo(){
        try
        {
            String phoneNo = telephonyManager.getLine1Number();
            if (phoneNo != null) {
                return capitalize(phoneNo);
            }
            else
            {
                return "No SIM Card";
            }

        }
        catch(Exception ex)
        {
            return ex.getMessage();
        }
    }


    public String getDeviceName() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        String serial = Build.SERIAL;
        if (manufacturer == null) {
             manufacturer = "";
        }

        if (model == null) {
             model = "";
        }

        if (serial == null) {
             serial = "";
        }

        if (model.startsWith(manufacturer)) {
            return capitalize(model);
        }

        return capitalize(manufacturer) + " " + model + " SN: " + serial;
    }

    private String capitalize(String str) {
        if (TextUtils.isEmpty(str)) {
            return str;
        }
        char[] arr = str.toCharArray();
        boolean capitalizeNext = true;

//        String phrase = "";
        StringBuilder phrase = new StringBuilder();
        for (char c : arr) {
            if (capitalizeNext && Character.isLetter(c)) {
//                phrase += Character.toUpperCase(c);
                phrase.append(Character.toUpperCase(c));
                capitalizeNext = false;
                continue;
            } else if (Character.isWhitespace(c)) {
                capitalizeNext = true;
            }
//            phrase += c;
            phrase.append(c);
        }

        return phrase.toString();
    }
}
