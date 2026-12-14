package br.com.libbs.note20launcher;

import android.app.Activity;
import android.app.WallpaperManager;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.DateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout homeGrid;
    private List<ResolveInfo> launchableApps = new ArrayList<>();
    private PackageManager pm;

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        );
        pm = getPackageManager();
        loadLaunchableApps();
        showHome();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void loadLaunchableApps() {
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        launchableApps = pm.queryIntentActivities(query, 0);
        Collections.sort(launchableApps, (a, b) ->
            String.CASE_INSENSITIVE_ORDER.compare(
                a.loadLabel(pm).toString(), b.loadLabel(pm).toString()
            )
        );
    }

    private Drawable wallpaper() {
        try {
            Drawable current = WallpaperManager.getInstance(this).getDrawable();
            if (current != null) return current;
        } catch (Exception ignored) {}
        GradientDrawable fallback = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xffb9c6d5, 0xff526d78, 0xff102b35}
        );
        return fallback;
    }

    private void showHome() {
        FrameLayout canvas = new FrameLayout(this);
        canvas.setBackground(wallpaper());

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x33202a38, 0x22202a38, 0x77051218}
        ));
        canvas.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(48), dp(20), dp(18));

        LinearLayout weather = new LinearLayout(this);
        weather.setOrientation(LinearLayout.VERTICAL);
        weather.setPadding(dp(4), dp(10), dp(4), dp(10));
        TextView temperature = label("☀   --°", 31, Color.WHITE);
        temperature.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        weather.addView(temperature);
        TextView place = label("Clima  •  Toque para atualizar", 12, 0xfff4f5f7);
        LinearLayout.LayoutParams placeParams = new LinearLayout.LayoutParams(-2, -2);
        placeParams.topMargin = dp(2);
        weather.addView(place, placeParams);
        content.addView(weather);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setTextColor(0xff263238);
        search.setHintTextColor(0xff707982);
        search.setHint("⌕   Pesquisar");
        search.setPadding(dp(18), 0, dp(16), 0);
        search.setBackground(rounded(0xeef7f8fa, 30));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, dp(48));
        searchParams.topMargin = dp(10);
        searchParams.bottomMargin = dp(14);
        content.addView(search, searchParams);

        homeGrid = new LinearLayout(this);
        homeGrid.setOrientation(LinearLayout.VERTICAL);
        homeGrid.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(-1, 0, 1);
        gridParams.topMargin = dp(2);
        content.addView(homeGrid, gridParams);

        TextView dots = label("·     ●     ·", 15, Color.WHITE);
        dots.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dotsParams = new LinearLayout.LayoutParams(-1, dp(24));
        dotsParams.topMargin = dp(2);
        content.addView(dots, dotsParams);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(7), dp(8), dp(7));
        dock.setBackground(rounded(0x553f4b52, 28));
        addDockApps(dock);
        LinearLayout.LayoutParams dockParams = new LinearLayout.LayoutParams(-1, dp(72));
        dockParams.topMargin = dp(4);
        content.addView(dock, dockParams);

        canvas.addView(content, new FrameLayout.LayoutParams(-1, -1));
        setContentView(canvas);
        renderHomeApps("");
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderHomeApps(s.toString());
            }
            public void afterTextChanged(android.text.Editable e) {}
        });
        place.setOnClickListener(v -> openWeather());
        temperature.setOnClickListener(v -> openWeather());
    }

    private void renderHomeApps(String filter) {
        if (homeGrid == null) return;
        homeGrid.removeAllViews();
        String f = filter == null ? "" : filter.toLowerCase(Locale.ROOT);
        int shown = 0;
        LinearLayout row = null;
        for (ResolveInfo app : launchableApps) {
            String name = app.loadLabel(pm).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(f)) continue;
            if (shown >= 12 && f.isEmpty()) break;
            if (shown % 4 == 0) {
                row = new LinearLayout(this);
                row.setGravity(Gravity.TOP);
                homeGrid.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
            addAppIcon(row, app, 1f, 12);
            shown++;
        }
    }

    private void addAppIcon(LinearLayout parent, ResolveInfo app, float weight, int verticalPadding) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3), dp(verticalPadding), dp(3), dp(verticalPadding));
        ImageView icon = new ImageView(this);
        try { icon.setImageDrawable(app.loadIcon(pm)); } catch (Exception ignored) {}
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        item.addView(icon, new LinearLayout.LayoutParams(dp(50), dp(50)));
        TextView name = label(app.loadLabel(pm).toString(), 10, Color.WHITE);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(2);
        name.setShadowLayer(3f, 1f, 1f, 0xff172026);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-1, -2);
        nameParams.topMargin = dp(4);
        item.addView(name, nameParams);
        item.setOnClickListener(v -> {
            Intent launch = pm.getLaunchIntentForPackage(app.activityInfo.packageName);
            if (launch != null) startActivity(launch);
        });
        parent.addView(item, new LinearLayout.LayoutParams(0, -2, weight));
    }

    private void addDockApps(LinearLayout dock) {
        String[] preferred = {"com.android.dialer", "com.google.android.apps.messaging",
            "com.android.chrome", "com.google.android.apps.photos"};
        Set<String> used = new HashSet<>();
        List<ResolveInfo> selected = new ArrayList<>();
        for (String pkg : preferred) {
            for (ResolveInfo app : launchableApps) {
                if (pkg.equals(app.activityInfo.packageName) && used.add(pkg)) {
                    selected.add(app);
                    break;
                }
            }
        }
        for (ResolveInfo app : launchableApps) {
            if (selected.size() >= 4) break;
            if (used.add(app.activityInfo.packageName)) selected.add(app);
        }
        for (ResolveInfo app : selected) addAppIcon(dock, app, 1f, 0);
    }

    private void openWeather() {
        Intent intent = new Intent("android.intent.action.MAIN");
        intent.addCategory("android.intent.category.APP_WEATHER");
        try { startActivity(intent); }
        catch (Exception e) {
            Toast.makeText(this, "Nenhum aplicativo de clima encontrado.", Toast.LENGTH_SHORT).show();
        }
    }
}
