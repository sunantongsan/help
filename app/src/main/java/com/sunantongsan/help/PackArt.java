package com.sunantongsan.help;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class PackArt {
    static final String[] NAMES={"ชานชา","วงโคจร","สวนเบอร์รี","เป็ดเดินแถว"};
    static final int[] INK={0xff49382e,0xff263b64,0xff683753,0xff294d45};
    static final int[] PAPER={0xfff7e9c9,0xffdfe9ff,0xffffe6ed,0xfff6e6b7};
    static final int[] ACCENT={0xffb96543,0xff727fc6,0xffb35379,0xffc99536};
    static final int[] LIGHT={0xffd4b587,0xffa4b5e5,0xffe9adc3,0xff9fc3a6};
    static final int[] MARK={R.drawable.mark_bus,R.drawable.mark_orbit,R.drawable.mark_berry,R.drawable.mark_duck};
    static final int[] GLYPHS={R.drawable.launch_phone,R.drawable.kit_chat,R.drawable.launch_camera,R.drawable.kit_browser,
        R.drawable.kit_photo,R.drawable.kit_music,R.drawable.kit_map,R.drawable.kit_game,R.drawable.kit_play,
        R.drawable.kit_book,R.drawable.launch_mail,R.drawable.kit_bag};
    static final String[] LABELS={"โทรศัพท์","แชต","กล้อง","เว็บ","รูปภาพ","เพลง","แผนที่","เกม","วิดีโอ","หนังสือ","จดหมาย","ร้านค้า"};
    static final Locale TH=new Locale("th","TH");
    final int k;
    final Context ctx;
    PackArt(Context ctx,int k){this.ctx=ctx;this.k=Math.max(0,Math.min(3,k));}
    private Paint brush(int color){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);return p;}
    private void mark(Canvas c,int res,int color,float x,float y,float size){
        Drawable d=ctx.getDrawable(res).mutate();d.setTint(color);
        d.setBounds(Math.round(x),Math.round(y),Math.round(x+size),Math.round(y+size));d.draw(c);
    }
    private void round(Canvas c,float x,float y,float w,float h,float r,int color){
        c.drawRoundRect(x,y,x+w,y+h,r,r,brush(color));
    }
    private void wave(Canvas c,float height,float lift,int color){
        Path p=new Path();p.moveTo(-20, height);p.cubicTo(45,height-lift,110,height+lift,173,height);
        p.cubicTo(220,height-lift,260,height-lift,280,height);p.lineTo(280,520);p.lineTo(-20,520);p.close();c.drawPath(p,brush(color));
    }
    void wallpaper(Canvas c,int w,int h){
        c.save();c.scale(w/256f,h/512f);c.drawColor(PAPER[k]);
        Paint pen=brush(LIGHT[k]);pen.setStrokeWidth(1f);
        switch(k){
            case 0:
                c.drawCircle(183,146,45,brush(ACCENT[k]));
                for(int i=0;i<6;i++)c.drawLine(120,122+i*11,243,122+i*11,brush(PAPER[k]));
                wave(c,262,86,0xffc5b78d);wave(c,325,91,0xff899c7d);wave(c,417,67,0xff596f60);
                for(int j=0;j<6;j++){Path line=new Path();line.moveTo(-12,453+j*13);line.quadTo(97,391+j*7,266,458+j*9);
                    Paint p=brush(0xffa7b397);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.1f);c.drawPath(line,p);}
                break;
            case 1:
                c.drawColor(0xff253450);Paint ring=brush(0xff899dc9);ring.setStyle(Paint.Style.STROKE);ring.setStrokeWidth(.75f);
                for(int n=0;n<62;n++){int x=(73*n+19)%257,y=(n*n*13+29*n+21)%509;c.drawCircle(x,y,n%7==0?1.6f:.7f,brush(PAPER[k]));}
                c.save();c.rotate(-32,159,281);
                for(int n=0;n<4;n++)c.drawOval(-44-n*17,215-n*12,335+n*22,328+n*13,ring);
                c.drawCircle(161,269,50,brush(LIGHT[k]));c.drawArc(105,214,213,318,68,69,false,brush(ACCENT[k]));
                c.drawOval(42,248,277,293,ring);c.restore();break;
            case 2:
                for(int j=0;j<9;j++)for(int i=-1;i<6;i++){
                    float x=i*61+(j%2)*28,y=j*66+10;
                    c.drawCircle(x+16,y+17,7,brush(0xfff9cad9));c.drawCircle(x+23,y+22,7,brush(0xfff9cad9));
                    c.drawCircle(x+17,y+28,7,brush(0xfff9cad9));c.drawCircle(x+11,y+22,7,brush(0xfff9cad9));c.drawCircle(x+17,y+22,3,brush(0xfff6dbab));
                    if((i+j)%3==0)mark(c,MARK[k],ACCENT[k],x+32,y+38,15);
                }
                wave(c,438,45,0xffeeb5c6);wave(c,475,34,0xffd690aa);break;
            default:
                c.drawColor(0xffdeead6);for(int j=0;j<12;j++)for(int i=-1;i<6;i++){
                    float x=i*60+(j%2)*30,y=j*50;
                    if((j+i)%3==0)mark(c,MARK[k],0xff8ea995,x,y,23);
                    else {c.drawCircle(x+8,y+10,1.4f,pen);c.drawCircle(x+12,y+13,1.1f,pen);}
                }
                wave(c,360,65,0xffafc7a6);wave(c,413,57,0xff78a18b);wave(c,470,51,0xff507968);break;
        }
        c.restore();
    }
    Bitmap wallBitmap(int w,int h){Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);wallpaper(new Canvas(out),w,h);return out;}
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
            case 2: // A scalloped confectioner's seal.
                for(int i=0;i<10;i++){
                    double angle=Math.PI*i/5;
                    c.drawCircle(50+(float)Math.cos(angle)*29,49+(float)Math.sin(angle)*29,17,brush(LIGHT[k]));
                }
                c.drawCircle(50,49,33,brush(PAPER[k]));mark(c,GLYPHS[g],INK[k],26,25,48);break;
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
        }else if(k==2){
            for(int x=18;x<w-17;x+=15)c.drawCircle(x,h-9,2,brush(tint));
        }else{
            p.setPathEffect(new DashPathEffect(new float[]{5,4},0));c.drawRoundRect(10,10,w-10,h-10,Math.min(w,h)*.1f,Math.min(w,h)*.1f,p);
        }
    }
    Bitmap clockPlate(){Bitmap b=Bitmap.createBitmap(360,220,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);plate(c,360,220,true);
        mark(c,MARK[k],LIGHT[k],274,23,59);return b;}
    void text(Canvas c,String value,float x,float y,float size,int color,boolean bold,boolean center){
        Paint p=brush(color);p.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));p.setTextSize(size);
        if(center)p.setTextAlign(Paint.Align.CENTER);c.drawText(value,x,y,p);
    }
    Bitmap month(LocalDate today){
        Bitmap b=Bitmap.createBitmap(320,240,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);plate(c,320,240,false);
        text(c,today.format(DateTimeFormatter.ofPattern("MMMM yyyy",TH)),18,40,25,INK[k],true,false);
        mark(c,MARK[k],ACCENT[k],263,13,34);
        String[] week={"อา","จ","อ","พ","พฤ","ศ","ส"};for(int i=0;i<7;i++)text(c,week[i],29+i*43,71,15,INK[k],true,true);
        int first=today.withDayOfMonth(1).getDayOfWeek().getValue()%7;
        for(int day=1;day<=today.lengthOfMonth();day++){int at=first+day-1;int x=29+(at%7)*43,y=97+(at/7)*25;
            boolean now=day==today.getDayOfMonth();if(now)c.drawCircle(x,y-6,12,brush(INK[k]));
            text(c,String.valueOf(day),x,y,17,now?PAPER[k]:INK[k],now,true);}
        return b;
    }
    private PackArt(){throw new AssertionError();}
}
