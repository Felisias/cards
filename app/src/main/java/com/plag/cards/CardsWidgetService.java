package com.plag.cards;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import java.util.ArrayList;
import java.util.List;

public class CardsWidgetService extends RemoteViewsService {
    @Override public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext());
    }

    static class Factory implements RemoteViewsService.RemoteViewsFactory {
        private final Context context;
        private List<Card> items = new ArrayList<>();

        Factory(Context context) { this.context = context; }

        @Override public void onCreate() { load(); }
        @Override public void onDataSetChanged() { load(); }
        @Override public void onDestroy() { items.clear(); }
        @Override public int getCount() { return items.size(); }
        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) { return position; }
        @Override public boolean hasStableIds() { return true; }

        private void load() {
            List<Card> all = CardStorage.load(context);
            List<String> selected = PaymentStorage.getWidgetCardIds(context);
            items = new ArrayList<>();
            if (selected.isEmpty()) {
                items.addAll(all);
            } else {
                for (String id : selected) {
                    for (Card card : all) if (card.id.equals(id)) { items.add(card); break; }
                }
            }
        }

        @Override public RemoteViews getViewAt(int position) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.cards_widget_item);
            if (position < 0 || position >= items.size()) return views;
            Card card = items.get(position);
            views.setImageViewBitmap(R.id.widget_card_image, CardArt.render(context, card, 960, 520, true));
            Intent fill = new Intent();
            fill.putExtra("card_id", card.id);
            views.setOnClickFillInIntent(R.id.widget_card_image, fill);
            return views;
        }
    }
}
