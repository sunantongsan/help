package com.sunantongsan.help;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.util.Log;
import org.json.*;
import javax.net.ssl.HttpsURLConnection;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** The testing channel accepts declarative theme data and verified WebP artwork. */
final class ThemeUpdates {
    private static final String ROOT="https://raw.githubusercontent.com/sunantongsan/help/main/patches/v1/";
    private static final String TAG="BaanThemePatch";
    private static final int MAX_IMAGE=3*1024*1024;
    private static final AtomicBoolean busy=new AtomicBoolean();
    private static long checkedAt;
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("theme-content-v1",0);}
    static String config(Context c){return prefs(c).getString("manifest","{}");}
    static int revision(Context c){return prefs(c).getInt("revision",0);}
    private static File folder(Context c){return new File(c.getFilesDir(),"theme-content-v1");}
    private static boolean validKey(String s){return s.matches("home[0-5]|pets[0-5]|scenes[0-8]|portrait([6-9]|1[0-4])");}

    static File image(Context c,int version,String key){
        if(version<=0||!validKey(key))return null;
        SharedPreferences p=prefs(c);
        String hash=p.getString("v"+version+"/"+key,null);
        return hash!=null?new File(folder(c),hash+".webp"):null;
    }

    static InputStream openArt(Context context,String key)throws IOException{
        File f=image(context,revision(context),key);
        return f!=null&&f.isFile()?new FileInputStream(f):null;
    }

    static void check(Context context,Runnable updated){
        Context c=context.getApplicationContext();
        if(!busy.compareAndSet(false,true))return;
        new Thread(()->{
            try{
                long now=android.os.SystemClock.elapsedRealtime();
                if(checkedAt!=0&&now-checkedAt<15000)return;
                checkedAt=now;
                byte[] data=download("manifest.json",48*1024);
                JSONObject m=new JSONObject(new String(data,StandardCharsets.UTF_8));
                if(m.getInt("schema")!=1||m.getInt("revision")<=revision(c))return;
                install(c,m);
                Log.i(TAG,"Applied content revision "+revision(c));
                updated.run();
            }catch(Exception e){Log.w(TAG,"Using cached or bundled themes",e);}
            finally{busy.set(false);}
        },"theme-update").start();
    }

    private static void install(Context c,JSONObject m)throws Exception{
        JSONObject images=new JSONObject(m.getJSONObject("images").toString());
        JSONObject home=m.optJSONObject("homeArt");
        if(home!=null){
            if(home.length()!=6)throw new IOException("Expected six home themes");
            for(int k=0;k<6;k++)images.put("home"+k,home.getJSONObject("home"+k));
        }
        if(images.length()>30)throw new IOException("Too many images");
        JSONArray groups=m.getJSONArray("collections");
        if(groups.length()!=4)throw new IOException("Expected four collections");
        text(m,"heading");
        Set<Integer> positions=new HashSet<>();
        for(int i=0;i<4;i++){
            JSONObject g=groups.getJSONObject(i);
            text(g,"title");text(g,"subtitle");
            int cover=g.getInt("cover"),category=cover<9?0:cover<11?1:cover<13?2:3;
            if(cover<0||cover>14||category!=i||!g.getString("color").matches("#[0-9a-fA-F]{6}")||
                    !g.getString("ink").matches("#[0-9a-fA-F]{6}"))throw new IOException("Invalid theme");
            int pos=g.getInt("position");
            if(pos<0||pos>3||!positions.add(pos))throw new IOException("Invalid order");
        }
        File dir=folder(c);
        if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Patch directory");
        int next=m.getInt("revision"),previous=revision(c);
        SharedPreferences p=prefs(c);
        SharedPreferences.Editor change=p.edit();
        for(Map.Entry<String,?> entry:p.getAll().entrySet()){
            if(!entry.getKey().startsWith("v"))continue;
            if(!entry.getKey().startsWith("v"+previous+"/"))change.remove(entry.getKey());
        }
        long total=0;
        try{
            for(Iterator<String> it=images.keys();it.hasNext();){
                String key=it.next();JSONObject info=images.getJSONObject(key);
                String hash=info.getString("sha256");int size=info.getInt("bytes");
                total+=size;
                if(!validKey(key)||!hash.matches("[0-9a-f]{64}")||size<12||size>MAX_IMAGE||total>24L*1024*1024)
                    throw new IOException("Invalid artwork");
                // Identical installed assets need no network transfer.
                if(key.startsWith("home") && HomeAtlas.isBundled(c,key,hash))continue;
                File target=new File(dir,hash+".webp");
                if(!target.isFile()||target.length()!=size){
                    byte[] bytes=download("art/"+hash+".webp",size);
                    if(bytes.length!=size||!digest(bytes).equals(hash))throw new IOException("Artwork checksum");
                    BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
                    BitmapFactory.decodeByteArray(bytes,0,bytes.length,bounds);
                    if(!"image/webp".equals(bounds.outMimeType)||bounds.outWidth<1||bounds.outHeight<1||
                        (long)bounds.outWidth*bounds.outHeight>8000000)throw new IOException("Unsupported artwork");
                    if(key.startsWith("home") && (bounds.outWidth!=512||bounds.outHeight!=1536))throw new IOException("Unexpected home atlas size");
                    File staged=new File(dir,"incoming.tmp");
                    try(FileOutputStream out=new FileOutputStream(staged)){out.write(bytes);out.getFD().sync();}
                    Files.move(staged.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
                }
                change.putString("v"+next+"/"+key,hash);
            }
            if(!change.putString("manifest",m.toString()).putInt("revision",next).commit())throw new IOException("Cannot activate patch");
        }finally{
            // Keep only files referenced by a committed manifest (including the preceding revision).
            Set<String> committed=new HashSet<>();
            for(Map.Entry<String,?> e:p.getAll().entrySet())if(e.getKey().startsWith("v"))committed.add(e.getValue()+".webp");
            File[] files=dir.listFiles();if(files!=null)for(File f:files)if(!committed.contains(f.getName()))f.delete();
        }
    }

    private static void text(JSONObject o,String k)throws Exception{
        Object value=o.get(k);
        if(!(value instanceof String)||((String)value).trim().isEmpty()||((String)value).length()>100)throw new IOException("Invalid label");
    }
    private static String digest(byte[] b)throws Exception{
        StringBuilder hex=new StringBuilder();
        for(byte v:MessageDigest.getInstance("SHA-256").digest(b))hex.append(String.format(Locale.ROOT,"%02x",v&255));
        return hex.toString();
    }
    private static byte[] download(String path,int limit)throws IOException{
        HttpsURLConnection conn=(HttpsURLConnection)new URL(ROOT+path).openConnection();
        conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(6500);conn.setReadTimeout(12000);
        conn.setUseCaches(false);
        try{
            if(conn.getResponseCode()!=200||conn.getContentLengthLong()>limit)throw new IOException("Content unavailable");
            try(InputStream in=conn.getInputStream();ByteArrayOutputStream data=new ByteArrayOutputStream()){
                byte[] buf=new byte[8192];int count;
                while((count=in.read(buf))!=-1){
                    if(data.size()+count>limit)throw new IOException("Content too large");
                    data.write(buf,0,count);
                }
                return data.toByteArray();
            }
        }finally{conn.disconnect();}
    }
}
