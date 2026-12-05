package com.plag.cards;
import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.TextView;
final class UI {
    static final int BG=0xfff5f6fa, INK=0xff202c46, MUTED=0xff747f94, BLUE=0xff5067cd, WHITE=0xffffffff;
    static int dp(Activity a,float n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    static GradientDrawable bg(Activity a,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(a,radius));return d;}
    static TextView text(Activity a,String s,int size,int color,boolean bold){TextView t=new TextView(a);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));return t;}
    static void insets(Activity a,View root,int l,int t,int r,int b){root.setPadding(dp(a,l),dp(a,t),dp(a,r),dp(a,b)); if(Build.VERSION.SDK_INT>=35){root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()); v.setPadding(dp(a,l)+bars.left,dp(a,t)+bars.top,dp(a,r)+bars.right,dp(a,b)+bars.bottom);return i;});root.requestApplyInsets();}}
}
