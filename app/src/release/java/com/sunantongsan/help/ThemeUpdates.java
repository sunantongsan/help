package com.sunantongsan.help;

import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;

// Play builds contain a frozen asset pack and no downloader.
final class ThemeUpdates {
    static void check(Context context,Runnable updated) {}
    static int revision(Context context){return 0;}
    static File image(Context context,int revision,String key){return null;}
    static InputStream openArt(Context context,String key){
        try{return context.getAssets().open("frozen-theme/"+key+".webp");}
        catch(IOException missing){return null;}
    }
    static String config(Context context){
        try(InputStream in=context.getAssets().open("frozen-theme/manifest.json");
            BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
            StringBuilder out=new StringBuilder();String line;
            while((line=r.readLine())!=null)out.append(line);
            return out.toString();
        }catch(IOException missing){return "{}";}
    }
}
