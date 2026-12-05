package com.plag.cards;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class CardDisplayActivity extends Activity {
    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        String name = getIntent().getStringExtra("name");
        String code = getIntent().getStringExtra("code");
        String format = getIntent().getStringExtra("format");
        if (name == null) name = "Карта";
        if (code == null) code = "";
        if (format == null) format = "CODE_128";

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(24));
        root.setBackgroundColor(Color.WHITE);

        TextView back = new TextView(this);
        back.setText("‹  Назад");
        back.setTextSize(17);
        back.setTextColor(Color.rgb(49, 91, 234));
        back.setGravity(Gravity.CENTER_VERTICAL);
        back.setOnClickListener(v -> finish());
        root.addView(back, new LinearLayout.LayoutParams(-1, dp(46)));

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextSize(28);
        title.setTextColor(Color.rgb(25, 29, 40));
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView hint = new TextView(this);
        hint.setText("Покажите этот код на кассе");
        hint.setTextSize(16);
        hint.setTextColor(Color.rgb(104, 109, 124));
        hint.setGravity(Gravity.CENTER);
        root.addView(hint, new LinearLayout.LayoutParams(-1, dp(42)));

        ImageView barcode = new ImageView(this);
        barcode.setImageBitmap(BarcodeUtils.createBitmap(code, format, dp(340), dp(170)));
        barcode.setScaleType(ImageView.ScaleType.FIT_CENTER);
        root.addView(barcode, new LinearLayout.LayoutParams(-1, dp(205)));

        TextView number = new TextView(this);
        number.setText(code);
        number.setTextSize(18);
        number.setTextColor(Color.rgb(25, 29, 40));
        number.setGravity(Gravity.CENTER);
        number.setPadding(0, dp(10), 0, 0);
        root.addView(number, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView formatLabel = new TextView(this);
        formatLabel.setText(format);
        formatLabel.setTextSize(13);
        formatLabel.setTextColor(Color.rgb(145, 149, 160));
        formatLabel.setGravity(Gravity.CENTER);
        root.addView(formatLabel, new LinearLayout.LayoutParams(-1, dp(32)));

        setContentView(root);
    }
}
