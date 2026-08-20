package com.paolo.tessereapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.io.FileOutputStream;

public class CardActivity extends AppCompatActivity {
    private static final int BLUE = 0xFF155EEF;
    private static final int DARK = 0xFF172033;
    private static final int MUTED = 0xFF667085;
    private static final int BG = 0xFFF5F7FB;

    private String id;
    private CardItem card;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        id = getIntent().getStringExtra("id");
        getWindow().setStatusBarColor(BLUE);

        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = 1.0f;
        getWindow().setAttributes(lp);

        refresh();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView text(String value, float sp, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(DARK);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private MaterialButton actionButton(String label, boolean primary) {
        MaterialButton b = new MaterialButton(this);
        b.setText(label);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setCornerRadius(dp(15));
        b.setInsetTop(0);
        b.setInsetBottom(0);
        if (primary) {
            b.setTextColor(Color.WHITE);
            b.setBackgroundTintList(ColorStateList.valueOf(BLUE));
        } else {
            b.setTextColor(BLUE);
            b.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            b.setStrokeColor(ColorStateList.valueOf(0xFFD9E2F0));
            b.setStrokeWidth(dp(1));
        }
        return b;
    }

    private void refresh() {
        card = CardStore.find(this, id);
        if (card == null) {
            finish();
            return;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(8), dp(16), dp(12));
        header.setBackgroundColor(BLUE);
        root.addView(header, new LinearLayout.LayoutParams(-1, dp(64)));

        TextView back = text("‹", 42, false);
        back.setTextColor(Color.WHITE);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(52), -1));

        TextView headerTitle = text("Tessera", 21, true);
        headerTitle.setTextColor(Color.WHITE);
        header.addView(headerTitle, new LinearLayout.LayoutParams(0, -2, 1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(18), dp(16), dp(22));
        scroll.addView(body, new ScrollView.LayoutParams(-1, -2));

        MaterialCardView cardBox = new MaterialCardView(this);
        cardBox.setCardBackgroundColor(Color.WHITE);
        cardBox.setRadius(dp(24));
        cardBox.setCardElevation(dp(2));
        cardBox.setStrokeColor(0xFFE7ECF3);
        cardBox.setStrokeWidth(dp(1));
        body.addView(cardBox, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(18), dp(24), dp(18), dp(22));
        cardBox.addView(content);

        TextView store = text(card.storeName, 29, true);
        store.setGravity(Gravity.CENTER);
        content.addView(store, new LinearLayout.LayoutParams(-1, -2));

        if (!card.cardName.trim().isEmpty()) {
            TextView name = text(card.cardName, 15, false);
            name.setTextColor(MUTED);
            name.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
            nlp.setMargins(0, dp(4), 0, 0);
            content.addView(name, nlp);
        }

        ImageView barcode = new ImageView(this);
        barcode.setAdjustViewBounds(true);
        barcode.setScaleType(ImageView.ScaleType.FIT_CENTER);
        barcode.setBackgroundColor(Color.WHITE);
        barcode.setPadding(dp(4), dp(6), dp(4), dp(6));
        boolean qr = "QR_CODE".equals(card.format);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, qr ? dp(300) : dp(220));
        blp.setMargins(0, dp(24), 0, dp(10));
        content.addView(barcode, blp);

        try {
            int w = qr ? 900 : 1500;
            int h = qr ? 900 : 520;
            barcode.setImageBitmap(BarcodeUtils.make(card.code, card.format, w, h));
        } catch (Exception e) {
            Toast.makeText(this, "Impossibile generare questo codice", Toast.LENGTH_LONG).show();
        }

        TextView number = text(card.code, 19, true);
        number.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        number.setGravity(Gravity.CENTER);
        number.setTextIsSelectable(true);
        content.addView(number, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = text("Mostra il codice al lettore della cassa", 14, false);
        hint.setTextColor(MUTED);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.setMargins(0, dp(10), 0, 0);
        content.addView(hint, hlp);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(-1, dp(54));
        actionsLp.setMargins(0, dp(16), 0, 0);
        body.addView(actions, actionsLp);

        MaterialButton share = actionButton("Condividi", true);
        share.setOnClickListener(v -> shareCard());
        actions.addView(share, buttonLp(0, 6));

        MaterialButton edit = actionButton("Modifica", false);
        edit.setOnClickListener(v -> editCard());
        actions.addView(edit, buttonLp(6, 6));

        MaterialButton more = actionButton("Altro", false);
        more.setOnClickListener(v -> showMoreMenu());
        actions.addView(more, buttonLp(6, 0));

        TextView brightness = text("Luminosità aumentata automaticamente per facilitare la lettura del codice.", 12, false);
        brightness.setTextColor(0xFF98A2B3);
        brightness.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(-1, -2);
        brlp.setMargins(dp(15), dp(14), dp(15), 0);
        body.addView(brightness, brlp);

        setContentView(root);
    }

    private LinearLayout.LayoutParams buttonLp(int left, int right) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
        lp.setMargins(dp(left), 0, dp(right), 0);
        return lp;
    }

    private void showMoreMenu() {
        String[] items = {"Elimina tessera"};
        new AlertDialog.Builder(this)
                .setTitle(card.storeName)
                .setItems(items, (dialog, which) -> confirmDelete())
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void editCard() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(4), dp(20), 0);

        EditText store = new EditText(this);
        store.setHint("Nome negozio");
        store.setText(card.storeName);
        form.addView(store, new LinearLayout.LayoutParams(-1, dp(58)));

        EditText name = new EditText(this);
        name.setHint("Nome tessera");
        name.setText(card.cardName);
        form.addView(name, new LinearLayout.LayoutParams(-1, dp(58)));

        EditText code = new EditText(this);
        code.setHint("Codice");
        code.setText(card.code);
        form.addView(code, new LinearLayout.LayoutParams(-1, dp(58)));

        TextView formatLabel = text("Tipo di codice", 13, false);
        formatLabel.setTextColor(MUTED);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, -2);
        flp.setMargins(0, dp(8), 0, 0);
        form.addView(formatLabel, flp);

        Spinner format = new Spinner(this);
        String[] formats = {"CODE_128", "EAN_13", "EAN_8", "UPC_A", "QR_CODE", "CODABAR", "CODE_39"};
        format.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, formats));
        for (int i = 0; i < formats.length; i++) {
            if (formats[i].equals(card.format)) format.setSelection(i);
        }
        form.addView(format, new LinearLayout.LayoutParams(-1, dp(52)));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifica tessera")
                .setView(form)
                .setNegativeButton("Annulla", null)
                .setPositiveButton("Salva", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String s = store.getText().toString().trim();
            String c = code.getText().toString().trim();
            if (s.isEmpty()) {
                store.setError("Inserisci il negozio");
                return;
            }
            if (c.isEmpty()) {
                code.setError("Inserisci il codice");
                return;
            }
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
                .setPositiveButton("Elimina", (d, w) -> {
                    CardStore.delete(this, card.id);
                    finish();
                })
                .show();
    }

    private void shareCard() {
        try {
            boolean qr = "QR_CODE".equals(card.format);
            Bitmap barcode = BarcodeUtils.make(card.code, card.format, qr ? 900 : 1400, qr ? 900 : 520);
            int width = Math.max(barcode.getWidth(), 1400);
            int height = barcode.getHeight() + 260;
            Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(out);
            canvas.drawColor(Color.WHITE);

            android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.BLACK);
            paint.setTextAlign(android.graphics.Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(64);
            canvas.drawText(card.storeName, width / 2f, 75, paint);

            paint.setTypeface(Typeface.DEFAULT);
            paint.setTextSize(36);
            if (!card.cardName.trim().isEmpty()) {
                canvas.drawText(card.cardName, width / 2f, 125, paint);
            }

            float left = (width - barcode.getWidth()) / 2f;
            canvas.drawBitmap(barcode, left, 155, null);

            paint.setTypeface(Typeface.MONOSPACE);
            paint.setTextSize(36);
            canvas.drawText(card.code, width / 2f, height - 45, paint);

            File dir = new File(getCacheDir(), "shared");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "tessera.png");
            try (FileOutputStream fos = new FileOutputStream(file)) {
                out.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }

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
