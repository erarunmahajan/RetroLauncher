package com.arun.retro;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.camera2.CameraManager;
import android.os.*;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.view.*;
import android.view.animation.AlphaAnimation;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    private static final int LOCK=0, HOME=1, APPS=2, PANEL=3, SETTINGS=4;
    private int screen=LOCK;
    private LinearLayout root, content, header;
    private boolean torch=false, dark=true;
    private float downY, downX;
    private EditText search;
    private final ArrayList<AppEntry> allApps=new ArrayList<>();
    private SharedPreferences prefs;

    static class AppEntry {
        String name, pkg, cls;
        AppEntry(String n,String p,String c){name=n;pkg=p;cls=c;}
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("retro",MODE_PRIVATE);
        dark=prefs.getBoolean("dark",true);
        loadApps();
        try {
            IntentFilter filter=new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if(Build.VERSION.SDK_INT>=33) registerReceiver(screenOff,filter,Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(screenOff,filter);
        } catch(Exception ignored){}
        show(LOCK);
    }
    private final BroadcastReceiver screenOff=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent i){ show(LOCK); }
    };
    @Override protected void onDestroy(){ try{unregisterReceiver(screenOff);}catch(Exception ignored){} super.onDestroy(); }
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);show(HOME);}
    @Override public void onBackPressed(){ if(screen!=HOME)show(HOME); else show(LOCK); }

    private int bg(){return dark?Color.rgb(9,13,18):Color.rgb(239,242,235);}
    private int fg(){return dark?Color.rgb(237,242,230):Color.rgb(23,34,32);}
    private int muted(){return dark?Color.rgb(130,151,145):Color.rgb(94,112,105);}
    private int accent(){return dark?Color.rgb(153,231,192):Color.rgb(30,116,83);}

    private void show(int s){
        screen=s;
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg()); root.setPadding(dp(24),dp(24),dp(24),dp(18));
        content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        if(s==LOCK) lockScreen(); else if(s==HOME) homeScreen(); else if(s==APPS) appsScreen(); else if(s==PANEL) panelScreen(); else settingsScreen();
        setContentView(root);
        AlphaAnimation a=new AlphaAnimation(0f,1f); a.setDuration(180); root.startAnimation(a);
    }

    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private TextView label(String t,int size,boolean bold){
        TextView v=new TextView(this); v.setText(t); v.setTextSize(size); v.setTextColor(fg());
        v.setTypeface(Typeface.create("monospace",bold?Typeface.BOLD:Typeface.NORMAL));
        v.setPadding(0,dp(8),0,dp(8)); return v;
    }
    private void addText(String t,int size,boolean bold,Runnable action){
        TextView v=label(t,size,bold); content.addView(v);
        if(action!=null){v.setClickable(true);v.setOnClickListener(x->action.run());}
    }
    private void gap(int h){View v=new View(this);content.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void rule(){TextView v=label("────────────────────────",12,false);v.setTextColor(muted());content.addView(v);}
    private void heading(String t){TextView v=label(t.toUpperCase(Locale.ROOT),12,true);v.setTextColor(accent());content.addView(v);}
    private void button(String t,Runnable r){
        TextView v=label(t,17,true); v.setTextColor(fg()); v.setPadding(dp(14),dp(13),dp(14),dp(13));
        v.setBackground(round(dark?Color.rgb(20,29,34):Color.WHITE,dp(12)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);content.addView(v,lp);
        v.setOnClickListener(x->r.run());
    }
    private android.graphics.drawable.GradientDrawable round(int color,int radius){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;
    }
    private void clockBlock(){
        TextView time=label("",62,true);time.setGravity(Gravity.CENTER);time.setTextColor(accent());
        time.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL)); content.addView(time);
        TextClock clock=new TextClock(this);clock.setFormat12Hour("hh:mm");clock.setFormat24Hour("HH:mm");
        clock.setTextSize(62);clock.setGravity(Gravity.CENTER);clock.setTextColor(accent());
        content.removeView(time);content.addView(clock);
        TextClock date=new TextClock(this);date.setFormat12Hour("EEEE  ·  dd MMM");date.setFormat24Hour("EEEE  ·  dd MMM");
        date.setTextSize(13);date.setTextColor(muted());date.setGravity(Gravity.CENTER);content.addView(date);
    }
    private void lockScreen(){
        gap(70);heading("RETRO / READY");gap(28);clockBlock();gap(55);
        TextView unlock=label("HOLD TO ENTER  →",15,true);unlock.setGravity(Gravity.CENTER);unlock.setTextColor(fg());
        content.addView(unlock);unlock.setOnLongClickListener(v->{show(HOME);return true;});
        gap(20);TextView hint=label("Your phone, simplified.",12,false);hint.setGravity(Gravity.CENTER);hint.setTextColor(muted());content.addView(hint);
    }
    private void homeScreen(){
        heading("RETRO LAUNCHER");gap(22);clockBlock();gap(26);rule();gap(8);
        heading("FAVOURITES");
        button("01   PHONE",()->go(new Intent(Intent.ACTION_DIAL)));
        button("02   MESSAGES",()->go(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_MESSAGING)));
        button("03   CAMERA",()->go(new Intent("android.media.action.STILL_IMAGE_CAMERA")));
        button("04   APPLICATIONS",()->show(APPS));
        button("05   CONTROL CENTRE",()->show(PANEL));
        gap(12);rule();
        TextView foot=label("SWIPE ↑ APPS     ·     SWIPE ↓ CONTROLS",10,true);foot.setTextColor(muted());foot.setGravity(Gravity.CENTER);content.addView(foot);
        button("⚙   LAUNCHER SETTINGS",()->show(SETTINGS));
    }
    private void loadApps(){
        allApps.clear();Intent q=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list=getPackageManager().queryIntentActivities(q,0);
        Collections.sort(list,new ResolveInfo.DisplayNameComparator(getPackageManager()));
        for(ResolveInfo r:list) allApps.add(new AppEntry(r.loadLabel(getPackageManager()).toString(),r.activityInfo.packageName,r.activityInfo.name));
    }
    private void appsScreen(){
        heading("APPLICATIONS  /  "+allApps.size());gap(12);
        search=new EditText(this);search.setSingleLine(true);search.setTextColor(fg());search.setHintTextColor(muted());
        search.setHint("Search applications");search.setTextSize(15);search.setPadding(dp(14),dp(12),dp(14),dp(12));
        search.setBackground(round(dark?Color.rgb(22,31,36):Color.WHITE,dp(12)));content.addView(search);
        LinearLayout results=new LinearLayout(this);results.setOrientation(LinearLayout.VERTICAL);content.addView(results);
        Runnable refresh=()->{
            results.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);int count=0;
            for(AppEntry app:allApps){if(!app.name.toLowerCase(Locale.ROOT).contains(q))continue;
                TextView item=label("›  "+app.name,16,true);item.setPadding(dp(12),dp(12),dp(8),dp(12));
                results.addView(item);item.setOnClickListener(v->launch(app));count++;
            }
            if(count==0){TextView none=label("No matching applications",13,false);none.setTextColor(muted());results.addView(none);}
        };
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}public void afterTextChanged(android.text.Editable e){}});
        refresh.run();
        gap(16);button("← BACK TO HOME",()->show(HOME));
    }
    private void launch(AppEntry a){
        Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);
        i.setClassName(a.pkg,a.cls);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);go(i);
    }
    private void panelScreen(){
        heading("CONTROL CENTRE");gap(12);button("← HOME",()->show(HOME));
        button("FLASHLIGHT   ·   "+(torch?"ON":"OFF"),this::toggleTorch);
        button("WI-FI SETTINGS",()->go(new Intent(Settings.ACTION_WIFI_SETTINGS)));
        button("BLUETOOTH SETTINGS",()->go(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
        button("SOUND & VOLUME",()->((android.media.AudioManager)getSystemService(AUDIO_SERVICE)).adjustVolume(android.media.AudioManager.ADJUST_SAME,android.media.AudioManager.FLAG_SHOW_UI));
        button("DISPLAY SETTINGS",()->go(new Intent(Settings.ACTION_DISPLAY_SETTINGS)));
        button("ALL ANDROID SETTINGS",()->go(new Intent(Settings.ACTION_SETTINGS)));
        gap(10);rule();heading("NOTIFICATIONS");
        if(Notes.self==null){
            addText("Notification access is not enabled.",13,false,null);
            button("ENABLE NOTIFICATION ACCESS",()->go(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        }else{
            StatusBarNotification[] ns=Notes.self.getActiveNotifications();
            if(ns==null||ns.length==0)addText("No active notifications.",13,false,null);
            else for(StatusBarNotification n:ns){
                Bundle e=n.getNotification().extras;CharSequence title=e.getCharSequence(Notification.EXTRA_TITLE),body=e.getCharSequence(Notification.EXTRA_TEXT);
                if(title==null)continue;button(title+(body==null?"":"\n"+body),()->{try{if(n.getNotification().contentIntent!=null)n.getNotification().contentIntent.send();}catch(Exception ignored){}});
            }
        }
    }
    private void settingsScreen(){
        heading("LAUNCHER SETTINGS");gap(14);button("← HOME",()->show(HOME));
        button("THEME   ·   "+(dark?"DARK":"LIGHT"),()->{dark=!dark;prefs.edit().putBoolean("dark",dark).apply();show(SETTINGS);});
        button("REFRESH APPLICATION LIST",()->{loadApps();toast("Applications refreshed");});
        button("ANDROID HOME SETTINGS",()->go(new Intent(Settings.ACTION_HOME_SETTINGS)));
        button("NOTIFICATION ACCESS",()->go(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        gap(16);rule();heading("ABOUT RETRO");
        addText("A lightweight, text-first launcher built for focus.",14,false,null);
        addText("Version 2.0  ·  Android 8.0+",12,false,null);
        addText("Note: Android's secure lock screen remains controlled by the operating system.",11,false,null);
    }
    private void toggleTorch(){
        if(android.os.Build.VERSION.SDK_INT>=23 && checkSelfPermission(android.Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.CAMERA},41); return;
        }
        try{CameraManager c=(CameraManager)getSystemService(CAMERA_SERVICE);String[] ids=c.getCameraIdList();if(ids.length==0)throw new Exception();
            c.setTorchMode(ids[0],!torch);torch=!torch;show(PANEL);
        }catch(Exception e){toast("Flashlight unavailable. Check camera permission or device support.");}
    }
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==41 && grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED) toggleTorch();
        else if(requestCode==41) toast("Camera permission is needed for the flashlight.");
    }
    private void go(Intent i){try{startActivity(i);}catch(Exception e){toast("This feature is unavailable on this device.");}}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent e){
        if(e.getAction()==MotionEvent.ACTION_DOWN){downY=e.getY();downX=e.getX();}
        if(e.getAction()==MotionEvent.ACTION_UP&&screen==HOME){
            float dy=e.getY()-downY,dx=e.getX()-downX;
            if(Math.abs(dy)>dp(85)&&Math.abs(dy)>Math.abs(dx)){show(dy<0?APPS:PANEL);return true;}
        }
        return super.dispatchTouchEvent(e);
    }
}
