package com.example.clock.helpers.permission_helpers;

import android.annotation.SuppressLint;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;

import java.lang.reflect.Method;

public class DisplayOnLockScreenHelper {
    public static Boolean isDisplayOnLockScreenPermissionEnable(Context context) {
        try {
            @SuppressLint("DiscouragedPrivateApi") Method method = AppOpsManager.class.getDeclaredMethod("checkOpNoThrow",
                    Integer.TYPE, Integer.TYPE, String.class);
            Integer result = (Integer) method.invoke(context.getSystemService(Context.APP_OPS_SERVICE), 10020, Binder.getCallingUid(),
                    context.getPackageName());
            if (result == null) return null;
            return result == AppOpsManager.MODE_ALLOWED;
        } catch (Exception exception) {
            return null;
        }
    }

    public static void goToDisplayOnLockScreenPermission(Context context) {
        if (Build.MANUFACTURER.equals("Xiaomi")) {
            Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
            intent.setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity");
            intent.putExtra("extra_pkgname", context.getPackageName());
            context.startActivity(intent);
        }
    }
}