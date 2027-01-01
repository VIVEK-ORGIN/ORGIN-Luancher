package com . vivek . orginlauncher ;

import android . app . Activity ;
import android . content . Context ;
import android . content . Intent ;
import android . content . pm . ApplicationInfo ;
import android . content . pm . ResolveInfo ;
import android . graphics . Color ;
import android . graphics . drawable . GradientDrawable ;
import android . hardware . camera2 . CameraManager ;
import android . media . AudioManager ;
import android . net . Uri ;
import android . os . BatteryManager ;
import android . os . Bundle ;
import android . provider . MediaStore ;
import android . provider . Settings ;
import android . text . Editable ;
import android . text . TextUtils ;
import android . text . TextWatcher ;
import android . view . Gravity ;
import android . view . MotionEvent ;
import android . view . View ;
import android . view . ViewGroup ;
import android . view . WindowManager ;
import android . widget . BaseAdapter ;
import android . widget . EditText ;
import android . widget . FrameLayout ;
import android . widget . GridView ;
import android . widget . HorizontalScrollView ;
import android . widget . ImageView ;
import android . widget . LinearLayout ;
import android . widget . ScrollView ;
import android . widget . SeekBar ;
import android . widget . TextClock ;
import android . widget . TextView ;
import android . widget . Toast ;
import java . util . ArrayList ;
import java . util . Collections ;
import java . util . HashSet ;
import java . util . List ;
import java . util . Set ;

public class MainActivity extends Activity {
List<ResolveInfo> allApps = new ArrayList<>() ;
List<ResolveInfo> apps = new ArrayList<>() ;
Set<String> hidden = new HashSet<>() ;
List<LinearLayout> docks = new ArrayList<>() ;
BaseAdapter adapter ;
FrameLayout frame ;
LinearLayout home ;
LinearLayout appPage ;
LinearLayout settingsPage ;
LinearLayout control ;
GridView grid ;
String category = "All" ;
String query = "" ;
boolean dark = false ;
boolean dockOn = true ;
boolean torch = false ;
int iconSize = 118 ;
int columns = 5 ;
int wallpaper = 0 ;

GradientDrawable glass(int r) {
GradientDrawable g = new GradientDrawable() ;
g . setColor(Color . argb(85, 255, 255, 255)) ;
g . setCornerRadius(r) ;
g . setStroke(2, Color . argb(120, 255, 255, 255)) ;
return g ;
}

GradientDrawable solid(int color, int r) {
GradientDrawable g = new GradientDrawable() ;
g . setColor(color) ;
g . setCornerRadius(r) ;
return g ;
}

void toast(String s) { Toast . makeText(this, s, Toast . LENGTH_SHORT) . show() ; }

void applyWallpaper() {
int[] colors ;
if (dark) colors = new int[]{Color . rgb(8, 12, 28), Color . rgb(35, 25, 70), Color . rgb(10, 35, 60)} ;
else if (wallpaper == 1) colors = new int[]{Color . rgb(255, 183, 197), Color . rgb(190, 210, 255), Color . rgb(150, 230, 220)} ;
else if (wallpaper == 2) colors = new int[]{Color . rgb(160, 220, 255), Color . rgb(210, 245, 255), Color . rgb(255, 220, 190)} ;
else colors = new int[]{Color . rgb(126, 170, 230), Color . rgb(190, 205, 240), Color . rgb(244, 183, 170), Color . rgb(130, 175, 235)} ;
frame . setBackground(new GradientDrawable(GradientDrawable . Orientation . TL_BR, colors)) ;
}

void filter() {
apps . clear() ;
for (ResolveInfo app : allApps) {
String name = app . loadLabel(getPackageManager()) . toString() ;
int c = app . activityInfo . applicationInfo . category ;
boolean ok = category . equals("All") ;
if (category . equals("Communication")) ok = c == ApplicationInfo . CATEGORY_SOCIAL ;
if (category . equals("Entertainment")) ok = c == ApplicationInfo . CATEGORY_VIDEO || c == ApplicationInfo . CATEGORY_AUDIO ;
if (category . equals("Tools")) ok = c == ApplicationInfo . CATEGORY_PRODUCTIVITY || c == ApplicationInfo . CATEGORY_MAPS || c == ApplicationInfo . CATEGORY_IMAGE ;
if (category . equals("Games")) ok = c == ApplicationInfo . CATEGORY_GAME ;
if (ok && !hidden . contains(app . activityInfo . packageName) && name . toLowerCase() . contains(query)) apps . add(app) ;
}
if (adapter != null) adapter . notifyDataSetChanged() ;
}

void show(View page) {
home . setVisibility(View . GONE) ;
appPage . setVisibility(View . GONE) ;
settingsPage . setVisibility(View . GONE) ;
control . setVisibility(View . GONE) ;
page . setVisibility(View . VISIBLE) ;
}

void open(String action) {
try { startActivity(new Intent(action)) ; } catch (Exception e) { toast("Open cheyyan pattiyilla") ; }
}

void dockApp(LinearLayout dock, Intent intent, String label) {
LinearLayout box = new LinearLayout(this) ;
box . setOrientation(LinearLayout . VERTICAL) ;
box . setGravity(Gravity . CENTER) ;
ResolveInfo info = getPackageManager() . resolveActivity(intent, 0) ;
ImageView icon = new ImageView(this) ;
if (info != null) icon . setImageDrawable(info . loadIcon(getPackageManager())) ;
box . addView(icon, new LinearLayout . LayoutParams(145, 145)) ;
TextView name = new TextView(this) ;
name . setText(label) ;
name . setTextColor(Color . WHITE) ;
name . setTextSize(12) ;
name . setGravity(Gravity . CENTER) ;
box . addView(name) ;
box . setOnClickListener(v -> { try { startActivity(intent) ; } catch (Exception e) {} }) ;
dock . addView(box, new LinearLayout . LayoutParams(0, -2, 1)) ;
}

LinearLayout makeDock() {
LinearLayout dock = new LinearLayout(this) ;
dock . setPadding(24, 24, 24, 20) ;
dock . setBackground(glass(55)) ;
dockApp(dock, new Intent(Intent . ACTION_DIAL), "Phone") ;
dockApp(dock, new Intent(Intent . ACTION_SENDTO, Uri . parse("smsto:")), "Messages") ;
dockApp(dock, new Intent(Intent . ACTION_VIEW, Uri . parse("https://www.google.com")), "Browser") ;
dockApp(dock, new Intent(MediaStore . ACTION_IMAGE_CAPTURE), "Camera") ;
docks . add(dock) ;
return dock ;
}

TextView row(String title, String sub, View . OnClickListener click) {
TextView t = new TextView(this) ;
t . setText(title + "\n" + sub) ;
t . setTextColor(Color . WHITE) ;
t . setTextSize(19) ;
t . setPadding(36, 28, 36, 28) ;
t . setBackground(glass(42)) ;
t . setOnClickListener(click) ;
LinearLayout . LayoutParams p = new LinearLayout . LayoutParams(-1, -2) ;
p . setMargins(0, 0, 0, 22) ;
t . setLayoutParams(p) ;
return t ;
}

TextView tile(String label, int color, View . OnClickListener click) {
TextView t = new TextView(this) ;
t . setText(label) ;
t . setTextColor(Color . WHITE) ;
t . setTextSize(17) ;
t . setGravity(Gravity . CENTER) ;
t . setPadding(18, 42, 18, 42) ;
t . setBackground(solid(color, 55)) ;
t . setOnClickListener(click) ;
LinearLayout . LayoutParams p = new LinearLayout . LayoutParams(0, -2, 1) ;
p . setMargins(8, 8, 8, 8) ;
t . setLayoutParams(p) ;
return t ;
}

TextView round(String label, View . OnClickListener click) {
TextView t = new TextView(this) ;
t . setText(label) ;
t . setTextColor(Color . WHITE) ;
t . setTextSize(14) ;
t . setGravity(Gravity . CENTER) ;
t . setPadding(8, 34, 8, 34) ;
t . setBackground(solid(Color . argb(150, 70, 90, 130), 100)) ;
t . setOnClickListener(click) ;
LinearLayout . LayoutParams p = new LinearLayout . LayoutParams(0, -2, 1) ;
p . setMargins(8, 8, 8, 8) ;
t . setLayoutParams(p) ;
return t ;
}

public void onBackPressed() {
if (home . getVisibility() != View . VISIBLE) show(home) ;
}

protected void onCreate(Bundle b) {
super . onCreate(b) ;
frame = new FrameLayout(this) ;
applyWallpaper() ;

home = new LinearLayout(this) ;
home . setOrientation(LinearLayout . VERTICAL) ;
home . setPadding(42, 80, 42, 34) ;
TextClock date = new TextClock(this) ;
date . setFormat12Hour("EEE, MMM d") ;
date . setTextColor(Color . WHITE) ;
date . setTextSize(21) ;
date . setGravity(Gravity . CENTER) ;
home . addView(date) ;
TextClock clock = new TextClock(this) ;
clock . setFormat12Hour("h:mm") ;
clock . setTextColor(Color . WHITE) ;
clock . setTextSize(100) ;
clock . setGravity(Gravity . CENTER) ;
clock . setTextScaleX(0.72f) ;
clock . setScaleY(1.8f) ;
clock . setPadding(0, 70, 0, 70) ;
home . addView(clock) ;
BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE) ;
TextView widget = new TextView(this) ;
widget . setText("Battery " + bm . getIntProperty(BatteryManager . BATTERY_PROPERTY_CAPACITY) + "%") ;
widget . setTextColor(Color . WHITE) ;
widget . setTextSize(17) ;
widget . setGravity(Gravity . CENTER) ;
widget . setPadding(30, 24, 30, 24) ;
widget . setBackground(glass(45)) ;
home . addView(widget) ;
TextView swipe = new TextView(this) ;
swipe . setText("Swipe down: control centre\nSwipe up: apps\nLauncher settings") ;
swipe . setTextColor(Color . WHITE) ;
swipe . setTextSize(16) ;
swipe . setGravity(Gravity . CENTER) ;
swipe . setPadding(0, 34, 0, 30) ;
swipe . setOnClickListener(v -> show(settingsPage)) ;
home . addView(swipe, new LinearLayout . LayoutParams(-1, 0, 1)) ;
home . addView(makeDock()) ;
final float[] startY = new float[1] ;
final long[] lastTap = new long[1] ;
home . setOnTouchListener((v, e) -> {
if (e . getAction() == MotionEvent . ACTION_DOWN) startY[0] = e . getY() ;
if (e . getAction() == MotionEvent . ACTION_UP) {
if (startY[0] - e . getY() > 120) show(appPage) ;
else if (e . getY() - startY[0] > 120) show(control) ;
else if (System . currentTimeMillis() - lastTap[0] < 350) show(settingsPage) ;
lastTap[0] = System . currentTimeMillis() ;
}
return true ;
}) ;

appPage = new LinearLayout(this) ;
appPage . setOrientation(LinearLayout . VERTICAL) ;
appPage . setPadding(36, 70, 36, 34) ;
appPage . setVisibility(View . GONE) ;
EditText search = new EditText(this) ;
search . setHint("Search apps") ;
search . setTextColor(Color . WHITE) ;
search . setHintTextColor(Color . argb(220, 255, 255, 255)) ;
search . setSingleLine(true) ;
search . setPadding(36, 24, 36, 24) ;
search . setBackground(glass(60)) ;
appPage . addView(search) ;
LinearLayout cats = new LinearLayout(this) ;
cats . setPadding(6, 26, 6, 10) ;
String[] names = {"All", "Communication", "Entertainment", "Tools", "Games"} ;
for (String n : names) {
TextView t = new TextView(this) ;
t . setText(n) ;
t . setTextColor(Color . WHITE) ;
t . setTextSize(16) ;
t . setPadding(18, 8, 18, 8) ;
t . setOnClickListener(v -> { category = n ; filter() ; }) ;
cats . addView(t) ;
}
HorizontalScrollView scroll = new HorizontalScrollView(this) ;
scroll . setHorizontalScrollBarEnabled(false) ;
scroll . addView(cats) ;
appPage . addView(scroll) ;
grid = new GridView(this) ;
grid . setNumColumns(columns) ;
grid . setVerticalSpacing(30) ;
grid . setHorizontalSpacing(10) ;
grid . setPadding(0, 24, 0, 18) ;
appPage . addView(grid, new LinearLayout . LayoutParams(-1, 0, 1)) ;
appPage . addView(makeDock()) ;

settingsPage = new LinearLayout(this) ;
settingsPage . setOrientation(LinearLayout . VERTICAL) ;
settingsPage . setPadding(36, 70, 36, 34) ;
settingsPage . setVisibility(View . GONE) ;
TextView heading = new TextView(this) ;
heading . setText("<  Launcher") ;
heading . setTextColor(Color . WHITE) ;
heading . setTextSize(34) ;
heading . setPadding(6, 0, 0, 30) ;
heading . setOnClickListener(v -> show(home)) ;
settingsPage . addView(heading) ;
LinearLayout list = new LinearLayout(this) ;
list . setOrientation(LinearLayout . VERTICAL) ;
list . addView(row("Personalize your home", "Orgin Launcher 1.0", v -> toast("Keezhe settings maattu anna"))) ;
list . addView(row("Dark mode", "On / off", v -> { dark = !dark ; applyWallpaper() ; toast(dark ? "Dark mode on" : "Dark mode off") ; })) ;
list . addView(row("Hide apps", "App long press hide. Reset press cheyyu", v -> { hidden . clear() ; filter() ; toast("Hidden apps thirichu vannu") ; })) ;
list . addView(row("OriginOS widgets", "Clock, battery home-il", v -> show(home))) ;
list . addView(row("Icon size", "Maattan press cheyyu", v -> { iconSize = iconSize >= 140 ? 100 : iconSize + 20 ; filter() ; })) ;
list . addView(row("Dock settings", "Glass dock on / off", v -> { dockOn = !dockOn ; for (LinearLayout d : docks) d . setVisibility(dockOn ? View . VISIBLE : View . GONE) ; })) ;
list . addView(row("Gesture controls", "Swipe up apps, swipe down control, double tap settings", v -> toast("Gestures ready"))) ;
list . addView(row("Wallpaper and style", "Wallpaper maattan press cheyyu", v -> { wallpaper = (wallpaper + 1) % 3 ; dark = false ; applyWallpaper() ; })) ;
list . addView(row("Layout and grid", "4 / 5 icons", v -> { columns = columns == 5 ? 4 : 5 ; grid . setNumColumns(columns) ; })) ;
list . addView(row("Reset to default", "Ellam pazhaya pole", v -> { dark = false ; wallpaper = 0 ; columns = 5 ; iconSize = 118 ; hidden . clear() ; grid . setNumColumns(5) ; applyWallpaper() ; filter() ; })) ;
ScrollView ss = new ScrollView(this) ;
ss . addView(list) ;
settingsPage . addView(ss) ;

control = new LinearLayout(this) ;
control . setOrientation(LinearLayout . VERTICAL) ;
control . setPadding(34, 70, 34, 34) ;
control . setVisibility(View . GONE) ;
LinearLayout controlList = new LinearLayout(this) ;
controlList . setOrientation(LinearLayout . VERTICAL) ;
LinearLayout pills = new LinearLayout(this) ;
pills . addView(tile("Wi-Fi", Color . rgb(45, 125, 245), v -> open(Settings . ACTION_WIFI_SETTINGS))) ;
pills . addView(tile("Mobile data", Color . rgb(45, 125, 245), v -> open(Settings . ACTION_DATA_ROAMING_SETTINGS))) ;
controlList . addView(pills) ;
LinearLayout r1 = new LinearLayout(this) ;
r1 . addView(round("Bluetooth", v -> open(Settings . ACTION_BLUETOOTH_SETTINGS))) ;
r1 . addView(round("Torch", v -> {
try {
CameraManager cm = (CameraManager) getSystemService(Context . CAMERA_SERVICE) ;
torch = !torch ;
cm . setTorchMode(cm . getCameraIdList()[0], torch) ;
} catch (Exception e) { toast("Torch pattiyilla") ; }
})) ;
r1 . addView(round("Airplane", v -> open(Settings . ACTION_AIRPLANE_MODE_SETTINGS))) ;
r1 . addView(round("Dark mode", v -> { dark = !dark ; applyWallpaper() ; })) ;
controlList . addView(r1) ;
LinearLayout r2 = new LinearLayout(this) ;
r2 . addView(round("Location", v -> open(Settings . ACTION_LOCATION_SOURCE_SETTINGS))) ;
r2 . addView(round("Auto-rotate", v -> open(Settings . ACTION_DISPLAY_SETTINGS))) ;
r2 . addView(round("NFC", v -> open(Settings . ACTION_NFC_SETTINGS))) ;
r2 . addView(round("Eye comfort", v -> { dark = true ; applyWallpaper() ; })) ;
controlList . addView(r2) ;
TextView brightLabel = new TextView(this) ;
brightLabel . setText("Brightness") ;
brightLabel . setTextColor(Color . WHITE) ;
brightLabel . setTextSize(17) ;
brightLabel . setPadding(10, 26, 0, 4) ;
controlList . addView(brightLabel) ;
SeekBar bright = new SeekBar(this) ;
bright . setMax(100) ;
bright . setProgress(70) ;
bright . setOnSeekBarChangeListener(new SeekBar . OnSeekBarChangeListener() {
public void onProgressChanged(SeekBar s, int p, boolean u) {
WindowManager . LayoutParams lp = getWindow() . getAttributes() ;
lp . screenBrightness = Math . max(0.05f, p / 100f) ;
getWindow() . setAttributes(lp) ;
}
public void onStartTrackingTouch(SeekBar s) {}
public void onStopTrackingTouch(SeekBar s) {}
}) ;
controlList . addView(bright) ;
AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE) ;
TextView volLabel = new TextView(this) ;
volLabel . setText("Volume") ;
volLabel . setTextColor(Color . WHITE) ;
volLabel . setTextSize(17) ;
volLabel . setPadding(10, 20, 0, 4) ;
controlList . addView(volLabel) ;
SeekBar vol = new SeekBar(this) ;
vol . setMax(audio . getStreamMaxVolume(AudioManager . STREAM_MUSIC)) ;
vol . setProgress(audio . getStreamVolume(AudioManager . STREAM_MUSIC)) ;
vol . setOnSeekBarChangeListener(new SeekBar . OnSeekBarChangeListener() {
public void onProgressChanged(SeekBar s, int p, boolean u) { audio . setStreamVolume(AudioManager . STREAM_MUSIC, p, 0) ; }
public void onStartTrackingTouch(SeekBar s) {}
public void onStopTrackingTouch(SeekBar s) {}
}) ;
controlList . addView(vol) ;
LinearLayout r3 = new LinearLayout(this) ;
r3 . addView(round("Performance", v -> toast("Performance mode on"))) ;
r3 . addView(round("Scan", v -> { try { startActivity(new Intent(MediaStore . ACTION_IMAGE_CAPTURE)) ; } catch (Exception e) {} })) ;
r3 . addView(round("Edit", v -> show(settingsPage))) ;
r3 . addView(round("Power", v -> open(Settings . ACTION_SETTINGS))) ;
controlList . addView(r3) ;
TextView notif = new TextView(this) ;
notif . setText("Notifications\nOrgin Launcher 1.0 ready aanu anna") ;
notif . setTextColor(Color . WHITE) ;
notif . setTextSize(17) ;
notif . setPadding(32, 28, 32, 28) ;
notif . setBackground(glass(42)) ;
LinearLayout . LayoutParams np = new LinearLayout . LayoutParams(-1, -2) ;
np . setMargins(8, 24, 8, 8) ;
notif . setLayoutParams(np) ;
controlList . addView(notif) ;
ScrollView cs = new ScrollView(this) ;
cs . addView(controlList) ;
control . addView(cs) ;

Intent main = new Intent(Intent . ACTION_MAIN) ;
main . addCategory(Intent . CATEGORY_LAUNCHER) ;
allApps = getPackageManager() . queryIntentActivities(main, 0) ;
Collections . sort(allApps, (a, c) -> a . loadLabel(getPackageManager()) . toString() . compareToIgnoreCase(c . loadLabel(getPackageManager()) . toString())) ;
filter() ;
adapter = new BaseAdapter() {
public int getCount() { return apps . size() ; }
public Object getItem(int i) { return apps . get(i) ; }
public long getItemId(int i) { return i ; }
public View getView(int i, View v, ViewGroup p) {
LinearLayout box = new LinearLayout(MainActivity . this) ;
box . setOrientation(LinearLayout . VERTICAL) ;
box . setGravity(Gravity . CENTER) ;
ImageView icon = new ImageView(MainActivity . this) ;
icon . setImageDrawable(apps . get(i) . loadIcon(getPackageManager())) ;
box . addView(icon, new LinearLayout . LayoutParams(iconSize, iconSize)) ;
TextView name = new TextView(MainActivity . this) ;
name . setText(apps . get(i) . loadLabel(getPackageManager())) ;
name . setTextColor(Color . WHITE) ;
name . setTextSize(11) ;
name . setGravity(Gravity . CENTER) ;
name . setSingleLine(true) ;
name . setEllipsize(TextUtils . TruncateAt . END) ;
name . setPadding(2, 7, 2, 0) ;
box . addView(name, new LinearLayout . LayoutParams(-1, -2)) ;
return box ;
}
} ;
grid . setAdapter(adapter) ;
grid . setOnItemClickListener((p, v, i, id) -> {
Intent launch = getPackageManager() . getLaunchIntentForPackage(apps . get(i) . activityInfo . packageName) ;
if (launch != null) startActivity(launch) ;
}) ;
grid . setOnItemLongClickListener((p, v, i, id) -> {
hidden . add(apps . get(i) . activityInfo . packageName) ;
filter() ;
toast("App hide cheythu") ;
return true ;
}) ;
search . addTextChangedListener(new TextWatcher() {
public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
public void onTextChanged(CharSequence s, int a, int c, int d) { query = s . toString() . toLowerCase() ; filter() ; }
public void afterTextChanged(Editable s) {}
}) ;

frame . addView(home) ;
frame . addView(appPage) ;
frame . addView(settingsPage) ;
frame . addView(control) ;
setContentView(frame) ;
}
}
else colors = new int[]{Color . rgb(126, 170, 230), Color . rgb(190, 205, 240), Color . rgb(244, 183, 170), Color . rgb(130, 175, 235)} ;
frame . setBackground(new GradientDrawable(GradientDrawable . Orientation . TL_BR, colors)) ;
}

void filter() {
apps . clear() ;
for (ResolveInfo app : allApps) {
String name = app . loadLabel(getPackageManager()) . toString() ;
int c = app . activityInfo . applicationInfo . category ;
boolean ok = category . equals("All") ;
if (category . equals("Communication")) ok = c == ApplicationInfo . CATEGORY_SOCIAL ;
if (category . equals("Entertainment")) ok = c == ApplicationInfo . CATEGORY_VIDEO || c == ApplicationInfo . CATEGORY_AUDIO ;
if (category . equals("Tools")) ok = c == ApplicationInfo . CATEGORY_PRODUCTIVITY || c == ApplicationInfo . CATEGORY_MAPS || c == ApplicationInfo . CATEGORY_IMAGE ;
if (category . equals("Games")) ok = c == ApplicationInfo . CATEGORY_GAME ;
if (ok && !hidden . contains(app . activityInfo . packageName) && name . toLowerCase() . contains(query)) apps . add(app) ;
}
if (adapter != null) adapter . notifyDataSetChanged() ;
}

void show(View page) {
home . setVisibility(View . GONE) ;
appPage . setVisibility(View . GONE) ;
settingsPage . setVisibility(View . GONE) ;
control . setVisibility(View . GONE) ;
page . setVisibility(View . VISIBLE) ;
}

void open(String action) {
try { startActivity(new Intent(action)) ; } catch (Exception e) { toast("Open cheyyan pattiyilla") ; }
}

void dockApp(LinearLayout dock, Intent intent, String label) {
LinearLayout box = new LinearLayout(this) ;
box . setOrientation(LinearLayout . VERTICAL) ;
box . setGravity(Gravity . CENTER) ;
ResolveInfo info = getPackageManager() . resolveActivity(intent, 0) ;
ImageView icon = new ImageView(this) ;
if (info != null) icon . setImageDrawable(info . loadIcon(getPackageManager())) ;
box . addView(icon, new LinearLayout . LayoutParams(145, 145)) ;
TextView name = new TextView(this) ;
name . setText(label) ;
name . setTextColor(Color . WHITE) ;
name . setTextSize(12) ;
name . setGravity(Gravity . CENTER) ;
box . addView(name) ;
box . setOnClickListener(v -> { try { startActivity(intent) ; } catch (Exception e) {} }) ;
dock . addView(box, new LinearLayout . LayoutParams(0, -2, 1)) ;
}

LinearLayout makeDock() {
LinearLayout dock = new LinearLayout(this) ;
dock . setPadding(24, 24, 24, 20) ;
dock . setBackground(glass(55)) ;
dockApp(dock, new Intent(Intent . ACTION_DIAL), "Phone") ;
dockApp(dock, new Intent(Intent . ACTION_SENDTO, Uri . parse("smsto:")), "Messages") ;
dockApp(dock, new Intent(Intent . ACTION_VIEW, Uri . parse("https://www.google.com")), "Browser") ;
dockApp(dock, new Intent(MediaStore . ACTION_IMAGE_CAPTURE), "Camera") ;
docks . add(dock) ;
return dock ;
}

TextView row(String title, String sub, View . OnClickListener click) {
TextView t = new TextView(this) ;
t . setText(title + "\n" + sub) ;
t . setTextColor(Color . WHITE) ;
t . setTextSize(19) ;
t . setPadding(36, 28, 36, 28) ;
t . setBackground(glass(42)) ;
t . setOnClickListener(click) ;
LinearLayout . LayoutParams p = new LinearLayout . LayoutParams(-1, -2) ;
p . setMargins(0, 0, 0, 22) ;
t . setLayoutParams(p) ;
return t ;
}

TextView tile(String label, int color, View . OnClickListener click) {
TextView t = new TextView(this) ;
t . setText(label) ;
t . setTextColor(Color . WHITE) ;
t . setTextSize(17) ;
t . setGravity(Gravity . CENTER) ;
t . setPadding(18, 42, 18, 42) ;
t . setBackground(solid(color, 55)) ;
t . setOnClickListener(click) ;
LinearLayout . LayoutParams p = new LinearLayout . LayoutParams(0, -2, 1) ;
p . setMargins(8, 8, 8, 8) ;
t . setLayoutParams(p) ;
return t ;
}

TextView round(String label, View . OnClickListener click) {
TextView t = new TextView(this) ;
t . setText(label) ;
t . setTextColor(Color . WHITE) ;
t . setTextSize(14) ;
t . setGravity(Gravity . CENTER) ;
t . setPadding(8, 34, 8, 34) ;
t . setBackground(solid(Color . argb(150, 70, 90, 130), 100)) ;
t . setOnClickListener(click) ;
LinearLayout . LayoutParams p = new LinearLayout . LayoutParams(0, -2, 1) ;
p . setMargins(8, 8, 8, 8) ;
t . setLayoutParams(p) ;
return t ;
}

public void onBackPressed() {
if (home . getVisibility() != View . VISIBLE) show(home) ;
}

protected void onCreate(Bundle b) {
super . onCreate(b) ;
frame = new FrameLayout(this) ;
applyWallpaper() ;

home = new LinearLayout(this) ;
home . setOrientation(LinearLayout . VERTICAL) ;
home . setPadding(42, 80, 42, 34) ;
TextClock date = new TextClock(this) ;
date . setFormat12Hour("EEE, MMM d") ;
date . setTextColor(Color . WHITE) ;
date . setTextSize(21) ;
date . setGravity(Gravity . CENTER) ;
home . addView(date) ;
TextClock clock = new TextClock(this) ;
clock . setFormat12Hour("h:mm") ;
clock . setTextColor(Color . WHITE) ;
clock . setTextSize(100) ;
clock . setGravity(Gravity . CENTER) ;
clock . setTextScaleX(0.72f) ;
clock . setScaleY(1.8f) ;
clock . setPadding(0, 70, 0, 70) ;
home . addView(clock) ;
BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE) ;
TextView widget = new TextView(this) ;
widget . setText("Battery " + bm . getIntProperty(BatteryManager . BATTERY_PROPERTY_CAPACITY) + "%") ;
widget . setTextColor(Color . WHITE) ;
widget . setTextSize(17) ;
widget . setGravity(Gravity . CENTER) ;
widget . setPadding(30, 24, 30, 24) ;
widget . setBackground(glass(45)) ;
home . addView(widget) ;
TextView swipe = new TextView(this) ;
swipe . setText("Swipe down: control centre\nSwipe up: apps\nLauncher settings") ;
swipe . setTextColor(Color . WHITE) ;
swipe . setTextSize(16) ;
swipe . setGravity(Gravity . CENTER) ;
swipe . setPadding(0, 34, 0, 30) ;
swipe . setOnClickListener(v -> show(settingsPage)) ;
home . addView(swipe, new LinearLayout . LayoutParams(-1, 0, 1)) ;
home . addView(makeDock()) ;
final float[] startY = new float[1] ;
final long[] lastTap = new long[1] ;
home . setOnTouchListener((v, e) -> {
if (e . getAction() == MotionEvent . ACTION_DOWN) startY[0] = e . getY() ;
if (e . getAction() == MotionEvent . ACTION_UP) {
if (startY[0] - e . getY() > 120) show(appPage) ;
else if (e . getY() - startY[0] > 120) show(control) ;
else if (System . currentTimeMillis() - lastTap[0] < 350) show(settingsPage) ;
lastTap[0] = System . currentTimeMillis() ;
}
return true ;
}) ;

appPage = new LinearLayout(this) ;
appPage . setOrientation(LinearLayout . VERTICAL) ;
appPage . setPadding(36, 70, 36, 34) ;
appPage . setVisibility(View . GONE) ;
EditText search = new EditText(this) ;
search . setHint("Search apps") ;
search . setTextColor(Color . WHITE) ;
search . setHintTextColor(Color . argb(220, 255, 255, 255)) ;
search . setSingleLine(true) ;
search . setPadding(36, 24, 36, 24) ;
search . setBackground(glass(60)) ;
appPage . addView(search) ;
LinearLayout cats = new LinearLayout(this) ;
cats . setPadding(6, 26, 6, 10) ;
String[] names = {"All", "Communication", "Entertainment", "Tools", "Games"} ;
for (String n : names) {
TextView t = new TextView(this) ;
t . setText(n) ;
t . setTextColor(Color . WHITE) ;
t . setTextSize(16) ;
t . setPadding(18, 8, 18, 8) ;
t . setOnClickListener(v -> { category = n ; filter() ; }) ;
cats . addView(t) ;
}
HorizontalScrollView scroll = new HorizontalScrollView(this) ;
scroll . setHorizontalScrollBarEnabled(false) ;
scroll . addView(cats) ;
appPage . addView(scroll) ;
grid = new GridView(this) ;
grid . setNumColumns(columns) ;
grid . setVerticalSpacing(30) ;
grid . setHorizontalSpacing(10) ;
grid . setPadding(0, 24, 0, 18) ;
appPage . addView(grid, new LinearLayout . LayoutParams(-1, 0, 1)) ;
appPage . addView(makeDock()) ;

settingsPage = new LinearLayout(this) ;
settingsPage . setOrientation(LinearLayout . VERTICAL) ;
settingsPage . setPadding(36, 70, 36, 34) ;
settingsPage . setVisibility(View . GONE) ;
TextView heading = new TextView(this) ;
heading . setText("<  Launcher") ;
heading . setTextColor(Color . WHITE) ;
heading . setTextSize(34) ;
heading . setPadding(6, 0, 0, 30) ;
heading . setOnClickListener(v -> show(home)) ;
settingsPage . addView(heading) ;
LinearLayout list = new LinearLayout(this) ;
list . setOrientation(LinearLayout . VERTICAL) ;
list . addView(row("Personalize your home", "Orgin Launcher 1.0", v -> toast("Keezhe settings maattu anna"))) ;
list . addView(row("Dark mode", "On / off", v -> { dark = !dark ; applyWallpaper() ; toast(dark ? "Dark mode on" : "Dark mode off") ; })) ;
list . addView(row("Hide apps", "App long press hide. Reset press cheyyu", v -> { hidden . clear() ; filter() ; toast("Hidden apps thirichu vannu") ; })) ;
list . addView(row("OriginOS widgets", "Clock, battery home-il", v -> show(home))) ;
list . addView(row("Icon size", "Maattan press cheyyu", v -> { iconSize = iconSize >= 140 ? 100 : iconSize + 20 ; filter() ; })) ;
list . addView(row("Dock settings", "Glass dock on / off", v -> { dockOn = !dockOn ; for (LinearLayout d : docks) d . setVisibility(dockOn ? View . VISIBLE : View . GONE) ; })) ;
list . addView(row("Gesture controls", "Swipe up apps, swipe down control, double tap settings", v -> toast("Gestures ready"))) ;
list . addView(row("Wallpaper and style", "Wallpaper maattan press cheyyu", v -> { wallpaper = (wallpaper + 1) % 3 ; dark = false ; applyWallpaper() ; })) ;
list . addView(row("Layout and grid", "4 / 5 icons", v -> { columns = columns == 5 ? 4 : 5 ; grid . setNumColumns(columns) ; })) ;
list . addView(row("Reset to default", "Ellam pazhaya pole", v -> { dark = false ; wallpaper = 0 ; columns = 5 ; iconSize = 118 ; hidden . clear() ; grid . setNumColumns(5) ; applyWallpaper() ; filter() ; })) ;
ScrollView ss = new ScrollView(this) ;
ss . addView(list) ;
settingsPage . addView(ss) ;

control = new LinearLayout(this) ;
control . setOrientation(LinearLayout . VERTICAL) ;
control . setPadding(34, 70, 34, 34) ;
control . setVisibility(View . GONE) ;
LinearLayout controlList = new LinearLayout(this) ;
controlList . setOrientation(LinearLayout . VERTICAL) ;
LinearLayout pills = new LinearLayout(this) ;
pills . addView(tile("Wi-Fi", Color . rgb(45, 125, 245), v -> open(Settings . ACTION_WIFI_SETTINGS))) ;
pills . addView(tile("Mobile data", Color . rgb(45, 125, 245), v -> open(Settings . ACTION_DATA_ROAMING_SETTINGS))) ;
controlList . addView(pills) ;
LinearLayout r1 = new LinearLayout(this) ;
r1 . addView(round("Bluetooth", v -> open(Settings . ACTION_BLUETOOTH_SETTINGS))) ;
r1 . addView(round("Torch", v -> {
try {
CameraManager cm = (CameraManager) getSystemService(Context . CAMERA_SERVICE) ;
torch = !torch ;
cm . setTorchMode(cm . getCameraIdList()[0], torch) ;
} catch (Exception e) { toast("Torch pattiyilla") ; }
})) ;
r1 . addView(round("Airplane", v -> open(Settings . ACTION_AIRPLANE_MODE_SETTINGS))) ;
r1 . addView(round("Dark mode", v -> { dark = !dark ; applyWallpaper() ; })) ;
controlList . addView(r1) ;
LinearLayout r2 = new LinearLayout(this) ;
r2 . addView(round("Location", v -> open(Settings . ACTION_LOCATION_SOURCE_SETTINGS))) ;
r2 . addView(round("Auto-rotate", v -> open(Settings . ACTION_DISPLAY_SETTINGS))) ;
r2 . addView(round("NFC", v -> open(Settings . ACTION_NFC_SETTINGS))) ;
r2 . addView(round("Eye comfort", v -> { dark = true ; applyWallpaper() ; })) ;
controlList . addView(r2) ;
TextView brightLabel = new TextView(this) ;
brightLabel . setText("Brightness") ;
brightLabel . setTextColor(Color . WHITE) ;
brightLabel . setTextSize(17) ;
brightLabel . setPadding(10, 26, 0, 4) ;
controlList . addView(brightLabel) ;
SeekBar bright = new SeekBar(this) ;
bright . setMax(100) ;
bright . setProgress(70) ;
bright . setOnSeekBarChangeListener(new SeekBar . OnSeekBarChangeListener() {
public void onProgressChanged(SeekBar s, int p, boolean u) {
WindowManager . LayoutParams lp = getWindow() . getAttributes() ;
lp . screenBrightness = Math . max(0.05f, p / 100f) ;
getWindow() . setAttributes(lp) ;
}
public void onStartTrackingTouch(SeekBar s) {}
public void onStopTrackingTouch(SeekBar s) {}
}) ;
controlList . addView(bright) ;
AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE) ;
TextView volLabel = new TextView(this) ;
volLabel . setText("Volume") ;
volLabel . setTextColor(Color . WHITE) ;
volLabel . setTextSize(17) ;
volLabel . setPadding(10, 20, 0, 4) ;
controlList . addView(volLabel) ;
SeekBar vol = new SeekBar(this) ;
vol . setMax(audio . getStreamMaxVolume(AudioManager . STREAM_MUSIC)) ;
vol . setProgress(audio . getStreamVolume(AudioManager . STREAM_MUSIC)) ;
vol . setOnSeekBarChangeListener(new SeekBar . OnSeekBarChangeListener() {
public void onProgressChanged(SeekBar s, int p, boolean u) { audio . setStreamVolume(AudioManager . STREAM_MUSIC, p, 0) ; }
public void onStartTrackingTouch(SeekBar s) {}
public void onStopTrackingTouch(SeekBar s) {}
}) ;
controlList . addView(vol) ;
LinearLayout r3 = new LinearLayout(this) ;
r3 . addView(round("Performance", v -> toast("Performance mode on"))) ;
r3 . addView(round("Scan", v -> { try { startActivity(new Intent(MediaStore . ACTION_IMAGE_CAPTURE)) ; } catch (Exception e) {} })) ;
r3 . addView(round("Edit", v -> show(settingsPage))) ;
r3 . addView(round("Power", v -> open(Settings . ACTION_SETTINGS))) ;
controlList . addView(r3) ;
TextView notif = new TextView(this) ;
notif . setText("Notifications\nOrgin Launcher 1.0 ready aanu anna") ;
notif . setTextColor(Color . WHITE) ;
notif . setTextSize(17) ;
notif . setPadding(32, 28, 32, 28) ;
notif . setBackground(glass(42)) ;
LinearLayout . LayoutParams np = new LinearLayout . LayoutParams(-1, -2) ;
np . setMargins(8, 24, 8, 8) ;
notif . setLayoutParams(np) ;
controlList . addView(notif) ;
ScrollView cs = new ScrollView(this) ;
cs . addView(controlList) ;
control . addView(cs) ;

Intent main = new Intent(Intent . ACTION_MAIN) ;
main . addCategory(Intent . CATEGORY_LAUNCHER) ;
allApps = getPackageManager() . queryIntentActivities(main, 0) ;
Collections . sort(allApps, (a, c) -> a . loadLabel(getPackageManager()) . toString() . compareToIgnoreCase(c . loadLabel(getPackageManager()) . toString())) ;
filter() ;
adapter = new BaseAdapter() {
public int getCount() { return apps . size() ; }
public Object getItem(int i) { return apps . get(i) ; }
public long getItemId(int i) { return i ; }
public View getView(int i, View v, ViewGroup p) {
LinearLayout box = new LinearLayout(MainActivity . this) ;
box . setOrientation(LinearLayout . VERTICAL) ;
box . setGravity(Gravity . CENTER) ;
ImageView icon = new ImageView(MainActivity . this) ;
icon . setImageDrawable(apps . get(i) . loadIcon(getPackageManager())) ;
box . addView(icon, new LinearLayout . LayoutParams(iconSize, iconSize)) ;
TextView name = new TextView(MainActivity . this) ;
name . setText(apps . get(i) . loadLabel(getPackageManager())) ;
name . setTextColor(Color . WHITE) ;
name . setTextSize(11) ;
name . setGravity(Gravity . CENTER) ;
name . setSingleLine(true) ;
name . setEllipsize(TextUtils . TruncateAt . END) ;
name . setPadding(2, 7, 2, 0) ;
box . addView(name, new LinearLayout . LayoutParams(-1, -2)) ;
return box ;
}
} ;
grid . setAdapter(adapter) ;
grid . setOnItemClickListener((p, v, i, id) -> {
Intent launch = getPackageManager() . getLaunchIntentForPackage(apps . get(i) . activityInfo . packageName) ;
if (launch != null) startActivity(launch) ;
}) ;
grid . setOnItemLongClickListener((p, v, i, id) -> {
hidden . add(apps . get(i) . activityInfo . packageName) ;
filter() ;
toast("App hide cheythu") ;
return true ;
}) ;
search . addTextChangedListener(new TextWatcher() {
public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
public void onTextChanged(CharSequence s, int a, int c, int d) { query = s . toString() . toLowerCase() ; filter() ; }
public void afterTextChanged(Editable s) {}
}) ;

frame . addView(home) ;
frame . addView(appPage) ;
frame . addView(settingsPage) ;
frame . addView(control) ;
setContentView(frame) ;
}
}
icon . setImageDrawable(apps . get(i) . loadIcon(getPackageManager())) ;
box . addView(icon, new LinearLayout . LayoutParams(130, 130)) ;
TextView name = new TextView(MainActivity . this) ;
name . setText(apps . get(i) . loadLabel(getPackageManager())) ;
name . setTextColor(Color . WHITE) ;
name . setTextSize(12) ;
name . setGravity(Gravity . CENTER) ;
name . setSingleLine(true) ;
name . setEllipsize(TextUtils . TruncateAt . END) ;
name . setPadding(2, 8, 2, 0) ;
box . addView(name, new LinearLayout . LayoutParams(-1, -2)) ;
return box ;
}
} ;
grid . setAdapter(adapter) ;

grid . setOnItemClickListener((p, v, i, id) -> {
Intent launch = getPackageManager() . getLaunchIntentForPackage(apps . get(i) . activityInfo . packageName) ;
if (launch != null) startActivity(launch) ;
}) ;

search . addTextChangedListener(new TextWatcher() {
public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
public void onTextChanged(CharSequence s, int a, int c, int d) {
apps . clear() ;
for (ResolveInfo app : allApps) {
if (app . loadLabel(getPackageManager()) . toString() . toLowerCase() . contains(s . toString() . toLowerCase())) apps . add(app) ;
}
adapter . notifyDataSetChanged() ;
}
public void afterTextChanged(Editable s) {}
}) ;

setContentView(root) ;
}
}
