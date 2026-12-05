package com.plag.cards;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class PaymentWidget extends AppWidgetProvider {
    public static void refresh(Context context){
        AppWidgetManager m=AppWidgetManager.getInstance(context);
        int[] ids=m.getAppWidgetIds(new ComponentName(context,PaymentWidget.class));
        for(int id:ids) update(context,m,id);
    }
    @Override public void onUpdate(Context context,AppWidgetManager manager,int[] ids){ for(int id:ids) update(context,manager,id); }
    private static void update(Context context,AppWidgetManager manager,int id){
        String method = PaymentStorage.getSelectedMethod(context);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.payment_widget);
        views.setImageViewBitmap(R.id.payment_widget_image, PaymentMethod.render(context, method, 420, 420));
        Intent intent = new Intent(context, PaymentChooserActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 12, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.payment_widget_root, pi);
        manager.updateAppWidget(id, views);
    }
}
