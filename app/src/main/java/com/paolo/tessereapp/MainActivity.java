package com.paolo.tessereapp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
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
    private static final int BLUE = 0xFF155EEF;
    private static final int DARK = 0xFF172033;
    private static final int MUTED = 0xFF667085;
    private static final int BG = 0xFFF5F7FB;

    private LinearLayout cardsContainer;
    private EditText search;
    private List<CardItem> allCards = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BLUE);
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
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

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp((int) radiusDp));
        return d;
    }

    private void buildUi() {
        FrameLayout stage = new FrameLayout(this);
        stage.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        stage.addView(root, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(22), dp(20), dp(22), dp(28));
        header.setBackgroundColor(BLUE);
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        TextView title = text("Le Mie Tessere", 30, true);
        title.setTextColor(Color.WHITE);
        header.addView(title);

        TextView subtitle = text("Le tue carte sempre pronte alla cassa", 14, false);
        subtitle.setTextColor(0xFFDCE8FF);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.setMargins(0, dp(4), 0, 0);
        header.addView(subtitle, slp);

        MaterialCardView searchCard = new MaterialCardView(this);
        searchCard.setCardBackgroundColor(Color.WHITE);
        searchCard.setRadius(dp(17));
        searchCard.setCardElevation(dp(3));
        LinearLayout.LayoutParams searchCardLp = new LinearLayout.LayoutParams(-1, dp(56));
        searchCardLp.setMargins(dp(18), dp(-14), dp(18), dp(12));
        root.addView(searchCard, searchCardLp);

        search = new EditText(this);
        search.setHint("Cerca tessera...");
        search.setHintTextColor(0xFF98A2B3);
        search.setTextColor(DARK);
        search.setTextSize(16);
        search.setSingleLine(true);
        search.setBackgroundColor(Color.TRANSPARENT);
        search.setPadding(dp(18), 0, dp(18), 0);
        searchCard.addView(search, new MaterialCardView.LayoutParams(-1, -1));

        TextView section = text("Le tue tessere", 17, true);
        LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(-1, -2);
        secLp.setMargins(dp(20), dp(4), dp(20), dp(10));
        root.addView(section, secLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setPadding(dp(18), 0, dp(18), dp(92));
        cardsContainer = new LinearLayout(this);
        cardsContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(cardsContainer, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        MaterialButton add = new MaterialButton(this);
        add.setText("+");
        add.setTextSize(30);
        add.setTextColor(Color.WHITE);
        add.setGravity(Gravity.CENTER);
        add.setInsetTop(0);
        add.setInsetBottom(0);
        add.setMinWidth(0);
        add.setMinHeight(0);
        add.setPadding(0, 0, 0, dp(3));
        add.setCornerRadius(dp(30));
        add.setBackgroundTintList(ColorStateList.valueOf(BLUE));
        add.setElevation(dp(8));
        add.setOnClickListener(v -> showAddMenu());
        FrameLayout.LayoutParams addLp = new FrameLayout.LayoutParams(dp(62), dp(62), Gravity.END | Gravity.BOTTOM);
        addLp.setMargins(0, 0, dp(22), dp(22));
        stage.addView(add, addLp);

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            public void onTextChanged(CharSequence s, int st, int b, int c) { render(); }
            public void afterTextChanged(Editable e) { }
        });

        setContentView(stage);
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
            LinearLayout emptyBox = new LinearLayout(this);
            emptyBox.setOrientation(LinearLayout.VERTICAL);
            emptyBox.setGravity(Gravity.CENTER);
            emptyBox.setPadding(dp(20), dp(35), dp(20), dp(20));

            TextView icon = text("＋", 44, false);
            icon.setTextColor(BLUE);
            icon.setGravity(Gravity.CENTER);
            emptyBox.addView(icon);

            TextView empty = text(allCards.isEmpty() ? "Nessuna tessera salvata" : "Nessun risultato", 18, true);
            empty.setGravity(Gravity.CENTER);
            emptyBox.addView(empty);

            TextView hint = text(allCards.isEmpty() ? "Premi + per aggiungere la prima tessera" : "Prova con un altro nome", 14, false);
            hint.setTextColor(MUTED);
            hint.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
            hlp.setMargins(0, dp(6), 0, 0);
            emptyBox.addView(hint, hlp);

            cardsContainer.addView(emptyBox, new LinearLayout.LayoutParams(-1, dp(240)));
        }
    }

    private View makeCard(CardItem item) {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(dp(20));
        card.setCardElevation(dp(1));
        card.setStrokeColor(0xFFE7ECF3);
        card.setStrokeWidth(dp(1));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> openCard(item));
        card.setOnLongClickListener(v -> {
            showEditDialog(item, null, null);
            return true;
        });

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(15), dp(14), dp(15));

        TextView badge = text(firstLetter(item.storeName), 21, true);
        badge.setTextColor(Color.WHITE);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(rounded(BLUE, 14));
        row.addView(badge, new LinearLayout.LayoutParams(dp(52), dp(52)));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, -2, 1);
        infoLp.setMargins(dp(15), 0, dp(8), 0);
        row.addView(info, infoLp);

        TextView store = text(item.storeName, 19, true);
        store.setSingleLine(true);
        info.addView(store);

        String detail = item.cardName.trim().isEmpty() ? "Tessera fedeltà" : item.cardName;
        TextView name = text(detail, 14, false);
        name.setTextColor(MUTED);
        name.setSingleLine(true);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
        nlp.setMargins(0, dp(3), 0, 0);
        info.addView(name, nlp);

        TextView arrow = text("›", 34, false);
        arrow.setTextColor(0xFF98A2B3);
        arrow.setGravity(Gravity.CENTER);
        row.addView(arrow, new LinearLayout.LayoutParams(dp(28), dp(52)));

        card.addView(row);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(11));
        card.setLayoutParams(lp);
        return card;
    }

    private String firstLetter(String value) {
        if (value == null || value.trim().isEmpty()) return "T";
        return value.trim().substring(0, 1).toUpperCase(Locale.ROOT);
    }

    private void openCard(CardItem item) {
        Intent i = new Intent(this, CardActivity.class);
        i.putExtra("id", item.id);
        startActivity(i);
    }

    private void showAddMenu() {
        String[] options = {"Scansiona codice a barre", "Inserisci manualmente"};
        new AlertDialog.Builder(this)
                .setTitle("Aggiungi tessera")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) requestScan();
                    else showEditDialog(null, null, null);
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void requestScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST);
        } else {
            startScan();
        }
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
        if (requestCode == CAMERA_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startScan();
        } else if (requestCode == CAMERA_REQUEST) {
            Toast.makeText(this, "Permesso fotocamera necessario per la scansione", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                showEditDialog(null, result.getContents(), result.getFormatName());
            }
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
        fmtLabel.setTextColor(MUTED);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, -2);
        flp.setMargins(0, dp(8), 0, 0);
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
        for (int i = 0; i < formats.length; i++) {
            if (formats[i].equals(initialFormat)) format.setSelection(i);
        }

        String dialogTitle;
        if (editing != null) dialogTitle = "Modifica tessera";
        else if (scannedCode != null) dialogTitle = "Completa la tessera";
        else dialogTitle = "Nuova tessera";

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(dialogTitle)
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
