package com.mge.guard;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.hardware.display.DisplayManager;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: Rules.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Rules {
    public static final String APP_NAME = "FLARE";
    private static volatile long cachedAt;
    public static final Rules INSTANCE = new Rules();
    private static final Set<String> SYSTEM = SetsKt.setOf((Object[]) new String[]{"android", "com.android.systemui", "com.samsung.android.app.aodservice", "com.android.server.telecom", "com.android.phone", "com.samsung.android.incallui", "com.android.incallui", "com.google.android.dialer", "com.samsung.android.dialer", "com.android.emergency", "com.samsung.android.emergency", "com.sec.android.emergencylauncher", "com.android.stk", "com.samsung.android.biometrics.app.setting", "com.samsung.android.kgclient", "com.android.managedprovisioning", "com.samsung.android.knox.containercore", "com.sec.android.app.SecSetupWizard", "com.google.android.setupwizard", "com.samsung.android.honeyboard", "com.sec.android.inputmethod", "com.google.android.inputmethod.latin", "com.samsung.android.app.cocktailbarservice", "com.samsung.android.MtpApplication", "com.android.printspooler", "com.android.documentsui", "com.google.android.documentsui", "com.android.providers.downloads.ui", "com.sec.android.app.clockpackage", "com.google.android.deskclock", "com.android.deskclock", "com.sec.android.app.desktoplauncher", "com.samsung.desktopsystemui", "com.sec.android.desktopmode.uiservice", "com.samsung.android.desktopmode.uiservice"});
    private static final Set<String> SETTINGS = SetsKt.setOf((Object[]) new String[]{"com.android.settings", "com.android.settings.intelligence", "com.samsung.accessibility", "com.google.android.permissioncontroller", "com.android.permissioncontroller", "com.samsung.android.permissioncontroller", "com.google.android.packageinstaller", "com.android.packageinstaller", "com.samsung.android.packageinstaller", "com.samsung.android.lool", "com.samsung.android.sm.devicesecurity", "com.samsung.android.sm", "com.samsung.android.app.galaxyfinder", "com.samsung.android.app.taskedge", "com.samsung.android.app.routines", "com.samsung.android.secsoundpicker", "com.samsung.android.app.updatecenter", "com.wssyncmldm", "com.samsung.android.forest"});
    private static final Set<String> MANAGEMENT = SetsKt.setOf((Object[]) new String[]{"com.android.vending", "com.google.android.gms", "com.google.android.gsf", "com.sec.android.app.samsungapps", "com.samsung.android.app.updatecenter", "com.google.android.apps.work.clouddpc", "com.google.android.apps.work.oobconfig", "com.sds.emm.client", "com.sds.emm.cloud.knox.samsung", "com.samsung.klmsagent", "com.sec.enterprise.knox.cloudmdm.smdms", "com.sec.enterprise.mdm.services.simpin", "com.samsung.android.mdm", "com.sec.android.app.mdm", "com.samsung.android.knox.kpu", "com.samsung.android.knox.attestation", "com.samsung.android.knox.pushmanager", "com.samsung.android.knox.zt.agent", "com.samsung.android.knox.containeragent", "com.samsung.android.knox.mpos"});
    private static final Set<String> MGMT_SEGMENTS = SetsKt.setOf((Object[]) new String[]{"knox", "mdm", "emm", "enterprise", "klms", "dpc", "clouddpc", "devicepolicy", "kme", "kpe"});
    private static final List<String> NEVER_MGMT_PREFIX = CollectionsKt.listOf((Object[]) new String[]{Web.EDGE, "com.android.chrome", "org.mozilla.", "com.opera.", "com.brave.", "com.sec.android.app.sbrowser", "com.UCMobile", "com.duckduckgo.", "com.kiwibrowser.", "com.vivaldi."});
    private static final List<String> BROWSER_WORDS = CollectionsKt.listOf((Object[]) new String[]{"browser", "edge", "chrome", "firefox", "opera", "brave", "duckduckgo", "vivaldi"});
    private static final Set<String> STOP_PANELS = SetsKt.setOf("com.android.systemui");
    private static final Set<String> STOP_WORDS = SetsKt.setOf((Object[]) new String[]{"stop", "force stop", "stop app", "stop all", "end", "close app"});
    private static final Set<String> DANGER_WORDS = SetsKt.setOf((Object[]) new String[]{"uninstall", "disable", "turn off", "deactivate", "ok", "remove", "delete", "clear data", "clear storage", "uninstall updates", "uninstall app", "force stop?"});
    private static final Set<String> INSTALLERS = SetsKt.setOf((Object[]) new String[]{"com.google.android.packageinstaller", "com.android.packageinstaller", "com.samsung.android.packageinstaller"});
    private static final List<String> UPD_BAD = CollectionsKt.listOf((Object[]) new String[]{"uninstall", "force stop", "clear data", "clear storage", "disable", "deactivate", "accessibility", "usb debugging", "wireless debugging", "developer options", "device admin"});
    private static final List<String> TAMPER_WORDS = CollectionsKt.listOf((Object[]) new String[]{"USB debugging", "Wireless debugging", "Install unknown apps", "Build number"});
    private static final Regex OWN_NAME = new Regex("(^|[^A-Za-z])((?i:flare)|Guard)([^A-Za-z]|$)");
    private static volatile Set<String> launchers = SetsKt.emptySet();
    private static volatile Set<String> imes = SetsKt.emptySet();

    /* JADX INFO: compiled from: Rules.kt */
    public enum Kind {
        ALLOWED,
        SYSTEM,
        SETTINGS,
        BLOCKED;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Kind> getEntries() {
            return $ENTRIES;
        }
    }

    private Rules() {
    }

    public final Set<String> getSYSTEM() {
        return SYSTEM;
    }

    public final boolean isFloating(int w, int h, int sw, int sh) {
        if (w <= 0 || h <= 0 || sw <= 0 || sh <= 0) {
            return false;
        }
        return ((double) w) / ((double) Math.max(sw, 1)) < 0.9d || ((double) h) / ((double) Math.max(sh, 1)) < 0.8d;
    }

    public final Pair<Integer, Integer> screenSize(Context c, int displayId) {
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            Object systemService = c.getSystemService("display");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.hardware.display.DisplayManager");
            Display display = ((DisplayManager) systemService).getDisplay(displayId);
            DisplayMetrics displayMetrics = new DisplayMetrics();
            if (display != null) {
                display.getRealMetrics(displayMetrics);
            }
            return TuplesKt.to(Integer.valueOf(displayMetrics.widthPixels), Integer.valueOf(displayMetrics.heightPixels));
        } catch (Exception unused) {
            return TuplesKt.to(0, 0);
        }
    }

    public final boolean isDex(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        boolean z = false;
        try {
            try {
                Configuration configuration = c.getResources().getConfiguration();
                Class<?> cls = configuration.getClass();
                if (cls.getField("semDesktopModeEnabled").getInt(configuration) == cls.getField("SEM_DESKTOP_MODE_ENABLED").getInt(null)) {
                    return true;
                }
            } catch (Throwable unused) {
                z = (c.getResources().getConfiguration().uiMode & 15) == 2;
            }
        } catch (Throwable unused2) {
        }
        return z;
    }

    public final Set<String> getSETTINGS() {
        return SETTINGS;
    }

    public final Set<String> getMANAGEMENT() {
        return MANAGEMENT;
    }

    public final boolean isManagement(String pkg, String label) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(label, "label");
        if (MANAGEMENT.contains(pkg)) {
            return true;
        }
        List<String> list = NEVER_MGMT_PREFIX;
        if (!(list instanceof Collection) || !list.isEmpty()) {
            Iterator<T> it = list.iterator();
            while (it.hasNext()) {
                if (StringsKt.startsWith$default(pkg, (String) it.next(), false, 2, (Object) null)) {
                    return false;
                }
            }
        }
        String lowerCase = label.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        List<String> list2 = BROWSER_WORDS;
        if (!(list2 instanceof Collection) || !list2.isEmpty()) {
            Iterator<T> it2 = list2.iterator();
            while (it2.hasNext()) {
                if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) it2.next(), false, 2, (Object) null)) {
                    if (StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) "knox", false, 2, (Object) null)) {
                        break;
                    }
                    return false;
                }
            }
        }
        String lowerCase2 = pkg.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
        List<String> listSplit$default = StringsKt.split$default((CharSequence) lowerCase2, new char[]{'.'}, false, 0, 6, (Object) null);
        if (!(listSplit$default instanceof Collection) || !listSplit$default.isEmpty()) {
            for (String str : listSplit$default) {
                if (MGMT_SEGMENTS.contains(str) || StringsKt.startsWith$default(str, "knox", false, 2, (Object) null) || ((StringsKt.startsWith$default(str, "mdm", false, 2, (Object) null) && str.length() >= 6) || ((StringsKt.startsWith$default(str, "emm", false, 2, (Object) null) && str.length() >= 6) || (StringsKt.endsWith$default(str, "mdm", false, 2, (Object) null) && str.length() >= 4)))) {
                    return true;
                }
            }
        }
        String str2 = lowerCase;
        return StringsKt.contains$default((CharSequence) str2, (CharSequence) "knox", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str2, (CharSequence) "device policy", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str2, (CharSequence) "mdm agent", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str2, (CharSequence) "emm agent", false, 2, (Object) null);
    }

    public final Set<String> getSTOP_PANELS() {
        return STOP_PANELS;
    }

    public final Set<String> getSTOP_WORDS() {
        return STOP_WORDS;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ boolean isStopButton$default(Rules rules, CharSequence charSequence, Collection collection, int i, Object obj) {
        if ((i & 2) != 0) {
            collection = CollectionsKt.emptyList();
        }
        return rules.isStopButton(charSequence, collection);
    }

    public final boolean isStopButton(CharSequence text, Collection<String> extra) {
        String string;
        String string2;
        Intrinsics.checkNotNullParameter(extra, "extra");
        if (text == null || (string = text.toString()) == null || (string2 = StringsKt.trim((CharSequence) string).toString()) == null) {
            return false;
        }
        String lowerCase = string2.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (lowerCase == null) {
            return false;
        }
        if (!STOP_WORDS.contains(lowerCase)) {
            Collection<String> collection = extra;
            if (collection.isEmpty()) {
                return false;
            }
            Iterator<T> it = collection.iterator();
            while (it.hasNext()) {
                String lowerCase2 = StringsKt.trim((CharSequence) it.next()).toString().toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                if (Intrinsics.areEqual(lowerCase2, lowerCase)) {
                }
            }
            return false;
        }
        return true;
    }

    public final Set<String> getDANGER_WORDS() {
        return DANGER_WORDS;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ boolean isDangerButton$default(Rules rules, CharSequence charSequence, Collection collection, int i, Object obj) {
        if ((i & 2) != 0) {
            collection = CollectionsKt.emptyList();
        }
        return rules.isDangerButton(charSequence, collection);
    }

    public final boolean isDangerButton(CharSequence text, Collection<String> extra) {
        String string;
        String string2;
        Intrinsics.checkNotNullParameter(extra, "extra");
        if (text == null || (string = text.toString()) == null || (string2 = StringsKt.trim((CharSequence) string).toString()) == null) {
            return false;
        }
        String lowerCase = string2.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (lowerCase == null) {
            return false;
        }
        return DANGER_WORDS.contains(lowerCase) || isStopButton(text, extra);
    }

    public final List<String> extra(Context c, String key) {
        JSONArray jSONArrayOptJSONArray;
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(key, "key");
        JSONObject jSONObjectOptJSONObject = Store.INSTANCE.conf(c).optJSONObject("rules");
        if (jSONObjectOptJSONObject == null || (jSONArrayOptJSONArray = jSONObjectOptJSONObject.optJSONArray(key)) == null) {
            return CollectionsKt.emptyList();
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            String strOptString = jSONArrayOptJSONArray.optString(((IntIterator) it).nextInt());
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            arrayList.add(StringsKt.trim((CharSequence) strOptString).toString());
        }
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            String str = (String) obj;
            if (!StringsKt.isBlank(str) && str.length() <= 60) {
                arrayList2.add(obj);
            }
        }
        return CollectionsKt.take(arrayList2, 40);
    }

    public final List<String> stopWords(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return extra(c, "stop_words");
    }

    public final Set<String> stopPanels(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return SetsKt.plus((Set) STOP_PANELS, (Iterable) extra(c, "stop_panels"));
    }

    public final List<String> tamperWords(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return CollectionsKt.distinct(CollectionsKt.plus((Collection) TAMPER_WORDS, (Iterable) extra(c, "tamper_words")));
    }

    public final Set<String> settingsPkgs(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return SetsKt.plus((Set) SETTINGS, (Iterable) extra(c, "settings_pkgs"));
    }

    public final Set<String> getINSTALLERS() {
        return INSTALLERS;
    }

    /* JADX WARN: Code duplicated, block: B:29:0x00a1  */
    /* JADX WARN: Code duplicated, block: B:32:0x00ab  */
    /* JADX WARN: Code duplicated, block: B:37:0x00c3 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:38:0x00c4  */
    /* JADX WARN: Code duplicated, block: B:45:0x00da  */
    /* JADX WARN: Code duplicated, block: B:59:0x00b9 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:61:? A[LOOP:2: B:30:0x00a5->B:61:?, LOOP_END, SYNTHETIC] */
    public final boolean updatePageOk(String pkg, List<String> texts) {
        Iterator it;
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(texts, "texts");
        List<String> list = texts;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it2 = list.iterator();
        while (it2.hasNext()) {
            String lowerCase = StringsKt.trim((CharSequence) it2.next()).toString().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            arrayList.add(lowerCase);
        }
        ArrayList<String> arrayList2 = arrayList;
        boolean z = arrayList2 instanceof Collection;
        if (z && arrayList2.isEmpty()) {
            if (z) {
                it = arrayList2.iterator();
                while (it.hasNext()) {
                    if (STOP_WORDS.contains((String) it.next())) {
                    }
                }
            } else {
                it = arrayList2.iterator();
                while (it.hasNext()) {
                    if (STOP_WORDS.contains((String) it.next())) {
                    }
                }
            }
            if (INSTALLERS.contains(pkg)) {
                return true;
            }
            if (!z) {
            }
            for (String str : arrayList2) {
                if (!StringsKt.contains$default((CharSequence) str, (CharSequence) "allow from this source", false, 2, (Object) null)) {
                }
                return true;
            }
            return false;
        }
        Iterator it3 = arrayList2.iterator();
        while (true) {
            if (!it3.hasNext()) {
                break;
            }
            String str2 = (String) it3.next();
            List<String> list2 = UPD_BAD;
            if (!(list2 instanceof Collection) || !list2.isEmpty()) {
                Iterator<T> it4 = list2.iterator();
                while (it4.hasNext()) {
                    if (StringsKt.contains$default((CharSequence) str2, (CharSequence) it4.next(), false, 2, (Object) null)) {
                    }
                }
            }
        }
        if (z || !arrayList2.isEmpty()) {
            it = arrayList2.iterator();
            while (it.hasNext()) {
                if (STOP_WORDS.contains((String) it.next())) {
                }
            }
        }
        if (INSTALLERS.contains(pkg)) {
            return true;
        }
        if (!z && arrayList2.isEmpty()) {
            return false;
        }
        while (r10.hasNext()) {
            if (!StringsKt.contains$default((CharSequence) str, (CharSequence) "allow from this source", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "install unknown apps", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "unknown apps", false, 2, (Object) null)) {
                return true;
            }
        }
        return false;
        return false;
    }

    public final List<String> getTAMPER_WORDS() {
        return TAMPER_WORDS;
    }

    public final boolean isOwnName(CharSequence text) {
        String string;
        String string2;
        if (text == null || (string = text.toString()) == null || (string2 = StringsKt.trim((CharSequence) string).toString()) == null || string2.length() > 40) {
            return false;
        }
        String str = string2;
        return OWN_NAME.containsMatchIn(str) && !StringsKt.contains((CharSequence) str, (CharSequence) "Knox", true);
    }

    private final void refresh(Context c) {
        Set<String> setEmptySet;
        Set<String> setEmptySet2;
        if (System.currentTimeMillis() - cachedAt >= 600000 || launchers.isEmpty()) {
            try {
                List<ResolveInfo> listQueryIntentActivities = c.getPackageManager().queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.HOME"), 131072);
                Intrinsics.checkNotNullExpressionValue(listQueryIntentActivities, "queryIntentActivities(...)");
                List<ResolveInfo> list = listQueryIntentActivities;
                ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
                Iterator<T> it = list.iterator();
                while (it.hasNext()) {
                    arrayList.add(((ResolveInfo) it.next()).activityInfo.packageName);
                }
                setEmptySet = CollectionsKt.toSet(arrayList);
            } catch (Exception unused) {
                setEmptySet = SetsKt.emptySet();
            }
            launchers = setEmptySet;
            try {
                Object systemService = c.getSystemService("input_method");
                Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.inputmethod.InputMethodManager");
                List<InputMethodInfo> inputMethodList = ((InputMethodManager) systemService).getInputMethodList();
                Intrinsics.checkNotNullExpressionValue(inputMethodList, "getInputMethodList(...)");
                List<InputMethodInfo> list2 = inputMethodList;
                ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list2, 10));
                Iterator<T> it2 = list2.iterator();
                while (it2.hasNext()) {
                    arrayList2.add(((InputMethodInfo) it2.next()).getPackageName());
                }
                setEmptySet2 = CollectionsKt.toSet(arrayList2);
            } catch (Exception unused2) {
                setEmptySet2 = SetsKt.emptySet();
            }
            imes = setEmptySet2;
            cachedAt = System.currentTimeMillis();
        }
    }

    public final String label(Context c, String pkg) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        try {
            PackageManager packageManager = c.getPackageManager();
            return packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString();
        } catch (Exception unused) {
            return pkg;
        }
    }

    public final Kind classify(Context c, String pkg) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        refresh(c);
        String strHome = Store.INSTANCE.home(c);
        Set<String> setPlus = SetsKt.plus((Set) (strHome != null ? SetsKt.plus(Store.INSTANCE.allowPkgs(c), strHome) : Store.INSTANCE.allowPkgs(c)), (Iterable) Web.INSTANCE.allowedPkgs(c));
        String strLabel = label(c, pkg);
        String packageName = c.getPackageName();
        Intrinsics.checkNotNullExpressionValue(packageName, "getPackageName(...)");
        return classifyWith(pkg, strLabel, packageName, launchers, imes, setPlus, Store.INSTANCE.allowNames(c), settingsPkgs(c));
    }

    public final Kind classifyWith(String pkg, String label, String self, Set<String> launchers2, Set<String> imes2, Set<String> allow, List<String> allowNames, Set<String> settings) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(label, "label");
        Intrinsics.checkNotNullParameter(self, "self");
        Intrinsics.checkNotNullParameter(launchers2, "launchers");
        Intrinsics.checkNotNullParameter(imes2, "imes");
        Intrinsics.checkNotNullParameter(allow, "allow");
        Intrinsics.checkNotNullParameter(allowNames, "allowNames");
        Intrinsics.checkNotNullParameter(settings, "settings");
        if (Intrinsics.areEqual(pkg, self)) {
            return Kind.SYSTEM;
        }
        if (settings.contains(pkg) && !isManagement(pkg, label)) {
            return Kind.SETTINGS;
        }
        if (allow.contains(pkg)) {
            return Kind.ALLOWED;
        }
        String lowerCase = StringsKt.trim((CharSequence) label).toString().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        List<String> list = allowNames;
        if (!(list instanceof Collection) || !list.isEmpty()) {
            for (String str : list) {
                if (!StringsKt.isBlank(str)) {
                    String lowerCase2 = StringsKt.trim((CharSequence) str).toString().toLowerCase(Locale.ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                    if (StringsKt.startsWith$default(lowerCase, lowerCase2, false, 2, (Object) null)) {
                        return Kind.ALLOWED;
                    }
                }
            }
        }
        if (isManagement(pkg, label)) {
            return Kind.SYSTEM;
        }
        if (settings.contains(pkg)) {
            return Kind.SETTINGS;
        }
        if (SYSTEM.contains(pkg) || launchers2.contains(pkg) || imes2.contains(pkg)) {
            return Kind.SYSTEM;
        }
        String str2 = pkg;
        if (StringsKt.contains$default((CharSequence) str2, (CharSequence) "incallui", false, 2, (Object) null) || StringsKt.endsWith$default(pkg, ".launcher", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str2, (CharSequence) "inputmethod", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str2, (CharSequence) "keyboard", false, 2, (Object) null)) {
            return Kind.SYSTEM;
        }
        return Kind.BLOCKED;
    }

    public final Intent homeIntent(Context c) {
        Intent launchIntentForPackage;
        Object next;
        Intent launchIntentForPackage2;
        String lowerCase;
        Intrinsics.checkNotNullParameter(c, "c");
        PackageManager packageManager = c.getPackageManager();
        String strHome = Store.INSTANCE.home(c);
        if (strHome != null) {
            try {
                launchIntentForPackage = packageManager.getLaunchIntentForPackage(strHome);
            } catch (Exception unused) {
                launchIntentForPackage = null;
            }
            if (launchIntentForPackage != null) {
                return launchIntentForPackage.addFlags(270532608);
            }
        }
        List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER"), 0);
        Intrinsics.checkNotNullExpressionValue(listQueryIntentActivities, "queryIntentActivities(...)");
        ArrayList arrayList = new ArrayList();
        for (Object obj : listQueryIntentActivities) {
            Rules rules = INSTANCE;
            String packageName = ((ResolveInfo) obj).activityInfo.packageName;
            Intrinsics.checkNotNullExpressionValue(packageName, "packageName");
            if (rules.classify(c, packageName) == Kind.ALLOWED) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        Iterator it = arrayList2.iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            lowerCase = ((ResolveInfo) next).loadLabel(packageManager).toString().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        } while (!StringsKt.startsWith$default(lowerCase, "ignite", false, 2, (Object) null));
        ResolveInfo resolveInfo = (ResolveInfo) next;
        if (resolveInfo == null) {
            resolveInfo = (ResolveInfo) CollectionsKt.firstOrNull((List) arrayList2);
        }
        if (resolveInfo == null || (launchIntentForPackage2 = packageManager.getLaunchIntentForPackage(resolveInfo.activityInfo.packageName)) == null) {
            return null;
        }
        return launchIntentForPackage2.addFlags(270532608);
    }

    public final Intent igniteIntent(Context c) {
        Intent launchIntentForPackage;
        Intent intentAddFlags;
        Object next;
        Policy policy;
        String string;
        String packageName;
        Intrinsics.checkNotNullParameter(c, "c");
        PackageManager packageManager = c.getPackageManager();
        List<String> listLockNames = Policy.INSTANCE.lockNames(c);
        ResolveInfo resolveInfo = null;
        try {
            List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER"), 0);
            Intrinsics.checkNotNullExpressionValue(listQueryIntentActivities, "queryIntentActivities(...)");
            Iterator<T> it = listQueryIntentActivities.iterator();
            do {
                if (!it.hasNext()) {
                    next = null;
                    break;
                }
                next = it.next();
                ResolveInfo resolveInfo2 = (ResolveInfo) next;
                policy = Policy.INSTANCE;
                string = resolveInfo2.loadLabel(packageManager).toString();
                packageName = resolveInfo2.activityInfo.packageName;
                Intrinsics.checkNotNullExpressionValue(packageName, "packageName");
            } while (!policy.isLockApp(string, packageName, listLockNames));
            resolveInfo = (ResolveInfo) next;
        } catch (Exception unused) {
        }
        return (resolveInfo == null || (launchIntentForPackage = packageManager.getLaunchIntentForPackage(resolveInfo.activityInfo.packageName)) == null || (intentAddFlags = launchIntentForPackage.addFlags(270532608)) == null) ? homeIntent(c) : intentAddFlags;
    }

    public final boolean igniteInstalled(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return homeIntent(c) != null;
    }

    public final String homeName(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String strHomeLabel = Store.INSTANCE.homeLabel(c);
        if (strHomeLabel != null) {
            return strHomeLabel;
        }
        String strHome = Store.INSTANCE.home(c);
        String strLabel = strHome != null ? INSTANCE.label(c, strHome) : null;
        return strLabel == null ? "Ignite" : strLabel;
    }

    public final boolean homeInstalled(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String strHome = Store.INSTANCE.home(c);
        if (strHome == null) {
            return igniteInstalled(c);
        }
        try {
            return c.getPackageManager().getLaunchIntentForPackage(strHome) != null;
        } catch (Exception unused) {
            return false;
        }
    }

    public final List<Pair<String, String>> installed(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        PackageManager packageManager = c.getPackageManager();
        List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER"), 0);
        Intrinsics.checkNotNullExpressionValue(listQueryIntentActivities, "queryIntentActivities(...)");
        List<ResolveInfo> list = listQueryIntentActivities;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        for (ResolveInfo resolveInfo : list) {
            arrayList.add(TuplesKt.to(resolveInfo.activityInfo.packageName, resolveInfo.loadLabel(packageManager).toString()));
        }
        HashSet hashSet = new HashSet();
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            if (hashSet.add((String) ((Pair) obj).getFirst())) {
                arrayList2.add(obj);
            }
        }
        return CollectionsKt.sortedWith(arrayList2, new Comparator() { // from class: com.mge.guard.Rules$installed$$inlined$sortedBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(T t, T t2) {
                String lowerCase = ((String) ((Pair) t).getSecond()).toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                String lowerCase2 = ((String) ((Pair) t2).getSecond()).toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                return ComparisonsKt.compareValues(lowerCase, lowerCase2);
            }
        });
    }
}
