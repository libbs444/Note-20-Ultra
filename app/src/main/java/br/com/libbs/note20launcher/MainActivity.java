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
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private HorizontalScrollView pager;
    private LinearLayout pages;
    private TextView dots;
    private List<ResolveInfo> launchableApps = new ArrayList<>();
    private PackageManager pm;
    private int pageCount = 1;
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
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        return t;
    }
    private void loadLaunchableApps() {
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        launchableApps = pm.queryIntentActivities(query, 0);
        Collections.sort(launchableApps, (a,b) ->
            String.CASE_INSENSITIVE_ORDER.compare(a.loadLabel(pm).toString(), b.loadLabel(pm).toString()));
    }
    private Drawable wallpaper() {
        try {
            Drawable current = WallpaperManager.getInstance(this).getDrawable();
            if (current != null) return current;
        } catch (Exception ignored) {}
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xffb9c6d5,0xff526d78,0xff102b35});
    }

    private void showHome() {
        FrameLayout canvas = new FrameLayout(this);
        canvas.setBackground(wallpaper());
        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x33202a38,0x22202a38,0x77051218}));
        canvas.addView(shade, new FrameLayout.LayoutParams(-1,-1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20),dp(48),dp(20),dp(18));

        LinearLayout weather = new LinearLayout(this);
        weather.setOrientation(LinearLayout.VERTICAL);
        weather.setPadding(dp(4),dp(10),dp(4),dp(10));
        TextView temperature = label("☀   Clima",31,Color.WHITE);
        temperature.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL));
        weather.addView(temperature);
        TextView place = label("Toque para ver a previsão no Google",12,0xfff4f5f7);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-2,-2);
        pp.topMargin=dp(2); weather.addView(place,pp); content.addView(weather);

        EditText search = new EditText(this);
        search.setSingleLine(true); search.setTextSize(14);
        search.setTextColor(0xff263238); search.setHintTextColor(0xff707982);
        search.setHint("⌕   Pesquisar aplicativos");
        search.setPadding(dp(18),0,dp(16),0);
        search.setBackground(rounded(0xeef7f8fa,30));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,dp(48));
        sp.topMargin=dp(10); sp.bottomMargin=dp(14); content.addView(search,sp);

        pager = new HorizontalScrollView(this);
        pager.setHorizontalScrollBarEnabled(false);
        pager.setFillViewport(true);
        pager.setOverScrollMode(View.OVER_SCROLL_NEVER);
        pages = new LinearLayout(this);
        pages.setOrientation(LinearLayout.HORIZONTAL);
        pager.addView(pages,new HorizontalScrollView.LayoutParams(-1,-1));
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1,0,1);
        content.addView(pager,gp);

        dots = label("●",15,Color.WHITE); dots.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1,dp(24));
        content.addView(dots,dp);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER); dock.setPadding(dp(8),dp(7),dp(8),dp(7));
        dock.setBackground(rounded(0x553f4b52,28)); addDockApps(dock);
        LinearLayout.LayoutParams dockp = new LinearLayout.LayoutParams(-1,dp(72));
        dockp.topMargin=dp(4); content.addView(dock,dockp);

        canvas.addView(content,new FrameLayout.LayoutParams(-1,-1));
        setContentView(canvas);
        renderApps("");
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) { renderApps(s.toString()); }
            public void afterTextChanged(android.text.Editable e) {}
        });
        pager.setOnScrollChangeListener((View v,int x,int y,int ox,int oy) -> updateDots());
        View.OnClickListener weatherClick = v -> openWeather();
        place.setOnClickListener(weatherClick); temperature.setOnClickListener(weatherClick);
    }

    private void renderApps(String filter) {
        if (pages == null) return;
        pages.removeAllViews();
        String f = filter == null ? "" : filter.toLowerCase(Locale.ROOT);
        List<ResolveInfo> matches = new ArrayList<>();
        for (ResolveInfo app : launchableApps) {
            if (app.loadLabel(pm).toString().toLowerCase(Locale.ROOT).contains(f)) matches.add(app);
        }
        int perPage = 12;
        pageCount = Math.max(1,(matches.size()+perPage-1)/perPage);
        int screenWidth = getResources().getDisplayMetrics().widthPixels - dp(40);
        for (int p=0;p<pageCount;p++) {
            ScrollView vertical = new ScrollView(this);
            vertical.setFillViewport(false);
            vertical.setVerticalScrollBarEnabled(false);
            LinearLayout page = new LinearLayout(this);
            page.setOrientation(LinearLayout.VERTICAL);
            page.setGravity(Gravity.TOP);
            int start=p*perPage, end=Math.min(matches.size(),start+perPage);
            for (int i=start;i<end;i+=4) {
                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.TOP);
                for (int j=i;j<Math.min(end,i+4);j++) addAppIcon(row,matches.get(j),1f,12);
                for (int j=Math.min(end,i+4);j<i+4;j++) {
                    View spacer = new View(this);
                    row.addView(spacer,new LinearLayout.LayoutParams(0,dp(86),1f));
                }
                page.addView(row,new LinearLayout.LayoutParams(-1,-2));
            }
            vertical.addView(page,new ScrollView.LayoutParams(-1,-2));
            pages.addView(vertical,new LinearLayout.LayoutParams(screenWidth,-1));
        }
        pager.scrollTo(0,0);
        updateDots();
    }

    private void updateDots() {
        if (dots == null || pager == null) return;
        int w = Math.max(1,pager.getWidth());
        int current = Math.min(pageCount-1,Math.max(0, pager.getScrollX()/w));
        StringBuilder b = new StringBuilder();
        for(int i=0;i<pageCount;i++) b.append(i==current ? "●" : "·").append("   ");
        dots.setText(b.toString().trim());
    }

    private void addAppIcon(LinearLayout parent,ResolveInfo app,float weight,int verticalPadding) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL); item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3),dp(verticalPadding),dp(3),dp(verticalPadding));
        ImageView icon = new ImageView(this);
        try { icon.setImageDrawable(app.loadIcon(pm)); } catch(Exception ignored) {}
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        item.addView(icon,new LinearLayout.LayoutParams(dp(50),dp(50)));
        TextView name=label(app.loadLabel(pm).toString(),10,Color.WHITE);
        name.setGravity(Gravity.CENTER); name.setMaxLines(2);
        name.setShadowLayer(3f,1f,1f,0xff172026);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);
        np.topMargin=dp(4); item.addView(name,np);
        item.setOnClickListener(v -> {
            Intent launch=pm.getLaunchIntentForPackage(app.activityInfo.packageName);
            if(launch!=null) startActivity(launch);
        });
        parent.addView(item,new LinearLayout.LayoutParams(0,-2,weight));
    }

    private void addDockApps(LinearLayout dock) {
        String[] preferred={"com.android.dialer","com.google.android.apps.messaging",
            "com.android.chrome","com.google.android.apps.photos"};
        Set<String> used=new HashSet<>();
        List<ResolveInfo> selected=new ArrayList<>();
        for(String pkg:preferred) for(ResolveInfo app:launchableApps)
            if(pkg.equals(app.activityInfo.packageName)&&used.add(pkg)){selected.add(app);break;}
        for(ResolveInfo app:launchableApps) {
            if(selected.size()>=4) break;
            if(used.add(app.activityInfo.packageName)) selected.add(app);
        }
        for(ResolveInfo app:selected) addAppIcon(dock,app,1f,0);
    }

    private void openWeather() {
        try {
            Intent google = new Intent(Intent.ACTION_WEB_SEARCH);
            google.putExtra("query","clima hoje");
            google.setPackage("com.google.android.googlequicksearchbox");
            startActivity(google);
            return;
        } catch(Exception ignored) {}
        try {
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=clima+hoje"));
            startActivity(web);
        } catch(Exception e) {
            Toast.makeText(this,"Não foi possível abrir o Google.",Toast.LENGTH_SHORT).show();
        }
    }
}
