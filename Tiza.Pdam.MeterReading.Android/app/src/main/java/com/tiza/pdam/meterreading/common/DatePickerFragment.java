package com.tiza.pdam.meterreading.common;

import java.util.Calendar;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import androidx.fragment.app.DialogFragment;
import android.widget.DatePicker;
import android.widget.EditText;

public class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {

    public EditText valToSet;

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // Use the current date as the default date in the picker
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        // Create a new instance of DatePickerDialog and return it
        return new DatePickerDialog(getActivity(), this, year, month, day);
    }

    public void onDateSet(DatePicker view, int year, int month, int day) {
        // Do something with the date chosen by the user
        String strDate = getddmmyyDate(year, month + 1, day);
        valToSet.setText(strDate);
        //Toast.makeText(getActivity(), String.valueOf(year), Toast.LENGTH_SHORT).show();
    }

    private String getddmmyyDate(int year, int month, int day) {
        String strDate = "";
        String dd = "";
        String mm = "";
        String yy = String.valueOf(year);
        if (day > 9) {
            dd = String.valueOf(day);
        } else {
            dd = "0" + String.valueOf(day);
        }
        if (month > 9) {
            mm = String.valueOf(month);
        } else {
            mm = "0" + String.valueOf(month);
        }
        strDate = dd + "-" + mm + "-" + yy;
        return strDate;
    }

}
