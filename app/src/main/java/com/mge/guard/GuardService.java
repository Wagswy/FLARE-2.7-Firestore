package com.mge.guard;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: GuardService.kt */
/* JADX INFO: loaded from: classes.dex */
public final class GuardService extends Service {
    private static final String CH = "guard";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static volatile GuardService inst;

    /* JADX INFO: renamed from: devLock$delegate, reason: from kotlin metadata */
    private final Lazy devLock;
    private final GuardService$devObs$1 devObs;
    private final GuardService$fast$1 fast;
    private final Handler h;
    private String lastFallbackPkg;
    private String lastNote;
    private long lastReport;
    private long lastSweep;
    private String lastTag;
    private final GuardService$netCb$1 netCb;

    /* JADX INFO: renamed from: offLock$delegate, reason: from kotlin metadata */
    private final Lazy offLock;
    private final GuardService$pkgRx$1 pkgRx;
    private final GuardService$screenRx$1 screenRx;
    private final GuardService$tick$1 tick;
    private final GuardService$usbRx$1 usbRx;
    private Boolean wasOnline;

    /* JADX INFO: compiled from: GuardService.kt */
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Policy.State.values().length];
            try {
                iArr[Policy.State.TEST.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[Policy.State.NIGHT_ONLY.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[Policy.State.NIGHT_LOCK.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[Policy.State.NIGHT_REPORT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[Policy.State.NORMAL.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        return 1;
    }

    /* JADX INFO: compiled from: GuardService.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final void start(Context c) {
            Intrinsics.checkNotNullParameter(c, "c");
            try {
                ContextCompat.startForegroundService(c, new Intent(c, (Class<?>) GuardService.class));
            } catch (Exception unused) {
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void poke$lambda$1$lambda$0(GuardService guardService) {
            try {
                guardService.getDevLock().check("poke");
            } catch (Exception unused) {
            }
        }

        public final void poke() {
            final GuardService guardService = GuardService.inst;
            if (guardService != null) {
                guardService.h.post(new Runnable() { // from class: com.mge.guard.GuardService$Companion$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        GuardService.Companion.poke$lambda$1$lambda$0(guardService);
                    }
                });
            }
        }
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [com.mge.guard.GuardService$usbRx$1] */
    /* JADX WARN: Type inference failed for: r0v2, types: [com.mge.guard.GuardService$pkgRx$1] */
    /* JADX WARN: Type inference failed for: r1v10, types: [com.mge.guard.GuardService$devObs$1] */
    /* JADX WARN: Type inference failed for: r1v6, types: [com.mge.guard.GuardService$tick$1] */
    /* JADX WARN: Type inference failed for: r1v7, types: [com.mge.guard.GuardService$fast$1] */
    /* JADX WARN: Type inference failed for: r1v8, types: [com.mge.guard.GuardService$screenRx$1] */
    /* JADX WARN: Type inference failed for: r1v9, types: [com.mge.guard.GuardService$netCb$1] */
    public GuardService() {
        final Handler handler = new Handler(Looper.getMainLooper());
        this.h = handler;
        this.lastNote = "";
        this.lastTag = "";
        this.offLock = LazyKt.lazy(new Function0() { // from class: com.mge.guard.GuardService$$ExternalSyntheticLambda1
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return GuardService.offLock_delegate$lambda$0(this.f$0);
            }
        });
        this.devLock = LazyKt.lazy(new Function0() { // from class: com.mge.guard.GuardService$$ExternalSyntheticLambda2
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return GuardService.devLock_delegate$lambda$1(this.f$0);
            }
        });
        this.tick = new Runnable() { // from class: com.mge.guard.GuardService$tick$1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    this.this$0.check();
                } catch (Exception unused) {
                }
                this.this$0.h.postDelayed(this, 15000L);
            }
        };
        this.fast = new Runnable() { // from class: com.mge.guard.GuardService$fast$1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    this.this$0.fallbackWatch();
                } catch (Exception unused) {
                }
                try {
                    this.this$0.getOffLock().check();
                } catch (Exception unused2) {
                }
                try {
                    this.this$0.getDevLock().check("timer");
                } catch (Exception unused3) {
                }
                this.this$0.h.postDelayed(this, 2000L);
            }
        };
        this.screenRx = new BroadcastReceiver() { // from class: com.mge.guard.GuardService$screenRx$1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context c, Intent i) {
                Intrinsics.checkNotNullParameter(c, "c");
                Intrinsics.checkNotNullParameter(i, "i");
                if (Store.INSTANCE.registered(c)) {
                    Beat.INSTANCE.tick(c);
                    this.this$0.lastReport = System.currentTimeMillis();
                    Reporter.INSTANCE.soon(c, Intrinsics.areEqual(i.getAction(), "android.intent.action.SCREEN_ON") ? 1500L : 0L);
                    if (!Intrinsics.areEqual(i.getAction(), "android.intent.action.SCREEN_ON") || Store.INSTANCE.isPaused(c) || Intrinsics.areEqual(Store.INSTANCE.mode(c), "report") || Policy.now$default(Policy.INSTANCE, c, 0L, 2, null).getState() != Policy.State.NIGHT_LOCK) {
                        return;
                    }
                    try {
                        c.startActivity(new Intent(c, (Class<?>) LockActivity.class).addFlags(268435456));
                    } catch (Exception unused) {
                    }
                }
            }
        };
        this.netCb = new ConnectivityManager.NetworkCallback() { // from class: com.mge.guard.GuardService$netCb$1
            @Override // android.net.ConnectivityManager.NetworkCallback
            public void onCapabilitiesChanged(Network n, NetworkCapabilities caps) {
                Intrinsics.checkNotNullParameter(n, "n");
                Intrinsics.checkNotNullParameter(caps, "caps");
                this.this$0.netChanged();
            }

            @Override // android.net.ConnectivityManager.NetworkCallback
            public void onLost(Network n) {
                Intrinsics.checkNotNullParameter(n, "n");
                this.this$0.netChanged();
            }
        };
        this.devObs = new ContentObserver(handler) { // from class: com.mge.guard.GuardService$devObs$1
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                try {
                    this.this$0.getDevLock().check("the moment it was switched on");
                } catch (Exception unused) {
                }
            }
        };
        this.usbRx = new BroadcastReceiver() { // from class: com.mge.guard.GuardService$usbRx$1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context c, Intent i) {
                Intrinsics.checkNotNullParameter(c, "c");
                Intrinsics.checkNotNullParameter(i, "i");
                try {
                    DevWatch.INSTANCE.onUsb(c, i);
                } catch (Exception unused) {
                }
            }
        };
        this.pkgRx = new BroadcastReceiver() { // from class: com.mge.guard.GuardService$pkgRx$1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context c, Intent i) {
                Intrinsics.checkNotNullParameter(c, "c");
                Intrinsics.checkNotNullParameter(i, "i");
                try {
                    Uri data = i.getData();
                    String schemeSpecificPart = data != null ? data.getSchemeSpecificPart() : null;
                    String action = i.getAction();
                    if (action != null) {
                        int iHashCode = action.hashCode();
                        if (iHashCode == -810471698) {
                            if (action.equals("android.intent.action.PACKAGE_REPLACED")) {
                                DevWatch.INSTANCE.onPackage(c, schemeSpecificPart, true);
                            }
                        } else if (iHashCode == 1544582882 && action.equals("android.intent.action.PACKAGE_ADDED") && !i.getBooleanExtra("android.intent.extra.REPLACING", false)) {
                            DevWatch.INSTANCE.onPackage(c, schemeSpecificPart, false);
                        }
                    }
                } catch (Exception unused) {
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final OffLock getOffLock() {
        return (OffLock) this.offLock.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final OffLock offLock_delegate$lambda$0(GuardService guardService) {
        return new OffLock(guardService);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final DevLock devLock_delegate$lambda$1(GuardService guardService) {
        return new DevLock(guardService);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final DevLock getDevLock() {
        return (DevLock) this.devLock.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void netChanged() {
        Context applicationContext = getApplicationContext();
        Store store = Store.INSTANCE;
        Intrinsics.checkNotNull(applicationContext);
        if (store.registered(applicationContext)) {
            boolean zOnline = Beat.INSTANCE.online(applicationContext);
            if (Intrinsics.areEqual(Boolean.valueOf(zOnline), this.wasOnline)) {
                return;
            }
            this.wasOnline = Boolean.valueOf(zOnline);
            Beat.INSTANCE.tick(applicationContext);
            if (zOnline) {
                Reporter.INSTANCE.soon(applicationContext, 3000L);
            }
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        ((NotificationManager) getSystemService(NotificationManager.class)).createNotificationChannel(new NotificationChannel(CH, Rules.APP_NAME, 2));
        ServiceCompat.startForeground(this, 1, note(), Build.VERSION.SDK_INT >= 34 ? 1073741824 : 0);
        this.h.post(this.tick);
        this.h.postDelayed(this.fast, 2000L);
        try {
            GuardService$screenRx$1 guardService$screenRx$1 = this.screenRx;
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.intent.action.SCREEN_ON");
            intentFilter.addAction("android.intent.action.SCREEN_OFF");
            Unit unit = Unit.INSTANCE;
            ContextCompat.registerReceiver(this, guardService$screenRx$1, intentFilter, 4);
        } catch (Exception unused) {
        }
        try {
            Object systemService = getSystemService("connectivity");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.ConnectivityManager");
            ((ConnectivityManager) systemService).registerDefaultNetworkCallback(this.netCb);
        } catch (Exception unused2) {
        }
        inst = this;
        try {
            for (Object obj : CollectionsKt.listOf((Object[]) new String[]{"development_settings_enabled", "adb_enabled", "adb_wifi_enabled"})) {
                Intrinsics.checkNotNullExpressionValue(obj, "next(...)");
                getContentResolver().registerContentObserver(Settings.Global.getUriFor((String) obj), false, this.devObs);
            }
        } catch (Exception unused3) {
        }
        try {
            ContextCompat.registerReceiver(this, this.usbRx, new IntentFilter("android.hardware.usb.action.USB_STATE"), 4);
        } catch (Exception unused4) {
        }
        try {
            GuardService$pkgRx$1 guardService$pkgRx$1 = this.pkgRx;
            IntentFilter intentFilter2 = new IntentFilter();
            intentFilter2.addAction("android.intent.action.PACKAGE_ADDED");
            intentFilter2.addAction("android.intent.action.PACKAGE_REPLACED");
            intentFilter2.addDataScheme("package");
            Unit unit2 = Unit.INSTANCE;
            ContextCompat.registerReceiver(this, guardService$pkgRx$1, intentFilter2, 4);
        } catch (Exception unused5) {
        }
        this.h.post(new Runnable() { // from class: com.mge.guard.GuardService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                GuardService.onCreate$lambda$4(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$4(GuardService guardService) {
        try {
            guardService.getDevLock().check("at start-up");
        } catch (Exception unused) {
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.h.removeCallbacksAndMessages(null);
        try {
            getOffLock().down();
        } catch (Exception unused) {
        }
        try {
            getDevLock().down();
        } catch (Exception unused2) {
        }
        if (inst == this) {
            inst = null;
        }
        try {
            getContentResolver().unregisterContentObserver(this.devObs);
        } catch (Exception unused3) {
        }
        try {
            unregisterReceiver(this.usbRx);
        } catch (Exception unused4) {
        }
        try {
            unregisterReceiver(this.pkgRx);
        } catch (Exception unused5) {
        }
        try {
            unregisterReceiver(this.screenRx);
        } catch (Exception unused6) {
        }
        try {
            Object systemService = getSystemService("connectivity");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.ConnectivityManager");
            ((ConnectivityManager) systemService).unregisterNetworkCallback(this.netCb);
        } catch (Exception unused7) {
        }
        super.onDestroy();
    }

    private final Notification note() {
        String str;
        GuardService guardService = this;
        String strCode = Store.INSTANCE.code(guardService);
        long jPausedUntil = Store.INSTANCE.pausedUntil(guardService);
        if (Store.INSTANCE.registered(guardService)) {
            if (jPausedUntil > System.currentTimeMillis()) {
                str = "Paused until " + new SimpleDateFormat(jPausedUntil - System.currentTimeMillis() >= 64800000 ? "d MMM, h:mm a" : "h:mm a", Locale.US).format(new Date(jPausedUntil));
            } else {
                Policy.Now nowNow$default = Policy.now$default(Policy.INSTANCE, guardService, 0L, 2, null);
                String str2 = nowNow$default.getUntil() > 0 ? new SimpleDateFormat("h:mm a", Locale.US).format(new Date(nowNow$default.getUntil())) : "";
                int i = WhenMappings.$EnumSwitchMapping$0[nowNow$default.getState().ordinal()];
                if (i == 1) {
                    String title = nowNow$default.getTitle();
                    if (title == null) {
                        title = "now";
                    }
                    str = "Ignite test (" + title + "): only Ignite until " + str2;
                } else if (i == 2) {
                    str = "Night hours: only Ignite until " + str2;
                } else if (i == 3) {
                    str = "Night hours: tablet locked until " + str2;
                } else if (i == 4) {
                    str = "Night hours until " + str2 + ": apps used are reported to MGE";
                } else {
                    if (i != 5) {
                        throw new NoWhenBranchMatchedException();
                    }
                    str = "Only Ignite and approved apps. Apps used and data are reported to MGE.";
                }
            }
        } else {
            str = "Not set up yet — staff: open FLARE";
        }
        String str3 = str;
        Notification notificationBuild = new NotificationCompat.Builder(guardService, CH).setSmallIcon(R.drawable.ic_stat).setContentTitle("This tablet is monitored by MGE" + (StringsKt.isBlank(strCode) ? "" : " · " + strCode)).setContentText(str3).setStyle(new NotificationCompat.BigTextStyle().bigText(str3)).setOngoing(true).setContentIntent(PendingIntent.getActivity(guardService, 0, new Intent(guardService, (Class<?>) MainActivity.class), AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL)).setShowWhen(false).build();
        Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
        return notificationBuild;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void check() {
        GuardService guardService = this;
        boolean zRegistered = Store.INSTANCE.registered(guardService);
        Notification notificationNote = note();
        String str = notificationNote.extras.getString(NotificationCompat.EXTRA_TEXT, "") + notificationNote.extras.getString(NotificationCompat.EXTRA_TITLE, "");
        if (!Intrinsics.areEqual(str, this.lastNote)) {
            this.lastNote = str;
            ((NotificationManager) getSystemService(NotificationManager.class)).notify(1, notificationNote);
        }
        if (zRegistered) {
            Beat.INSTANCE.tick(guardService);
            if (!Reporter.INSTANCE.accessibilityOn(guardService) && !Store.flag$default(Store.INSTANCE, guardService, "acc_off", false, 4, null)) {
                Store.INSTANCE.setFlag(guardService, "acc_off", true);
                Store.INSTANCE.addEvent(guardService, "guard_off", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Accessibility for FLARE is off");
                Reporter.INSTANCE.soon(guardService, 1000L);
            }
            boolean zUsageAccess = Collect.INSTANCE.usageAccess(guardService);
            if (!zUsageAccess && !Store.flag$default(Store.INSTANCE, guardService, "usage_off", false, 4, null)) {
                Store.INSTANCE.setFlag(guardService, "usage_off", true);
                Store.INSTANCE.addEvent(guardService, "perm_off", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Usage access for FLARE is off (no screen time / data figures)");
                Reporter.INSTANCE.soon(guardService, 1000L);
            } else if (zUsageAccess && Store.flag$default(Store.INSTANCE, guardService, "usage_off", false, 4, null)) {
                Store.INSTANCE.setFlag(guardService, "usage_off", false);
            }
            boolean zCanDrawOverlays = Settings.canDrawOverlays(guardService);
            if (!zCanDrawOverlays && !Store.flag$default(Store.INSTANCE, guardService, "overlay_off", false, 4, null)) {
                Store.INSTANCE.setFlag(guardService, "overlay_off", true);
                Store.INSTANCE.addEvent(guardService, "perm_off", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "“Display over other apps” for FLARE is off — the lock screens can't show");
                Reporter.INSTANCE.soon(guardService, 1000L);
            } else if (zCanDrawOverlays && Store.flag$default(Store.INSTANCE, guardService, "overlay_off", false, 4, null)) {
                Store.INSTANCE.setFlag(guardService, "overlay_off", false);
            }
            if (System.currentTimeMillis() - this.lastSweep > OffLock.BREAK_WINDOW_MS) {
                this.lastSweep = System.currentTimeMillis();
                try {
                    DevWatch.INSTANCE.sweep(this);
                } catch (Exception unused) {
                }
            }
            Object systemService = getSystemService("power");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
            boolean zIsInteractive = ((PowerManager) systemService).isInteractive();
            if (System.currentTimeMillis() - this.lastReport >= (zIsInteractive ? ((long) Store.INSTANCE.reportEverySec(guardService)) * 1000 : 1800000L)) {
                this.lastReport = System.currentTimeMillis();
                Reporter.INSTANCE.soon(guardService, 0L);
            }
            Reporter.INSTANCE.pollMaybe(guardService, zIsInteractive);
            String strTag = Policy.INSTANCE.tag(Policy.now$default(Policy.INSTANCE, guardService, 0L, 2, null).getState());
            String str2 = strTag != null ? strTag : "";
            if (Intrinsics.areEqual(str2, this.lastTag)) {
                return;
            }
            this.lastTag = str2;
            Reporter.INSTANCE.soon(guardService, 2000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void fallbackWatch() {
        GuardService guardService = this;
        if (!Store.INSTANCE.registered(guardService) || GuardAccessibility.INSTANCE.getRunning() || Reporter.INSTANCE.accessibilityOn(guardService)) {
            this.lastFallbackPkg = null;
            return;
        }
        Object systemService = getSystemService("power");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
        if (((PowerManager) systemService).isInteractive() && Collect.INSTANCE.usageAccess(guardService)) {
            Object systemService2 = getSystemService("usagestats");
            Intrinsics.checkNotNull(systemService2, "null cannot be cast to non-null type android.app.usage.UsageStatsManager");
            long jCurrentTimeMillis = System.currentTimeMillis();
            UsageEvents usageEventsQueryEvents = ((UsageStatsManager) systemService2).queryEvents(jCurrentTimeMillis - 10000, jCurrentTimeMillis);
            UsageEvents.Event event = new UsageEvents.Event();
            String packageName = null;
            while (usageEventsQueryEvents.hasNextEvent()) {
                usageEventsQueryEvents.getNextEvent(event);
                if (event.getEventType() == 1) {
                    packageName = event.getPackageName();
                }
            }
            if (packageName == null || Intrinsics.areEqual(packageName, this.lastFallbackPkg)) {
                return;
            }
            this.lastFallbackPkg = packageName;
            Rules.Kind kindClassify = Rules.INSTANCE.classify(guardService, packageName);
            Reporter.INSTANCE.setCurrent(TuplesKt.to(packageName, Rules.INSTANCE.label(guardService, packageName)));
            if (kindClassify != Rules.Kind.BLOCKED || Store.INSTANCE.isPaused(guardService)) {
                return;
            }
            String strLabel = Rules.INSTANCE.label(guardService, packageName);
            if (Intrinsics.areEqual(Store.INSTANCE.mode(guardService), "report") || !Settings.canDrawOverlays(guardService)) {
                Store.INSTANCE.addEvent(guardService, "opened", packageName, strLabel, "guard off — not closed");
            } else {
                Store.INSTANCE.addEvent(guardService, "blocked", packageName, strLabel, "closed by the backup check");
                Intent intentHomeIntent = Rules.INSTANCE.homeIntent(guardService);
                if (intentHomeIntent != null) {
                    try {
                        startActivity(intentHomeIntent);
                    } catch (Exception unused) {
                    }
                }
            }
            Reporter.soon$default(Reporter.INSTANCE, guardService, 0L, 2, null);
        }
    }
}
