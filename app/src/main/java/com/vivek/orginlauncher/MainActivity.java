package com.vivek.orginlauncher;
import android.app.Activity;import android.content.*;import android.content.pm.ResolveInfo;
import android.graphics.*;import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraManager;import android.os.*;
import android.provider.*;import android.text.*;import android.view.*;
import android.widget.*;import java.text.SimpleDateFormat;import java.util.*;
public class MainActivity extends Activity{
FrameLayout root;LinearLayout lock,home,drawer,control,settings,widgets,folder,custom,features,ai;
GridLayout drawerGrid,folderGrid;EditText search;List<ResolveInfo>apps=new ArrayList<>();
boolean dark,torch;int theme;float downY;SharedPreferences pref;
int dp(int v){return(int)(v*getResources().getDisplayMetrics().density);}
GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);
d.setCornerRadius(dp(r));d.setStroke(dp(1),Color.argb(110,255,255,255));return d;}
int glass(){return Color.argb(58,255,255,255);}
TextView tv(String s,int z,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);
t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER);
t.setTypeface(Typeface.SANS_SERIF,b?Typeface.BOLD:Typeface.NORMAL);return t;}
View sp(int h){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(h)));return v;}
void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
void open(Intent i){try{startActivity(i);}catch(Exception e){toast("Ee phone-il athu illa anna");}}
String label(ResolveInfo a){return a.loadLabel(getPackageManager()).toString();}
@Override protected void onCreate(Bundle b){super.onCreate(b);
pref=getSharedPreferences("orgin4",MODE_PRIVATE);dark=pref.getBoolean("dark",false);theme=pref.getInt("theme",0);
Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);
apps=getPackageManager().queryIntentActivities(i,0);
Collections.sort(apps,(a,c)->label(a).compareToIgnoreCase(label(c)));build();}
void build(){root=new FrameLayout(this);
int[][]th={{Color.rgb(45,145,255),Color.rgb(165,125,255),Color.rgb(255,145,175)},
{Color.rgb(0,165,255),Color.rgb(0,215,200),Color.rgb(120,255,170)},
{Color.rgb(255,140,70),Color.rgb(255,90,140),Color.rgb(165,80,255)},
{Color.rgb(10,16,45),Color.rgb(55,30,110),Color.rgb(120,35,95)}};
root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,dark?th[3]:th[theme]));
lock=page();home=page();drawer=page();control=page();settings=page();widgets=page();
folder=page();custom=page();features=page();ai=page();
LinearLayout[]all={home,drawer,control,settings,widgets,folder,custom,features,ai,lock};
for(LinearLayout p:all)root.addView(p);
buildLock();buildHome();buildDrawer();buildControl();buildSettings();buildWidgets();
buildFolder();buildCustom();buildFeatures();buildAi();show(lock);setContentView(root);}
LinearLayout page(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
l.setPadding(dp(18),dp(42),dp(18),dp(14));l.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));return l;}
ScrollView scroll(View v){ScrollView s=new ScrollView(this);
s.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));s.addView(v);return s;}
void show(View v){LinearLayout[]all={lock,home,drawer,control,settings,widgets,folder,custom,features,ai};
for(LinearLayout p:all)p.setVisibility(p==v?View.VISIBLE:View.GONE);}
void title(LinearLayout p,String s){TextView t=tv(s,32,true);t.setGravity(Gravity.START);p.addView(t);p.addView(sp(14));}
TextClock tallClock(int size){TextClock c=new TextClock(this);c.setFormat12Hour("hh:mm");c.setFormat24Hour("HH:mm");
c.setTextSize(size);c.setTextColor(Color.WHITE);c.setTypeface(Typeface.SANS_SERIF,Typeface.BOLD);
c.setGravity(Gravity.CENTER);c.setScaleX(.62f);c.setIncludeFontPadding(false);return c;}
String date(){return new SimpleDateFormat("EEE, MMM d",Locale.ENGLISH).format(new Date());}
ResolveInfo find(String...keys){for(String k:keys)for(ResolveInfo a:apps)
if(a.activityInfo.packageName.toLowerCase().contains(k)||label(a).toLowerCase().equals(k))return a;return null;}
void launch(ResolveInfo a,String name){if(a==null){toast(name+" ee phone-il illa anna");return;}
Intent i=getPackageManager().getLaunchIntentForPackage(a.activityInfo.packageName);if(i!=null)startActivity(i);}
View tile(String name,String symbol,boolean showLabel,int col,String...keys){
ResolveInfo a=find(keys);LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
box.setGravity(Gravity.CENTER);int w=getResources().getDisplayMetrics().widthPixels/col-dp(9);
box.setLayoutParams(new ViewGroup.LayoutParams(w,dp(showLabel?96:78)));
FrameLayout circle=new FrameLayout(this);GradientDrawable g=new GradientDrawable();
g.setShape(GradientDrawable.OVAL);g.setColor(Color.argb(72,255,255,255));
g.setStroke(dp(1),Color.argb(130,255,255,255));circle.setBackground(g);
circle.setLayoutParams(new LinearLayout.LayoutParams(dp(68),dp(68)));
if(a!=null){ImageView icon=new ImageView(this);icon.setImageDrawable(a.loadIcon(getPackageManager()));
circle.addView(icon,new FrameLayout.LayoutParams(dp(40),dp(40),Gravity.CENTER));}
else circle.addView(tv(symbol,29,true),new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
box.addView(circle);if(showLabel)box.addView(tv(name,13,false));
box.setOnClickListener(v->launch(a,name));
box.setOnLongClickListener(v->{if(a!=null)open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
android.net.Uri.parse("package:"+a.activityInfo.packageName)));return true;});return box;}
View appTile(ResolveInfo a,int col){return tile(label(a),"●",true,col,a.activityInfo.packageName);}
void buildLock(){lock.setGravity(Gravity.CENTER_HORIZONTAL);lock.addView(sp(35));
lock.addView(tv(date(),18,false));lock.addView(tallClock(165));lock.addView(sp(230));
LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER);
r.addView(tile("Phone","☎",false,5,"dialer","phone"));
View s=new View(this);s.setLayoutParams(new LinearLayout.LayoutParams(dp(180),1));r.addView(s);
r.addView(tile("Camera","◎",false,5,"camera"));lock.addView(r);
lock.setOnLongClickListener(v->{show(custom);return true;});}
void buildHome(){LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.BOTTOM);
LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
TextView d=tv(date(),17,false);d.setGravity(Gravity.START);left.addView(d);
TextClock c=tallClock(104);c.setGravity(Gravity.START);left.addView(c);
head.addView(left,new LinearLayout.LayoutParams(0,-2,1.35f));
TextView weather=tv("☀ Clear 24°\nSunny · H:27° L:16°",15,false);weather.setGravity(Gravity.START);
head.addView(weather,new LinearLayout.LayoutParams(0,-2,1f));home.addView(head);home.addView(sp(8));
TextView s=tv("⌕   Search apps                         🎤",16,false);
s.setGravity(Gravity.CENTER_VERTICAL);s.setPadding(dp(20),0,dp(20),0);s.setBackground(bg(glass(),32));
s.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
s.setOnClickListener(v->{show(drawer);search.requestFocus();});home.addView(s);home.addView(sp(14));
GridLayout g=new GridLayout(this);g.setColumnCount(4);home.addView(scroll(g));
g.addView(tile("Photos","✿",true,4,"photos","album","gallery"));
g.addView(tile("Camera","◎",true,4,"camera"));g.addView(tile("Maps","◆",true,4,"maps"));
g.addView(tile("Clock","◷",true,4,"clock","alarm"));g.addView(tile("Weather","☁",true,4,"weather"));
g.addView(tile("Notes","▤",true,4,"notes","keep","note"));
g.addView(tile("Calendar","21",true,4,"calendar"));g.addView(tile("Health","♥",true,4,"health","fitness"));
g.addView(tile("Music","♪",true,4,"music"));g.addView(tile("Files","▰",true,4,"files","filemanager","documents"));
g.addView(tile("Settings","⚙",true,4,"settings"));g.addView(tile("Store","▣",true,4,"vending","playstore","store"));
g.addView(tile("Mail","✉",true,4,"gmail","mail","email"));g.addView(tile("Videos","▶",true,4,"youtube","video"));
g.addView(tile("Wallet","▭",true,4,"wallet","pay"));g.addView(tile("Tools","⚒",true,4,"tools","calculator"));
home.addView(tv("●  ○  ○",11,false));home.addView(sp(6));
LinearLayout dock=new LinearLayout(this);dock.setGravity(Gravity.CENTER);
dock.setPadding(dp(8),dp(8),dp(8),dp(8));dock.setBackground(bg(glass(),38));
dock.addView(tile("Phone","☎",false,4,"dialer","phone"));
dock.addView(tile("Messages","●●●",false,4,"messaging","messages"));
dock.addView(tile("Browser","◎",false,4,"browser","chrome"));
dock.addView(tile("Camera","◎",false,4,"camera"));home.addView(dock);
home.setOnLongClickListener(v->{show(settings);return true;});}
void buildDrawer(){search=new EditText(this);search.setHint("Search apps");search.setTextColor(Color.WHITE);
search.setHintTextColor(Color.argb(200,255,255,255));search.setTypeface(Typeface.SANS_SERIF);
search.setSingleLine(true);search.setPadding(dp(22),0,dp(22),0);search.setBackground(bg(glass(),32));
search.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(58)));drawer.addView(search);drawer.addView(sp(12));
LinearLayout cats=new LinearLayout(this);String[]names={"All","Communication","Entertainment","Tools","Games"};
for(String name:names){TextView t=tv(name,12,true);
t.setBackground(bg(name.equals("All")?Color.argb(220,255,255,255):glass(),24));
if(name.equals("All"))t.setTextColor(Color.rgb(90,70,180));
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(42),1);lp.setMargins(dp(3),0,dp(3),0);
t.setLayoutParams(lp);t.setOnClickListener(v->filterDrawer(name));cats.addView(t);}
drawer.addView(cats);drawer.addView(sp(14));drawerGrid=new GridLayout(this);drawerGrid.setColumnCount(5);
drawer.addView(scroll(drawerGrid));fillDrawer("");
LinearLayout dock=new LinearLayout(this);dock.setGravity(Gravity.CENTER);dock.setBackground(bg(glass(),36));
dock.setPadding(dp(6),dp(6),dp(6),dp(6));
dock.addView(tile("Phone","☎",false,5,"dialer","phone"));
dock.addView(tile("Messages","●●●",false,5,"messaging","messages"));
dock.addView(tile("Google","G",false,5,"googlequicksearchbox","chrome"));
dock.addView(tile("Camera","◎",false,5,"camera"));
dock.addView(tile("Settings","⚙",false,5,"settings"));drawer.addView(dock);
search.addTextChangedListener(new TextWatcher(){
public void beforeTextChanged(CharSequence s,int a,int b,int c){}
public void onTextChanged(CharSequence s,int a,int b,int c){fillDrawer(s.toString());}
public void afterTextChanged(Editable s){}});}
void fillDrawer(String q){drawerGrid.removeAllViews();for(ResolveInfo a:apps)
if(label(a).toLowerCase().contains(q.toLowerCase()))drawerGrid.addView(appTile(a,5));}
void filterDrawer(String cat){if(cat.equals("All")){fillDrawer("");return;}
String[]keys=cat.equals("Communication")?new String[]{"whatsapp","telegram","messaging","dialer","gmail","instagram","facebook"}:
cat.equals("Entertainment")?new String[]{"youtube","music","video","spotify","netflix"}:
cat.equals("Games")?new String[]{"freefire","game","pubg","bgmi"}:
new String[]{"settings","calculator","files","clock","calendar"};
drawerGrid.removeAllViews();for(ResolveInfo a:apps)for(String k:keys)
if(a.activityInfo.packageName.toLowerCase().contains(k))drawerGrid.addView(appTile(a,5));}
TextView card(String t,String sub,View.OnClickListener c){TextView v=tv(t+(sub==null?"":"\n"+sub),16,true);
v.setGravity(Gravity.CENTER_VERTICAL);v.setPadding(dp(20),dp(12),dp(20),dp(12));v.setBackground(bg(glass(),28));
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(12));
v.setLayoutParams(lp);v.setOnClickListener(c);return v;}
void two(LinearLayout p,String a,String as,View.OnClickListener ac,String b,String bs,View.OnClickListener bc){
LinearLayout r=new LinearLayout(this);TextView x=card(a,as,ac),y=card(b,bs,bc);
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(150),1);lp.setMargins(dp(4),0,dp(4),dp(10));
x.setLayoutParams(lp);y.setLayoutParams(lp);r.addView(x);r.addView(y);p.addView(r);}
void buildSettings(){TextView back=tv("‹",34,true);back.setGravity(Gravity.START);
back.setOnClickListener(v->show(home));settings.addView(back);
settings.addView(tv("Orgin Settings",36,false));settings.addView(sp(24));
LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18),dp(8),dp(18),dp(8));box.setBackground(bg(glass(),30));
box.addView(row("▧","Wallpaper","Blue & Pink Gradient","›",v->show(custom)));
box.addView(row("▦","Icon shape","Glass Circle","›",v->toast("Glass circle aanu anna")));
box.addView(row("☾","Dark mode","Use dark theme",dark?"●━━":"━━●",v->{dark=!dark;
pref.edit().putBoolean("dark",dark).apply();build();show(settings);}));
box.addView(row("▬","Dock","4 apps, centered","›",v->show(home)));
box.addView(row("⌕","Search bar","Show on home screen","━━●",v->show(home)));
settings.addView(box);settings.addView(sp(18));
LinearLayout about=new LinearLayout(this);about.setOrientation(LinearLayout.VERTICAL);
about.setPadding(dp(18),dp(8),dp(18),dp(8));about.setBackground(bg(glass(),30));
about.addView(row("i","About Orgin","Version 1.0.0","›",v->show(features)));
settings.addView(about);settings.addView(sp(80));settings.addView(tv("Orgin Launcher\nMake it yours",15,true));}
View row(String icon,String t,String sub,String right,View.OnClickListener c){
LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(0,dp(14),0,dp(14));
TextView ic=tv(icon,24,true);ic.setBackground(bg(glass(),30));
r.addView(ic,new LinearLayout.LayoutParams(dp(58),dp(58)));
TextView tx=tv(t+"\n"+sub,17,false);tx.setGravity(Gravity.START);
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(16),0,0,0);
r.addView(tx,lp);r.addView(tv(right,22,false));r.setOnClickListener(c);return r;}
void buildControl(){title(control,"Control Centre");
two(control,"Wi-Fi","Open panel",v->open(new Intent(Settings.Panel.ACTION_WIFI)),
"Bluetooth","Settings",v->open(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
two(control,"Airplane","Settings",v->open(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)),
"Torch","On / Off",v->toggleTorch());
two(control,"Brightness","Display",v->open(new Intent(Settings.ACTION_DISPLAY_SETTINGS)),
"Dark Mode",dark?"ON":"OFF",v->{dark=!dark;pref.edit().putBoolean("dark",dark).apply();build();show(control);});
control.addView(card("Back to Home",null,v->show(home)));}
void toggleTorch(){try{CameraManager cm=(CameraManager)getSystemService(CAMERA_SERVICE);
torch=!torch;cm.setTorchMode(cm.getCameraIdList()[0],torch);}catch(Exception e){toast("Torch work aayilla");}}
int battery(){Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
return i==null?0:i.getIntExtra(BatteryManager.EXTRA_LEVEL,0);}
void buildWidgets(){TextView s=tv("⌕   Search apps and web        🎤  G",15,false);
s.setGravity(Gravity.CENTER_VERTICAL);s.setPadding(dp(20),0,dp(20),0);s.setBackground(bg(glass(),32));
s.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));s.setOnClickListener(v->show(drawer));
widgets.addView(s);widgets.addView(sp(16));
LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
two(body,date()+"\n08:21","Sunny 24°",v->open(new Intent(AlarmClock.ACTION_SHOW_ALARMS)),
"☀ 24°","Sunny\nH:27° L:18°",v->toast("Live weather alla anna"));
two(body,"Calendar","Design Review\nLunch\nGym",v->open(new Intent(Intent.ACTION_VIEW,CalendarContract.CONTENT_URI)),
"Midnight City","M83 · Neon Nights\n◁  ❚❚  ▷",v->open(new Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER)));
body.addView(card("Battery "+battery()+"%","Good",v->open(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))));
body.addView(card("AI Features",null,v->show(ai)));body.addView(card("Back to Home",null,v->show(home)));
widgets.addView(scroll(body));}
void buildFolder(){LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
panel.setPadding(dp(18),dp(20),dp(18),dp(20));panel.setBackground(bg(glass(),38));
panel.addView(tv("Social",26,false));panel.addView(sp(16));
folderGrid=new GridLayout(this);folderGrid.setColumnCount(3);panel.addView(folderGrid);
folderGrid.addView(tile("Instagram","◎",true,3,"instagram"));
folderGrid.addView(tile("WhatsApp","☎",true,3,"whatsapp"));
folderGrid.addView(tile("Telegram","➤",true,3,"telegram"));
folderGrid.addView(tile("TikTok","♪",true,3,"tiktok","musically"));
folderGrid.addView(tile("Snapchat","●",true,3,"snapchat"));
folderGrid.addView(tile("X","X",true,3,"twitter"));
folderGrid.addView(tile("Facebook","f",true,3,"facebook"));
folderGrid.addView(tile("YouTube","▶",true,3,"youtube"));
folderGrid.addView(tile("Messages","●●●",true,3,"messaging","messages"));
folder.addView(sp(40));folder.addView(panel);folder.addView(sp(30));
folder.addView(tv("Recent  ^",18,false));folder.addView(sp(12));
folder.addView(card("Lock Screen  08:21",date(),v->show(lock)));
folder.addView(card("Back to Apps",null,v->show(drawer)));}
void buildCustom(){LinearLayout head=new LinearLayout(this);
TextView back=tv("‹",30,true);back.setOnClickListener(v->show(settings));head.addView(back);
head.addView(tv("Customize Lock Screen",20,true),new LinearLayout.LayoutParams(0,-2,1));
TextView done=tv("Done",15,true);done.setTextColor(Color.BLACK);done.setBackground(bg(Color.WHITE,18));
done.setPadding(dp(16),dp(8),dp(16),dp(8));done.setOnClickListener(v->show(lock));head.addView(done);
custom.addView(head);custom.addView(sp(20));custom.addView(tv(date(),17,false));custom.addView(tallClock(150));
LinearLayout r=new LinearLayout(this);TextView a=card("24°\nSunny","H:28° L:16°",v->{}),b=card(battery()+"%","Battery",v->{});
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(110),1);lp.setMargins(dp(4),0,dp(4),dp(10));
a.setLayoutParams(lp);b.setLayoutParams(lp);r.addView(a);r.addView(b);custom.addView(r);
custom.addView(card("8,432 Steps","Goal 10,000",v->toast("Steps live alla anna")));
LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
panel.setPadding(dp(16),dp(16),dp(16),dp(16));panel.setBackground(bg(Color.argb(235,25,25,35),28));
panel.addView(tv("Font        Wallpaper        Widgets        Effects",14,true));panel.addView(sp(14));
String[]names={"Blue Pink","Blue Green","Orange Pink","Dark"};
for(int i=0;i<names.length;i++){final int x=i;panel.addView(card(names[i],null,v->{theme=x;dark=x==3;
pref.edit().putInt("theme",x).putBoolean("dark",dark).apply();build();show(custom);}));}
panel.addView(card("Add Wallpaper Photo",null,v->open(Intent.createChooser(
new Intent(Intent.ACTION_SET_WALLPAPER),"Wallpaper"))));custom.addView(scroll(panel));}
void buildFeatures(){title(features,"Features");
LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
body.addView(card("Floating Window","Recents-il app icon adikku",v->toast("Recents-il app icon adikku anna")));
body.addView(card("Split Screen","Recents-il ninnu split cheyyu",v->toast("Recents-il Split kaanum")));
body.addView(card("Stacked Widgets",null,v->show(widgets)));
body.addView(card("Stacked Notifications",null,v->open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS))));
body.addView(card("Private Space","Fingerprint / PIN",v->{android.app.KeyguardManager km=
(android.app.KeyguardManager)getSystemService(KEYGUARD_SERVICE);
Intent i=km.createConfirmDeviceCredentialIntent("Private Space","Fingerprint / PIN idu");
if(i!=null)startActivity(i);else open(new Intent(Settings.ACTION_SECURITY_SETTINGS));}));
body.addView(card("Set Default Launcher",null,v->open(new Intent(Settings.ACTION_HOME_SETTINGS))));
body.addView(card("Back to Home",null,v->show(home)));features.addView(scroll(body));}
void buildAi(){title(ai,"AI features");
LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
two(body,"AI Search","Answers",v->show(drawer),"AI Retouch","Photos",
v->open(new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)));
two(body,"AI Erase","Gallery edit",v->open(new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)),
"Circle Search","Assistant",v->open(new Intent(Intent.ACTION_ASSIST)));
two(body,"AI Captions","Accessibility",v->open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)),
"Smart Call","Call settings",v->open(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)));
body.addView(card("DocMaster  NEW","Documents",v->open(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*"))));
body.addView(card("Back to Home",null,v->show(home)));ai.addView(scroll(body));}
@Override public boolean dispatchTouchEvent(MotionEvent e){
if(e.getAction()==MotionEvent.ACTION_DOWN)downY=e.getY();
if(e.getAction()==MotionEvent.ACTION_UP){float dy=e.getY()-downY;
if(dy<-dp(110)&&lock.getVisibility()==View.VISIBLE)show(home);
else if(dy<-dp(110)&&home.getVisibility()==View.VISIBLE)show(drawer);
else if(dy>dp(110)&&home.getVisibility()==View.VISIBLE)show(control);
else if(dy>dp(130)&&(drawer.getVisibility()==View.VISIBLE||control.getVisibility()==View.VISIBLE))show(home);}
return super.dispatchTouchEvent(e);}
@Override public void onBackPressed(){
if(lock.getVisibility()!=View.VISIBLE&&home.getVisibility()!=View.VISIBLE)show(home);}
}
