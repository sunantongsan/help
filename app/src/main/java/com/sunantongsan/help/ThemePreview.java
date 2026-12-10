package com.sunantongsan.help;

import android.app.role.RoleManager;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.provider.Settings;
import android.widget.*;

public class ThemePreview extends ThemeHome {
    private static final int SELECT_HOME=61;
    @Override boolean preview(){return true;}
    @Override int selection(){return Math.max(0,Math.min(14,getIntent().getIntExtra("scene",6)));}
    @Override void addControls(LinearLayout parent){
        parent.addView(pill("ใช้หน้าหลักนี้",this::selectHome));
    }
    private boolean isHome(){
        if(Build.VERSION.SDK_INT>=29){
            RoleManager roles=getSystemService(RoleManager.class);
            if(roles!=null&&roles.isRoleAvailable(RoleManager.ROLE_HOME))return roles.isRoleHeld(RoleManager.ROLE_HOME);
        }
        ResolveInfo r=getPackageManager().resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),0);
        return r!=null&&r.activityInfo!=null&&getPackageName().equals(r.activityInfo.packageName);
    }
    private void selectHome(){
        if(isHome()){apply();return;}
        if(Build.VERSION.SDK_INT>=29){
            RoleManager roles=getSystemService(RoleManager.class);
            if(roles!=null&&roles.isRoleAvailable(RoleManager.ROLE_HOME)){
                try{startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME),SELECT_HOME);return;}
                catch(ActivityNotFoundException|SecurityException ignored){}
            }
        }
        try{startActivityForResult(new Intent(Settings.ACTION_HOME_SETTINGS),SELECT_HOME);}
        catch(ActivityNotFoundException|SecurityException e){
            Toast.makeText(this,"เปิดการตั้งค่า แล้วเลือก บ้านธีม ในเมนูแอปหน้าจอหลักเริ่มต้น",Toast.LENGTH_LONG).show();
        }
    }
    private void apply(){
        getSharedPreferences(STORE,0).edit().putInt("scene",selection()).apply();
        startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            .setClass(this,ThemeHome.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));
        finish();
    }
    @Override public void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==SELECT_HOME&&isHome())apply();
    }
}
