package br.com.libbs.note20launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout root, grid;
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().setStatusBarColor(Color.rgb(12,16,28)); getWindow().setNavigationBarColor(Color.rgb(12,16,28)); showHome(); }
    private GradientDrawable bg(int color, int radius) { GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private TextView text(String s,int size,int color) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t; }
    private void showHome() {
        root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(20),dp(28),dp(20),dp(16)); root.setBackgroundColor(Color.rgb(12,16,28));
        TextView date=text("SEGUNDA-FEIRA  •  SEU ESPAÇO",12,0xffaab5ce); root.addView(date);
        TextView clock=text(java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(new java.util.Date()),48,Color.WHITE); clock.setTypeface(Typeface.create("sans-serif-light",0)); root.addView(clock);
        TextView title=text("Note 20 Ultra",22,Color.WHITE); title.setTypeface(null,Typeface.BOLD); LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2); tp.topMargin=dp(28); root.addView(title,tp);
        EditText search=new EditText(this); search.setSingleLine(true); search.setTextColor(Color.WHITE); search.setHintTextColor(0xff9ba7c0); search.setHint("Pesquisar aplicativos"); search.setPadding(dp(16),0,dp(16),0); search.setBackground(bg(0xff202a40,28)); LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(50)); sp.topMargin=dp(14); root.addView(search,sp);
        TextView apps=text("APLICATIVOS",12,0xffaab5ce); LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2); ap.topMargin=dp(24); root.addView(apps,ap);
        ScrollView scroll=new ScrollView(this); grid=new LinearLayout(this); grid.setOrientation(1); scroll.addView(grid); LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,0,1); gp.topMargin=dp(12); root.addView(scroll,gp);
        Button all=new Button(this); all.setText("Atualizar aplicativos"); all.setTextColor(Color.WHITE); all.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff33476b)); root.addView(all); all.setOnClickListener(v->loadApps(""));
        search.addTextChangedListener(new android.text.TextWatcher(){ public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){loadApps(s.toString());} public void afterTextChanged(android.text.Editable e){} });
        setContentView(root); loadApps("");
    }
    private void loadApps(String filter) {
        if(grid==null)return; grid.removeAllViews(); PackageManager pm=getPackageManager(); Intent i=new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER); List<ResolveInfo> list=pm.queryIntentActivities(i,0);
        java.util.Collections.sort(list,(a,b)->String.CASE_INSENSITIVE_ORDER.compare(a.loadLabel(pm).toString(),b.loadLabel(pm).toString()));
        LinearLayout row=null; int col=0; String f=filter.toLowerCase();
        for(ResolveInfo r:list){ String name=r.loadLabel(pm).toString(); if(!name.toLowerCase().contains(f))continue; if(col==0){row=new LinearLayout(this); row.setGravity(Gravity.TOP); grid.addView(row,new LinearLayout.LayoutParams(-1,-2));}
            LinearLayout item=new LinearLayout(this); item.setOrientation(1); item.setGravity(Gravity.CENTER); item.setPadding(dp(4),dp(12),dp(4),dp(12)); ImageView icon=new ImageView(this); try{icon.setImageDrawable(r.loadIcon(pm));}catch(Exception ignored){} item.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48))); TextView label=text(name,11,Color.WHITE); label.setGravity(Gravity.CENTER); label.setMaxLines(2); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(6); item.addView(label,lp); row.addView(item,new LinearLayout.LayoutParams(0,-2,1)); item.setOnClickListener(v->{Intent launch=pm.getLaunchIntentForPackage(r.activityInfo.packageName); if(launch!=null)startActivity(launch);}); col=(col+1)%4;
        }
    }
}
