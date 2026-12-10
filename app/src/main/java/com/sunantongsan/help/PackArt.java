package com.sunantongsan.help;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class PackArt {
    static final String[] NAMES={"อดีต","อนาคต","การ์ตูน","เป็ดเป็ด","วิว","ดอกไม้"};
    static final String[] TITLES={"รถเมล์วันวาน","นครลอยฟ้า","แมวส่งสุข","ผู้พัน Nova Duck","แสงแรกบนดอย","คอสมอสแย้มบาน"};
    static final int[] INK={0xff4b3326,0xff25264c,0xff2d375f,0xff263f38,0xff174b53,0xff682f45};
    static final int[] PAPER={0xffffe6b7,0xffd9f8ff,0xffffed9c,0xffffe3a1,0xffe1f1da,0xffffefe7};
    static final int[] ACCENT={0xffad633c,0xff7862bc,0xffd76062,0xffbd8634,0xff498987,0xffb85e72};
    static final int[] LIGHT={0xffddb785,0xffa9dbf3,0xffaee7de,0xffa7bf9e,0xffacd2bf,0xffffb6b8};
    static final int[] MARK={R.drawable.mark_bus,R.drawable.mark_orbit,R.drawable.mark_cat,R.drawable.mark_duck,R.drawable.mark_peak,R.drawable.mark_flower};
    private static final String[] ART={"art/portrait6.webp","art/portrait9.webp","themes/toon.webp","art/portrait13.webp","themes/vista.webp","themes/bloom.webp"};
    private static final android.util.LruCache<Integer,Bitmap> PREVIEWS=new android.util.LruCache<>(6);
    static final int[] GLYPHS={R.drawable.launch_phone,R.drawable.kit_chat,R.drawable.launch_camera,R.drawable.kit_browser,
        R.drawable.kit_photo,R.drawable.kit_music,R.drawable.kit_map,R.drawable.kit_game,R.drawable.kit_play,
        R.drawable.kit_book,R.drawable.launch_mail,R.drawable.kit_bag};
    static final String[] LABELS={"โทรศัพท์","แชต","กล้อง","เว็บ","รูปภาพ","เพลง","แผนที่","เกม","วิดีโอ","หนังสือ","จดหมาย","ร้านค้า"};
    static final Locale TH=new Locale("th","TH");
    final int k;
    final Context ctx;
    PackArt(Context ctx,int k){this.ctx=ctx;this.k=Math.max(0,Math.min(NAMES.length-1,k));}
    private Paint brush(int color){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);return p;}
    private void mark(Canvas c,int res,int color,float x,float y,float size){
        Drawable d=ctx.getDrawable(res).mutate();d.setTint(color);
        d.setBounds(Math.round(x),Math.round(y),Math.round(x+size),Math.round(y+size));d.draw(c);
    }
    private void round(Canvas c,float x,float y,float w,float h,float r,int color){
        c.drawRoundRect(x,y,x+w,y+h,r,r,brush(color));
    }
    private Bitmap picture(boolean full){
        if(!full){Bitmap cached=PREVIEWS.get(k);if(cached!=null)return cached;}
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=full?1:2;
        try(java.io.InputStream stream=ctx.getAssets().open(ART[k])){
            Bitmap bitmap=BitmapFactory.decodeStream(stream,null,opts);
            if(bitmap==null)throw new IllegalStateException(ART[k]);
            if(!full)PREVIEWS.put(k,bitmap);return bitmap;
        }catch(java.io.IOException ex){throw new IllegalStateException(ART[k],ex);}
    }
    private void crop(Canvas c,Bitmap image,int w,int h){
        float zoom=Math.max(w/(float)image.getWidth(),h/(float)image.getHeight());
        float rw=image.getWidth()*zoom,rh=image.getHeight()*zoom;
        float x=(w-rw)*.5f,y=(h-rh)*(k==3?.39f:.48f);
        c.drawBitmap(image,null,new RectF(x,y,x+rw,y+rh),new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG));
    }
    void wallpaper(Canvas c,int w,int h){crop(c,picture(false),w,h);}
    Bitmap wallBitmap(int w,int h){
        boolean full=w>600||h>900;Bitmap src=picture(full);
        try{
            Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);crop(new Canvas(out),src,w,h);return out;
        }finally{if(full)src.recycle();}
    }
    void icon(Canvas c,int g,float x,float y,float size){
        c.save();c.translate(x,y);c.scale(size/100f,size/100f);
        switch(k){
            case 0: // A printed paper ticket with a perforated edge.
                round(c,4,9,92,82,12,INK[k]);round(c,4,5,92,82,12,PAPER[k]);
                for(int i=0;i<7;i++)round(c,13+i*11,72,5,2,1,ACCENT[k]);
                mark(c,GLYPHS[g],INK[k],26,16,49);break;
            case 1: // An instrument face with a clipped upper corner.
                Path face=new Path();face.moveTo(10,5);face.lineTo(73,5);face.lineTo(94,25);
                face.lineTo(94,83);face.lineTo(84,94);face.lineTo(8,94);face.close();
                c.drawPath(face,brush(INK[k]));Paint rim=brush(LIGHT[k]);rim.setStyle(Paint.Style.STROKE);rim.setStrokeWidth(2);
                c.drawPath(face,rim);mark(c,GLYPHS[g],PAPER[k],24,24,50);
                c.drawLine(16,83,36,83,rim);c.drawCircle(82,78,3,brush(0xffa2f6ef));break;
            case 2: // Offset ink and an asymmetric comic speech bubble.
                Path bubble=new Path();bubble.moveTo(17,7);bubble.quadTo(4,7,4,23);bubble.lineTo(4,68);
                bubble.quadTo(4,82,21,82);bubble.lineTo(23,95);bubble.lineTo(42,82);bubble.lineTo(77,82);
                bubble.quadTo(95,82,95,65);bubble.lineTo(95,22);bubble.quadTo(95,8,79,8);bubble.close();
                c.drawPath(bubble,brush(INK[k]));c.save();c.scale(.90f,.89f,49,40);c.drawPath(bubble,brush(g%2==0?PAPER[k]:LIGHT[k]));c.restore();
                mark(c,GLYPHS[g],INK[k],25,18,47);c.drawCircle(78,59,3,brush(ACCENT[k]));break;
            case 4: // A trail marker with layered ridges below the main symbol.
                round(c,5,5,90,90,32,INK[k]);round(c,9,9,82,82,29,LIGHT[k]);
                Path ridge=new Path();ridge.moveTo(11,70);ridge.lineTo(30,53);ridge.lineTo(47,67);ridge.lineTo(65,51);
                ridge.lineTo(88,72);ridge.quadTo(76,91,50,91);ridge.quadTo(20,92,11,70);c.drawPath(ridge,brush(ACCENT[k]));
                mark(c,GLYPHS[g],INK[k],26,15,47);break;
            case 5: // Petals around an ivory medallion.
                for(int i=0;i<8;i++){double a=Math.PI*i/4;c.drawCircle(50+(float)Math.cos(a)*29,50+(float)Math.sin(a)*29,17,brush(i%2==0?LIGHT[k]:0xffee95a3));}
                c.drawCircle(50,50,31,brush(PAPER[k]));mark(c,GLYPHS[g],INK[k],27,27,46);break;
            default: // A stitched field badge, with a little duck on the hem.
                Path badge=new Path();badge.moveTo(8,10);badge.quadTo(50,0,92,10);badge.lineTo(89,65);
                badge.quadTo(88,79,50,96);badge.quadTo(12,79,11,65);badge.close();c.drawPath(badge,brush(INK[k]));
                Paint seam=brush(LIGHT[k]);seam.setStyle(Paint.Style.STROKE);seam.setStrokeWidth(1.5f);
                seam.setPathEffect(new DashPathEffect(new float[]{4,3},0));
                c.save();c.scale(.88f,.88f,50,46);c.drawPath(badge,seam);c.restore();
                mark(c,GLYPHS[g],PAPER[k],26,18,48);mark(c,MARK[k],0xffedbd6f,40,67,20);break;
        }
        c.restore();
    }
    Bitmap iconBitmap(int glyph){Bitmap b=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);icon(new Canvas(b),glyph,0,0,192);return b;}
    private void plate(Canvas c,int w,int h,boolean dark){
        int tint=dark?LIGHT[k]:ACCENT[k];
        round(c,0,0,w,h,Math.min(w,h)*.15f,dark?INK[k]:PAPER[k]);
        Paint p=brush(dark?LIGHT[k]:ACCENT[k]);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.2f);
        c.drawRoundRect(5,5,w-5,h-5,Math.min(w,h)*.13f,Math.min(w,h)*.13f,p);
        if(k==0){
            for(int x=18;x<w-17;x+=14)c.drawLine(x,h-14,x+6,h-14,brush(tint));
        }else if(k==1){
            c.drawLine(w*.72f,12,w-20,12,p);c.drawCircle(w-17,h-15,3,brush(tint));
        }else if(k==4){
            Path line=new Path();line.moveTo(w*.74f,h-12);line.lineTo(w*.82f,h-25);line.lineTo(w*.86f,h-16);line.lineTo(w*.90f,h-23);line.lineTo(w-14,h-13);c.drawPath(line,p);
        }else if(k==2||k==5){
            for(int x=18;x<w-17;x+=15)c.drawCircle(x,h-9,2,brush(tint));
        }else{
            p.setPathEffect(new DashPathEffect(new float[]{5,4},0));c.drawRoundRect(10,10,w-10,h-10,Math.min(w,h)*.1f,Math.min(w,h)*.1f,p);
        }
    }
    private void illustration(Canvas c,RectF bounds,float radius){
        c.save();Path clip=new Path();clip.addRoundRect(bounds,radius,radius,Path.Direction.CW);c.clipPath(clip);
        c.translate(bounds.left,bounds.top);wallpaper(c,Math.round(bounds.width()),Math.round(bounds.height()));c.restore();
    }
    Bitmap clockPlate(){
        Bitmap b=Bitmap.createBitmap(360,220,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);plate(c,360,220,true);
        illustration(c,new RectF(236,16,344,204),18);
        c.drawCircle(322,181,16,brush(PAPER[k]));mark(c,MARK[k],INK[k],312,171,20);
        return b;
    }
    void text(Canvas c,String value,float x,float y,float size,int color,boolean bold,boolean center){
        Paint p=brush(color);p.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));p.setTextSize(size);
        if(center)p.setTextAlign(Paint.Align.CENTER);c.drawText(value,x,y,p);
    }
    Bitmap month(LocalDate today){
        Bitmap b=Bitmap.createBitmap(320,240,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);plate(c,320,240,false);
        text(c,today.format(DateTimeFormatter.ofPattern("MMMM yyyy",TH)),18,40,25,INK[k],true,false);
        illustration(c,new RectF(250,10,303,53),10);
        String[] week={"อา","จ","อ","พ","พฤ","ศ","ส"};for(int i=0;i<7;i++)text(c,week[i],29+i*43,71,15,INK[k],true,true);
        int first=today.withDayOfMonth(1).getDayOfWeek().getValue()%7;
        for(int day=1;day<=today.lengthOfMonth();day++){int at=first+day-1;int x=29+(at%7)*43,y=97+(at/7)*25;
            boolean now=day==today.getDayOfMonth();if(now)c.drawCircle(x,y-6,12,brush(INK[k]));
            text(c,String.valueOf(day),x,y,17,now?PAPER[k]:INK[k],now,true);}
        return b;
    }
    private PackArt(){throw new AssertionError();}
}
