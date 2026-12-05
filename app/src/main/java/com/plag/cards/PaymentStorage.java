package com.plag.cards;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class PaymentStorage {
    private static final String PREFS = "wallet";
    private static final String KEY_METHOD = "selected_method";
    private static final String KEY_WIDGET_CARDS = "widget_cards";

    private PaymentStorage() { }

    public static String getSelectedMethod(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_METHOD, "yandex_pay");
    }

    public static void setSelectedMethod(Context context, String id) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_METHOD, id).apply();
        PaymentWidget.refresh(context);
    }

    public static List<String> getWidgetCardIds(Context context) {
        String csv = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_WIDGET_CARDS, "");
        List<String> ids = new ArrayList<>();
        if (csv == null || csv.trim().isEmpty()) return ids;
        for (String id : Arrays.asList(csv.split(","))) {
            String trimmed = id.trim();
            if (!trimmed.isEmpty()) ids.add(trimmed);
        }
        return ids;
    }

    public static void setWidgetCardIds(Context context, List<String> ids) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(ids.get(i));
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_WIDGET_CARDS, sb.toString()).apply();
        CardsWidget.refresh(context);
    }
}
