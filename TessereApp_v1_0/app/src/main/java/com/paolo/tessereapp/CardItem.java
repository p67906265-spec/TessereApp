package com.paolo.tessereapp;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;

public class CardItem {
    public String id;
    public String storeName;
    public String cardName;
    public String code;
    public String format;

    public CardItem(String id, String storeName, String cardName, String code, String format) {
        this.id = id;
        this.storeName = storeName;
        this.cardName = cardName;
        this.code = code;
        this.format = format;
    }

    public static CardItem create(String storeName, String cardName, String code, String format) {
        return new CardItem(UUID.randomUUID().toString(), storeName, cardName, code, format);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("storeName", storeName);
        o.put("cardName", cardName);
        o.put("code", code);
        o.put("format", format);
        return o;
    }

    public static CardItem fromJson(JSONObject o) {
        return new CardItem(
                o.optString("id"),
                o.optString("storeName"),
                o.optString("cardName"),
                o.optString("code"),
                o.optString("format", "CODE_128")
        );
    }
}
