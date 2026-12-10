package com.mge.guard;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONObject;

/* JADX INFO: compiled from: DevWatch.kt */
/* JADX INFO: loaded from: classes.dex */
public final class DevWatch {
    public static final DevWatch INSTANCE = new DevWatch();

    /* JADX INFO: compiled from: DevWatch.kt */
    public static final /* data */ class State {
        private final boolean adb;
        private final boolean dev;
        private final boolean wadb;

        public static /* synthetic */ State copy$default(State state, boolean z, boolean z2, boolean z3, int i, Object obj) {
            if ((i & 1) != 0) {
                z = state.dev;
            }
            if ((i & 2) != 0) {
                z2 = state.adb;
            }
            if ((i & 4) != 0) {
                z3 = state.wadb;
            }
            return state.copy(z, z2, z3);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final boolean getDev() {
            return this.dev;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final boolean getAdb() {
            return this.adb;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final boolean getWadb() {
            return this.wadb;
        }

        public final State copy(boolean dev, boolean adb, boolean wadb) {
            return new State(dev, adb, wadb);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof State)) {
                return false;
            }
            State state = (State) other;
            return this.dev == state.dev && this.adb == state.adb && this.wadb == state.wadb;
        }

        public int hashCode() {
            return (((Boolean.hashCode(this.dev) * 31) + Boolean.hashCode(this.adb)) * 31) + Boolean.hashCode(this.wadb);
        }

        public String toString() {
            return "State(dev=" + this.dev + ", adb=" + this.adb + ", wadb=" + this.wadb + ")";
        }

        public State(boolean z, boolean z2, boolean z3) {
            this.dev = z;
            this.adb = z2;
            this.wadb = z3;
        }

        public final boolean getAdb() {
            return this.adb;
        }

        public final boolean getDev() {
            return this.dev;
        }

        public final boolean getWadb() {
            return this.wadb;
        }

        public final boolean getBad() {
            return this.dev || this.adb || this.wadb;
        }
    }

    private DevWatch() {
    }

    public final String describe(State s) {
        String string;
        Object obj;
        StringBuilder sbAppend;
        Intrinsics.checkNotNullParameter(s, "s");
        String[] strArr = new String[3];
        strArr[0] = s.getAdb() ? "USB debugging" : null;
        strArr[1] = s.getWadb() ? "Wireless debugging" : null;
        strArr[2] = s.getDev() ? "Developer options" : null;
        List listListOfNotNull = CollectionsKt.listOfNotNull((Object[]) strArr);
        if (listListOfNotNull.isEmpty()) {
            return null;
        }
        int size = listListOfNotNull.size();
        if (size != 1) {
            if (size != 2) {
                Object obj2 = listListOfNotNull.get(0);
                Object obj3 = listListOfNotNull.get(1);
                obj = listListOfNotNull.get(2);
                sbAppend = new StringBuilder().append(obj2).append(", ").append(obj3);
            } else {
                Object obj4 = listListOfNotNull.get(0);
                obj = listListOfNotNull.get(1);
                sbAppend = new StringBuilder().append(obj4);
            }
            string = sbAppend.append(" and ").append(obj).toString();
        } else {
            string = (String) listListOfNotNull.get(0);
        }
        return string + (listListOfNotNull.size() == 1 ? " is ON" : " are ON");
    }

    public final boolean coverMode(String devLock, String tabletMode) {
        if (devLock == null) {
            devLock = "cover";
        }
        String lowerCase = StringsKt.trim((CharSequence) devLock).toString().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (!Intrinsics.areEqual(lowerCase, "report")) {
            if (tabletMode == null) {
                tabletMode = "bounce";
            }
            if (!Intrinsics.areEqual(tabletMode, "report")) {
                return true;
            }
        }
        return false;
    }

    public final boolean shouldCover(State s, boolean registered, boolean paused, boolean cover, boolean staffOnTop) {
        Intrinsics.checkNotNullParameter(s, "s");
        return registered && s.getBad() && !paused && cover && !staffOnTop;
    }

    /* JADX WARN: Code duplicated, block: B:25:0x0047 A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:32:0x005c A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:36:0x0068 A[RETURN, SYNTHETIC] */
    public final String installerName(String pkg) {
        if (pkg != null) {
            switch (pkg.hashCode()) {
                case -1225090538:
                    return !pkg.equals("com.sec.android.app.samsungapps") ? pkg : "Galaxy Store";
                case -1046965711:
                    return !pkg.equals("com.android.vending") ? pkg : "Play Store";
                case -472626718:
                    if (pkg.equals("com.samsung.android.packageinstaller")) {
                        return "an APK file";
                    }
                    return pkg;
                case -71769067:
                    if (pkg.equals("com.google.android.apps.nbu.files")) {
                        return "an APK file (Files app)";
                    }
                    return pkg;
                case 0:
                    if (!pkg.equals("")) {
                        return pkg;
                    }
                    break;
                case 256457446:
                    if (pkg.equals("com.android.chrome")) {
                        return "a browser download";
                    }
                    return pkg;
                case 307846473:
                    if (pkg.equals("com.google.android.packageinstaller")) {
                        return "an APK file";
                    }
                    return pkg;
                case 394871662:
                    if (pkg.equals("com.android.packageinstaller")) {
                        return "an APK file";
                    }
                    return pkg;
                case 469096949:
                    if (pkg.equals("com.sec.android.app.myfiles")) {
                        return "an APK file (Files app)";
                    }
                    return pkg;
                case 640747243:
                    if (pkg.equals("com.sec.android.app.sbrowser")) {
                        return "a browser download";
                    }
                    return pkg;
                case 1547057220:
                    return !pkg.equals("com.android.shell") ? pkg : "a computer over USB debugging (adb)";
                default:
                    return pkg;
            }
        }
        return "unknown (no installer — e.g. from a computer)";
    }

    public final boolean reportUpdate(String installer, boolean system) {
        return (system || Intrinsics.areEqual(installer, "com.android.vending") || Intrinsics.areEqual(installer, "com.sec.android.app.samsungapps")) ? false : true;
    }

    public final String usbKind(boolean connected, boolean configured, boolean adb) {
        if (!connected) {
            return null;
        }
        if (adb && configured) {
            return "adb";
        }
        return "computer";
    }

    public final State read(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        ContentResolver contentResolver = c.getContentResolver();
        return new State(read$g(contentResolver, "development_settings_enabled"), read$g(contentResolver, "adb_enabled"), read$g(contentResolver, "adb_wifi_enabled"));
    }

    private static final boolean read$g(ContentResolver contentResolver, String str) {
        try {
            return Settings.Global.getInt(contentResolver, str, 0) == 1;
        } catch (Exception unused) {
            return false;
        }
    }

    public final String devLockRule(Context c) {
        String strOptString;
        Intrinsics.checkNotNullParameter(c, "c");
        JSONObject jSONObjectOptJSONObject = Store.INSTANCE.conf(c).optJSONObject("rules");
        if (jSONObjectOptJSONObject == null || (strOptString = jSONObjectOptJSONObject.optString("dev_lock", "")) == null || StringsKt.isBlank(strOptString)) {
            return null;
        }
        return strOptString;
    }

    public final synchronized State check(Context c, String why) {
        String str;
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(why, "why");
        State state = read(c);
        if (!Store.INSTANCE.registered(c)) {
            return state;
        }
        State state2 = new State(Store.flag$default(Store.INSTANCE, c, "dv_dev", false, 4, null), Store.flag$default(Store.INSTANCE, c, "dv_adb", false, 4, null), Store.flag$default(Store.INSTANCE, c, "dv_wadb", false, 4, null));
        if (!Intrinsics.areEqual(state, state2)) {
            Store.INSTANCE.setFlag(c, "dv_dev", state.getDev());
            Store.INSTANCE.setFlag(c, "dv_adb", state.getAdb());
            Store.INSTANCE.setFlag(c, "dv_wadb", state.getWadb());
            boolean z = true;
            if (new State(state.getDev() && !state2.getDev(), state.getAdb() && !state2.getAdb(), state.getWadb() && !state2.getWadb()).getBad()) {
                if (!coverMode(devLockRule(c), Store.INSTANCE.mode(c)) || Store.INSTANCE.isPaused(c)) {
                    z = false;
                }
                Store store = Store.INSTANCE;
                String strDescribe = describe(state);
                if (z) {
                    str = " — tablet covered until switched off";
                } else {
                    str = Store.INSTANCE.isPaused(c) ? " — FLARE paused by staff" : " — only reported";
                }
                store.addEvent(c, "devmode", "com.android.settings", "Settings", strDescribe + " (" + why + ")" + str);
                Reporter.INSTANCE.soon(c, 1000L);
            } else if (!state.getBad() && state2.getBad()) {
                Store.INSTANCE.addEvent(c, "dev_off", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "USB debugging / Developer options switched off again");
                Reporter.INSTANCE.soon(c, 2000L);
            }
        }
        return state;
    }

    public final void onUsb(Context c, Intent i) {
        Intrinsics.checkNotNullParameter(c, "c");
        if (i == null || !Store.INSTANCE.registered(c)) {
            return;
        }
        String strUsbKind = usbKind(i.getBooleanExtra("connected", false), i.getBooleanExtra("configured", false), i.getBooleanExtra("adb", false));
        String str = Store.INSTANCE.str(c, "usb_kind");
        if (Intrinsics.areEqual(strUsbKind == null ? "" : strUsbKind, str)) {
            return;
        }
        Store.INSTANCE.setStr(c, "usb_kind", strUsbKind == null ? "" : strUsbKind);
        if (strUsbKind == null) {
            return;
        }
        List listListOf = CollectionsKt.listOf((Object[]) new Pair[]{TuplesKt.to("mtp", "file transfer"), TuplesKt.to("ptp", "photo transfer"), TuplesKt.to("rndis", "USB tethering"), TuplesKt.to("midi", "MIDI")});
        ArrayList arrayList = new ArrayList();
        for (Object obj : listListOf) {
            if (i.getBooleanExtra((String) ((Pair) obj).getFirst(), false)) {
                arrayList.add(obj);
            }
        }
        String strJoinToString$default = CollectionsKt.joinToString$default(arrayList, ", ", null, null, 0, null, new Function1() { // from class: com.mge.guard.DevWatch$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj2) {
                return DevWatch.onUsb$lambda$2((Pair) obj2);
            }
        }, 30, null);
        if (Intrinsics.areEqual(strUsbKind, "adb")) {
            Store.INSTANCE.addEvent(c, "devmode", "com.android.shell", "Computer (USB)", "Plugged into a computer WITH USB debugging — the computer can control the tablet" + (strJoinToString$default.length() > 0 ? " (" + strJoinToString$default + ")" : ""));
        } else if (!Intrinsics.areEqual(str, "adb")) {
            Store.INSTANCE.addEvent(c, "usb", "com.android.mtp", "Computer (USB)", "Plugged into a computer" + (strJoinToString$default.length() > 0 ? " (" + strJoinToString$default + ")" : " (charging only)"));
        }
        Reporter.INSTANCE.soon(c, 2000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence onUsb$lambda$2(Pair it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return (CharSequence) it.getSecond();
    }

    public final void onPackage(Context c, String pkg, boolean replacing) {
        ApplicationInfo applicationInfo;
        Intrinsics.checkNotNullParameter(c, "c");
        String str = pkg;
        if (str == null || StringsKt.isBlank(str) || Intrinsics.areEqual(pkg, c.getPackageName()) || !Store.INSTANCE.registered(c)) {
            return;
        }
        PackageManager packageManager = c.getPackageManager();
        boolean z = false;
        String string = null;
        try {
            applicationInfo = packageManager.getApplicationInfo(pkg, 0);
        } catch (Exception unused) {
            applicationInfo = null;
        }
        if (applicationInfo != null && (applicationInfo.flags & 1) != 0) {
            z = true;
        }
        Intrinsics.checkNotNull(packageManager);
        String strInstaller = installer(packageManager, pkg);
        rememberSeen(c, pkg);
        if (!replacing || reportUpdate(strInstaller, z)) {
            if (applicationInfo != null) {
                try {
                    CharSequence charSequenceLoadLabel = applicationInfo.loadLabel(packageManager);
                    if (charSequenceLoadLabel != null) {
                        string = charSequenceLoadLabel.toString();
                    }
                } catch (Exception unused2) {
                }
            }
            String str2 = string == null ? pkg : string;
            Store.INSTANCE.addEvent(c, "installed", pkg, str2, (replacing ? new StringBuilder("Updated ") : new StringBuilder("Installed ")).append(str2).toString() + " — from " + installerName(strInstaller));
            Reporter.soon$default(Reporter.INSTANCE, c, 0L, 2, null);
        }
    }

    public final void sweep(Context c) {
        ApplicationInfo applicationInfo;
        Intrinsics.checkNotNullParameter(c, "c");
        if (Store.INSTANCE.registered(c)) {
            PackageManager packageManager = c.getPackageManager();
            try {
                List<PackageInfo> installedPackages = packageManager.getInstalledPackages(0);
                Intrinsics.checkNotNullExpressionValue(installedPackages, "getInstalledPackages(...)");
                List<PackageInfo> list = installedPackages;
                ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
                Iterator<T> it = list.iterator();
                while (it.hasNext()) {
                    arrayList.add(((PackageInfo) it.next()).packageName);
                }
                Set set = CollectionsKt.toSet(arrayList);
                String str = Store.INSTANCE.str(c, "pk_seen");
                Store.INSTANCE.setStr(c, "pk_seen", CollectionsKt.joinToString$default(CollectionsKt.sorted(set), "\n", null, null, 0, null, null, 62, null));
                String str2 = str;
                if (StringsKt.isBlank(str2)) {
                    return;
                }
                Set set2 = CollectionsKt.toSet(StringsKt.split$default((CharSequence) str2, new char[]{'\n'}, false, 0, 6, (Object) null));
                for (Object obj : SetsKt.minus(set, (Iterable) set2)) {
                    Intrinsics.checkNotNullExpressionValue(obj, "next(...)");
                    String str3 = (String) obj;
                    if (!Intrinsics.areEqual(str3, c.getPackageName())) {
                        String string = null;
                        try {
                            applicationInfo = packageManager.getApplicationInfo(str3, 0);
                        } catch (Exception unused) {
                            applicationInfo = null;
                        }
                        if (applicationInfo != null) {
                            try {
                                CharSequence charSequenceLoadLabel = applicationInfo.loadLabel(packageManager);
                                if (charSequenceLoadLabel != null) {
                                    string = charSequenceLoadLabel.toString();
                                }
                            } catch (Exception unused2) {
                            }
                        }
                        String str4 = string == null ? str3 : string;
                        Store store = Store.INSTANCE;
                        Intrinsics.checkNotNull(packageManager);
                        store.addEvent(c, "installed", str3, str4, "Installed " + str4 + " — from " + installerName(installer(packageManager, str3)) + " (found later)");
                    }
                }
                if (SetsKt.minus(set, (Iterable) set2).isEmpty()) {
                    return;
                }
                Reporter.soon$default(Reporter.INSTANCE, c, 0L, 2, null);
            } catch (Exception unused3) {
            }
        }
    }

    private final void rememberSeen(Context c, String pkg) {
        String str = Store.INSTANCE.str(c, "pk_seen");
        String str2 = str;
        if (StringsKt.isBlank(str2) || StringsKt.split$default((CharSequence) str2, new char[]{'\n'}, false, 0, 6, (Object) null).contains(pkg)) {
            return;
        }
        Store.INSTANCE.setStr(c, "pk_seen", str + "\n" + pkg);
    }

    private final String installer(PackageManager pm, String pkg) {
        String installerPackageName;
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                InstallSourceInfo installSourceInfo = pm.getInstallSourceInfo(pkg);
                installerPackageName = installSourceInfo.getInstallingPackageName();
                if (installerPackageName == null) {
                    installerPackageName = installSourceInfo.getInitiatingPackageName();
                }
            } else {
                installerPackageName = pm.getInstallerPackageName(pkg);
            }
            return installerPackageName;
        } catch (Exception unused) {
            return null;
        }
    }
}
