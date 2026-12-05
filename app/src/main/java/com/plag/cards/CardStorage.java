package com.plag.cards;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Small JSON-backed store. It keeps the MVP dependency-free and works offline. */
public final class CardStorage {
    private static final String PREFS = "cards";
    private static final String KEY = "saved_cards";

    private CardStorage() { }

    public static List<Card> load(Context context) {
        List<Card> result = new ArrayList<>();
        String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                Card card = new Card(
                        item.optString("id", UUID.randomUUID().toString()),
                        item.optString("name", "Без названия"),
                        item.optString("code", ""),
                        item.optString("format", "CODE_128")
                );
                card.image = item.optString("image", "");
                result.add(card);
            }
        } catch (Exception ignored) {
            // A damaged preference should not prevent the app from opening.
        }
        return result;
    }

    public static void save(Context context, List<Card> cards) {
        JSONArray array = new JSONArray();
        for (Card card : cards) {
            JSONObject item = new JSONObject();
            try {
                item.put("id", card.id);
                item.put("name", card.name);
                item.put("code", card.code);
                item.put("format", card.format);
                item.put("image", card.image);
                array.put(item);
            } catch (Exception ignored) {
                // Values are simple strings, so this should never happen.
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, array.toString())
                .apply();
        CardsWidget.refresh(context);
    }
}
