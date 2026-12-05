package com.plag.cards;

import android.content.Context;
import android.graphics.*;

import java.util.ArrayList;
import java.util.List;

public final class PaymentMethod {
    public final String id;
    public final String name;
    public final int start;
    public final int end;
    public final String mark;

    public PaymentMethod(String id, String name, int start, int end, String mark) {
        this.id = id;
        this.name = name;
        this.start = start;
        this.end = end;
        this.mark = mark;
    }

    public static List<PaymentMethod> all() {
        List<PaymentMethod> list = new ArrayList<>();
        list.add(new PaymentMethod("yandex_pay", "Яндекс Пэй", 0xffff5f40, 0xffff8f3d, "Я"));
        list.add(new PaymentMethod("tinkoff_pay", "T-Pay / Tinkoff Pay", 0xffffd11a, 0xffffef85, "T"));
        list.add(new PaymentMethod("sber_pay", "SberPay", 0xff22b463, 0xff70d86b, "S"));
        list.add(new PaymentMethod("mir_pay", "Mir Pay", 0xff2c7cf6, 0xff3cc8c8, "MIR"));
        list.add(new PaymentMethod("google_wallet", "Google Wallet", 0xff2f6df6, 0xff8bb3ff, "G"));
        list.add(new PaymentMethod("cash", "Наличка / карта", 0xff595f7a, 0xff8b93a8, "₽"));
        return list;
    }

    public static PaymentMethod byId(String id) {
        for (PaymentMethod method : all()) if (method.id.equals(id)) return method;
        return all().get(0);
    }

    public static Bitmap render(Context context, String id, int w, int h) {
        PaymentMethod method = byId(id);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        RectF frame = new RectF(0, 0, w, h);
        Path clip = new Path();
        float radius = Math.min(w, h) * 0.18f;
        clip.addRoundRect(frame, radius, radius, Path.Direction.CW);
        c.clipPath(clip);
        p.setShader(new LinearGradient(0, 0, w, h, method.start, method.end, Shader.TileMode.CLAMP));
        c.drawRect(frame, p);
        p.setShader(null);
        p.setColor(0x20ffffff);
        c.drawCircle(w * 0.82f, h * 0.18f, h * 0.5f, p);
        c.drawCircle(w * 0.14f, h * 0.88f, h * 0.45f, p);
        p.setColor(0xeeffffff);
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(h * 0.42f);
        c.drawText(method.mark, w / 2f, h * 0.50f, p);
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(h * 0.12f);
        c.drawText(method.name, w / 2f, h * 0.79f, p);
        return b;
    }
}
