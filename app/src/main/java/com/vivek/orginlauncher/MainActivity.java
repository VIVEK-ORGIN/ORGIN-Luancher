package com.vivek.orginlauncher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    List<ResolveInfo> allApps = new ArrayList<>();
    List<ResolveInfo> apps = new ArrayList<>();
    BaseAdapter adapter;

    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0F14"));
        root.setPadding(40, 70, 40, 30);

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("hh:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(56);
        clock.setGravity(Gravity.CENTER);
        root.addView(clock);

        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEE, dd MMM");
        date.setFormat24Hour("EEE, dd MMM");
        date.setTextColor(Color.parseColor("#8A94A6"));
        date.setTextSize(16);
        date.setGravity(Gravity.CENTER);
        date.setPadding(0, 0, 0, 40);
        root.addView(date);

        EditText search = new EditText(this);
        search.setHint("Search apps");
        search.setHintTextColor(Color.parseColor("#8A94A6"));
        search.setTextColor(Color.WHITE);
        search.setBackgroundColor(Color.parseColor("#1A2230"));
        search.setPadding(35, 25, 35, 25);
        root.addView(search);

        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        allApps = getPackageManager().queryIntentActivities(i, 0);
        allApps.sort((a, c) -> a.loadLabel(getPackageManager()).toString()
            .compareToIgnoreCase(c.loadLabel(getPackageManager()).toString()));
        apps.addAll(allApps);

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setVerticalSpacing(45);
        grid.setHorizontalSpacing(20);
        grid.setPadding(0, 45, 0, 0);

        adapter = new BaseAdapter() {
            public int getCount() { return apps.size(); }
            public Object getItem(int p) { return apps.get(p); }
            public long getItemId(int p) { return p; }
            public View getView(int p, View v, ViewGroup parent) {
                LinearLayout box = new LinearLayout(MainActivity.this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setGravity(Gravity.CENTER);

                ImageView icon = new ImageView(MainActivity.this);
                icon.setImageDrawable(apps.get(p).loadIcon(getPackageManager()));
                box.addView(icon, new LinearLayout.LayoutParams(130, 130));

                TextView name = new TextView(MainActivity.this);
                name.setText(apps.get(p).loadLabel(getPackageManager()));
                name.setTextColor(Color.WHITE);
                name.setTextSize(12);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(1);
                box.addView(name);
                return box;
            }
        };
        grid.setAdapter(adapter);

        grid.setOnItemClickListener((p, v, pos, id) -> {
            ResolveInfo a = apps.get(pos);
            Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.addCategory(Intent.CATEGORY_LAUNCHER);
            launch.setClassName(a.activityInfo.packageName, a.activityInfo.name);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
        });

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                apps.clear();
                for (ResolveInfo app : allApps) {
                    if (app.loadLabel(getPackageManager()).toString()
                        .toLowerCase().contains(s.toString().toLowerCase())) {
                        apps.add(app);
                    }
                }
                adapter.notifyDataSetChanged();
            }
            public void afterTextChanged(Editable s) {}
        });

        root.addView(grid);
        setContentView(root);
    }
}
