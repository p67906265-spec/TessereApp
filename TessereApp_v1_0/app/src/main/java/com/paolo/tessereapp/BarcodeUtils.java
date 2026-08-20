package com.paolo.tessereapp;

import android.graphics.Bitmap;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class BarcodeUtils {
    public static BarcodeFormat parseFormat(String name) {
        if (name == null) return BarcodeFormat.CODE_128;
        try { return BarcodeFormat.valueOf(name); }
        catch (Exception e) { return BarcodeFormat.CODE_128; }
    }

    public static Bitmap make(String value, String formatName, int width, int height) throws Exception {
        BarcodeFormat format = parseFormat(formatName);
        BarcodeEncoder encoder = new BarcodeEncoder();
        try {
            return encoder.encodeBitmap(value, format, width, height);
        } catch (Exception first) {
            return encoder.encodeBitmap(value, BarcodeFormat.CODE_128, width, height);
        }
    }
}
