package com.sunantongsan.help;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.*;
import android.graphics.drawable.Icon;

final class ThemeShortcut {
    private static final String[] ACTIONS={"dial","appointments","family"};
    private static final String[] NAMES={"โทรศัพท์","นัดหมาย","คนในบ้าน"};
    private static final int[] PAPER={0xfff6e7c9,0xff172d4b,0xfffff0e8,0xfff8da85};
    private static final int[] INK={0xff654027,0xff91efff,0xff9d445e,0xff3c4637};
    private static final int[] RADIUS={20,10,60,22};

    static boolean pin(Context context,int action,int family){
        if(action<0||action>=ACTIONS.length||family<0||family>=PAPER.length)return false;
        ShortcutManager manager=context.getSystemService(ShortcutManager.class);
        if(manager==null||!manager.isRequestPinShortcutSupported())return false;
        Intent intent=new Intent(context,Home.class).setAction(Intent.ACTION_VIEW)
            .putExtra("themeAction",ACTIONS[action]).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        ShortcutInfo item=new ShortcutInfo.Builder(context,"theme."+family+"."+ACTIONS[action])
            .setIntent(intent).setShortLabel(NAMES[action]).setIcon(draw(action,family)).build();
        return manager.requestPinShortcut(item,null);
    }
    private static Icon draw(int action,int family){
        Bitmap bitmap=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(PAPER[family]);c.drawRoundRect(4,4,124,124,RADIUS[family],RADIUS[family],p);
        p.setColor(INK[family]);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(6);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        if(action==0){
            Path phone=new Path();phone.moveTo(41,34);phone.lineTo(54,48);phone.lineTo(48,58);
            phone.quadTo(54,71,71,80);phone.lineTo(81,72);phone.lineTo(95,85);phone.lineTo(87,94);
            phone.cubicTo(65,98,28,60,34,42);phone.close();c.drawPath(phone,p);
        }else if(action==1){
            c.drawCircle(64,64,29,p);c.drawLine(64,45,64,65,p);c.drawLine(64,65,78,73,p);
        }else{
            c.drawCircle(64,47,13,p);c.drawArc(37,70,91,110,180,180,false,p);
        }
        return Icon.createWithBitmap(bitmap);
    }
    private ThemeShortcut(){}
}
