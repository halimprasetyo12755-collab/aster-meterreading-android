package com.tiza.pdam.meterreading.common;

import android.app.FragmentManager;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.support.v4.app.Fragment;

import com.jeremyfeinstein.slidingmenu.lib.app.SlidingFragmentActivity;
import com.jeremyfeinstein.slidingmenu.lib.SlidingMenu;
import com.tiza.pdam.meterreading.Main_Fragment;
import com.tiza.pdam.meterreading.Menu_Fragment;
import com.tiza.pdam.meterreading.R;

public class Layout_Helper {
	
	private Context context;
	
	public Layout_Helper(Context context){
		this.context = context;
	}
	
	public void switchContent(Fragment fragment, String tag) {
		((SlidingFragmentActivity)context).getSupportFragmentManager().popBackStack();
		((SlidingFragmentActivity)context).getSupportFragmentManager()
		.beginTransaction()
		.addToBackStack(null)
		.replace(R.id.FrameUtama, fragment, tag)
		.commit();
		((SlidingFragmentActivity)context).getSlidingMenu().showContent();
	}
	
	public void popBackStack(Fragment fragment, String tag) {
		
		((SlidingFragmentActivity)context).getSupportFragmentManager().popBackStack(null,FragmentManager.POP_BACK_STACK_INCLUSIVE);
		((SlidingFragmentActivity)context).getSupportFragmentManager().popBackStack();
		((SlidingFragmentActivity)context).getSupportFragmentManager()
		.beginTransaction()
		.addToBackStack(null)
		.replace(R.id.FrameUtama, fragment, tag)
		.commit();
	}
	
	public void switchContentWithBackStack(Fragment fragment, String tag) {
		((SlidingFragmentActivity)context).getSupportFragmentManager()
		.beginTransaction()
		.addToBackStack(null)
		.replace(R.id.FrameUtama, fragment, tag)
		.commit();
	}
	
	public void switchMenuContent(Fragment fragment, String tag) {
		((SlidingFragmentActivity)context).getSupportFragmentManager()
		.beginTransaction()
		.replace(R.id.FrameMenu, fragment, tag)
		.commit();
	}

	public void configureSlideMenu(){
		((SlidingFragmentActivity)context).getSupportFragmentManager()
		.beginTransaction()
		.replace(R.id.FrameUtama, new Main_Fragment())
		.commit();
		
		((SlidingFragmentActivity)context).setBehindContentView(R.layout.frame_menu);
		((SlidingFragmentActivity)context).getSupportFragmentManager()
		.beginTransaction()
		.replace(R.id.FrameMenu, new Menu_Fragment())
		.commit();
		
		SlidingMenu menu = ((SlidingFragmentActivity)context).getSlidingMenu();
		menu.setMode(SlidingMenu.LEFT);
		menu.setBehindOffsetRes(R.dimen.slidingmenu_offset);
        menu.setFadeDegree(0.35f);      
        menu.setTouchModeAbove(SlidingMenu.TOUCHMODE_MARGIN);
        
        ((SlidingFragmentActivity)context).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        GradientDrawable bg = (GradientDrawable)((SlidingFragmentActivity)context).getResources().getDrawable(R.drawable.actionbar_gradient);
        ((SlidingFragmentActivity)context).getSupportActionBar().setBackgroundDrawable(bg);
        
        ((SlidingFragmentActivity)context).getSlidingMenu().setTouchModeAbove(SlidingMenu.TOUCHMODE_MARGIN);
	}
}
