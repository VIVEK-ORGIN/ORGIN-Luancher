package com.vivek.orginlauncher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.GridView;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    List<ResolveInfo> apps;

    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0F14"));
        root.setPadding(40, 80, 40, 40);

        TextView title = new TextView(this);
        title.setText("ORGIN");
        title.setTextColor(Color.WHITE);
        title.setTextSize(42);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Launcher");
        sub.setTextColor(Color.parseColor("#8A94A6"));
        sub.setTextSize(16);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 50);
        root.addView(sub);

        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        apps = getPackageManager().queryIntentActivities(i, 0);
        apps.sort((a, c) -> a.loadLabel(getPackageManager()).toString()
            .compareToIgnoreCase(c.loadLabel(getPackageManager()).toString()));

        ArrayList<String> names = new ArrayList<>();
        for (ResolveInfo a : apps) {
            names.add(a.loadLabel(getPackageManager()).toString());
        }

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setVerticalSpacing(50);
        grid.setAdapter(new ArrayAdapter<>(this,
            android.R.layout.simple_list_item_1, names));
        grid.setOnItemClickListener((p, v, pos, id) -> {
            ResolveInfo a = apps.get(pos);
            Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.addCategory(Intent.CATEGORY_LAUNCHER);
            launch.setClassName(a.activityInfo.packageName, a.activityInfo.name);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
        });

        root.addView(grid);
        setContentView(root);
    }
}
