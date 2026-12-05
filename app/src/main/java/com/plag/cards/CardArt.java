package com.plag.cards;

import android.content.Context;
import android.graphics.*;

import java.io.File;
import java.util.Locale;

/** Locally rendered card artwork; no network required. */
public final class CardArt {
    private static final int[][] PALETTES = {
            {0xff243650,0xff496a93},
            {0xff236552,0xff69a98a},
            {0xff68517e,0xffac8cb8},
            {0xffa35442,0xffe6a16c},
            {0xff394a91,0xff738ce5},
            {0xff66533d,0xffb29a71}
    };
    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private CardArt() {}

    public static String[] presetLabels() {
        return new String[]{"Авто", "Красная", "Зелёная", "Синяя", "Фиолетовая"};
    }

    public static String[] presetValues() {
        return new String[]{"auto", "red_market", "green_fresh", "blue_modern", "violet_soft"};
    }

    public static Bitmap render(Context context, Card card, int w, int h, boolean compact) {
        Bitmap b = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(w/320f,h/188f);
        String name=card==null?"Добавить":card.name;
        int[] colors = colorsFor(card, name);
        RectF frame=new RectF(0,0,320,188);
        Path clip=new Path();
        clip.addRoundRect(frame,24,24,Path.Direction.CW);
        c.clipPath(clip);
        p.setShader(new LinearGradient(0,0,320,188,colors[0],colors[1],Shader.TileMode.CLAMP));
        c.drawRect(frame,p);
        p.setShader(null);

        if(card!=null && !card.image.isEmpty()) {
            Bitmap photo = BitmapFactory.decodeFile(new File(context.getFilesDir(),card.image).getPath());
            if(photo!=null){
                float scale=Math.max(320f/photo.getWidth(),188f/photo.getHeight());
                float pw=photo.getWidth()*scale,ph=photo.getHeight()*scale;
                c.drawBitmap(photo,null,new RectF((320-pw)/2,(188-ph)/2,(320+pw)/2,(188+ph)/2),p);
                photo.recycle();
                p.setShader(new LinearGradient(0,50,0,188,0x10000000,0xd0000000,Shader.TileMode.CLAMP));
                c.drawRect(frame,p); p.setShader(null);
            }
        } else {
            drawPattern(c, card, name);
        }

        drawTitle(c, card, name, compact);
        return b;
    }

    private static int[] colorsFor(Card card, String name){
        String preset = card == null ? "auto" : card.preset;
        if ("red_market".equals(preset)) return new int[]{0xffd22d46,0xffef4b5f};
        if ("green_fresh".equals(preset)) return new int[]{0xff2f8c3c,0xff45b457};
        if ("blue_modern".equals(preset)) return new int[]{0xff234f99,0xff4b8cf4};
        if ("violet_soft".equals(preset)) return new int[]{0xff7350a6,0xffb085d2};
        return PALETTES[Math.floorMod(name.toLowerCase(Locale.ROOT).hashCode(),PALETTES.length)];
    }

    private static void drawPattern(Canvas c, Card card, String name) {
        String preset = card == null ? "auto" : card.preset;
        p.setColor(0x18ffffff);
        if ("green_fresh".equals(preset)) {
            for (int i = -1; i < 10; i++) {
                Path chevron = new Path();
                float x = i * 42f;
                chevron.moveTo(x, 188);
                chevron.lineTo(x + 18, 126);
                chevron.lineTo(x + 36, 188);
                c.drawPath(chevron, p);
            }
            drawProduce(c);
            drawGreenBadge(c);
            return;
        }
        if ("red_market".equals(preset)) {
            drawRedIconPattern(c);
            drawRedBadge(c);
            return;
        }
        p.setColor(0x20ffffff);
        c.drawCircle(288,20,104,p);
        c.drawCircle(315,170,101,p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.5f); p.setColor(0x35ffffff);
        c.drawCircle(288,20,82,p); c.drawCircle(288,20,66,p); p.setStyle(Paint.Style.FILL);
        c.save(); c.translate(251,77); p.setColor(0xeaffffff); p.setStrokeWidth(4); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setStyle(Paint.Style.STROKE);
        if(card==null){c.drawLine(-20,0,20,0,p); c.drawLine(0,-20,0,20,p);} else {
            String n=name.toLowerCase(Locale.ROOT);
            if(n.matches(".*(аптек|pharm|etos|kruidvat).*")){c.drawRoundRect(new RectF(-22,-22,22,22),12,12,p);c.drawLine(-11,0,11,0,p);c.drawLine(0,-11,0,11,p);} 
            else if(n.matches(".*(кофе|coffee|cafe|кафе|starbucks).*")){c.drawRoundRect(new RectF(-23,-13,15,18),6,6,p);c.drawArc(new RectF(7,-10,28,8),-85,170,false,p);c.drawLine(-26,24,20,24,p);c.drawLine(-10,-24,-10,-20,p);c.drawLine(3,-27,3,-20,p);} 
            else if(n.matches(".*(lidl|aldi|jumbo|heijn|пятёр|пятер|магнит|spar|super|продукт|перекр|лента|ашан).*")){Path basket=new Path();basket.moveTo(-25,-8);basket.lineTo(-17,21);basket.lineTo(17,21);basket.lineTo(25,-8);basket.close();c.drawPath(basket,p);c.drawLine(-14,-8,0,-28,p);c.drawLine(0,-28,14,-8,p);c.drawLine(-8,0,-5,13,p);c.drawLine(8,0,5,13,p);} 
            else {c.drawRoundRect(new RectF(-22,-15,22,25),7,7,p);c.drawArc(new RectF(-10,-28,10,-4),180,180,false,p);c.drawLine(-10,6,10,6,p);} }
        p.setStyle(Paint.Style.FILL); c.restore();
    }

    private static void drawRedIconPattern(Canvas c) {
        p.setColor(0x25000000);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3f);
        drawBottle(c, 22, 140, 0.85f);
        drawBottle(c, 258, 42, 0.7f);
        drawCart(c, 200, 115, 0.8f);
        drawBottle(c, 94, 38, 0.6f);
        drawBarcode(c, 54, 92);
        drawCheese(c, 246, 146);
        drawGrapes(c, 150, 92);
        p.setStyle(Paint.Style.FILL);
    }

    private static void drawBottle(Canvas c,float x,float y,float s){
        Path path=new Path();
        path.moveTo(x, y);
        path.lineTo(x+7*s, y-8*s);
        path.lineTo(x+10*s, y-22*s);
        path.lineTo(x+24*s, y-22*s);
        path.lineTo(x+27*s, y-8*s);
        path.lineTo(x+34*s, y);
        path.lineTo(x+28*s, y+28*s);
        path.lineTo(x+6*s, y+28*s);
        path.close();
        c.drawPath(path,p);
    }
    private static void drawCart(Canvas c,float x,float y,float s){
        c.drawLine(x,y,x+28*s,y,p); c.drawLine(x+4*s,y,x+11*s,y+20*s,p); c.drawLine(x+28*s,y,x+22*s,y+20*s,p); c.drawLine(x+11*s,y+20*s,x+22*s,y+20*s,p); c.drawCircle(x+10*s,y+24*s,2.2f*s,p); c.drawCircle(x+21*s,y+24*s,2.2f*s,p);
    }
    private static void drawBarcode(Canvas c,float x,float y){ for(int i=0;i<8;i++){float h=(i%3==0?18:12); c.drawLine(x+i*5,y-h,x+i*5,y,p);} }
    private static void drawCheese(Canvas c,float x,float y){ Path t=new Path(); t.moveTo(x,y); t.lineTo(x+34,y); t.lineTo(x+22,y+20); t.close(); c.drawPath(t,p); c.drawCircle(x+12,y+6,2,p); c.drawCircle(x+21,y+9,2.4f,p); }
    private static void drawGrapes(Canvas c,float x,float y){ for(int r=0;r<3;r++) for(int col=0; col<3-r; col++) c.drawCircle(x+col*9-r*3, y+r*9, 3.2f, p); }

    private static void drawRedBadge(Canvas c) {
        p.setColor(0xeeffffff);
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        p.setTextSize(26);
        c.drawText("СЕМЬЯ МАГАЗИНОВ", 18, 62, p);
        p.setTextSize(18);
        c.drawText("КАРТА ЛОЯЛЬНОСТИ", 18, 82, p);
        p.setTextSize(116);
        c.drawText("M", 196, 134, p);
        p.setTextSize(14);
        c.drawText("RED MARKET", 18, 26, p);
    }

    private static void drawGreenBadge(Canvas c) {
        p.setColor(0xeeffffff);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(36, 34, 18, p);
        p.setColor(0xffdb3a33);
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        p.setTextSize(28);
        c.drawText("5", 28, 42, p);
        p.setColor(0xeeffffff);
        p.setTextSize(18);
        c.drawText("Ждём в гости", 18, 88, p);
        c.drawText("каждый день!", 18, 111, p);
    }

    private static void drawProduce(Canvas c) {
        p.setColor(0xfff2f0ea);
        Path bag = new Path();
        bag.moveTo(222, 66); bag.lineTo(300, 66); bag.lineTo(287, 182); bag.lineTo(228, 182); bag.close();
        c.drawPath(bag, p);
        p.setColor(0xffd8d2c7);
        c.drawLine(246,66,246,182,p); c.drawLine(267,66,267,182,p);
        p.setColor(0xff84bf45); c.drawOval(new RectF(246,38,278,62),p);
        p.setColor(0xffefb64a); c.drawCircle(232,72,14,p);
        p.setColor(0xffd43d3d); c.drawCircle(265,89,12,p);
        p.setColor(0xff74a941); c.drawOval(new RectF(214,45,230,80),p);
        c.drawOval(new RectF(205,46,218,83),p);
        p.setColor(0xffd4ba64); c.drawOval(new RectF(286,42,305,74),p);
        p.setColor(0xff4e7f3c); c.drawLine(296,44,305,28,p); c.drawLine(296,44,289,28,p);
    }

    private static void drawTitle(Canvas c, Card card, String name, boolean compact) {
        p.setColor(0xffFFFFFF);
        p.setTypeface(Typeface.create("sans-serif-black",Typeface.NORMAL));
        p.setTextSize(compact?28:28);
        float max=282;
        String label=name;
        while(label.length()>1 && p.measureText(label)>max) label=label.substring(0,label.length()-1);
        if(!label.equals(name)){ while(label.length()>1 && p.measureText(label+"…")>max) label=label.substring(0,label.length()-1); label+="…"; }
        c.drawText(label,18,145,p);
        p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        p.setTextSize(13); p.setColor(0xdfffffff);
        c.drawText(card==null?"НОВАЯ КАРТА":"КАРТА ЛОЯЛЬНОСТИ",19,168,p);
        if(card!=null){p.setColor(0xdfffffff); for(int i=0,x=19;i<13;i++){int bw=i%3==0?4:2;c.drawRect(x,20,x+bw,40,p);x+=bw+3;}}
    }
}
