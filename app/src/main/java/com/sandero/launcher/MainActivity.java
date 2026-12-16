package com.sandero.launcher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.Collections;
import java.util.List;

public class MainActivity extends Activity {
    static final int BG = 0xFF0D0F12, CARD = 0xFF1A1D22, YELLOW = 0xFFFFCC00, GRAY = 0xFF9AA0A6;
    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;

    FrameLayout root;
    LinearLayout home, drawer;
    GridView grid;

    int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    GradientDrawable box(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(18));
        return d;
    }

    TextView label(String t, int sp, int color) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        return v;
    }

    TextView tile(String t, View.OnClickListener l) {
        TextView v = label(t, 20, Color.WHITE);
        v.setGravity(Gravity.CENTER);
        v.setBackground(box(CARD));
        v.setOnClickListener(l);
        return v;
    }

    void open(Intent i) {
        try {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "App not found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        buildHome();
        buildDrawer();
        root.addView(home, new FrameLayout.LayoutParams(MATCH, MATCH));
        root.addView(drawer, new FrameLayout.LayoutParams(MATCH, MATCH));
        drawer.setVisibility(View.GONE);
        setContentView(root);
    }

    void buildHome() {
        home = new LinearLayout(this);
        home.setOrientation(LinearLayout.HORIZONTAL);
        home.setPadding(dp(16), dp(16), dp(16), dp(16));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.VERTICAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(box(CARD));
        nav.addView(label("NAVIGATION", 14, YELLOW));
        nav.addView(label("Tap to open maps", 22, Color.WHITE));
        nav.setOnClickListener(v -> open(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0"))));
        home.addView(nav, new LinearLayout.LayoutParams(0, MATCH, 1.4f));

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setPadding(dp(16), 0, 0, 0);

        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm");
        clock.setFormat12Hour("HH:mm");
        clock.setTextSize(64);
        clock.setTextColor(Color.WHITE);
        right.addView(clock);

        TextClock date = new TextClock(this);
        date.setFormat24Hour("EEEE, d MMMM");
        date.setFormat12Hour("EEEE, d MMMM");
        date.setTextSize(18);
        date.setTextColor(GRAY);
        right.addView(date);

        right.addView(new View(this), new LinearLayout.LayoutParams(MATCH, 0, 1f));

        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.addView(dockTile("Music", v -> open(Intent.makeMainSelectorActivity(
                Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC))));
        dock.addView(dockTile("Phone", v -> open(new Intent(Intent.ACTION_DIAL))));
        dock.addView(dockTile("Apps", v -> showDrawer()));
        right.addView(dock, new LinearLayout.LayoutParams(MATCH, dp(110)));

        home.addView(right, new LinearLayout.LayoutParams(0, MATCH, 1f));
    }

    View dockTile(String t, View.OnClickListener l) {
        TextView v = tile(t, l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, MATCH, 1f);
        p.setMargins(dp(5), 0, dp(5), 0);
        v.setLayoutParams(p);
        return v;
    }

    void buildDrawer() {
        drawer = new LinearLayout(this);
        drawer.setOrientation(LinearLayout.VERTICAL);
        drawer.setBackgroundColor(BG);
        drawer.setPadding(dp(16), dp(16), dp(16), dp(16));
        grid = new GridView(this);
        grid.setNumColumns(6);
        grid.setVerticalSpacing(dp(14));
        drawer.addView(grid, new LinearLayout.LayoutParams(MATCH, MATCH));
    }

    void showDrawer() {
        final PackageManager pm = getPackageManager();
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        final List<ResolveInfo> apps = pm.queryIntentActivities(q, 0);
        Collections.sort(apps, (a, c) ->
                a.loadLabel(pm).toString().compareToIgnoreCase(c.loadLabel(pm).toString()));
        grid.setAdapter(new ArrayAdapter<ResolveInfo>(this, 0, apps) {
            @Override
            public View getView(int i, View v, ViewGroup p) {
                ResolveInfo r = getItem(i);
                TextView t = label(r.loadLabel(pm).toString(), 13, Color.WHITE);
                t.setGravity(Gravity.CENTER);
                t.setSingleLine(true);
                Drawable ic = r.loadIcon(pm);
                ic.setBounds(0, 0, dp(56), dp(56));
                t.setCompoundDrawables(null, ic, null, null);
                t.setCompoundDrawablePadding(dp(6));
                return t;
            }
        });
        grid.setOnItemClickListener((p, v, i, id) -> {
            ActivityInfo ai = apps.get(i).activityInfo;
            Intent li = new Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(new ComponentName(ai.packageName, ai.name));
            open(li);
        });
        drawer.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        drawer.setVisibility(View.GONE);
    }

    @Override
    public void onBackPressed() {
        drawer.setVisibility(View.GONE);
    }
}
