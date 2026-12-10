package com.sunantongsan.help;

import android.content.Context;
import android.opengl.*;
import android.os.*;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import static android.opengl.EGL14.*;
import static android.opengl.GLES20.*;

/** GLES wallpaper; its mesh buffers and animation shaders also drive the theme picker. */
public final class VillageWallpaper extends WallpaperService {
    @Override public Engine onCreateEngine(){return new VillageEngine();}

    private final class VillageEngine extends Engine {
        private final Handler handler=new Handler(Looper.getMainLooper());
        private final Runnable frame=this::draw;
        private EGLDisplay display=EGL_NO_DISPLAY;
        private EGLContext context=EGL_NO_CONTEXT;
        private EGLSurface surface=EGL_NO_SURFACE;
        private boolean visible,reported;
        private int program,vertices,lastScene=-1,lastPet=-1;
        private int pos,pivot,color,time,aspect,yaw,zoom;
        private ByteBuffer data;
        private long start=SystemClock.elapsedRealtime();
        private float angle=-.55f,touchX;
        @Override public void onCreate(SurfaceHolder holder){super.onCreate(holder);setTouchEventsEnabled(true);}
        @Override public void onVisibilityChanged(boolean shown){visible=shown;handler.removeCallbacks(frame);if(shown)draw();}
        @Override public void onSurfaceChanged(SurfaceHolder h,int fmt,int w,int height){super.onSurfaceChanged(h,fmt,w,height);if(visible)draw();}
        @Override public void onSurfaceDestroyed(SurfaceHolder h){visible=false;release();super.onSurfaceDestroyed(h);}
        @Override public void onDestroy(){visible=false;release();super.onDestroy();}
        @Override public void onTouchEvent(MotionEvent e){
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN)touchX=e.getX();
            if(e.getActionMasked()==MotionEvent.ACTION_MOVE){angle+=(touchX-e.getX())*.005f;touchX=e.getX();}
        }
        private int compile(int type,String ext) throws IOException{
            int shader=glCreateShader(type);
            glShaderSource(shader,VillageAssets.shader(VillageWallpaper.this,ext));glCompileShader(shader);
            int[] ok=new int[1];glGetShaderiv(shader,GL_COMPILE_STATUS,ok,0);
            if(ok[0]==0)throw new IOException(glGetShaderInfoLog(shader));return shader;
        }
        private void init() throws IOException{
            display=eglGetDisplay(EGL_DEFAULT_DISPLAY);int[] count=new int[1];int[] version=new int[2];
            if(!eglInitialize(display,version,0,version,1))throw new IOException("EGL display");
            int[] attrs={EGL_RENDERABLE_TYPE,EGL_OPENGL_ES2_BIT,EGL_SURFACE_TYPE,EGL_WINDOW_BIT,EGL_RED_SIZE,8,EGL_GREEN_SIZE,8,EGL_BLUE_SIZE,8,EGL_DEPTH_SIZE,16,EGL_NONE};
            EGLConfig[] configs=new EGLConfig[1];
            if(!eglChooseConfig(display,attrs,0,configs,0,1,count,0)||count[0]==0)throw new IOException("EGL config");
            context=eglCreateContext(display,configs[0],EGL_NO_CONTEXT,new int[]{EGL_CONTEXT_CLIENT_VERSION,2,EGL_NONE},0);
            surface=eglCreateWindowSurface(display,configs[0],getSurfaceHolder(),new int[]{EGL_NONE},0);
            if(!eglMakeCurrent(display,surface,surface,context))throw new IOException("EGL surface");
            int vs=compile(GL_VERTEX_SHADER,"vert"),fs=compile(GL_FRAGMENT_SHADER,"frag");
            program=glCreateProgram();glAttachShader(program,vs);glAttachShader(program,fs);glLinkProgram(program);glDeleteShader(vs);glDeleteShader(fs);
            glGetProgramiv(program,GL_LINK_STATUS,count,0);if(count[0]==0)throw new IOException(glGetProgramInfoLog(program));
            pos=glGetAttribLocation(program,"point");pivot=glGetAttribLocation(program,"pivot");color=glGetAttribLocation(program,"ink");
            time=glGetUniformLocation(program,"time");aspect=glGetUniformLocation(program,"aspect");yaw=glGetUniformLocation(program,"yaw");zoom=glGetUniformLocation(program,"zoom");
            glUseProgram(program);glEnable(GL_DEPTH_TEST);glClearColor(.88f,.83f,.69f,1);
        }
        private void loadMeshes() throws IOException{
            Context c=VillageWallpaper.this;
            int scene=HouseWidget.number(c,"worldScene",6),pet=HouseWidget.number(c,"worldPet",0);
            if(isPreview()){scene=HouseWidget.number(c,"previewScene",scene);pet=HouseWidget.number(c,"previewPet",pet);}
            if(scene==lastScene&&pet==lastPet&&data!=null)return;
            byte[] world=VillageAssets.mesh(c,"world"+scene),animal=VillageAssets.mesh(c,"pet"+pet);
            data=ByteBuffer.allocateDirect(world.length+animal.length).order(ByteOrder.nativeOrder());
            data.put(world).put(animal);vertices=data.capacity()/16;
            data.position(0);glEnableVertexAttribArray(pos);glVertexAttribPointer(pos,3,GL_SHORT,false,16,data);
            data.position(6);glEnableVertexAttribArray(pivot);glVertexAttribPointer(pivot,3,GL_SHORT,false,16,data);
            data.position(12);glEnableVertexAttribArray(color);glVertexAttribPointer(color,4,GL_UNSIGNED_BYTE,false,16,data);
            if(scene==9)glClearColor(.31f,.29f,.49f,1);
            else if(scene==11)glClearColor(.68f,.86f,.89f,1);
            else if(scene==13)glClearColor(.62f,.78f,.76f,1);
            else glClearColor(.88f,.83f,.69f,1);
            lastScene=scene;lastPet=pet;
        }
        private void draw(){
            handler.removeCallbacks(frame);
            if(!visible||!getSurfaceHolder().getSurface().isValid())return;
            long delay=50;
            try {
                if(program==0)init();
                if(!eglMakeCurrent(display,surface,surface,context))throw new IOException("EGL current");
                loadMeshes();
                int w=getSurfaceHolder().getSurfaceFrame().width(),h=getSurfaceHolder().getSurfaceFrame().height();
                glViewport(0,0,w,h);glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);
                glUniform1f(time,(SystemClock.elapsedRealtime()-start)/1000f);glUniform1f(aspect,w/(float)Math.max(h,1));
                glUniform1f(yaw,angle);glUniform1f(zoom,1);glDrawArrays(GL_TRIANGLES,0,vertices);
                if(!eglSwapBuffers(display,surface))throw new IOException("EGL swap");
                if(!reported){Log.i("VillageWallpaper","First 3D frame displayed");reported=true;}
                eglMakeCurrent(display,EGL_NO_SURFACE,EGL_NO_SURFACE,EGL_NO_CONTEXT);
            }catch(IOException|RuntimeException e){Log.w("VillageWallpaper","Render unavailable",e);release();delay=1500;}
            if(visible)handler.postDelayed(frame,delay);
        }
        private void release(){
            handler.removeCallbacks(frame);
            if(display!=EGL_NO_DISPLAY){
                eglMakeCurrent(display,EGL_NO_SURFACE,EGL_NO_SURFACE,EGL_NO_CONTEXT);
                if(surface!=EGL_NO_SURFACE)eglDestroySurface(display,surface);
                if(context!=EGL_NO_CONTEXT)eglDestroyContext(display,context);
                eglTerminate(display);
            }
            display=EGL_NO_DISPLAY;surface=EGL_NO_SURFACE;context=EGL_NO_CONTEXT;program=0;data=null;
        }
    }
}
