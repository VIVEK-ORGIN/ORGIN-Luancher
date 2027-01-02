package com.vivek.orginlauncher;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.provider.CalendarContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    FrameLayout root;
    LinearLayout lock,home,drawer,control,settings,widgets,folder,custom,features,ai;
    GridLayout homeGrid,drawerGrid,folderGrid;
    EditText search;
    List<ResolveInfo> apps=new ArrayList<>();
    boolean dark,torch;
    int theme;
    float downY,downX;
    SharedPreferences pref;

    int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
    GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    int glass(){return Color.argb(72,255,255,255);}
    TextView tv(String s,int z,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER);if(b)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    View sp(int h){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(h)));return v;}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void open(Intent i){try{startActivity(i);}catch(Exception e){toast("Ee phone-il athu illa anna");}}

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        pref=getSharedPreferences("orgin",MODE_PRIVATE);
        dark=pref.getBoolean("dark",false);theme=pref.getInt("theme",0);
        Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);
        apps=getPackageManager().queryIntentActivities(i,0);
        Collections.sort(apps,(a,c)->label(a).compareToIgnoreCase(label(c)));
        build();
    }
    String label(ResolveInfo a){return a.loadLabel(getPackageManager()).toString();}

    void build(){
        root=new FrameLayout(this);
        int[][] themes={{Color.rgb(20,110,255),Color.rgb(150,90,255),Color.rgb(255,110,160)},
            {Color.rgb(0,160,255),Color.rgb(0,220,200),Color.rgb(120,255,170)},
            {Color.rgb(255,120,40),Color.rgb(255,70,120),Color.rgb(150,60,255)},
            {Color.rgb(5,8,25),Color.rgb(35,20,80),Color.rgb(90,20,70)}};
        int[] c=dark?themes[3]:themes[theme];
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,c);
        root.setBackground(g);
        lock=page();home=page();drawer=page();control=page();settings=page();
        widgets=page();folder=page();custom=page();features=page();ai=page();
        LinearLayout[] all={home,drawer,control,settings,widgets,folder,custom,features,ai,lock};
        for(LinearLayout p:all)root.addView(p);
        buildLock();buildHome();buildDrawer();buildControl();buildSettings();
        buildWidgets();buildFolder();buildCustom();buildFeatures();buildAi();
        show(lock);setContentView(root);
    }
    LinearLayout page(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(18),dp(44),dp(18),dp(16));l.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));return l;}
    ScrollView scroll(View v){ScrollView s=new ScrollView(this);s.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));s.addView(v);return s;}
    void show(View v){LinearLayout[] all={lock,home,drawer,control,settings,widgets,folder,custom,features,ai};
        for(LinearLayout p:all)p.setVisibility(p==v?View.VISIBLE:View.GONE);}
    TextView title(LinearLayout p,String s,String sub){TextView t=tv(s,34,true);t.setGravity(Gravity.START);p.addView(t);
        if(sub!=null){TextView u=tv(sub,15,false);u.setGravity(Gravity.START);u.setAlpha(.85f);p.addView(u);}p.addView(sp(16));return t;}

    void buildLock(){
        lock.setGravity(Gravity.CENTER_HORIZONTAL);
        lock.addView(tv("ORGIN",15,true));lock.addView(sp(55));
        lock.addView(tv(new SimpleDateFormat("EEEE, d MMMM",Locale.ENGLISH).format(new Date()),17,false));
        TextClock clock=new TextClock(this);clock.setFormat12Hour("h:mm");clock.setFormat24Hour("H:mm");
        clock.setTextSize(92);clock.setTextColor(Color.WHITE);clock.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        clock.setGravity(Gravity.CENTER);lock.addView(clock);
        lock.addView(tv("Clear 24°  Sunny",16,false));lock.addView(sp(190));
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);
        row.addView(circleBtn("🔦",v->toggleTorch()));row.addView(sp2(150));row.addView(circleBtn("📷",v->open(new Intent(MediaStore.ACTION_IMAGE_CAPTURE))));
        lock.addView(row);lock.addView(sp(24));lock.addView(tv("Swipe up to open  ^",16,false));
        lock.setOnLongClickListener(v->{show(custom);return true;});
    }
    View sp2(int w){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(dp(w),1));return v;}
    TextView circleBtn(String s,View.OnClickListener c){TextView t=tv(s,24,false);t.setBackground(bg(glass(),35));
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(62),dp(62)));t.setOnClickListener(c);return t;}

    void buildHome(){
        LinearLayout w=new LinearLayout(this);w.setOrientation(LinearLayout.VERTICAL);
        w.setPadding(dp(20),dp(14),dp(20),dp(14));w.setBackground(bg(glass(),30));
        TextClock clock=new TextClock(this);clock.setFormat12Hour("h:mm a");clock.setFormat24Hour("H:mm");
        clock.setTextSize(40);clock.setTextColor(Color.WHITE);clock.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        w.addView(clock);TextView d=tv(new SimpleDateFormat("EEEE, d MMMM",Locale.ENGLISH).format(new Date())+"   •   Clear 24°",14,false);
        d.setGravity(Gravity.START);w.addView(d);home.addView(w);home.addView(sp(12));
        TextView s=tv("⌕  Search apps",16,false);s.setGravity(Gravity.CENTER_VERTICAL);s.setPadding(dp(20),0,0,0);
        s.setBackground(bg(glass(),30));s.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(52)));
        s.setOnClickListener(v->{show(drawer);search.requestFocus();});home.addView(s);home.addView(sp(14));
        homeGrid=grid(4);home.addView(scroll(homeGrid));fill(homeGrid,"",16,4);
        LinearLayout dock=new LinearLayout(this);dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(6),dp(6),dp(6),dp(6));dock.setBackground(bg(glass(),34));
        for(int i=0;i<Math.min(4,apps.size());i++)dock.addView(appView(apps.get(i),true,4));
        home.addView(sp(8));home.addView(dock);home.addView(sp(8));
        home.addView(tv("Swipe up: Apps  •  Swipe down: Control  •  Long press: Settings",11,false));
        home.setOnLongClickListener(v->{show(settings);return true;});
    }
    GridLayout grid(int col){GridLayout g=new GridLayout(this);g.setColumnCount(col);g.setLayoutParams(new ViewGroup.LayoutParams(-1,-2));return g;}

    void buildDrawer(){
        title(drawer,"All Apps",null);
        search=new EditText(this);search.setHint("Search apps");search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.argb(190,255,255,255));search.setSingleLine(true);
        search.setPadding(dp(20),0,dp(20),0);search.setBackground(bg(glass(),30));
        search.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(52)));drawer.addView(search);drawer.addView(sp(12));
        LinearLayout cats=new LinearLayout(this);
        String[] names={"All","Social","AI","Widgets","Settings"};
        for(String n:names){TextView t=tv(n,13,true);t.setBackground(bg(glass(),22));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),1);lp.setMargins(dp(3),0,dp(3),0);t.setLayoutParams(lp);
            t.setOnClickListener(v->{if(n.equals("Social"))show(folder);else if(n.equals("AI"))show(ai);
                else if(n.equals("Widgets"))show(widgets);else if(n.equals("Settings"))show(settings);else fill(drawerGrid,"",999,5);});
            cats.addView(t);}
        drawer.addView(cats);drawer.addView(sp(12));
        drawerGrid=grid(5);drawer.addView(scroll(drawerGrid));fill(drawerGrid,"",999,5);
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){fill(drawerGrid,s.toString(),999,5);}
            public void afterTextChanged(Editable s){}});
    }
    void fill(GridLayout g,String q,int limit,int col){g.removeAllViews();int n=0;
        for(ResolveInfo a:apps){if(!label(a).toLowerCase().contains(q.toLowerCase()))continue;
            if(n++>=limit)break;g.addView(appView(a,false,col));}}
    View appView(ResolveInfo a,boolean dock,int col){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setGravity(Gravity.CENTER);
        int w=dock?dp(76):getResources().getDisplayMetrics().widthPixels/col-dp(9);
        box.setLayoutParams(new ViewGroup.LayoutParams(w,dp(dock?70:92)));
        ImageView icon=new ImageView(this);icon.setImageDrawable(a.loadIcon(getPackageManager()));
        icon.setPadding(dp(6),dp(6),dp(6),dp(6));icon.setBackground(bg(glass(),30));icon.setClipToOutline(true);
        icon.setOutlineProvider(new ViewOutlineProvider(){public void getOutline(View v,Outline o){o.setOval(0,0,v.getWidth(),v.getHeight());}});
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(56)));box.addView(icon);
        if(!dock){TextView l=tv(label(a),11,false);l.setSingleLine(true);l.setEllipsize(TextUtils.TruncateAt.END);box.addView(l);}
        box.setOnClickListener(v->{Intent i=getPackageManager().getLaunchIntentForPackage(a.activityInfo.packageName);
            if(i!=null)startActivity(i);});
        box.setOnLongClickListener(v->{open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            android.net.Uri.parse("package:"+a.activityInfo.packageName)));return true;});
        return box;
    }

    TextView card(String t,String sub,View.OnClickListener c){
        TextView v=tv(t+(sub==null?"":"\n"+sub),17,true);v.setGravity(Gravity.CENTER_VERTICAL);
        v.setPadding(dp(20),dp(12),dp(20),dp(12));v.setBackground(bg(glass(),28));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(12));
        v.setLayoutParams(lp);v.setOnClickListener(c);return v;
    }
    void twoCards(LinearLayout p,String a,String as,View.OnClickListener ac,String b,String bs,View.OnClickListener bc){
        LinearLayout r=new LinearLayout(this);
        TextView x=card(a,as,ac),y=card(b,bs,bc);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(128),1);lp.setMargins(dp(4),0,dp(4),dp(10));
        x.setLayoutParams(lp);y.setLayoutParams(lp);r.addView(x);r.addView(y);p.addView(r);
    }

    void buildControl(){
        title(control,"Control Centre",null);
        twoCards(control,"📶 Wi-Fi","Open panel",v->open(new Intent(Settings.Panel.ACTION_WIFI)),
            "🛜 Bluetooth","Settings",v->open(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
        twoCards(control,"✈️ Airplane","Settings",v->open(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)),
            "🔦 Torch","On / Off",v->toggleTorch());
        twoCards(control,"☀️ Brightness","Display",v->open(new Intent(Settings.ACTION_DISPLAY_SETTINGS)),
            "🌙 Dark Mode",dark?"ON":"OFF",v->{dark=!dark;pref.edit().putBoolean("dark",dark).apply();build();show(control);});
        control.addView(card("🔔 Notifications","Phone notification settings",v->open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS))));
        control.addView(card("Back to Home",null,v->show(home)));
    }
    void toggleTorch(){try{CameraManager cm=(CameraManager)getSystemService(CAMERA_SERVICE);
        torch=!torch;cm.setTorchMode(cm.getCameraIdList()[0],torch);}catch(Exception e){toast("Torch work aayilla");}}

    void buildSettings(){
        title(settings,"Settings","ORGIN Launcher");
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.addView(card("🎨 Customize Lock Screen","Colour-um style-um",v->show(custom)));
        body.addView(card("🧩 Widgets","Clock, weather, battery",v->show(widgets)));
        body.addView(card("✨ AI Features","AI Search, Retouch, Erase",v->show(ai)));
        body.addView(card("🪟 Floating / Split / Private","Features page",v->show(features)));
        body.addView(card("🌙 Dark Mode",dark?"ON":"OFF",v->{dark=!dark;pref.edit().putBoolean("dark",dark).apply();build();show(settings);}));
        body.addView(card("🖼️ Change Wallpaper",null,v->open(Intent.createChooser(new Intent(Intent.ACTION_SET_WALLPAPER),"Wallpaper"))));
        body.addView(card("🏠 Set Default Launcher",null,v->open(new Intent(Settings.ACTION_HOME_SETTINGS))));
        body.addView(card("⚙️ Phone Settings",null,v->open(new Intent(Settings.ACTION_SETTINGS))));
        body.addView(card("Back to Home",null,v->show(home)));
        settings.addView(scroll(body));
    }
    int battery(){Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        return i==null?0:i.getIntExtra(BatteryManager.EXTRA_LEVEL,0);}
    void buildWidgets(){
        title(widgets,"Widgets","Stacked widgets");
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.addView(card("🕐 Clock","Open alarm / clock",v->open(new Intent(AlarmClock.ACTION_SHOW_ALARMS))));
        body.addView(card("☀️ Weather 24°","Clear, Sunny",v->toast("Weather app open cheyyan home-il search cheyyu")));
        body.addView(card("🔋 Battery "+battery()+"%","Battery settings",v->open(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))));
        body.addView(card("📅 Calendar","Events today",v->open(new Intent(Intent.ACTION_VIEW,CalendarContract.CONTENT_URI))));
        body.addView(card("🎵 Music","Midnight Sky",v->open(new Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER))));
        body.addView(card("❤️ Health","Health app search",v->{show(drawer);search.setText("Health");}));
        body.addView(card("Back to Home",null,v->show(home)));
        widgets.addView(scroll(body));
    }
    void buildFolder(){
        title(folder,"Social","Folder");
        folderGrid=grid(4);folder.addView(scroll(folderGrid));
        String[] keys={"whatsapp","instagram","telegram","facebook","messenger","youtube","snapchat","twitter"};
        int n=0;for(ResolveInfo a:apps)for(String k:keys)
            if(a.activityInfo.packageName.toLowerCase().contains(k)){folderGrid.addView(appView(a,false,4));n++;}
        if(n==0)fill(folderGrid,"",12,4);
        folder.addView(card("Back to Apps",null,v->show(drawer)));
    }
    void buildCustom(){
        title(custom,"Customize","Lock screen");
        String[] names={"Blue Pink","Blue Green","Orange Pink","Dark"};
        for(int i=0;i<names.length;i++){final int x=i;
            custom.addView(card("🎨 "+names[i],"Ee colour idu",v->{theme=x;dark=x==3;
                pref.edit().putInt("theme",x).putBoolean("dark",dark).apply();build();show(custom);}));}
        custom.addView(card("🖼️ Wallpaper","Photo idu",v->open(Intent.createChooser(new Intent(Intent.ACTION_SET_WALLPAPER),"Wallpaper"))));
        custom.addView(card("Lock Screen Kaanu",null,v->show(lock)));
        custom.addView(card("Back to Home",null,v->show(home)));
    }
    void buildFeatures(){
        title(features,"Features","Floating, split, private");
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.addView(card("🪟 Floating Window","Recents-il app icon adichu floating nokku",v->toast("Recents open cheythu app icon adikku anna")));
        body.addView(card("◫ Split Screen","Recents-il ninnu split cheyyu",v->toast("Recents-il app icon adichal Split screen kaanum")));
        body.addView(card("🧩 Stacked Widgets",null,v->show(widgets)));
        body.addView(card("🔔 Stacked Notifications",null,v->open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS))));
        body.addView(card("🛡️ Private Space","Fingerprint / PIN vechu open cheyyu",v->{
            android.app.KeyguardManager km=(android.app.KeyguardManager)getSystemService(KEYGUARD_SERVICE);
            Intent i=km.createConfirmDeviceCredentialIntent("Private Space","Fingerprint / PIN idu");
            if(i!=null)startActivity(i);else open(new Intent(Settings.ACTION_SECURITY_SETTINGS));}));
        body.addView(card("Back to Home",null,v->show(home)));
        features.addView(scroll(body));
    }
    void buildAi(){
        title(ai,"AI features","Smarter tools");
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        twoCards(body,"⌕ AI Search","Answers",v->{show(drawer);search.requestFocus();},
            "✨ AI Retouch","Photos",v->open(new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)));
        twoCards(body,"🧽 AI Erase","Gallery-il edit",v->open(new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)),
            "⭕ Circle Search","Assistant",v->open(new Intent(Intent.ACTION_ASSIST)));
        twoCards(body,"💬 AI Captions","Accessibility",v->open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)),
            "📞 Smart Call","Call settings",v->open(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)));
        body.addView(card("📄 DocMaster  NEW","Documents",v->open(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*"))));
        body.addView(card("Back to Home",null,v->show(home)));
        ai.addView(scroll(body));
    }

    @Override public boolean dispatchTouchEvent(MotionEvent e){
        if(e.getAction()==MotionEvent.ACTION_DOWN){downY=e.getY();downX=e.getX();}
        if(e.getAction()==MotionEvent.ACTION_UP){
            float dy=e.getY()-downY;
            if(dy<-dp(110)&&lock.getVisibility()==View.VISIBLE)show(home);
            else if(dy<-dp(110)&&home.getVisibility()==View.VISIBLE)show(drawer);
            else if(dy>dp(110)&&home.getVisibility()==View.VISIBLE)show(control);
            else if(dy>dp(130)&&(drawer.getVisibility()==View.VISIBLE||control.getVisibility()==View.VISIBLE))show(home);
        }
        return super.dispatchTouchEvent(e);
    }
    @Override public void onBackPressed(){
        if(lock.getVisibility()!=View.VISIBLE&&home.getVisibility()!=View.VISIBLE)show(home);
    }
}
