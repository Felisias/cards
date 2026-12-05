package com.plag.cards;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;

public class CardDisplayActivity extends Activity {
    private int dp(float n){return UI.dp(this,n);}
    @Override public void onCreate(Bundle state){super.onCreate(state);String id=getIntent().getStringExtra("card_id");Card card=null;for(Card c:CardStorage.load(this))if(c.id.equals(id)){card=c;break;}if(card==null){startActivity(new Intent(this,MainActivity.class));finish();return;}
        WindowManager.LayoutParams w=getWindow().getAttributes();w.screenBrightness=1f;getWindow().setAttributes(w);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(UI.BG);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER_HORIZONTAL);UI.insets(this,root,20,14,20,24);scroll.addView(root);
        TextView back=UI.text(this,"‹   Мои карты",16,UI.BLUE,true);back.setGravity(Gravity.CENTER_VERTICAL);root.addView(back,new LinearLayout.LayoutParams(-1,dp(48)));back.setOnClickListener(v->finish());
        ImageView art=new ImageView(this);art.setImageBitmap(CardArt.render(this,card,640,376,false));art.setAdjustViewBounds(true);root.addView(art,new LinearLayout.LayoutParams(-1,-2));
        TextView hint=UI.text(this,"Покажите код на кассе",18,UI.INK,true);hint.setGravity(Gravity.CENTER);root.addView(hint,new LinearLayout.LayoutParams(-1,dp(62)));
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setGravity(Gravity.CENTER_HORIZONTAL);panel.setPadding(dp(12),dp(20),dp(12),dp(18));panel.setBackground(UI.bg(this,UI.WHITE,24));root.addView(panel,new LinearLayout.LayoutParams(-1,-2));
        Bitmap barcode=BarcodeUtils.createBitmap(card.code,card.format,960,480);ImageView img=new ImageView(this);img.setImageBitmap(barcode);img.setScaleType(ImageView.ScaleType.FIT_CENTER);img.setContentDescription("Штрихкод карты");panel.addView(img,new LinearLayout.LayoutParams(-1,dp(230)));TextView number=UI.text(this,card.code,18,UI.INK,true);number.setGravity(Gravity.CENTER);number.setTextIsSelectable(true);panel.addView(number,new LinearLayout.LayoutParams(-1,-2));TextView format=UI.text(this,card.format,12,UI.MUTED,false);format.setGravity(Gravity.CENTER);panel.addView(format,new LinearLayout.LayoutParams(-1,dp(32)));TextView bright=UI.text(this,"☀  Яркость повышена для сканирования",13,UI.MUTED,false);bright.setGravity(Gravity.CENTER);root.addView(bright,new LinearLayout.LayoutParams(-1,dp(56)));setContentView(scroll);
    }
}
