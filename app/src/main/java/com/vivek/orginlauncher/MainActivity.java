package com . vivek . orginlauncher ;

import android . app . Activity ;
import android . content . Intent ;
import android . content . pm . ResolveInfo ;
import android . graphics . Color ;
import android . os . Bundle ;
import android . text . Editable ;
import android . text . TextUtils ;
import android . text . TextWatcher ;
import android . view . Gravity ;
import android . view . View ;
import android . view . ViewGroup ;
import android . widget . BaseAdapter ;
import android . widget . EditText ;
import android . widget . GridView ;
import android . widget . ImageView ;
import android . widget . LinearLayout ;
import android . widget . TextClock ;
import android . widget . TextView ;
import java . util . ArrayList ;
import java . util . Collections ;
import java . util . List ;

public class MainActivity extends Activity {
List<ResolveInfo> allApps = new ArrayList<>() ;
List<ResolveInfo> apps = new ArrayList<>() ;
BaseAdapter adapter ;

protected void onCreate(Bundle b) {
super . onCreate(b) ;
LinearLayout root = new LinearLayout(this) ;
root . setOrientation(LinearLayout . VERTICAL) ;
root . setBackgroundColor(Color . BLACK) ;
root . setPadding(36, 48, 36, 24) ;

TextView title = new TextView(this) ;
title . setText("ORGIN") ;
title . setTextColor(Color . WHITE) ;
title . setTextSize(34) ;
title . setGravity(Gravity . CENTER) ;
root . addView(title) ;

TextClock clock = new TextClock(this) ;
clock . setFormat12Hour("hh:mm a") ;
clock . setTextColor(Color . LTGRAY) ;
clock . setTextSize(16) ;
clock . setGravity(Gravity . CENTER) ;
root . addView(clock) ;

EditText search = new EditText(this) ;
search . setHint("Search apps") ;
search . setTextColor(Color . WHITE) ;
search . setHintTextColor(Color . GRAY) ;
search . setSingleLine(true) ;
root . addView(search) ;

GridView grid = new GridView(this) ;
grid . setNumColumns(4) ;
grid . setVerticalSpacing(28) ;
grid . setHorizontalSpacing(12) ;
root . addView(grid, new LinearLayout . LayoutParams(-1, 0, 1)) ;

Intent main = new Intent(Intent . ACTION_MAIN) ;
main . addCategory(Intent . CATEGORY_LAUNCHER) ;
allApps = getPackageManager() . queryIntentActivities(main, 0) ;
Collections . sort(allApps, (a, c) -> a . loadLabel(getPackageManager()) . toString() . compareToIgnoreCase(c . loadLabel(getPackageManager()) . toString())) ;
apps . addAll(allApps) ;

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
