package io.github.ryandxter.padpower;

import android.content.Context;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * PadPowerModeUnlock — LSPosed module for Xiaomi Mi Pad 6S Pro (sheng).
 *
 * Research basis (verified from the device's own binaries, not guessed):
 * SecurityCenter 8.9.1-240321.1.1.pad (versionCode 100891), classes3.dex,
 * class com.miui.powercenter.batteryhistory.y (PowerFeatureViewHolder)
 * builds the battery-page mode spinner in its C()/B() methods:
 *   - Performance entry is added only when (l || m)
 *       l = cc.e.f()   -> PowerSaverUtils.isSupportPerformanceMode()
 *       m = ke.i.D()   -> wild boost, codename list is only ["peridot"]
 *   - Extreme (super power saver) entry is added only when n
 *       n = ke.i.C(Context) -> SuperPowerUtils support check
 * cc.e.f() can never return true on a tablet running a stable build,
 * because its condition is (!Build.IS_TABLET || !"stable".equals(buildType)).
 * This module forces those two genuine support checks to true inside
 * com.miui.securitycenter only, so the real system entries (with their
 * real titles, summaries and mode actions) appear in the spinner.
 */
public class HookEntry implements IXposedHookLoadPackage {

    private static final String TAG = "PadPowerModeUnlock";
    private static final String TARGET_PACKAGE = "com.miui.securitycenter";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PACKAGE.equals(lpparam.packageName)) {
            return;
        }
        hookPerformanceModeSupport(lpparam.classLoader);
        hookSuperPowerSupport(lpparam.classLoader);
    }

    /** cc.e.f() : public static boolean f() — isSupportPerformanceMode. */
    private void hookPerformanceModeSupport(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod("cc.e", cl, "f", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(Boolean.TRUE);
                }
            });
            XposedBridge.log(TAG + ": hooked cc.e.f() (performance mode support)");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": FAILED to hook cc.e.f() — " + t);
        }
    }

    /** ke.i.C(Context) : public static boolean C(android.content.Context) — super power support. */
    private void hookSuperPowerSupport(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod("ke.i", cl, "C", Context.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(Boolean.TRUE);
                }
            });
            XposedBridge.log(TAG + ": hooked ke.i.C(Context) (super power / extreme entry support)");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": FAILED to hook ke.i.C(Context) — " + t);
        }
    }
}
