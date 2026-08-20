package com.paolo.tessereapp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int CAMERA_REQUEST = 42;
    private LinearLayout cardsContainer;
    private EditText search;
    private List<CardItem> allCards = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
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

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(16));
        root.setBackgroundColor(0xFFF5F7FB);

        TextView title = text("Le Mie Tessere", 28, true);
        root.addView(title);
        TextView subtitle = text("Tocca una tessera per mostrare il codice alla cassa", 14, false);
        subtitle.setTextColor(0xFF667085);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.setMargins(0, dp(4), 0, dp(14));
        root.addView(subtitle, subLp);

        search = new EditText(this);
        search.setHint("Cerca negozio o tessera");
        search.setSingleLine(true);
        search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackgroundResource(android.R.drawable.edit_text);
        root.addView(search, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(-1, -2);
        actionsLp.setMargins(0, dp(12), 0, dp(12));
        root.addView(actions, actionsLp);

        MaterialButton scan = new MaterialButton(this);
        scan.setText("Scansiona tessera");
        scan.setOnClickListener(v -> requestScan());
        LinearLayout.LayoutParams a1 = new LinearLayout.LayoutParams(0, dp(52), 1);
        a1.setMargins(0,0,dp(6),0);
        actions.addView(scan, a1);

        MaterialButton manual = new MaterialButton(this);
        manual.setText("Inserisci manualmente");
        manual.setOnClickListener(v -> showEditDialog(null, null, null));
        LinearLayout.LayoutParams a2 = new LinearLayout.LayoutParams(0, dp(52), 1);
        a2.setMargins(dp(6),0,0,0);
        actions.addView(manual, a2);

        ScrollView scroll = new ScrollView(this);
        cardsContainer = new LinearLayout(this);
        cardsContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(cardsContainer, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            public void onTextChanged(CharSequence s, int st, int b, int c) { render(); }
            public void afterTextChanged(Editable e) { }
        });

        setContentView(root);
    }

    private void reload() {
        allCards = CardStore.load(this);
        render();
    }

    private void render() {
        if (cardsContainer == null) return;
        cardsContainer.removeAllViews();
        String q = search == null ? "" : search.getText().toString().trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (CardItem item : allCards) {
            String hay = (item.storeName + " " + item.cardName + " " + item.code).toLowerCase(Locale.ROOT);
            if (!q.isEmpty() && !hay.contains(q)) continue;
            shown++;
            cardsContainer.addView(makeCard(item));
        }
        if (shown == 0) {
            TextView empty = text(allCards.isEmpty() ? "Nessuna tessera salvata\n\nPremi “Scansiona tessera” per iniziare." : "Nessun risultato", 17, false);
            empty.setTextColor(0xFF667085);
            empty.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(220));
            cardsContainer.addView(empty, lp);
        }
    }

    private View makeCard(CardItem item) {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(0xFFFFFFFF);
        card.setRadius(dp(18));
        card.setCardElevation(dp(2));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            Intent i = new Intent(this, CardActivity.class);
            i.putExtra("id", item.id);
            startActivity(i);
        });
        card.setOnLongClickListener(v -> {
            showEditDialog(item, null, null);
            return true;
        });

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView store = text(item.storeName, 20, true);
        box.addView(store);
        if (!item.cardName.trim().isEmpty()) {
            TextView name = text(item.cardName, 14, false);
            name.setTextColor(0xFF667085);
            box.addView(name);
        }
        TextView code = text(item.code, 15, false);
        code.setTypeface(Typeface.MONOSPACE);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.setMargins(0, dp(8), 0, 0);
        box.addView(code, clp);
        card.addView(box);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(lp);
        return card;
    }

    private void requestScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST);
        } else startScan();
    }

    private void startScan() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setPrompt("Inquadra il codice a barre della tessera");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.setBarcodeImageEnabled(false);
        integrator.initiateScan();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) startScan();
        else if (requestCode == CAMERA_REQUEST) Toast.makeText(this, "Permesso fotocamera necessario per la scansione", Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) showEditDialog(null, result.getContents(), result.getFormatName());
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    public void showEditDialog(CardItem editing, String scannedCode, String scannedFormat) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(4), dp(20), 0);

        EditText store = new EditText(this);
        store.setHint("Nome negozio (es. CONAD)");
        form.addView(store, new LinearLayout.LayoutParams(-1, dp(58)));
        EditText name = new EditText(this);
        name.setHint("Nome tessera (facoltativo)");
        form.addView(name, new LinearLayout.LayoutParams(-1, dp(58)));
        EditText code = new EditText(this);
        code.setHint("Numero / codice");
        form.addView(code, new LinearLayout.LayoutParams(-1, dp(58)));

        TextView fmtLabel = text("Tipo di codice", 13, false);
        fmtLabel.setTextColor(0xFF667085);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, -2);
        flp.setMargins(0, dp(8),0,0);
        form.addView(fmtLabel, flp);

        Spinner format = new Spinner(this);
        String[] formats = {"CODE_128", "EAN_13", "EAN_8", "UPC_A", "QR_CODE", "CODABAR", "CODE_39"};
        format.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, formats));
        form.addView(format, new LinearLayout.LayoutParams(-1, dp(52)));

        String initialFormat = "CODE_128";
        if (editing != null) {
            store.setText(editing.storeName);
            name.setText(editing.cardName);
            code.setText(editing.code);
            initialFormat = editing.format;
        } else if (scannedCode != null) {
            code.setText(scannedCode);
            initialFormat = scannedFormat == null ? "CODE_128" : scannedFormat;
        }
        for (int i=0;i<formats.length;i++) if (formats[i].equals(initialFormat)) format.setSelection(i);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(editing == null ? "Nuova tessera" : "Modifica tessera")
                .setView(form)
                .setNegativeButton("Annulla", null)
                .setPositiveButton("Salva", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String s = store.getText().toString().trim();
            String c = code.getText().toString().trim();
            if (s.isEmpty()) { store.setError("Inserisci il negozio"); return; }
            if (c.isEmpty()) { code.setError("Inserisci il codice"); return; }
            CardItem item = editing == null
                    ? CardItem.create(s, name.getText().toString().trim(), c, format.getSelectedItem().toString())
                    : new CardItem(editing.id, s, name.getText().toString().trim(), c, format.getSelectedItem().toString());
            CardStore.upsert(this, item);
            dialog.dismiss();
            reload();
        }));
        dialog.show();
    }
}
