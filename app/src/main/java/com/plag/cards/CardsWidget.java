package com.plag.cards;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

public class CardsWidget extends AppWidgetProvider {
    public static void refresh(Context context){
        AppWidgetManager m=AppWidgetManager.getInstance(context);
        int[] ids=m.getAppWidgetIds(new ComponentName(context,CardsWidget.class));
        m.notifyAppWidgetViewDataChanged(ids, R.id.widget_stack);
        for(int id:ids) update(context,m,id);
    }

    @Override public void onUpdate(Context context,AppWidgetManager manager,int[] ids){ for(int id:ids) update(context,manager,id); }
    @Override public void onReceive(Context context, Intent intent){ super.onReceive(context,intent); if(AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(intent.getAction())) refresh(context); }

    private static void update(Context context,AppWidgetManager manager,int id){
        RemoteViews views=new RemoteViews(context.getPackageName(),R.layout.cards_widget);
        Intent serviceIntent = new Intent(context, CardsWidgetService.class);
        serviceIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        serviceIntent.setData(Uri.parse(serviceIntent.toUri(Intent.URI_INTENT_SCHEME)));
        views.setRemoteAdapter(R.id.widget_stack, serviceIntent);
        views.setEmptyView(R.id.widget_stack, R.id.widget_empty);

        Intent clickIntent = new Intent(context, CardDisplayActivity.class);
        PendingIntent clickPI = PendingIntent.getActivity(context, 0, clickIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setPendingIntentTemplate(R.id.widget_stack, clickPI);

        Intent openApp = new Intent(context, MainActivity.class);
        openApp.putExtra("add_card", true);
        PendingIntent openAppPI = PendingIntent.getActivity(context, 1, openApp, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_empty, openAppPI);

        manager.updateAppWidget(id,views);
        manager.notifyAppWidgetViewDataChanged(id,R.id.widget_stack);
    }
}
