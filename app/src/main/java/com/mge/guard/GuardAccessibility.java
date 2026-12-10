package com.mge.guard;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.SparseArray;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.DebugKt;

/* JADX INFO: compiled from: GuardAccessibility.kt */
/* JADX INFO: loaded from: classes.dex */
public final class GuardAccessibility extends AccessibilityService {
    private static final int BASE_EVENTS = 4194336;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static volatile boolean running;
    private long coverGoneAt;
    private long lastBounceAt;
    private long lastLockAt;
    private long lastPanelAt;
    private long lastPanelReport;
    private long lastScanAt;
    private long lastToastAt;
    private long lastWinAt;
    private boolean lockPanel;
    private boolean pausedV;
    private boolean watchingContent;
    private final Handler main = new Handler(Looper.getMainLooper());
    private String lastBounce = "";
    private final Runnable linkLook = new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda8
        @Override // java.lang.Runnable
        public final void run() {
            GuardAccessibility.linkLook$lambda$5(this.f$0);
        }
    };
    private final HashMap<String, Long> lastNight = new HashMap<>();
    private final GuardAccessibility$recheck$1 recheck = new Runnable() { // from class: com.mge.guard.GuardAccessibility$recheck$1
        @Override // java.lang.Runnable
        public void run() {
            CharSequence packageName;
            CharSequence packageName2;
            try {
                if (Store.INSTANCE.registered(this.this$0)) {
                    Object systemService = this.this$0.getSystemService("power");
                    Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
                    if (((PowerManager) systemService).isInteractive()) {
                        Policy.Now nowNow$default = Policy.now$default(Policy.INSTANCE, this.this$0, 0L, 2, null);
                        if (Rules.INSTANCE.isDex(this.this$0)) {
                            this.this$0.lastWinAt = 0L;
                            this.this$0.checkWindows();
                        }
                        Link.INSTANCE.look(this.this$0, OffLock.BREAK_BLIND_MS);
                        String string = null;
                        try {
                            AccessibilityNodeInfo rootInActiveWindow = this.this$0.getRootInActiveWindow();
                            String string2 = (rootInActiveWindow == null || (packageName2 = rootInActiveWindow.getPackageName()) == null) ? null : packageName2.toString();
                            if (string2 != null && Web.INSTANCE.watches(this.this$0, string2)) {
                                Web.INSTANCE.start(this.this$0);
                            }
                        } catch (Exception unused) {
                        }
                        if (nowNow$default.getState() != Policy.State.NORMAL || !Policy.INSTANCE.limits(this.this$0).isEmpty()) {
                            try {
                                AccessibilityNodeInfo rootInActiveWindow2 = this.this$0.getRootInActiveWindow();
                                if (rootInActiveWindow2 != null && (packageName = rootInActiveWindow2.getPackageName()) != null) {
                                    string = packageName.toString();
                                }
                            } catch (Exception unused2) {
                            }
                            if (string != null && !Intrinsics.areEqual(string, this.this$0.getPackageName())) {
                                this.this$0.onForeground(string);
                            }
                        }
                    }
                }
            } catch (Exception unused3) {
            }
            this.this$0.main.postDelayed(this, 15000L);
        }
    };
    private String scanPkg = "";
    private final Runnable settle = new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda9
        @Override // java.lang.Runnable
        public final void run() {
            GuardAccessibility.settle$lambda$8(this.f$0);
        }
    };
    private final Runnable burstLook = new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda10
        @Override // java.lang.Runnable
        public final void run() {
            GuardAccessibility.burstLook$lambda$9(this.f$0);
        }
    };
    private final ShieldClock clock = new ShieldClock();
    private final HashMap<Integer, Pair<WindowManager, View>> shields = new HashMap<>();
    private String lockPkg = "";
    private long pausedAt = -1000;
    private Set<String> setPkgs = Rules.INSTANCE.getSETTINGS();
    private long setPkgsAt = -10000;
    private final GuardAccessibility$shieldTick$1 shieldTick = new GuardAccessibility$shieldTick$1(this);
    private final Runnable panelLook = new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda11
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.checkStopPanel();
        }
    };
    private final HashMap<String, Pair<WindowManager, View>> covers = new HashMap<>();
    private String coverPkg = "";
    private final GuardAccessibility$coverTick$1 coverTick = new Runnable() { // from class: com.mge.guard.GuardAccessibility$coverTick$1
        @Override // java.lang.Runnable
        public void run() {
            List listEmptyList;
            if (this.this$0.paused() || !this.this$0.screenOn() || this.this$0.coverPkg.length() == 0) {
                this.this$0.coversOff();
                return;
            }
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            try {
                GuardAccessibility guardAccessibility = this.this$0;
                if (guardAccessibility.scanFind(guardAccessibility.coverPkg) != null) {
                    this.this$0.coverGoneAt = 0L;
                } else {
                    if (this.this$0.coverGoneAt == 0) {
                        this.this$0.coverGoneAt = jElapsedRealtime;
                    }
                    if (jElapsedRealtime - this.this$0.coverGoneAt > 800) {
                        this.this$0.coversOff();
                        return;
                    }
                }
            } catch (Exception unused) {
            }
            try {
                GuardAccessibility guardAccessibility2 = this.this$0;
                listEmptyList = guardAccessibility2.dangerRects(guardAccessibility2.coverPkg);
            } catch (Exception unused2) {
                listEmptyList = CollectionsKt.emptyList();
            }
            this.this$0.placeCovers(listEmptyList);
            this.this$0.main.postDelayed(this, 100L);
        }
    };

    /* JADX INFO: compiled from: GuardAccessibility.kt */
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;

        static {
            int[] iArr = new int[Rules.Kind.values().length];
            try {
                iArr[Rules.Kind.SYSTEM.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[Rules.Kind.ALLOWED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[Rules.Kind.SETTINGS.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[Rules.Kind.BLOCKED.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[Policy.State.values().length];
            try {
                iArr2[Policy.State.TEST.ordinal()] = 1;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr2[Policy.State.NIGHT_ONLY.ordinal()] = 2;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr2[Policy.State.NIGHT_LOCK.ordinal()] = 3;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr2[Policy.State.NIGHT_REPORT.ordinal()] = 4;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                iArr2[Policy.State.NORMAL.ordinal()] = 5;
            } catch (NoSuchFieldError unused9) {
            }
            $EnumSwitchMapping$1 = iArr2;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean addShield$lambda$18(View view, MotionEvent motionEvent) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean placeCovers$lambda$29$lambda$28(View view, MotionEvent motionEvent) {
        return true;
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onInterrupt() {
    }

    /* JADX INFO: compiled from: GuardAccessibility.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final boolean getRunning() {
            return GuardAccessibility.running;
        }

        public final void setRunning(boolean z) {
            GuardAccessibility.running = z;
        }
    }

    @Override // android.accessibilityservice.AccessibilityService
    protected void onServiceConnected() {
        running = true;
        try {
            AccessibilityServiceInfo serviceInfo = getServiceInfo();
            if (serviceInfo != null) {
                serviceInfo.notificationTimeout = 0L;
                setServiceInfo(serviceInfo);
            }
        } catch (Exception unused) {
        }
        this.main.removeCallbacks(this.recheck);
        this.main.postDelayed(this.recheck, 15000L);
        Web.INSTANCE.setOnBlock(new Function4() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda12
            @Override // kotlin.jvm.functions.Function4
            public final Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
                return GuardAccessibility.onServiceConnected$lambda$2(this.f$0, (String) obj, (Web.Url) obj2, (String) obj3, ((Boolean) obj4).booleanValue());
            }
        });
        GuardAccessibility guardAccessibility = this;
        if (Store.INSTANCE.registered(guardAccessibility)) {
            if (Store.flag$default(Store.INSTANCE, guardAccessibility, "acc_off", false, 4, null)) {
                Store.INSTANCE.addEvent(guardAccessibility, "guard_on", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "FLARE switched back on");
            }
            Store.INSTANCE.setFlag(guardAccessibility, "acc_off", false);
            Reporter.soon$default(Reporter.INSTANCE, guardAccessibility, 0L, 2, null);
        }
        GuardService.INSTANCE.start(guardAccessibility);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit onServiceConnected$lambda$2(final GuardAccessibility guardAccessibility, final String pkg, final Web.Url u, final String why, final boolean z) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(u, "u");
        Intrinsics.checkNotNullParameter(why, "why");
        guardAccessibility.main.post(new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                GuardAccessibility.onServiceConnected$lambda$2$lambda$1(this.f$0, pkg, u, why, z);
            }
        });
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onServiceConnected$lambda$2$lambda$1(GuardAccessibility guardAccessibility, String str, Web.Url url, String str2, boolean z) {
        try {
            guardAccessibility.webBlock(str, url, str2, z);
        } catch (Exception unused) {
        }
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        running = false;
        shieldDown();
        coversOff();
        GuardAccessibility guardAccessibility = this;
        if (Store.INSTANCE.registered(guardAccessibility) && !Store.flag$default(Store.INSTANCE, guardAccessibility, "acc_off", false, 4, null)) {
            Store.INSTANCE.setFlag(guardAccessibility, "acc_off", true);
            Store.INSTANCE.addEvent(guardAccessibility, "guard_off", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Accessibility for FLARE was turned off");
            Reporter.INSTANCE.soon(guardAccessibility, 500L);
        }
        return super.onUnbind(intent);
    }

    @Override // android.app.Service
    public void onDestroy() {
        running = false;
        shieldDown();
        coversOff();
        this.main.removeCallbacks(this.recheck);
        this.main.removeCallbacks(this.settle);
        this.main.removeCallbacks(this.burstLook);
        this.main.removeCallbacks(this.panelLook);
        this.main.removeCallbacks(this.linkLook);
        super.onDestroy();
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onAccessibilityEvent(AccessibilityEvent e) {
        String string;
        String string2;
        if (e == null || !Store.INSTANCE.registered(this)) {
            return;
        }
        int eventType = e.getEventType();
        if (eventType == 32) {
            CharSequence packageName = e.getPackageName();
            if (packageName == null || (string = packageName.toString()) == null) {
                return;
            }
            if (Intrinsics.areEqual(string, getPackageName()) && this.clock.getShowing()) {
                return;
            }
            if (Rules.INSTANCE.getSETTINGS().contains(string)) {
                preShield(string);
            }
            onForeground(string);
            return;
        }
        if (eventType == 2048) {
            CharSequence packageName2 = e.getPackageName();
            if (packageName2 == null || (string2 = packageName2.toString()) == null || !isSettingsPkg(string2)) {
                return;
            }
            scanSettings(string2);
            return;
        }
        if (eventType != 4194304) {
            return;
        }
        checkWindows();
        panelSoon$default(this, false, 1, null);
        if (this.watchingContent && this.scanPkg.length() > 0) {
            scanSettings(this.scanPkg);
        }
        if (this.coverPkg.length() > 0) {
            this.main.removeCallbacks(this.coverTick);
            this.main.post(this.coverTick);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onForeground(String pkg) {
        GuardAccessibility guardAccessibility = this;
        if (Rules.INSTANCE.stopPanels(guardAccessibility).contains(pkg)) {
            panelSoon(true);
        }
        Rules.Kind kindClassify = Rules.INSTANCE.classify(guardAccessibility, pkg);
        watchContent(kindClassify == Rules.Kind.SETTINGS);
        if (kindClassify != Rules.Kind.SETTINGS && Rules.INSTANCE.getSETTINGS().contains(pkg) && this.clock.getShowing() && !this.clock.getHard()) {
            shieldDown();
        }
        int i = WhenMappings.$EnumSwitchMapping$0[kindClassify.ordinal()];
        if (i == 1) {
            if (isHome(pkg)) {
                Reporter.INSTANCE.setCurrent(TuplesKt.to(pkg, "Home screen"));
                onHome(pkg);
                return;
            }
            return;
        }
        if (i == 2) {
            Reporter.INSTANCE.setCurrent(TuplesKt.to(pkg, Rules.INSTANCE.label(guardAccessibility, pkg)));
            linkSoon();
            onAllowed(pkg);
            if (Web.INSTANCE.watches(guardAccessibility, pkg)) {
                Web.INSTANCE.start(this);
                return;
            }
            return;
        }
        if (i == 3) {
            Reporter.INSTANCE.setCurrent(TuplesKt.to(pkg, Rules.INSTANCE.label(guardAccessibility, pkg)));
            if (!Rules.INSTANCE.getSETTINGS().contains(pkg)) {
                preShield(pkg);
            }
            burst(pkg);
            return;
        }
        if (i != 4) {
            throw new NoWhenBranchMatchedException();
        }
        Reporter.INSTANCE.setCurrent(TuplesKt.to(pkg, Rules.INSTANCE.label(guardAccessibility, pkg)));
        linkSoon();
        onBlocked(pkg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void linkLook$lambda$5(GuardAccessibility guardAccessibility) {
        try {
            Link.INSTANCE.look(guardAccessibility, 5000L);
        } catch (Exception unused) {
        }
    }

    private final void linkSoon() {
        this.main.removeCallbacks(this.linkLook);
        this.main.postDelayed(this.linkLook, 3000L);
    }

    private final void onHome(String pkg) {
        GuardAccessibility guardAccessibility = this;
        if (Store.INSTANCE.isPaused(guardAccessibility) || Intrinsics.areEqual(Store.INSTANCE.mode(guardAccessibility), "report") || Policy.now$default(Policy.INSTANCE, guardAccessibility, 0L, 2, null).getState() != Policy.State.NIGHT_LOCK) {
            return;
        }
        showLock();
    }

    private final void onAllowed(String pkg) {
        String str;
        String str2;
        GuardAccessibility guardAccessibility = this;
        if (Store.INSTANCE.isPaused(guardAccessibility)) {
            return;
        }
        String strLabel = Rules.INSTANCE.label(guardAccessibility, pkg);
        Policy.Now nowNow$default = Policy.now$default(Policy.INSTANCE, guardAccessibility, 0L, 2, null);
        int i = WhenMappings.$EnumSwitchMapping$1[nowNow$default.getState().ordinal()];
        if (i == 1 || i == 2) {
            if (!Policy.INSTANCE.isLockApp(strLabel, pkg, Policy.INSTANCE.lockNames(guardAccessibility))) {
                if (nowNow$default.getState() == Policy.State.TEST) {
                    String title = nowNow$default.getTitle();
                    if (title == null || (str2 = " (" + title + ")") == null) {
                        str2 = "";
                    }
                    str = "during the Ignite test" + str2;
                } else {
                    str = "night hours — only Ignite";
                }
                String str3 = str;
                if (Intrinsics.areEqual(Store.INSTANCE.mode(guardAccessibility), "report")) {
                    note(pkg, strLabel, nowNow$default.getState() == Policy.State.TEST ? "opened" : "night", str3 + " (not closed)");
                    return;
                } else {
                    bounce$default(this, pkg, strLabel, "blocked", str3, nowNow$default.getState(), false, 32, null);
                    return;
                }
            }
        } else {
            if (i == 3) {
                if (Intrinsics.areEqual(Store.INSTANCE.mode(guardAccessibility), "report")) {
                    note(pkg, strLabel, "night", "night hours (not closed)");
                    return;
                } else {
                    bounce$default(this, pkg, strLabel, "night", "night hours — tablet locked", nowNow$default.getState(), false, 32, null);
                    return;
                }
            }
            if (i == 4) {
                note(pkg, strLabel, "night", "used during night hours");
            } else if (i != 5) {
                throw new NoWhenBranchMatchedException();
            }
        }
        if (nowNow$default.getState() != Policy.State.TEST) {
            checkLimit(pkg, strLabel);
        }
    }

    private final void checkLimit(String pkg, String label) {
        GuardAccessibility guardAccessibility = this;
        Integer num = Policy.INSTANCE.limits(guardAccessibility).get(pkg);
        if (num != null) {
            int iIntValue = num.intValue();
            if (Collect.INSTANCE.fgToday(guardAccessibility, pkg) < ((long) iIntValue) * OffLock.BREAK_BLIND_MS) {
                return;
            }
            String str = "daily limit of " + iIntValue + " min reached";
            if (Intrinsics.areEqual(Store.INSTANCE.mode(guardAccessibility), "report")) {
                String str2 = "limit:" + pkg + ":" + Util.INSTANCE.today();
                if (Store.flag$default(Store.INSTANCE, guardAccessibility, str2, false, 4, null)) {
                    return;
                }
                Store.INSTANCE.setFlag(guardAccessibility, str2, true);
                Store.INSTANCE.addEvent(guardAccessibility, "limit", pkg, label, str + " (not closed)");
                Reporter.soon$default(Reporter.INSTANCE, guardAccessibility, 0L, 2, null);
                return;
            }
            bounce$default(this, pkg, label, "limit", str, Policy.State.NORMAL, false, 32, null);
        }
    }

    private final void note(String pkg, String label, String kind, String detail) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        Long l = this.lastNight.get(pkg);
        if (jElapsedRealtime - (l != null ? l.longValue() : -600000L) < 600000) {
            return;
        }
        this.lastNight.put(pkg, Long.valueOf(jElapsedRealtime));
        GuardAccessibility guardAccessibility = this;
        Store.INSTANCE.addEvent(guardAccessibility, kind, pkg, label, detail);
        Reporter.soon$default(Reporter.INSTANCE, guardAccessibility, 0L, 2, null);
    }

    private final void showLock() {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - this.lastLockAt < 1500) {
            return;
        }
        this.lastLockAt = jElapsedRealtime;
        try {
            startActivity(new Intent(this, (Class<?>) LockActivity.class).addFlags(268435456));
        } catch (Exception unused) {
        }
    }

    private final boolean isHome(String pkg) {
        ActivityInfo activityInfo;
        ResolveInfo resolveInfoResolveActivity = getPackageManager().resolveActivity(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.HOME"), 0);
        return Intrinsics.areEqual((resolveInfoResolveActivity == null || (activityInfo = resolveInfoResolveActivity.activityInfo) == null) ? null : activityInfo.packageName, pkg);
    }

    private final void onBlocked(String pkg) {
        String str;
        String str2;
        GuardAccessibility guardAccessibility = this;
        if (Store.INSTANCE.isPaused(guardAccessibility)) {
            return;
        }
        String strLabel = Rules.INSTANCE.label(guardAccessibility, pkg);
        Policy.Now nowNow$default = Policy.now$default(Policy.INSTANCE, guardAccessibility, 0L, 2, null);
        int i = WhenMappings.$EnumSwitchMapping$1[nowNow$default.getState().ordinal()];
        if (i == 1) {
            String title = nowNow$default.getTitle();
            if (title == null || (str = " (" + title + ")") == null) {
                str = "";
            }
            str2 = "during the Ignite test" + str;
        } else if (i == 2 || i == 3 || i == 4) {
            str2 = "night hours";
        } else {
            if (i != 5) {
                throw new NoWhenBranchMatchedException();
            }
            str2 = null;
        }
        String str3 = str2;
        if (Intrinsics.areEqual(Store.INSTANCE.mode(guardAccessibility), "report")) {
            Store.INSTANCE.addEvent(guardAccessibility, (nowNow$default.getState() == Policy.State.NORMAL || nowNow$default.getState() == Policy.State.TEST) ? "opened" : "night", pkg, strLabel, str3);
            Reporter.soon$default(Reporter.INSTANCE, guardAccessibility, 0L, 2, null);
        } else {
            bounce$default(this, pkg, strLabel, "blocked", str3, nowNow$default.getState(), false, 32, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void settle$lambda$8(GuardAccessibility guardAccessibility) {
        guardAccessibility.lastScanAt = SystemClock.elapsedRealtime();
        guardAccessibility.scanNow(guardAccessibility.scanPkg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void burstLook$lambda$9(GuardAccessibility guardAccessibility) {
        guardAccessibility.lastScanAt = SystemClock.elapsedRealtime();
        guardAccessibility.scanNow(guardAccessibility.scanPkg);
    }

    private final void burst(String pkg) {
        if (paused()) {
            return;
        }
        this.scanPkg = pkg;
        this.main.removeCallbacks(this.burstLook);
        this.main.removeCallbacks(this.settle);
        this.lastScanAt = SystemClock.elapsedRealtime();
        if (scanNow(pkg)) {
            return;
        }
        for (long j : ShieldClock.INSTANCE.getBURST()) {
            if (j > 0) {
                this.main.postDelayed(this.burstLook, j);
            }
        }
    }

    private final void scanSettings(String pkg) {
        if (paused()) {
            return;
        }
        this.scanPkg = pkg;
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        this.clock.quiet(jElapsedRealtime);
        this.main.removeCallbacks(this.settle);
        if (jElapsedRealtime - this.lastScanAt < 100) {
            this.main.postDelayed(this.settle, 110L);
            return;
        }
        this.lastScanAt = jElapsedRealtime;
        if (scanNow(pkg)) {
            return;
        }
        this.main.postDelayed(this.settle, 350L);
    }

    private final boolean scanNow(String pkg) {
        String strScanFind;
        if (pkg.length() == 0 || paused() || (strScanFind = scanFind(pkg)) == null) {
            return false;
        }
        locked(pkg, strScanFind);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String scanFind(String pkg) {
        AccessibilityNodeInfo rootInActiveWindow;
        AccessibilityNodeInfo root;
        try {
            ArrayList arrayList = new ArrayList();
            try {
                rootInActiveWindow = getRootInActiveWindow();
            } catch (Exception unused) {
                rootInActiveWindow = null;
            }
            if (rootInActiveWindow != null) {
                CharSequence packageName = rootInActiveWindow.getPackageName();
                if (Intrinsics.areEqual(packageName != null ? packageName.toString() : null, pkg)) {
                    arrayList.add(rootInActiveWindow);
                }
            }
            for (AccessibilityWindowInfo accessibilityWindowInfo : appWindows()) {
                if (accessibilityWindowInfo.getType() == 1 || accessibilityWindowInfo.getType() == 3) {
                    try {
                        root = accessibilityWindowInfo.getRoot();
                    } catch (Exception unused2) {
                        root = null;
                    }
                    if (root != null) {
                        CharSequence packageName2 = root.getPackageName();
                        if (Intrinsics.areEqual(packageName2 != null ? packageName2.toString() : null, pkg)) {
                            arrayList.add(root);
                        }
                    }
                }
            }
            if (!arrayList.isEmpty() && Updater.INSTANCE.windowOpen(this)) {
                ArrayList arrayList2 = arrayList;
                if (!(arrayList2 instanceof Collection) || !arrayList2.isEmpty()) {
                    Iterator it = arrayList2.iterator();
                    while (it.hasNext()) {
                        if (!Rules.INSTANCE.updatePageOk(pkg, pageTexts((AccessibilityNodeInfo) it.next()))) {
                        }
                    }
                }
                return null;
            }
            Iterator it2 = arrayList.iterator();
            Intrinsics.checkNotNullExpressionValue(it2, "iterator(...)");
            while (it2.hasNext()) {
                Object next = it2.next();
                Intrinsics.checkNotNullExpressionValue(next, "next(...)");
                AccessibilityNodeInfo accessibilityNodeInfo = (AccessibilityNodeInfo) next;
                List<AccessibilityNodeInfo> listFindAccessibilityNodeInfosByText = accessibilityNodeInfo.findAccessibilityNodeInfosByText(Rules.APP_NAME);
                Intrinsics.checkNotNullExpressionValue(listFindAccessibilityNodeInfosByText, "findAccessibilityNodeInfosByText(...)");
                List<AccessibilityNodeInfo> list = listFindAccessibilityNodeInfosByText;
                if (!(list instanceof Collection) || !list.isEmpty()) {
                    for (AccessibilityNodeInfo accessibilityNodeInfo2 : list) {
                        if (Rules.INSTANCE.isOwnName(accessibilityNodeInfo2.getText()) || Rules.INSTANCE.isOwnName(accessibilityNodeInfo2.getContentDescription())) {
                            return hasStopButton(accessibilityNodeInfo) ? "Tried to force stop / uninstall FLARE (its App info page)" : "Settings page with “FLARE”";
                        }
                    }
                }
            }
            Iterator it3 = arrayList.iterator();
            Intrinsics.checkNotNullExpressionValue(it3, "iterator(...)");
            while (it3.hasNext()) {
                Object next2 = it3.next();
                Intrinsics.checkNotNullExpressionValue(next2, "next(...)");
                AccessibilityNodeInfo accessibilityNodeInfo3 = (AccessibilityNodeInfo) next2;
                for (String str : Rules.INSTANCE.tamperWords(this)) {
                    Intrinsics.checkNotNullExpressionValue(str, "next(...)");
                    String str2 = str;
                    List<AccessibilityNodeInfo> listFindAccessibilityNodeInfosByText2 = accessibilityNodeInfo3.findAccessibilityNodeInfosByText(str2);
                    Intrinsics.checkNotNullExpressionValue(listFindAccessibilityNodeInfosByText2, "findAccessibilityNodeInfosByText(...)");
                    if (!listFindAccessibilityNodeInfosByText2.isEmpty()) {
                        return "Settings page with “" + str2 + "”";
                    }
                }
            }
        } catch (Exception unused3) {
        }
        return null;
    }

    /*  JADX ERROR: NullPointerException in pass: BlockProcessor
        java.lang.NullPointerException: Cannot invoke "jadx.core.dex.nodes.BlockNode.getPredecessors()" because "to" is null
        	at jadx.core.dex.visitors.blocks.BlockSplitter.connect(BlockSplitter.java:159)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.connectSplittersAndHandlers(BlockExceptionHandler.java:501)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.wrapBlocksWithTryCatch(BlockExceptionHandler.java:382)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.connectExcHandlers(BlockExceptionHandler.java:91)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.process(BlockExceptionHandler.java:62)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.independentBlockTreeMod(BlockProcessor.java:422)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.processBlocksTree(BlockProcessor.java:57)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.visit(BlockProcessor.java:50)
        */
    private final List<String> pageTexts(android.view.accessibility.AccessibilityNodeInfo root) {
        ArrayList<String> out = new ArrayList<>();
        if (root == null) {
            return out;
        }
        kotlin.collections.ArrayDeque<android.view.accessibility.AccessibilityNodeInfo> stack = new kotlin.collections.ArrayDeque<>();
        stack.addLast(root);
        int visited = 0;
        while (!stack.isEmpty() && visited < 300) {
            android.view.accessibility.AccessibilityNodeInfo node = stack.removeLast();
            visited++;
            CharSequence txt = node.getText();
            if (txt != null) {
                String s = txt.toString();
                if (!StringsKt.isBlank(s)) {
                    out.add(s);
                }
            }
            CharSequence desc = node.getContentDescription();
            if (desc != null) {
                String s = desc.toString();
                if (!StringsKt.isBlank(s)) {
                    out.add(s);
                }
            }
            for (int i = node.getChildCount() - 1; i >= 0; i--) {
                try {
                    android.view.accessibility.AccessibilityNodeInfo child = node.getChild(i);
                    if (child != null) {
                        stack.addLast(child);
                    }
                } catch (Exception unused) {
                }
            }
        }
        return out;
    }

    private final void locked(String pkg, String detail) {
        this.main.removeCallbacks(this.burstLook);
        this.main.removeCallbacks(this.settle);
        this.lockPkg = pkg;
        this.lockPanel = false;
        if (this.clock.lock(SystemClock.elapsedRealtime())) {
            shieldUp(true, pkg);
        } else {
            coversOn(pkg);
        }
        bounce$default(this, pkg, Rules.INSTANCE.label(this, pkg), "tamper", detail, null, false, 48, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean paused() {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - this.pausedAt > 400) {
            this.pausedV = Store.INSTANCE.isPaused(this);
            this.pausedAt = jElapsedRealtime;
        }
        return this.pausedV;
    }

    private final boolean isSettingsPkg(String pkg) {
        if (Rules.INSTANCE.getSETTINGS().contains(pkg)) {
            return true;
        }
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - this.setPkgsAt > 3000) {
            this.setPkgs = Rules.INSTANCE.settingsPkgs(this);
            this.setPkgsAt = jElapsedRealtime;
        }
        return this.setPkgs.contains(pkg);
    }

    private final void preShield(String pkg) {
        if (!paused() && this.clock.soft(SystemClock.elapsedRealtime())) {
            shieldUp(false, pkg);
        }
    }

    private final void shieldUp(boolean hard, final String pkg) {
        try {
            if (this.shields.isEmpty()) {
                addShield(0, hard);
            }
            for (Pair<WindowManager, View> pair : this.shields.values()) {
                Intrinsics.checkNotNullExpressionValue(pair, "next(...)");
                paint(pair.component2(), hard);
            }
        } catch (Exception unused) {
        }
        if (pkg != null && Build.VERSION.SDK_INT >= 30) {
            this.main.post(new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    GuardAccessibility.shieldUp$lambda$16(this.f$0, pkg);
                }
            });
        }
        this.main.removeCallbacks(this.shieldTick);
        this.main.postDelayed(this.shieldTick, 120L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void shieldUp$lambda$16(GuardAccessibility guardAccessibility, String str) {
        AccessibilityNodeInfo root;
        CharSequence packageName;
        try {
            if (guardAccessibility.clock.getShowing()) {
                for (AccessibilityWindowInfo accessibilityWindowInfo : guardAccessibility.appWindows()) {
                    int displayId = accessibilityWindowInfo.getDisplayId();
                    if (displayId != 0 && !guardAccessibility.shields.containsKey(Integer.valueOf(displayId)) && accessibilityWindowInfo.getType() == 1) {
                        String string = null;
                        try {
                            root = accessibilityWindowInfo.getRoot();
                        } catch (Exception unused) {
                            root = null;
                        }
                        if (root != null && (packageName = root.getPackageName()) != null) {
                            string = packageName.toString();
                        }
                        if (Intrinsics.areEqual(string, str)) {
                            guardAccessibility.addShield(displayId, guardAccessibility.clock.getHard());
                        }
                    }
                }
            }
        } catch (Exception unused2) {
        }
    }

    private final void addShield(int displayId, boolean hard) {
        GuardAccessibility guardAccessibilityCreateDisplayContext;
        try {
            if (displayId == 0) {
                guardAccessibilityCreateDisplayContext = this;
            } else {
                Object systemService = getSystemService("display");
                Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.hardware.display.DisplayManager");
                Display display = ((DisplayManager) systemService).getDisplay(displayId);
                if (display == null) {
                    return;
                }
                guardAccessibilityCreateDisplayContext = createDisplayContext(display);
                Intrinsics.checkNotNull(guardAccessibilityCreateDisplayContext);
            }
            Object systemService2 = guardAccessibilityCreateDisplayContext.getSystemService("window");
            Intrinsics.checkNotNull(systemService2, "null cannot be cast to non-null type android.view.WindowManager");
            WindowManager windowManager = (WindowManager) systemService2;
            FrameLayout frameLayout = new FrameLayout(guardAccessibilityCreateDisplayContext);
            TextView textView = new TextView(guardAccessibilityCreateDisplayContext);
            textView.setText("🔒  This is locked on MGE tablets.\nReported to the Centre head.");
            textView.setTextColor(-1);
            textView.setTextSize(22.0f);
            textView.setGravity(17);
            textView.setLineSpacing(0.0f, 1.3f);
            textView.setPadding(48, 48, 48, 48);
            frameLayout.addView(textView, new FrameLayout.LayoutParams(-1, -1));
            frameLayout.setOnTouchListener(new View.OnTouchListener() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda2
                @Override // android.view.View.OnTouchListener
                public final boolean onTouch(View view, MotionEvent motionEvent) {
                    return GuardAccessibility.addShield$lambda$18(view, motionEvent);
                }
            });
            frameLayout.setImportantForAccessibility(4);
            paint(frameLayout, hard);
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, 2032, 776, -3);
            layoutParams.gravity = 8388659;
            layoutParams.setTitle("Tablet lock");
            if (Build.VERSION.SDK_INT >= 28) {
                layoutParams.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30 ? 3 : 1;
            }
            if (Build.VERSION.SDK_INT >= 30) {
                layoutParams.setFitInsetsTypes(0);
            }
            windowManager.addView(frameLayout, layoutParams);
            this.shields.put(Integer.valueOf(displayId), TuplesKt.to(windowManager, frameLayout));
        } catch (Exception unused) {
        }
    }

    private final void paint(View v, boolean hard) {
        View childAt;
        v.setBackgroundColor(hard ? -233826270 : 0);
        FrameLayout frameLayout = v instanceof FrameLayout ? (FrameLayout) v : null;
        if (frameLayout == null || (childAt = frameLayout.getChildAt(0)) == null) {
            return;
        }
        childAt.setVisibility(hard ? 0 : 4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void shieldDown() {
        this.main.removeCallbacks(this.shieldTick);
        this.clock.hide();
        for (Pair<WindowManager, View> pair : this.shields.values()) {
            Intrinsics.checkNotNullExpressionValue(pair, "next(...)");
            Pair<WindowManager, View> pair2 = pair;
            try {
                pair2.component1().removeViewImmediate(pair2.component2());
            } catch (Exception unused) {
            }
        }
        this.shields.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean screenOn() {
        try {
            Object systemService = getSystemService("power");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
            return ((PowerManager) systemService).isInteractive();
        } catch (Exception unused) {
            return true;
        }
    }

    private final boolean hasStopButton(AccessibilityNodeInfo root) {
        try {
            List<String> listStopWords = Rules.INSTANCE.stopWords(this);
            List listDistinct = CollectionsKt.distinct(CollectionsKt.plus((Collection) CollectionsKt.listOf((Object[]) new String[]{"Stop", "Force stop", "End"}), (Iterable) listStopWords));
            ArrayList arrayList = new ArrayList();
            Iterator it = listDistinct.iterator();
            while (it.hasNext()) {
                List<AccessibilityNodeInfo> listFindAccessibilityNodeInfosByText = root.findAccessibilityNodeInfosByText((String) it.next());
                Intrinsics.checkNotNullExpressionValue(listFindAccessibilityNodeInfosByText, "findAccessibilityNodeInfosByText(...)");
                CollectionsKt.addAll(arrayList, listFindAccessibilityNodeInfosByText);
            }
            ArrayList<AccessibilityNodeInfo> arrayList2 = arrayList;
            if ((arrayList2 instanceof Collection) && arrayList2.isEmpty()) {
                return false;
            }
            for (AccessibilityNodeInfo accessibilityNodeInfo : arrayList2) {
                if (Rules.INSTANCE.isStopButton(accessibilityNodeInfo.getText(), listStopWords) || Rules.INSTANCE.isStopButton(accessibilityNodeInfo.getContentDescription(), listStopWords)) {
                    return true;
                }
            }
            return false;
        } catch (Exception unused) {
            return false;
        }
    }

    static /* synthetic */ void panelSoon$default(GuardAccessibility guardAccessibility, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        guardAccessibility.panelSoon(z);
    }

    private final void panelSoon(boolean force) {
        if (Store.INSTANCE.isPaused(this)) {
            return;
        }
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (force || jElapsedRealtime - this.lastPanelAt >= 500) {
            this.lastPanelAt = jElapsedRealtime;
            this.main.removeCallbacks(this.panelLook);
            for (long j : ShieldClock.INSTANCE.getPANEL_LOOKS()) {
                this.main.postDelayed(this.panelLook, j);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void checkStopPanel() {
        if (!Store.INSTANCE.isPaused(this) && panelFound()) {
            closePanel();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean panelFound() {
        AccessibilityNodeInfo root;
        CharSequence packageName;
        String string;
        try {
            Set<String> setStopPanels = Rules.INSTANCE.stopPanels(this);
            Iterator<AccessibilityWindowInfo> it = appWindows().iterator();
            while (it.hasNext()) {
                try {
                    root = it.next().getRoot();
                } catch (Exception unused) {
                    root = null;
                }
                if (root != null && (packageName = root.getPackageName()) != null && (string = packageName.toString()) != null && setStopPanels.contains(string)) {
                    List<AccessibilityNodeInfo> listFindAccessibilityNodeInfosByText = root.findAccessibilityNodeInfosByText(Rules.APP_NAME);
                    Intrinsics.checkNotNullExpressionValue(listFindAccessibilityNodeInfosByText, "findAccessibilityNodeInfosByText(...)");
                    List<AccessibilityNodeInfo> list = listFindAccessibilityNodeInfosByText;
                    if (!(list instanceof Collection) || !list.isEmpty()) {
                        for (AccessibilityNodeInfo accessibilityNodeInfo : list) {
                            if (Rules.INSTANCE.isOwnName(accessibilityNodeInfo.getText()) || Rules.INSTANCE.isOwnName(accessibilityNodeInfo.getContentDescription())) {
                                if (!hasStopButton(root)) {
                                    break;
                                }
                                return true;
                            }
                        }
                    }
                }
            }
            return false;
        } catch (Exception unused2) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void closePanel() {
        this.main.removeCallbacks(this.panelLook);
        this.lockPanel = true;
        if (this.clock.lock(SystemClock.elapsedRealtime())) {
            shieldUp(true, null);
        }
        performGlobalAction(1);
        this.main.postDelayed(new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                GuardAccessibility.closePanel$lambda$23(this.f$0);
            }
        }, 200L);
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - this.lastPanelReport > 5000) {
            this.lastPanelReport = jElapsedRealtime;
            GuardAccessibility guardAccessibility = this;
            Store.INSTANCE.addEvent(guardAccessibility, "tamper", "com.android.systemui", "Quick panel", "Tried to stop FLARE from the quick panel (Active apps)");
            Reporter.soon$default(Reporter.INSTANCE, guardAccessibility, 0L, 2, null);
        }
        if (jElapsedRealtime - this.lastToastAt > OffLock.OTHER_GRACE_MS) {
            this.lastToastAt = jElapsedRealtime;
            Toast.makeText(this, "FLARE can't be stopped on MGE tablets. Reported to the Centre head.", 1).show();
        }
        this.main.postDelayed(new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.checkStopPanel();
            }
        }, 900L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void closePanel$lambda$23(GuardAccessibility guardAccessibility) {
        if (Build.VERSION.SDK_INT >= 31) {
            guardAccessibility.performGlobalAction(15);
        } else {
            guardAccessibility.performGlobalAction(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void coversOn(String pkg) {
        if (pkg.length() == 0 || paused()) {
            return;
        }
        this.coverPkg = pkg;
        this.coverGoneAt = 0L;
        this.main.removeCallbacks(this.coverTick);
        this.main.post(this.coverTick);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void coversOff() {
        this.main.removeCallbacks(this.coverTick);
        this.coverPkg = "";
        for (Pair<WindowManager, View> pair : this.covers.values()) {
            Intrinsics.checkNotNullExpressionValue(pair, "next(...)");
            Pair<WindowManager, View> pair2 = pair;
            try {
                pair2.component1().removeViewImmediate(pair2.component2());
            } catch (Exception unused) {
            }
        }
        this.covers.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:40:0x0103  */
    /* JADX WARN: Code duplicated, block: B:50:0x0123  */
    public final List<Pair<Integer, Rect>> dangerRects(String pkg) {
        AccessibilityNodeInfo root;
        AccessibilityNodeInfo parent;
        int i;
        Rect rect;
        ArrayList arrayList = new ArrayList();
        GuardAccessibility guardAccessibility = this;
        List<String> listStopWords = Rules.INSTANCE.stopWords(guardAccessibility);
        float f = getResources().getDisplayMetrics().density;
        for (AccessibilityWindowInfo accessibilityWindowInfo : appWindows()) {
            if (accessibilityWindowInfo.getType() == 1 || accessibilityWindowInfo.getType() == 3) {
                try {
                    root = accessibilityWindowInfo.getRoot();
                } catch (Exception unused) {
                    root = null;
                }
                if (root != null) {
                    CharSequence packageName = root.getPackageName();
                    if (Intrinsics.areEqual(packageName != null ? packageName.toString() : null, pkg)) {
                        int displayId = Build.VERSION.SDK_INT >= 30 ? accessibilityWindowInfo.getDisplayId() : 0;
                        Rect rect2 = new Rect();
                        accessibilityWindowInfo.getBoundsInScreen(rect2);
                        Pair<Integer, Integer> pairScreenSize = Rules.INSTANCE.screenSize(guardAccessibility, displayId);
                        if (Rules.INSTANCE.isFloating(rect2.width(), rect2.height(), pairScreenSize.getFirst().intValue(), pairScreenSize.getSecond().intValue())) {
                            int i2 = (int) (14 * f);
                            arrayList.add(TuplesKt.to(Integer.valueOf(displayId), new Rect(rect2.left - i2, rect2.top - ((int) (48 * f)), rect2.right + i2, rect2.bottom + i2)));
                        } else {
                            ArrayDeque arrayDeque = new ArrayDeque();
                            arrayDeque.add(root);
                            int i3 = 0;
                            while (!arrayDeque.isEmpty() && i3 < 600) {
                                AccessibilityNodeInfo accessibilityNodeInfo = (AccessibilityNodeInfo) arrayDeque.removeLast();
                                i3++;
                                if (!accessibilityNodeInfo.isCheckable() || !accessibilityNodeInfo.isEnabled()) {
                                    List<String> list = listStopWords;
                                    if (Rules.INSTANCE.isDangerButton(accessibilityNodeInfo.getText(), list) || Rules.INSTANCE.isDangerButton(accessibilityNodeInfo.getContentDescription(), list)) {
                                        parent = accessibilityNodeInfo;
                                        for (i = 0; parent != null && !parent.isClickable() && !parent.isCheckable() && i < 3; i++) {
                                            parent = parent.getParent();
                                        }
                                        rect = new Rect();
                                        if (parent == null) {
                                            parent = accessibilityNodeInfo;
                                        }
                                        parent.getBoundsInScreen(rect);
                                        if (rect.width() > 4 && rect.height() > 4) {
                                            arrayList.add(TuplesKt.to(Integer.valueOf(displayId), rect));
                                        }
                                    }
                                } else {
                                    parent = accessibilityNodeInfo;
                                    while (parent != null) {
                                        parent = parent.getParent();
                                    }
                                    rect = new Rect();
                                    if (parent == null) {
                                        parent = accessibilityNodeInfo;
                                    }
                                    parent.getBoundsInScreen(rect);
                                    if (rect.width() > 4) {
                                        arrayList.add(TuplesKt.to(Integer.valueOf(displayId), rect));
                                    }
                                }
                                int childCount = accessibilityNodeInfo.getChildCount();
                                for (int i4 = 0; i4 < childCount; i4++) {
                                    AccessibilityNodeInfo child = accessibilityNodeInfo.getChild(i4);
                                    if (child != null) {
                                        arrayDeque.add(child);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:30:0x0199 A[Catch: Exception -> 0x00d3, TryCatch #1 {Exception -> 0x00d3, blocks: (B:23:0x0107, B:28:0x0126, B:30:0x0199, B:34:0x01a0, B:35:0x01a2, B:37:0x01a6, B:38:0x01aa, B:24:0x010b, B:27:0x011f), top: B:45:0x0107 }] */
    /* JADX WARN: Code duplicated, block: B:32:0x019d  */
    /* JADX WARN: Code duplicated, block: B:33:0x019f  */
    /* JADX WARN: Code duplicated, block: B:37:0x01a6 A[Catch: Exception -> 0x00d3, TryCatch #1 {Exception -> 0x00d3, blocks: (B:23:0x0107, B:28:0x0126, B:30:0x0199, B:34:0x01a0, B:35:0x01a2, B:37:0x01a6, B:38:0x01aa, B:24:0x010b, B:27:0x011f), top: B:45:0x0107 }] */
    public final void placeCovers(List<Pair<Integer, Rect>> rects) {
        GuardAccessibility guardAccessibilityCreateDisplayContext;
        WindowManager.LayoutParams layoutParams;
        int i;
        Pair<WindowManager, View> pairRemove;
        int i2 = (int) (6 * getResources().getDisplayMetrics().density);
        List<Pair<Integer, Rect>> list = rects;
        LinkedHashMap linkedHashMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(list, 10)), 16));
        for (Object obj : list) {
            Pair pair = (Pair) obj;
            int iIntValue = ((Number) pair.component1()).intValue();
            Rect rect = (Rect) pair.component2();
            linkedHashMap.put(iIntValue + ":" + rect.left + "," + rect.top + "," + rect.right + "," + rect.bottom, obj);
        }
        Set<String> setKeySet = this.covers.keySet();
        Intrinsics.checkNotNullExpressionValue(setKeySet, "<get-keys>(...)");
        for (Object obj2 : CollectionsKt.toList(setKeySet)) {
            Intrinsics.checkNotNullExpressionValue(obj2, "next(...)");
            String str = (String) obj2;
            if (!linkedHashMap.containsKey(str) && (pairRemove = this.covers.remove(str)) != null) {
                try {
                    pairRemove.component1().removeViewImmediate(pairRemove.component2());
                } catch (Exception unused) {
                }
            }
        }
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            String str2 = (String) entry.getKey();
            Pair pair2 = (Pair) entry.getValue();
            if (!this.covers.containsKey(str2)) {
                int iIntValue2 = ((Number) pair2.component1()).intValue();
                Rect rect2 = (Rect) pair2.component2();
                if (iIntValue2 == 0) {
                    try {
                        guardAccessibilityCreateDisplayContext = this;
                        Object systemService = guardAccessibilityCreateDisplayContext.getSystemService("window");
                        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.WindowManager");
                        WindowManager windowManager = (WindowManager) systemService;
                        TextView textView = new TextView(guardAccessibilityCreateDisplayContext);
                        textView.setText("🔒");
                        textView.setGravity(17);
                        textView.setTextSize(16.0f);
                        textView.setTextColor(-1);
                        textView.setBackgroundColor(-233826270);
                        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda7
                            @Override // android.view.View.OnTouchListener
                            public final boolean onTouch(View view, MotionEvent motionEvent) {
                                return GuardAccessibility.placeCovers$lambda$29$lambda$28(view, motionEvent);
                            }
                        });
                        textView.setImportantForAccessibility(2);
                        int i3 = i2 * 2;
                        layoutParams = new WindowManager.LayoutParams(rect2.width() + i3, rect2.height() + i3, 2032, 776, -3);
                        layoutParams.gravity = 8388659;
                        layoutParams.x = rect2.left - i2;
                        layoutParams.y = rect2.top - i2;
                        layoutParams.setTitle("Tablet lock (button)");
                        if (Build.VERSION.SDK_INT >= 28) {
                            if (Build.VERSION.SDK_INT >= 30) {
                                i = 3;
                            } else {
                                i = 1;
                            }
                            layoutParams.layoutInDisplayCutoutMode = i;
                        }
                        if (Build.VERSION.SDK_INT >= 30) {
                            layoutParams.setFitInsetsTypes(0);
                        }
                        windowManager.addView(textView, layoutParams);
                        this.covers.put(str2, TuplesKt.to(windowManager, textView));
                    } catch (Exception unused2) {
                    }
                } else {
                    Object systemService2 = getSystemService("display");
                    Intrinsics.checkNotNull(systemService2, "null cannot be cast to non-null type android.hardware.display.DisplayManager");
                    Display display = ((DisplayManager) systemService2).getDisplay(iIntValue2);
                    if (display != null) {
                        guardAccessibilityCreateDisplayContext = createDisplayContext(display);
                        Intrinsics.checkNotNull(guardAccessibilityCreateDisplayContext);
                        Object systemService3 = guardAccessibilityCreateDisplayContext.getSystemService("window");
                        Intrinsics.checkNotNull(systemService3, "null cannot be cast to non-null type android.view.WindowManager");
                        WindowManager windowManager2 = (WindowManager) systemService3;
                        TextView textView2 = new TextView(guardAccessibilityCreateDisplayContext);
                        textView2.setText("🔒");
                        textView2.setGravity(17);
                        textView2.setTextSize(16.0f);
                        textView2.setTextColor(-1);
                        textView2.setBackgroundColor(-233826270);
                        textView2.setOnTouchListener(new View.OnTouchListener() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda7
                            @Override // android.view.View.OnTouchListener
                            public final boolean onTouch(View view, MotionEvent motionEvent) {
                                return GuardAccessibility.placeCovers$lambda$29$lambda$28(view, motionEvent);
                            }
                        });
                        textView2.setImportantForAccessibility(2);
                        int i4 = i2 * 2;
                        layoutParams = new WindowManager.LayoutParams(rect2.width() + i4, rect2.height() + i4, 2032, 776, -3);
                        layoutParams.gravity = 8388659;
                        layoutParams.x = rect2.left - i2;
                        layoutParams.y = rect2.top - i2;
                        layoutParams.setTitle("Tablet lock (button)");
                        if (Build.VERSION.SDK_INT >= 28) {
                            if (Build.VERSION.SDK_INT >= 30) {
                                i = 3;
                            } else {
                                i = 1;
                            }
                            layoutParams.layoutInDisplayCutoutMode = i;
                        }
                        if (Build.VERSION.SDK_INT >= 30) {
                            layoutParams.setFitInsetsTypes(0);
                        }
                        windowManager2.addView(textView2, layoutParams);
                        this.covers.put(str2, TuplesKt.to(windowManager2, textView2));
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void checkWindows() {
        AccessibilityNodeInfo root;
        CharSequence packageName;
        String string;
        GuardAccessibility guardAccessibility = this;
        if (Store.INSTANCE.isPaused(guardAccessibility) || Intrinsics.areEqual(Store.INSTANCE.mode(guardAccessibility), "report")) {
            return;
        }
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - this.lastWinAt < 500) {
            return;
        }
        this.lastWinAt = jElapsedRealtime;
        try {
            boolean zIsDex = Rules.INSTANCE.isDex(this);
            for (AccessibilityWindowInfo accessibilityWindowInfo : appWindows()) {
                if (accessibilityWindowInfo.getType() == 1 && (root = accessibilityWindowInfo.getRoot()) != null && (packageName = root.getPackageName()) != null && (string = packageName.toString()) != null && Rules.INSTANCE.classify(this, string) == Rules.Kind.BLOCKED) {
                    bounce$default(this, string, Rules.INSTANCE.label(this, string), "blocked", zIsDex ? "Samsung DeX window" : "split screen / pop-up", null, false, 48, null);
                    return;
                }
            }
        } catch (Exception unused) {
        }
    }

    private final List<AccessibilityWindowInfo> appWindows() {
        List<AccessibilityWindowInfo> listEmptyList;
        ArrayList windows;
        try {
            try {
                if (Build.VERSION.SDK_INT >= 30) {
                    SparseArray<List<AccessibilityWindowInfo>> windowsOnAllDisplays = getWindowsOnAllDisplays();
                    Intrinsics.checkNotNullExpressionValue(windowsOnAllDisplays, "getWindowsOnAllDisplays(...)");
                    IntRange intRangeUntil = RangesKt.until(0, windowsOnAllDisplays.size());
                    ArrayList arrayList = new ArrayList();
                    Iterator<Integer> it = intRangeUntil.iterator();
                    while (it.hasNext()) {
                        List<AccessibilityWindowInfo> listValueAt = windowsOnAllDisplays.valueAt(((IntIterator) it).nextInt());
                        Intrinsics.checkNotNullExpressionValue(listValueAt, "valueAt(...)");
                        CollectionsKt.addAll(arrayList, listValueAt);
                    }
                    windows = arrayList;
                } else {
                    windows = getWindows();
                }
                Intrinsics.checkNotNull(windows);
                return windows;
            } catch (Exception unused) {
                listEmptyList = getWindows();
                Intrinsics.checkNotNull(listEmptyList);
                return listEmptyList;
            }
        } catch (Exception unused2) {
            listEmptyList = CollectionsKt.emptyList();
            return listEmptyList;
        }
    }

    private final boolean onOtherDisplay(String pkg) {
        CharSequence packageName;
        try {
            if (Build.VERSION.SDK_INT < 30) {
                return false;
            }
            List<AccessibilityWindowInfo> listAppWindows = appWindows();
            if ((listAppWindows instanceof Collection) && listAppWindows.isEmpty()) {
                return false;
            }
            for (AccessibilityWindowInfo accessibilityWindowInfo : listAppWindows) {
                if (accessibilityWindowInfo.getType() == 1 && accessibilityWindowInfo.getDisplayId() != 0) {
                    AccessibilityNodeInfo root = accessibilityWindowInfo.getRoot();
                    if (Intrinsics.areEqual((root == null || (packageName = root.getPackageName()) == null) ? null : packageName.toString(), pkg)) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception unused) {
            return false;
        }
    }

    private final void closeFloating(final String pkg, final Function0<Unit> after) {
        if (clickClose(pkg)) {
            this.main.postDelayed(new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    after.invoke();
                }
            }, 400L);
            return;
        }
        final Ref.IntRef intRef = new Ref.IntRef();
        this.main.post(new Runnable() { // from class: com.mge.guard.GuardAccessibility$closeFloating$step$1
            @Override // java.lang.Runnable
            public void run() {
                CharSequence packageName;
                String string = null;
                try {
                    AccessibilityNodeInfo rootInActiveWindow = this.this$0.getRootInActiveWindow();
                    if (rootInActiveWindow != null && (packageName = rootInActiveWindow.getPackageName()) != null) {
                        string = packageName.toString();
                    }
                } catch (Exception unused) {
                }
                if (!Intrinsics.areEqual(string, pkg) || intRef.element >= 6 || this.this$0.clickClose(pkg)) {
                    after.invoke();
                    return;
                }
                intRef.element++;
                this.this$0.performGlobalAction(1);
                this.this$0.main.postDelayed(this, 300L);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean clickClose(String pkg) {
        AccessibilityNodeInfo root;
        try {
            for (AccessibilityWindowInfo accessibilityWindowInfo : appWindows()) {
                if (accessibilityWindowInfo.getType() == 1 && (root = accessibilityWindowInfo.getRoot()) != null) {
                    CharSequence packageName = root.getPackageName();
                    if (Intrinsics.areEqual(packageName != null ? packageName.toString() : null, pkg)) {
                        List<AccessibilityNodeInfo> listFindAccessibilityNodeInfosByViewId = root.findAccessibilityNodeInfosByViewId("android:id/close_window");
                        Intrinsics.checkNotNullExpressionValue(listFindAccessibilityNodeInfosByViewId, "findAccessibilityNodeInfosByViewId(...)");
                        List<AccessibilityNodeInfo> list = listFindAccessibilityNodeInfosByViewId;
                        List listListOf = CollectionsKt.listOf((Object[]) new String[]{"Close", "Close window", "Close app"});
                        ArrayList arrayList = new ArrayList();
                        Iterator it = listListOf.iterator();
                        while (it.hasNext()) {
                            List<AccessibilityNodeInfo> listFindAccessibilityNodeInfosByText = root.findAccessibilityNodeInfosByText((String) it.next());
                            Intrinsics.checkNotNullExpressionValue(listFindAccessibilityNodeInfosByText, "findAccessibilityNodeInfosByText(...)");
                            CollectionsKt.addAll(arrayList, listFindAccessibilityNodeInfosByText);
                        }
                        ArrayList arrayList2 = new ArrayList();
                        for (Object obj : arrayList) {
                            AccessibilityNodeInfo accessibilityNodeInfo = (AccessibilityNodeInfo) obj;
                            Intrinsics.checkNotNull(accessibilityNodeInfo);
                            if (isCloseButton(accessibilityNodeInfo)) {
                                arrayList2.add(obj);
                            }
                        }
                        for (AccessibilityNodeInfo parent : CollectionsKt.plus((Collection) list, (Iterable) arrayList2)) {
                            for (int i = 0; parent != null && !parent.isClickable() && i < 3; i++) {
                                parent = parent.getParent();
                            }
                            if (parent != null && parent.isClickable() && parent.performAction(16)) {
                                return true;
                            }
                        }
                    } else {
                        continue;
                    }
                }
            }
        } catch (Exception unused) {
        }
        return false;
    }

    private final boolean isCloseButton(AccessibilityNodeInfo n) {
        String string;
        String string2;
        List listListOf = CollectionsKt.listOf((Object[]) new CharSequence[]{n.getContentDescription(), n.getText()});
        ArrayList arrayList = new ArrayList();
        Iterator it = listListOf.iterator();
        while (true) {
            String lowerCase = null;
            if (!it.hasNext()) {
                break;
            }
            CharSequence charSequence = (CharSequence) it.next();
            if (charSequence != null && (string = charSequence.toString()) != null && (string2 = StringsKt.trim((CharSequence) string).toString()) != null) {
                lowerCase = string2.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            }
            if (lowerCase != null) {
                arrayList.add(lowerCase);
            }
        }
        ArrayList<String> arrayList2 = arrayList;
        if ((arrayList2 instanceof Collection) && arrayList2.isEmpty()) {
            return false;
        }
        for (String str : arrayList2) {
            if (Intrinsics.areEqual(str, "close") || Intrinsics.areEqual(str, "close window") || Intrinsics.areEqual(str, "close app")) {
                CharSequence className = n.getClassName();
                String string3 = className != null ? className.toString() : null;
                if (string3 == null) {
                    string3 = "";
                }
                String viewIdResourceName = n.getViewIdResourceName();
                String lowerCase2 = (viewIdResourceName != null ? viewIdResourceName : "").toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                if (!StringsKt.endsWith$default(string3, "ImageButton", false, 2, (Object) null) && !StringsKt.endsWith$default(string3, "ImageView", false, 2, (Object) null) && !StringsKt.endsWith$default(string3, "Button", false, 2, (Object) null)) {
                    String str2 = lowerCase2;
                    if (!StringsKt.contains$default((CharSequence) str2, (CharSequence) "close", false, 2, (Object) null) && !StringsKt.contains$default((CharSequence) str2, (CharSequence) "caption", false, 2, (Object) null)) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }

    static /* synthetic */ void bounce$default(GuardAccessibility guardAccessibility, String str, String str2, String str3, String str4, Policy.State state, boolean z, int i, Object obj) {
        if ((i & 16) != 0) {
            state = Policy.State.NORMAL;
        }
        Policy.State state2 = state;
        if ((i & 32) != 0) {
            z = false;
        }
        guardAccessibility.bounce(str, str2, str3, str4, state2, z);
    }

    private final void bounce(final String pkg, String label, String kind, String detail, final Policy.State st, boolean retry) {
        String str;
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        boolean z = !retry && Intrinsics.areEqual(pkg, this.lastBounce) && jElapsedRealtime - this.lastBounceAt < 1500;
        this.lastBounce = pkg;
        this.lastBounceAt = jElapsedRealtime;
        boolean z2 = retry || Rules.INSTANCE.isDex(this) || onOtherDisplay(pkg);
        if (!z && !retry) {
            GuardAccessibility guardAccessibility = this;
            Store.INSTANCE.addEvent(guardAccessibility, kind, pkg, label, (!z2 || (detail != null && StringsKt.contains$default((CharSequence) detail, (CharSequence) "DeX", false, 2, (Object) null))) ? detail : CollectionsKt.joinToString$default(CollectionsKt.listOfNotNull((Object[]) new String[]{detail, "in Samsung DeX"}), " · ", null, null, 0, null, null, 62, null));
            Reporter.soon$default(Reporter.INSTANCE, guardAccessibility, 0L, 2, null);
        }
        final Function0 function0 = new Function0() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda14
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return GuardAccessibility.bounce$lambda$39(st, this);
            }
        };
        if (!z2) {
            performGlobalAction(2);
            this.main.postDelayed(new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda16
                @Override // java.lang.Runnable
                public final void run() {
                    function0.invoke();
                }
            }, 350L);
        } else if (!z) {
            closeFloating(pkg, new Function0() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda15
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    return GuardAccessibility.bounce$lambda$41(this.f$0, function0);
                }
            });
        }
        int iHashCode = kind.hashCode();
        if (iHashCode == -21437972 ? kind.equals("blocked") : iHashCode == 102976443 ? kind.equals("limit") : !(iHashCode != 104817688 || !kind.equals("night"))) {
            this.main.postDelayed(new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    GuardAccessibility.bounce$lambda$43(this.f$0, pkg);
                }
            }, 1500L);
        }
        if (retry || jElapsedRealtime - this.lastToastAt <= OffLock.OTHER_GRACE_MS) {
            return;
        }
        this.lastToastAt = jElapsedRealtime;
        if (Intrinsics.areEqual(kind, "tamper")) {
            str = "This setting is locked on MGE tablets. Reported to the Centre head.";
        } else if (Intrinsics.areEqual(kind, "limit")) {
            str = label + ": your " + (detail == null ? "daily limit" : detail) + " for today.";
        } else if (Intrinsics.areEqual(kind, "web_block")) {
            str = "This site is blocked on MGE tablets. Reported to your class mentor.";
        } else if (st == Policy.State.TEST) {
            str = "Your Ignite test is open — only Ignite until it ends or you submit.";
        } else if (st == Policy.State.NIGHT_ONLY) {
            str = "Night hours — only Ignite now.";
        } else {
            str = st == Policy.State.NIGHT_LOCK ? "Night hours — tablet time is over." : label + " isn't allowed on MGE tablets. Reported to the Centre head.";
        }
        Toast.makeText(this, str, 1).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit bounce$lambda$39(Policy.State state, GuardAccessibility guardAccessibility) {
        int i = WhenMappings.$EnumSwitchMapping$1[state.ordinal()];
        if (i == 1 || i == 2) {
            Intent intentIgniteIntent = Rules.INSTANCE.igniteIntent(guardAccessibility);
            if (intentIgniteIntent == null) {
                return null;
            }
            try {
                guardAccessibility.startActivity(intentIgniteIntent);
            } catch (Exception unused) {
            }
            return Unit.INSTANCE;
        }
        if (i == 3) {
            guardAccessibility.showLock();
            return Unit.INSTANCE;
        }
        Intent intentHomeIntent = Rules.INSTANCE.homeIntent(guardAccessibility);
        if (intentHomeIntent == null) {
            return null;
        }
        try {
            guardAccessibility.startActivity(intentHomeIntent);
        } catch (Exception unused2) {
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit bounce$lambda$41(GuardAccessibility guardAccessibility, final Function0 function0) {
        guardAccessibility.performGlobalAction(2);
        guardAccessibility.main.postDelayed(new Runnable() { // from class: com.mge.guard.GuardAccessibility$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                function0.invoke();
            }
        }, 350L);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bounce$lambda$43(GuardAccessibility guardAccessibility, String str) {
        try {
            Object systemService = guardAccessibility.getSystemService("activity");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.ActivityManager");
            ((ActivityManager) systemService).killBackgroundProcesses(str);
        } catch (Exception unused) {
        }
    }

    private final void webBlock(String pkg, Web.Url u, String why, boolean hard) {
        GuardAccessibility guardAccessibility = this;
        if (Store.INSTANCE.isPaused(guardAccessibility) || Intrinsics.areEqual(Store.INSTANCE.mode(guardAccessibility), "report")) {
            return;
        }
        String strLabel = Rules.INSTANCE.label(guardAccessibility, pkg);
        String strDetail = Web.INSTANCE.detail(u, why);
        if (hard) {
            bounce$default(this, pkg, strLabel, "web_block", strDetail, null, false, 48, null);
            return;
        }
        Store.INSTANCE.addEvent(guardAccessibility, "web_block", pkg, strLabel, strDetail);
        Reporter.soon$default(Reporter.INSTANCE, guardAccessibility, 0L, 2, null);
        performGlobalAction(1);
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - this.lastToastAt > OffLock.OTHER_GRACE_MS) {
            this.lastToastAt = jElapsedRealtime;
            Toast.makeText(guardAccessibility, Intrinsics.areEqual(why, "allow") ? "Only study sites are allowed in Edge. Reported to your class mentor." : "This site is blocked on MGE tablets. Reported to your class mentor.", 1).show();
        }
    }

    private final void watchContent(boolean on) {
        if (on == this.watchingContent) {
            return;
        }
        this.watchingContent = on;
        try {
            AccessibilityServiceInfo serviceInfo = getServiceInfo();
            if (serviceInfo == null) {
                return;
            }
            serviceInfo.eventTypes = (on ? 2048 : 0) | BASE_EVENTS;
            setServiceInfo(serviceInfo);
        } catch (Exception unused) {
        }
    }
}
