package com.sunantongsan.help;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;


final class VillageAssets {
    private VillageAssets() {}
    static byte[] mesh(Context c,String key) throws IOException {
        if(!key.matches("world([6-9]|11|13)|pet[0-5]"))throw new IOException("Unknown mesh");
        // Android packaging expands .gz source assets and drops that suffix.
        try(InputStream in=c.getAssets().open("world/"+key+".bin")){return read(in);}
    }
    static String shader(Context c,String ext) throws IOException {
        if(!ext.equals("vert")&&!ext.equals("frag"))throw new IOException("Unknown shader");
        try(InputStream in=c.getAssets().open("world/scene."+ext)){return new String(read(in),StandardCharsets.UTF_8);}
    }
    private static byte[] read(InputStream in) throws IOException {
        ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
        while((n=in.read(buf))!=-1)out.write(buf,0,n);
        return out.toByteArray();
    }
}
