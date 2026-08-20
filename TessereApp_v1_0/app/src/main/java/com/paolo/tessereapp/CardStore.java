package com.paolo.tessereapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class CardStore {
    private static final String PREFS = "cards_db";
    private static final String KEY = "cards";

    public static List<CardItem> load(Context context) {
        List<CardItem> result = new ArrayList<>();
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = p.getString(KEY, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                result.add(CardItem.fromJson(arr.getJSONObject(i)));
            }
        } catch (Exception ignored) { }
        return result;
    }

    public static void save(Context context, List<CardItem> cards) {
        JSONArray arr = new JSONArray();
        for (CardItem c : cards) {
            try { arr.put(c.toJson()); } catch (Exception ignored) { }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, arr.toString()).apply();
    }

    public static CardItem find(Context context, String id) {
        for (CardItem c : load(context)) if (c.id.equals(id)) return c;
        return null;
    }

    public static void upsert(Context context, CardItem item) {
        List<CardItem> cards = load(context);
        boolean found = false;
        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i).id.equals(item.id)) {
                cards.set(i, item);
                found = true;
                break;
            }
        }
        if (!found) cards.add(0, item);
        save(context, cards);
    }

    public static void delete(Context context, String id) {
        List<CardItem> cards = load(context);
        cards.removeIf(c -> c.id.equals(id));
        save(context, cards);
    }
}
