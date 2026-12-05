package com.plag.cards;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class PaymentChooserActivity extends Activity {
    private int dp(float v){return UI.dp(this,v);}    

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(UI.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        UI.insets(this,root,20,14,20,20);
        scroll.addView(root);

        TextView back = UI.text(this,"‹   Назад",16,UI.BLUE,true);
        back.setGravity(Gravity.CENTER_VERTICAL);
        back.setOnClickListener(v->finish());
        root.addView(back,new LinearLayout.LayoutParams(-1,dp(44)));
        root.addView(UI.text(this,"Платёжное средство",28,UI.INK,true));
        TextView hint = UI.text(this,"Это быстрый выбор внутри приложения и виджета. Системный NFC-кошелёк Android может переключаться только через системные настройки устройства.",13,UI.MUTED,false);
        hint.setPadding(0,dp(6),0,dp(16));
        root.addView(hint);

        String current = PaymentStorage.getSelectedMethod(this);
        for(PaymentMethod method : PaymentMethod.all()){
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(8),dp(8),dp(8),dp(8));
            card.setBackground(UI.bg(this,UI.WHITE,22));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1,-2);
            cardLp.bottomMargin = dp(12);
            ImageView image = new ImageView(this);
            image.setImageBitmap(PaymentMethod.render(this,method.id,900,260));
            image.setAdjustViewBounds(true);
            card.addView(image,new LinearLayout.LayoutParams(-1,dp(110)));
            TextView title = UI.text(this,method.name + (method.id.equals(current)?"  • выбрано":""),15,UI.INK,true);
            title.setPadding(dp(6),dp(12),dp(6),dp(10));
            card.addView(title);
            card.setOnClickListener(v->{
                PaymentStorage.setSelectedMethod(this, method.id);
                finish();
            });
            root.addView(card,cardLp);
        }
        setContentView(scroll);
    }
}
