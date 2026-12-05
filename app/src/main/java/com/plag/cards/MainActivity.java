package com.plag.cards;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainActivity extends Activity {
    private final List<Card> cards = new ArrayList<>();
    private LinearLayout cardContainer;
    private TextView emptyText;
    private GmsBarcodeScanner scanner;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        scanner = GmsBarcodeScanning.getClient(this);
        cards.addAll(CardStorage.load(this));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(246, 247, 251));
        root.setPadding(dp(20), dp(18), dp(20), 0);

        TextView title = text("Мои карты", 30, Color.rgb(25, 29, 40));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = text("Дисконтные карты всегда под рукой", 15, Color.rgb(104, 109, 124));
        subtitle.setPadding(0, dp(4), 0, dp(18));
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, -2));

        Button add = new Button(this);
        add.setText("＋  Добавить карту");
        add.setTextSize(16);
        add.setTextColor(Color.WHITE);
        add.setAllCaps(false);
        add.setBackgroundColor(Color.rgb(49, 91, 234));
        add.setOnClickListener(v -> showEditor(null));
        root.addView(add, new LinearLayout.LayoutParams(-1, dp(52)));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        cardContainer = new LinearLayout(this);
        cardContainer.setOrientation(LinearLayout.VERTICAL);
        cardContainer.setPadding(0, dp(18), 0, dp(24));
        scroll.addView(cardContainer, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        emptyText = text("Пока нет карт\nДобавьте первую карту кнопкой выше", 16, Color.rgb(110, 115, 128));
        emptyText.setGravity(Gravity.CENTER);
        cardContainer.addView(emptyText, new LinearLayout.LayoutParams(-1, dp(180)));

        setContentView(root);
        renderCards();
    }

    private void renderCards() {
        cardContainer.removeAllViews();
        if (cards.isEmpty()) {
            cardContainer.addView(emptyText, new LinearLayout.LayoutParams(-1, dp(180)));
            return;
        }
        for (Card card : cards) {
            cardContainer.addView(createCardRow(card));
        }
    }

    private View createCardRow(Card card) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(16), dp(14), dp(10), dp(10));
        android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(14));
        row.setBackground(background);
        row.setElevation(dp(2));
        row.setOnClickListener(v -> openCard(card));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = text(card.name, 19, Color.rgb(25, 29, 40));
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        top.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        TextView arrow = text("›", 30, Color.rgb(145, 149, 160));
        top.addView(arrow, new LinearLayout.LayoutParams(dp(28), -2));
        row.addView(top, new LinearLayout.LayoutParams(-1, -2));

        TextView code = text(card.code, 15, Color.rgb(104, 109, 124));
        code.setPadding(0, dp(5), 0, dp(8));
        row.addView(code, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.END);
        Button edit = smallButton("Изменить");
        edit.setOnClickListener(v -> showEditor(card));
        Button delete = smallButton("Удалить");
        delete.setTextColor(Color.rgb(190, 54, 67));
        delete.setOnClickListener(v -> confirmDelete(card));
        actions.addView(edit, new LinearLayout.LayoutParams(-2, dp(38)));
        actions.addView(delete, new LinearLayout.LayoutParams(-2, dp(38)));
        row.addView(actions, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, dp(12));
        row.setLayoutParams(params);
        return row;
    }

    private Button smallButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTextColor(Color.rgb(49, 91, 234));
        button.setPadding(dp(6), 0, dp(6), 0);
        return button;
    }

    private void openCard(Card card) {
        Intent intent = new Intent(this, CardDisplayActivity.class);
        intent.putExtra("name", card.name);
        intent.putExtra("code", card.code);
        intent.putExtra("format", card.format);
        startActivity(intent);
    }

    private void showEditor(Card existing) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(4), dp(22), 0);

        EditText name = new EditText(this);
        name.setHint("Название магазина");
        name.setSingleLine(true);
        if (existing != null) name.setText(existing.name);
        content.addView(name, new LinearLayout.LayoutParams(-1, dp(54)));

        EditText code = new EditText(this);
        code.setHint("Номер карты или штрихкод");
        code.setSingleLine(true);
        code.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        if (existing != null) code.setText(existing.code);
        content.addView(code, new LinearLayout.LayoutParams(-1, dp(54)));

        Button scan = new Button(this);
        scan.setText("Сканировать камерой");
        scan.setAllCaps(false);
        scan.setOnClickListener(v -> scanner.startScan()
                .addOnSuccessListener((OnSuccessListener<Barcode>) barcode -> {
                    if (barcode.getRawValue() != null) code.setText(barcode.getRawValue());
                    code.setSelection(code.length());
                    code.setTag(BarcodeUtils.formatName(barcode.getFormat()));
                })
                .addOnFailureListener(e -> code.setError("Не удалось отсканировать код")));
        content.addView(scan, new LinearLayout.LayoutParams(-1, dp(46)));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Добавить карту" : "Изменить карту")
                .setView(content)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String cardName = name.getText().toString().trim();
            String cardCode = code.getText().toString().trim();
            if (cardName.isEmpty()) {
                name.setError("Введите название");
                return;
            }
            if (cardCode.isEmpty()) {
                code.setError("Введите номер или отсканируйте код");
                return;
            }
            String format = code.getTag() instanceof String ? (String) code.getTag() :
                    (existing == null ? "CODE_128" : existing.format);
            if (existing == null) {
                cards.add(new Card(UUID.randomUUID().toString(), cardName, cardCode, format));
            } else {
                existing.name = cardName;
                existing.code = cardCode;
                existing.format = format;
            }
            CardStorage.save(this, cards);
            renderCards();
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void confirmDelete(Card card) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить карту?")
                .setMessage(card.name)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (d, which) -> {
                    cards.remove(card);
                    CardStorage.save(this, cards);
                    renderCards();
                })
                .show();
    }
}
