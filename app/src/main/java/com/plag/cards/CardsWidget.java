package com.plag.cards;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
import java.util.List;

public class CardsWidget extends AppWidgetProvider {
    public static void refresh(Context context){AppWidgetManager m=AppWidgetManager.getInstance(context);int[] ids=m.getAppWidgetIds(new ComponentName(context,CardsWidget.class)); for(int id:ids) update(context,m,id);}
    @Override public void onUpdate(Context context,AppWidgetManager manager,int[] ids){for(int id:ids) update(context,manager,id);}
    private static void update(Context context,AppWidgetManager manager,int id){
        List<Card> cards=CardStorage.load(context); RemoteViews views=new RemoteViews(context.getPackageName(),R.layout.cards_widget);
        int[] slots={R.id.widget_first,R.id.widget_second};
        for(int i=0;i<2;i++){
            Card card=i<cards.size()?cards.get(i):null;
            views.setImageViewBitmap(slots[i],CardArt.render(context,card,320,188,true));
            views.setContentDescription(slots[i],card==null?"Добавить карту":card.name);
            Intent intent=new Intent(context,card==null?MainActivity.class:CardDisplayActivity.class);
            intent.setData(Uri.parse("plagcards://widget/"+id+"/"+i));
            if(card!=null) intent.putExtra("card_id",card.id); else intent.putExtra("add_card",true);
            PendingIntent pi=PendingIntent.getActivity(context,0,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(slots[i],pi);
        }
        manager.updateAppWidget(id,views);
    }
}
