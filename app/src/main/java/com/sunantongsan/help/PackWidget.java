package com.sunantongsan.help;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.provider.CalendarContract;
import android.provider.AlarmClock;
import android.widget.RemoteViews;
import java.time.LocalDate;

public class PackWidget extends AppWidgetProvider {
    public static class Clock0 extends PackWidget{} public static class Calendar0 extends PackWidget{}
    public static class Clock1 extends PackWidget{} public static class Calendar1 extends PackWidget{}
    public static class Clock2 extends PackWidget{} public static class Calendar2 extends PackWidget{}
    public static class Clock3 extends PackWidget{} public static class Calendar3 extends PackWidget{}
    public static class Clock4 extends PackWidget{} public static class Calendar4 extends PackWidget{}
    public static class Clock5 extends PackWidget{} public static class Calendar5 extends PackWidget{}
    static final Class<?>[][] PROVIDERS={{Clock0.class,Calendar0.class},{Clock1.class,Calendar1.class},
        {Clock2.class,Calendar2.class},{Clock3.class,Calendar3.class},{Clock4.class,Calendar4.class},{Clock5.class,Calendar5.class}};
    @Override public void onUpdate(Context ctx,AppWidgetManager manager,int[] ids){
        for(int k=0;k<PROVIDERS.length;k++)for(int kind=0;kind<2;kind++)if(PROVIDERS[k][kind]==getClass()){
            PackArt art=new PackArt(ctx,k);boolean calendar=kind==1;
            boolean split=!calendar && (k==1 || k==2);
            int layout=calendar?R.layout.kit_calendar:split?R.layout.kit_clock_split:R.layout.kit_clock;
            RemoteViews v=new RemoteViews(ctx.getPackageName(),layout);
            LocalDate date=LocalDate.now();
            if(calendar){v.setImageViewBitmap(R.id.kitCalendar,art.month(date));v.setContentDescription(R.id.kitCalendar,"ปฏิทิน "+date);}
            else{v.setImageViewBitmap(R.id.kitPlate,art.clockPlate());
                if(split){
                    v.setTextColor(R.id.kitHours,art.clockInk());v.setTextColor(R.id.kitMinutes,art.clockInk());
                }else v.setTextColor(R.id.kitTime,art.clockInk());}
            Intent open=calendar?new Intent(Intent.ACTION_VIEW,ContentUris.withAppendedId(CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build(),System.currentTimeMillis())):new Intent(AlarmClock.ACTION_SHOW_ALARMS);
            if(open.resolveActivity(ctx.getPackageManager())==null)open=new Intent(ctx,PackStudio.class).putExtra("pack",k);
            v.setOnClickPendingIntent(calendar?R.id.kitCalendar:R.id.kitRoot,PendingIntent.getActivity(ctx,120+k*2+kind,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
            manager.updateAppWidget(ids,v);return;
        }
    }
}
