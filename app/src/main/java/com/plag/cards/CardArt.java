package com.plag.cards;

import android.content.Context;
import android.graphics.*;
import java.io.File;
import java.util.Locale;

/** Locally rendered card artwork; no network or third-party logos required. */
public final class CardArt {
    private static final int[][] PALETTES = {{0xff243650,0xff496a93},{0xff236552,0xff69a98a},{0xff68517e,0xffac8cb8},{0xffa35442,0xffe6a16c},{0xff394a91,0xff738ce5},{0xff66533d,0xffb29a71}};
    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private CardArt() {}
    public static Bitmap render(Context context, Card card, int w, int h, boolean compact) {
        Bitmap b = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b); c.scale(w/320f,h/188f);
        String name=card==null?"Добавить":card.name;
        int[] colors=PALETTES[card==null?0:Math.floorMod(name.toLowerCase(Locale.ROOT).hashCode(),PALETTES.length)];
        RectF frame=new RectF(0,0,320,188); Path clip=new Path(); clip.addRoundRect(frame,24,24,Path.Direction.CW); c.clipPath(clip);
        p.setShader(new LinearGradient(0,0,320,188,colors[0],colors[1],Shader.TileMode.CLAMP)); c.drawRect(frame,p); p.setShader(null);
        p.setColor(0x20ffffff); c.drawCircle(288,20,104,p); c.drawCircle(315,170,101,p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.5f); p.setColor(0x35ffffff); c.drawCircle(288,20,82,p); c.drawCircle(288,20,66,p); p.setStyle(Paint.Style.FILL);
        if(card!=null && !card.image.isEmpty()) {
            Bitmap photo=BitmapFactory.decodeFile(new File(context.getFilesDir(),card.image).getPath());
            if(photo!=null){float scale=Math.max(1f*320/photo.getWidth(),1f*188/photo.getHeight()); float pw=photo.getWidth()*scale,ph=photo.getHeight()*scale; c.drawBitmap(photo,null,new RectF((320-pw)/2,(188-ph)/2,(320+pw)/2,(188+ph)/2),p); photo.recycle(); p.setShader(new LinearGradient(0,40,0,188,0x10000000,0xd9000000,Shader.TileMode.CLAMP)); c.drawRect(frame,p); p.setShader(null);}
        } else {
            c.save(); c.translate(251,77); p.setColor(0xeaffffff); p.setStrokeWidth(4); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setStyle(Paint.Style.STROKE);
            if(card==null){c.drawLine(-20,0,20,0,p); c.drawLine(0,-20,0,20,p);}
            else {String n=name.toLowerCase(Locale.ROOT);
                if(n.matches(".*(аптек|pharm|etos|kruidvat).*")){c.drawRoundRect(new RectF(-22,-22,22,22),12,12,p);c.drawLine(-11,0,11,0,p);c.drawLine(0,-11,0,11,p);}
                else if(n.matches(".*(кофе|coffee|cafe|кафе|starbucks).*")){c.drawRoundRect(new RectF(-23,-13,15,18),6,6,p);c.drawArc(new RectF(7,-10,28,8),-85,170,false,p);c.drawLine(-26,24,20,24,p);c.drawLine(-10,-24,-10,-20,p);c.drawLine(3,-27,3,-20,p);}
                else if(n.matches(".*(lidl|aldi|jumbo|heijn|пятёр|пятер|магнит|spar|super|продукт|перекр|лента|ашан).*")){Path basket=new Path();basket.moveTo(-25,-8);basket.lineTo(-17,21);basket.lineTo(17,21);basket.lineTo(25,-8);basket.close();c.drawPath(basket,p);c.drawLine(-14,-8,0,-28,p);c.drawLine(0,-28,14,-8,p);c.drawLine(-8,0,-5,13,p);c.drawLine(8,0,5,13,p);}
                else {c.drawRoundRect(new RectF(-22,-15,22,25),7,7,p);c.drawArc(new RectF(-10,-28,10,-4),180,180,false,p);c.drawLine(-10,6,10,6,p);}
            }
            p.setStyle(Paint.Style.FILL); c.restore();
        }
        p.setColor(0xffFFFFFF); p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL)); p.setTextSize(compact?30:28);
        float max=280; String label=name; while(label.length()>1 && p.measureText(label)>max){label=label.substring(0,label.length()-1);} if(!label.equals(name)){while(label.length()>1 && p.measureText(label+"…")>max)label=label.substring(0,label.length()-1);label+="…";}
        c.drawText(label,18,compact?150:143,p);
        p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL)); p.setTextSize(13); p.setColor(0xdfffffff); c.drawText(card==null?"НОВАЯ КАРТА":"КАРТА ЛОЯЛЬНОСТИ",19,compact?173:169,p);
        if(card!=null){p.setColor(0xdfffffff); for(int i=0,x=19;i<13;i++){int bw=i%3==0?4:2;c.drawRect(x,20,x+bw,40,p);x+=bw+3;}}
        return b;
    }
}
