package com.mge.guard;

import android.app.AppOpsManager;
import android.app.usage.NetworkStats;
import android.app.usage.NetworkStatsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.os.Build;
import android.os.PowerManager;
import android.os.Process;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: Collect.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Collect {
    public static final String HOTSPOT = "#hotspot";
    public static final String REMOVED = "#removed";
    public static final String SYSTEM = "#system";
    public static final Collect INSTANCE = new Collect();
    private static final HashMap<String, Pair<Long, Long>> fgCache = new HashMap<>();

    private Collect() {
    }

    public final boolean usageAccess(Context c) {
        int iCheckOpNoThrow;
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            Object systemService = c.getSystemService("appops");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.AppOpsManager");
            AppOpsManager appOpsManager = (AppOpsManager) systemService;
            if (Build.VERSION.SDK_INT >= 29) {
                iCheckOpNoThrow = appOpsManager.unsafeCheckOpNoThrow("android:get_usage_stats", Process.myUid(), c.getPackageName());
            } else {
                iCheckOpNoThrow = appOpsManager.checkOpNoThrow("android:get_usage_stats", Process.myUid(), c.getPackageName());
            }
            return iCheckOpNoThrow == 0;
        } catch (Exception unused) {
            return false;
        }
    }

    /* JADX INFO: compiled from: Collect.kt */
    public static final class App {
        private long fg;
        private String label;
        private long mob;
        private int opens;
        private long wifi;

        public App(String label, long j, int i, long j2, long j3) {
            Intrinsics.checkNotNullParameter(label, "label");
            this.label = label;
            this.fg = j;
            this.opens = i;
            this.mob = j2;
            this.wifi = j3;
        }

        public /* synthetic */ App(String str, long j, int i, long j2, long j3, int i2, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, (i2 & 2) != 0 ? 0L : j, (i2 & 4) != 0 ? 0 : i, (i2 & 8) != 0 ? 0L : j2, (i2 & 16) == 0 ? j3 : 0L);
        }

        public final long getFg() {
            return this.fg;
        }

        public final String getLabel() {
            return this.label;
        }

        public final long getMob() {
            return this.mob;
        }

        public final int getOpens() {
            return this.opens;
        }

        public final long getWifi() {
            return this.wifi;
        }

        public final void setFg(long j) {
            this.fg = j;
        }

        public final void setLabel(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.label = str;
        }

        public final void setMob(long j) {
            this.mob = j;
        }

        public final void setOpens(int i) {
            this.opens = i;
        }

        public final void setWifi(long j) {
            this.wifi = j;
        }
    }

    /* JADX WARN: Type inference failed for: r0v19, types: [T, java.lang.String] */
    public final Pair<JSONObject, JSONObject> today(Context c) throws JSONException {
        String str;
        HashMap map;
        Intrinsics.checkNotNullParameter(c, "c");
        long jStartOfToday = Util.INSTANCE.startOfToday();
        long jCurrentTimeMillis = System.currentTimeMillis();
        HashMap map2 = new HashMap();
        int i = 2;
        int i2 = 1;
        if (usageAccess(c)) {
            try {
                Object systemService = c.getSystemService("usagestats");
                Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.usage.UsageStatsManager");
                UsageEvents usageEventsQueryEvents = ((UsageStatsManager) systemService).queryEvents(jStartOfToday, jCurrentTimeMillis);
                UsageEvents.Event event = new UsageEvents.Event();
                Ref.ObjectRef objectRef = new Ref.ObjectRef();
                Ref.LongRef longRef = new Ref.LongRef();
                Object obj = null;
                String packageName = null;
                while (usageEventsQueryEvents.hasNextEvent()) {
                    usageEventsQueryEvents.getNextEvent(event);
                    int eventType = event.getEventType();
                    if (eventType == i2) {
                        Ref.ObjectRef objectRef2 = objectRef;
                        Ref.LongRef longRef2 = longRef;
                        today$close(objectRef2, longRef2, map2, c, event.getTimeStamp());
                        objectRef2.element = event.getPackageName();
                        longRef2.element = event.getTimeStamp();
                        if (!Intrinsics.areEqual(event.getPackageName(), packageName)) {
                            String packageName2 = event.getPackageName();
                            Intrinsics.checkNotNullExpressionValue(packageName2, "getPackageName(...)");
                            App app = today$app(map2, c, packageName2);
                            app.setOpens(app.getOpens() + 1);
                        }
                        longRef = longRef2;
                        objectRef = objectRef2;
                        obj = null;
                        i = 2;
                        i2 = 1;
                        packageName = event.getPackageName();
                    } else if (eventType != i) {
                        if (eventType == 16 || eventType == 17 || eventType == 26) {
                            today$close(objectRef, longRef, map2, c, event.getTimeStamp());
                            packageName = null;
                        }
                        objectRef = objectRef;
                        longRef = longRef;
                        obj = null;
                        i = 2;
                    } else {
                        Ref.ObjectRef objectRef3 = objectRef;
                        Ref.LongRef longRef3 = longRef;
                        if (Intrinsics.areEqual(event.getPackageName(), objectRef3.element)) {
                            str = packageName;
                            today$close(objectRef3, longRef3, map2, c, event.getTimeStamp());
                        } else {
                            str = packageName;
                        }
                        objectRef = objectRef3;
                        packageName = str;
                        longRef = longRef3;
                        obj = null;
                        i = 2;
                        i2 = 1;
                    }
                }
                Ref.ObjectRef objectRef4 = objectRef;
                Ref.LongRef longRef4 = longRef;
                Object systemService2 = c.getSystemService("power");
                Intrinsics.checkNotNull(systemService2, "null cannot be cast to non-null type android.os.PowerManager");
                if (((PowerManager) systemService2).isInteractive()) {
                    today$close(objectRef4, longRef4, map2, c, jCurrentTimeMillis);
                } else {
                    objectRef4.element = null;
                }
            } catch (Exception unused) {
            }
        }
        JSONObject jSONObject = new JSONObject();
        Object systemService3 = c.getSystemService("netstats");
        Intrinsics.checkNotNull(systemService3, "null cannot be cast to non-null type android.app.usage.NetworkStatsManager");
        NetworkStatsManager networkStatsManager = (NetworkStatsManager) systemService3;
        Iterator it = CollectionsKt.listOf((Object[]) new Pair[]{TuplesKt.to(0, true), TuplesKt.to(1, false)}).iterator();
        long j = 0;
        long j2 = 0;
        long j3 = 0;
        long j4 = 0;
        while (it.hasNext()) {
            Pair pair = (Pair) it.next();
            int iIntValue = ((Number) pair.component1()).intValue();
            boolean zBooleanValue = ((Boolean) pair.component2()).booleanValue();
            long j5 = j2;
            HashMap map3 = map2;
            jCurrentTimeMillis = jCurrentTimeMillis;
            try {
                NetworkStats networkStatsQuerySummary = networkStatsManager.querySummary(iIntValue, null, jStartOfToday, jCurrentTimeMillis);
                NetworkStats.Bucket bucket = new NetworkStats.Bucket();
                while (networkStatsQuerySummary.hasNextBucket()) {
                    networkStatsQuerySummary.getNextBucket(bucket);
                    long rxBytes = bucket.getRxBytes() + bucket.getTxBytes();
                    if (rxBytes > j) {
                        try {
                            String strUidKey = uidKey(c, bucket.getUid());
                            map = map3;
                            if (zBooleanValue) {
                                try {
                                    App app2 = today$app(map, c, strUidKey);
                                    app2.setMob(app2.getMob() + rxBytes);
                                    j5 += rxBytes;
                                } catch (Exception unused2) {
                                    networkStatsManager = networkStatsManager;
                                    it = it;
                                    j2 = j5;
                                    networkStatsManager = networkStatsManager;
                                    it = it;
                                    map2 = map;
                                    j = 0;
                                }
                            } else {
                                App app3 = today$app(map, c, strUidKey);
                                app3.setWifi(app3.getWifi() + rxBytes);
                                j3 += rxBytes;
                            }
                            try {
                                if (bucket.getUid() == -5) {
                                    j4 += rxBytes;
                                }
                                networkStatsManager = networkStatsManager;
                                it = it;
                                map3 = map;
                            } catch (Exception unused3) {
                                j2 = j5;
                                networkStatsManager = networkStatsManager;
                                it = it;
                                map2 = map;
                                j = 0;
                            }
                        } catch (Exception unused4) {
                            networkStatsManager = networkStatsManager;
                            it = it;
                            map = map3;
                            j2 = j5;
                            networkStatsManager = networkStatsManager;
                            it = it;
                            map2 = map;
                            j = 0;
                        }
                    }
                    j = 0;
                }
                NetworkStatsManager networkStatsManager2 = networkStatsManager;
                Iterator it2 = it;
                HashMap map4 = map3;
                networkStatsQuerySummary.close();
                networkStatsManager = networkStatsManager2;
                it = it2;
                map2 = map4;
                j2 = j5;
            } catch (Exception unused5) {
            }
            j = 0;
        }
        long j6 = j2;
        JSONObject jSONObject2 = new JSONObject();
        long fg = 0;
        for (Map.Entry entry : map2.entrySet()) {
            String str2 = (String) entry.getKey();
            App app4 = (App) entry.getValue();
            if (app4.getFg() > 0 || app4.getMob() > 0 || app4.getWifi() > 0) {
                JSONObject jSONObjectPut = new JSONObject().put("l", app4.getLabel());
                if (app4.getFg() > 0) {
                    jSONObjectPut.put("fg", app4.getFg());
                }
                if (app4.getOpens() > 0) {
                    jSONObjectPut.put("o", app4.getOpens());
                }
                if (app4.getMob() > 0) {
                    jSONObjectPut.put("m", app4.getMob());
                }
                if (app4.getWifi() > 0) {
                    jSONObjectPut.put("w", app4.getWifi());
                }
                jSONObject2.put(str2, jSONObjectPut);
                fg += app4.getFg();
            }
        }
        jSONObject.put("m", j6).put("w", j3).put("hot", j4).put("fg", fg);
        return TuplesKt.to(jSONObject2, jSONObject);
    }

    private static final App today$app(HashMap<String, App> map, Context context, String str) {
        HashMap<String, App> map2 = map;
        App app = map2.get(str);
        if (app == null) {
            app = new App(INSTANCE.niceLabel(context, str), 0L, 0, 0L, 0L, 30, null);
            map2.put(str, app);
        }
        return app;
    }

    private static final void today$close(Ref.ObjectRef<String> objectRef, Ref.LongRef longRef, HashMap<String, App> map, Context context, long j) {
        String str = objectRef.element;
        if (str != null && j > longRef.element) {
            App app = today$app(map, context, str);
            app.setFg(app.getFg() + (j - longRef.element));
        }
        objectRef.element = null;
    }

    public final long fgToday(Context c, String pkg) {
        long j;
        long timeStamp;
        long timeStamp2;
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        long jCurrentTimeMillis = System.currentTimeMillis();
        HashMap<String, Pair<Long, Long>> map = fgCache;
        synchronized (map) {
            Pair<Long, Long> pair = map.get(pkg);
            if (pair != null) {
                long jLongValue = pair.component1().longValue();
                long jLongValue2 = pair.component2().longValue();
                if (jCurrentTimeMillis - jLongValue < 15000) {
                    return jLongValue2;
                }
                Unit unit = Unit.INSTANCE;
            }
            long j2 = 0;
            if (!usageAccess(c)) {
                return 0L;
            }
            try {
                Object systemService = c.getSystemService("usagestats");
                Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.usage.UsageStatsManager");
                UsageEvents usageEventsQueryEvents = ((UsageStatsManager) systemService).queryEvents(Util.INSTANCE.startOfToday(), jCurrentTimeMillis);
                UsageEvents.Event event = new UsageEvents.Event();
                j = 0;
                loop0: while (true) {
                    timeStamp = -1;
                    while (true) {
                        try {
                            if (!usageEventsQueryEvents.hasNextEvent()) {
                                break loop0;
                            }
                            usageEventsQueryEvents.getNextEvent(event);
                            int eventType = event.getEventType();
                            if (eventType != 1) {
                                if (eventType != 2) {
                                    if (eventType == 16 || eventType == 17 || eventType == 26) {
                                        if (timeStamp >= 0) {
                                            timeStamp2 = event.getTimeStamp();
                                            j += timeStamp2 - timeStamp;
                                        }
                                    }
                                } else if (Intrinsics.areEqual(event.getPackageName(), pkg) && timeStamp >= 0) {
                                    timeStamp2 = event.getTimeStamp();
                                    j += timeStamp2 - timeStamp;
                                }
                            } else if (Intrinsics.areEqual(event.getPackageName(), pkg)) {
                                if (timeStamp < 0) {
                                    timeStamp = event.getTimeStamp();
                                }
                            } else if (timeStamp >= 0) {
                                timeStamp2 = event.getTimeStamp();
                                j += timeStamp2 - timeStamp;
                            }
                        } catch (Exception unused) {
                            j2 = j;
                            j = j2;
                        }
                    }
                }
                if (timeStamp >= 0) {
                    j += jCurrentTimeMillis - timeStamp;
                }
            } catch (Exception unused2) {
            }
            HashMap<String, Pair<Long, Long>> map2 = fgCache;
            synchronized (map2) {
                map2.put(pkg, TuplesKt.to(Long.valueOf(jCurrentTimeMillis), Long.valueOf(j)));
                Unit unit2 = Unit.INSTANCE;
            }
            return j;
        }
    }

    public final void forgetFg() {
        HashMap<String, Pair<Long, Long>> map = fgCache;
        synchronized (map) {
            map.clear();
            Unit unit = Unit.INSTANCE;
        }
    }

    private final String uidKey(Context c, int uid) {
        String[] packagesForUid;
        if (uid == -5) {
            return HOTSPOT;
        }
        if (uid == -4) {
            return REMOVED;
        }
        if (uid == 0 || uid == 1000) {
            return SYSTEM;
        }
        String str = null;
        try {
            packagesForUid = c.getPackageManager().getPackagesForUid(uid);
        } catch (Exception unused) {
            packagesForUid = null;
        }
        if (packagesForUid == null || packagesForUid.length == 0) {
            return SYSTEM;
        }
        if (packagesForUid.length == 1) {
            String str2 = packagesForUid[0];
            Intrinsics.checkNotNullExpressionValue(str2, "get(...)");
            return str2;
        }
        for (String str3 : packagesForUid) {
            if (c.getPackageManager().getLaunchIntentForPackage(str3) != null) {
                str = str3;
                break;
            }
        }
        String str4 = str == null ? (String) ArraysKt.sorted(packagesForUid).get(0) : str;
        Intrinsics.checkNotNull(str4);
        return str4;
    }

    private final String niceLabel(Context c, String p) {
        int iHashCode = p.hashCode();
        if (iHashCode != 110529554) {
            if (iHashCode != 1960655581) {
                if (iHashCode == 1968423244 && p.equals(HOTSPOT)) {
                    return "Hotspot (shared to other phones)";
                }
            } else if (p.equals(REMOVED)) {
                return "Apps uninstalled today";
            }
        } else if (p.equals(SYSTEM)) {
            return "Android system";
        }
        return Rules.INSTANCE.label(c, p);
    }
}
