package com.stanuwu.carriernamechanger;

import android.app.Application;
import android.content.ContentResolver;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public final class CarrierNameChanger implements IXposedHookLoadPackage {
    private static final String SYSTEM_UI = "com.android.systemui";
    private static final Uri SETTINGS_URI =
            Uri.parse("content://com.stanuwu.carriernamechanger.settings");

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) {
        if (!SYSTEM_UI.equals(lpparam.packageName) || !SYSTEM_UI.equals(lpparam.processName)) {
            return;
        }

        hookCarrierViews();
    }

    private void hookCarrierViews() {
        try {
            XposedHelpers.findAndHookMethod(TextView.class, "setText", CharSequence.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            TextView view = (TextView) param.thisObject;
                            String className = view.getClass().getName();
                            if (!"com.zte.feature.custom.StatusBarCarrierText".equals(className)
                                    && !"com.android.keyguard.CarrierText".equals(className)) {
                                return;
                            }
                            String replacement = readReplacement();
                            if (replacement != null) {
                                param.args[0] = replacement;
                            }
                        }
                    });
        } catch (Throwable ignored) {
        }
    }

    /** Returns null when replacement is disabled; an empty string intentionally hides it. */
    private String readReplacement() {
        try {
            Application application = currentApplication();
            if (application == null) {
                return null;
            }
            ContentResolver resolver = application.getContentResolver();
            Bundle result = resolver.call(SETTINGS_URI, "getCarrierText", null, null);
            if (result != null && result.getBoolean("enabled", false)) {
                return result.getString("carrier_text", "");
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private Application currentApplication() {
        try {
            return (Application) XposedHelpers.callStaticMethod(
                    XposedHelpers.findClass("android.app.ActivityThread", null),
                    "currentApplication");
        } catch (Throwable ignored) {
            return null;
        }
    }
}
