package com.paolo.tessereapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;

public class CardActivity extends AppCompatActivity {
    private String id;
    private CardItem card;
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        id = getIntent().getStringExtra("id");
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = 1.0f;
        getWindow().setAttributes(lp);
        refresh();
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(String value, float sp, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(0xFF172033);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void refresh() {
        card = CardStore.find(this, id);
        if (card == null) { finish(); return; }

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(18));
        root.setBackgroundColor(0xFFFFFFFF);

        TextView store = text(card.storeName, 30, true);
        store.setGravity(Gravity.CENTER);
        root.addView(store, new LinearLayout.LayoutParams(-1, -2));
        if (!card.cardName.trim().isEmpty()) {
            TextView name = text(card.cardName, 16, false);
            name.setTextColor(0xFF667085);
            name.setGravity(Gravity.CENTER);
            root.addView(name);
        }

        ImageView barcode = new ImageView(this);
        barcode.setAdjustViewBounds(true);
        barcode.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, 0, 1);
        blp.setMargins(0, dp(22), 0, dp(10));
        root.addView(barcode, blp);

        try {
            boolean qr = "QR_CODE".equals(card.format);
            int w = qr ? 900 : 1400;
            int h = qr ? 900 : 520;
            barcode.setImageBitmap(BarcodeUtils.make(card.code, card.format, w, h));
        } catch (Exception e) {
            Toast.makeText(this, "Impossibile generare questo codice", Toast.LENGTH_LONG).show();
        }

        TextView number = text(card.code, 20, true);
        number.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        number.setGravity(Gravity.CENTER);
        number.setTextIsSelectable(true);
        root.addView(number, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = text("Mostra questo schermo al negoziante", 14, false);
        hint.setTextColor(0xFF667085);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.setMargins(0, dp(8), 0, dp(16));
        root.addView(hint, hlp);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton share = new MaterialButton(this); share.setText("Condividi"); share.setOnClickListener(v -> shareCard());
        MaterialButton edit = new MaterialButton(this); edit.setText("Modifica"); edit.setOnClickListener(v -> editCard());
        row1.addView(share, buttonLp(true));
        row1.addView(edit, buttonLp(false));
        root.addView(row1, new LinearLayout.LayoutParams(-1, dp(54)));

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton delete = new MaterialButton(this); delete.setText("Elimina"); delete.setOnClickListener(v -> confirmDelete());
        MaterialButton close = new MaterialButton(this); close.setText("Esci"); close.setOnClickListener(v -> finish());
        row2.addView(delete, buttonLp(true));
        row2.addView(close, buttonLp(false));
        LinearLayout.LayoutParams r2 = new LinearLayout.LayoutParams(-1, dp(54));
        r2.setMargins(0, dp(8), 0, 0);
        root.addView(row2, r2);

        setContentView(root);
    }

    private LinearLayout.LayoutParams buttonLp(boolean left) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
        if (left) lp.setMargins(0,0,dp(5),0); else lp.setMargins(dp(5),0,0,0);
        return lp;
    }

    private void editCard() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(4), dp(20), 0);
        EditText store = new EditText(this); store.setHint("Nome negozio"); store.setText(card.storeName); form.addView(store);
        EditText name = new EditText(this); name.setHint("Nome tessera"); name.setText(card.cardName); form.addView(name);
        EditText code = new EditText(this); code.setHint("Codice"); code.setText(card.code); form.addView(code);
        Spinner format = new Spinner(this);
        String[] formats = {"CODE_128", "EAN_13", "EAN_8", "UPC_A", "QR_CODE", "CODABAR", "CODE_39"};
        format.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, formats));
        for (int i=0;i<formats.length;i++) if (formats[i].equals(card.format)) format.setSelection(i);
        form.addView(format);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifica tessera").setView(form)
                .setNegativeButton("Annulla", null).setPositiveButton("Salva", null).create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String s = store.getText().toString().trim();
            String c = code.getText().toString().trim();
            if (s.isEmpty()) { store.setError("Inserisci il negozio"); return; }
            if (c.isEmpty()) { code.setError("Inserisci il codice"); return; }
            card = new CardItem(card.id, s, name.getText().toString().trim(), c, format.getSelectedItem().toString());
            CardStore.upsert(this, card);
            dialog.dismiss();
            refresh();
        }));
        dialog.show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminare la tessera?")
                .setMessage(card.storeName + " verrà rimossa dal telefono.")
                .setNegativeButton("Annulla", null)
                .setPositiveButton("Elimina", (d,w) -> { CardStore.delete(this, card.id); finish(); })
                .show();
    }

    private void shareCard() {
        try {
            Bitmap barcode = BarcodeUtils.make(card.code, card.format, "QR_CODE".equals(card.format) ? 900 : 1400, "QR_CODE".equals(card.format) ? 900 : 520);
            int width = Math.max(barcode.getWidth(), 1400);
            int height = barcode.getHeight() + 260;
            Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(out);
            canvas.drawColor(android.graphics.Color.WHITE);
            android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            paint.setColor(android.graphics.Color.BLACK);
            paint.setTextAlign(android.graphics.Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(64);
            canvas.drawText(card.storeName, width / 2f, 75, paint);
            paint.setTypeface(Typeface.DEFAULT);
            paint.setTextSize(36);
            if (!card.cardName.trim().isEmpty()) canvas.drawText(card.cardName, width / 2f, 125, paint);
            float left = (width - barcode.getWidth()) / 2f;
            canvas.drawBitmap(barcode, left, 155, null);
            paint.setTypeface(Typeface.MONOSPACE);
            paint.setTextSize(36);
            canvas.drawText(card.code, width / 2f, height - 45, paint);

            File dir = new File(getCacheDir(), "shared");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "tessera.png");
            try (FileOutputStream fos = new FileOutputStream(file)) { out.compress(Bitmap.CompressFormat.PNG, 100, fos); }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("image/png");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.putExtra(Intent.EXTRA_TEXT, card.storeName + " - " + card.code);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Condividi tessera"));
        } catch (Exception e) {
            Toast.makeText(this, "Errore durante la condivisione", Toast.LENGTH_LONG).show();
        }
    }
}
