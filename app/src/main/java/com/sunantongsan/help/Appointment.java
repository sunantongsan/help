package com.sunantongsan.help;

import android.app.*;
import android.content.*;
import android.net.Uri;

public class Appointment extends BroadcastReceiver {
    static final String CHANNEL="home_appointments";
    static PendingIntent event(Context c,String id,String text) {
        Intent i=new Intent(c,Appointment.class).setData(Uri.parse("house://appointment/"+id)).putExtra("subject",text);
        return PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    static void channel(Context c){
        c.getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"น้องเตือนนัด",NotificationManager.IMPORTANCE_HIGH));
    }
    @Override public void onReceive(Context c,Intent i){
        channel(c);String text=i.getStringExtra("subject");if(text==null)return;
        PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,Home.class),PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("น้องเตือนนัด").setContentText(text).setContentIntent(open).setAutoCancel(true).build();
        c.getSystemService(NotificationManager.class).notify(i.getDataString(),1,n);
    }
}
