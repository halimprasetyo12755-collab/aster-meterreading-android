package com.tiza.pdam.meterreading.common;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;

// import com.jeremyfeinstein.slidingmenu.lib.app.SlidingFragmentActivity;
import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;
import com.tiza.pdam.meterreading.Main_Fragment;
import com.tiza.pdam.meterreading.Menu_Fragment;
import com.tiza.pdam.meterreading.R;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

public class Layout_Helper {

    private Context context;
    private SlidingMenu slidingMenu;

    public Layout_Helper(Context context, SlidingMenu slidingMenu) {
        this.context = context;
        this.slidingMenu = slidingMenu;
    }

    public void switchContent(Fragment fragment, String tag) {
        ((AppCompatActivity) context).getSupportFragmentManager().popBackStack();
        ((AppCompatActivity) context).getSupportFragmentManager()
                .beginTransaction()
                .addToBackStack(null)
                .replace(R.id.FrameUtama, fragment, tag)
                .commit();
        slidingMenu.showContent();
    }

    public void popBackStack(Fragment fragment, String tag) {

        ((AppCompatActivity) context).getSupportFragmentManager().popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        ((AppCompatActivity) context).getSupportFragmentManager().popBackStack();
        ((AppCompatActivity) context).getSupportFragmentManager()
                .beginTransaction()
                .addToBackStack(null)
                .replace(R.id.FrameUtama, fragment, tag)
                .commit();
    }

    public void switchContentWithBackStack(Fragment fragment, String tag) {
        ((AppCompatActivity) context).getSupportFragmentManager()
                .beginTransaction()
                .addToBackStack(null)
                .replace(R.id.FrameUtama, fragment, tag)
                .commit();
    }

    public void switchMenuContent(Fragment fragment, String tag) {
        ((AppCompatActivity) context).getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.FrameMenu, fragment, tag)
                .commit();
    }

    public void configureSlideMenu() {
        ((AppCompatActivity) context).getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.FrameUtama, new Main_Fragment())
                .commit();

        slidingMenu.setMenu(R.layout.frame_menu);
        ((AppCompatActivity) context).getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.FrameMenu, new Menu_Fragment())
                .commit();

        slidingMenu.setMode(SlidingMenu.LEFT);
        slidingMenu.setBehindOffsetRes(R.dimen.slidingmenu_offset);
        slidingMenu.setFadeDegree(0.35f);
        slidingMenu.setTouchModeAbove(SlidingMenu.TOUCHMODE_MARGIN);

        ((AppCompatActivity) context).getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        GradientDrawable bg = (GradientDrawable) ContextCompat.getDrawable(((AppCompatActivity) context), R.drawable.actionbar_gradient);
        ((AppCompatActivity) context).getSupportActionBar().setBackgroundDrawable(bg);

        slidingMenu.setTouchModeAbove(SlidingMenu.TOUCHMODE_MARGIN);
    }
}
