package com.mge.guard;

import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import androidx.core.app.NotificationCompat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlinx.coroutines.DebugKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: Beat.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Beat {
    public static final long JOIN_MS = 150000;
    private static final long KEEP_MS = 259200000;
    private static final int MAX = 800;
    public static final Beat INSTANCE = new Beat();
    private static final Object lock = new Object();
    private static final long proc = Random.INSTANCE.nextLong(1, DurationKt.MAX_MILLIS) % 2000000000;
    private static final long procStart = System.currentTimeMillis();

    /* JADX INFO: compiled from: Beat.kt */
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Rules.Kind.values().length];
            try {
                iArr[Rules.Kind.BLOCKED.ordinal()] = 1;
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
                iArr[Rules.Kind.SYSTEM.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    private Beat() {
    }

    public final long getProc() {
        return proc;
    }

    public final long getProcStart() {
        return procStart;
    }

    private final SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences("beat", 0);
    }

    public final String installId(Context c) {
        String string;
        Intrinsics.checkNotNullParameter(c, "c");
        synchronized (lock) {
            Beat beat = INSTANCE;
            string = beat.p(c).getString("iid", null);
            if (string == null) {
                string = UUID.randomUUID().toString();
                beat.p(c).edit().putString("iid", string).apply();
                Intrinsics.checkNotNullExpressionValue(string, "also(...)");
            }
        }
        return string;
    }

    public final String hardwareId(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            String string = Settings.Secure.getString(c.getContentResolver(), "android_id");
            if (string == null) {
                string = "";
            }
            return StringsKt.isBlank(string) ? "" : StringsKt.take(Util.INSTANCE.sha256("mge-guard:" + string), 32);
        } catch (Exception unused) {
            return "";
        }
    }

    public final long firstInstall(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).firstInstallTime;
        } catch (PackageManager.NameNotFoundException unused) {
            return 0L;
        }
    }

    public final int bootCount(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            return Settings.Global.getInt(c.getContentResolver(), "boot_count");
        } catch (Exception unused) {
            return -1;
        }
    }

    public final long bootTime() {
        return System.currentTimeMillis() - SystemClock.elapsedRealtime();
    }

    public final JSONObject identity(Context c) throws JSONException {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONObject jSONObjectPut = new JSONObject().put("hw", hardwareId(c)).put("iid", installId(c)).put("fi", firstInstall(c)).put("boot", bootTime()).put("bc", bootCount(c)).put("pid", proc).put("pst", procStart);
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
        return jSONObjectPut;
    }

    public final boolean online(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            Object systemService = c.getSystemService("connectivity");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.ConnectivityManager");
            ConnectivityManager connectivityManager = (ConnectivityManager) systemService;
            NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());
            return networkCapabilities != null && networkCapabilities.hasCapability(12) && networkCapabilities.hasCapability(16);
        } catch (Exception unused) {
            return false;
        }
    }

    public final void advance(List<long[]> spans, long now, long f, long b, long pr) {
        Intrinsics.checkNotNullParameter(spans, "spans");
        long[] jArr = (long[]) CollectionsKt.lastOrNull((List) spans);
        if (jArr != null) {
            long j = jArr[1];
            if (now >= j && now - j <= JOIN_MS && jArr[3] == b && jArr[4] == pr) {
                if (jArr[2] == f) {
                    jArr[1] = now;
                    return;
                } else {
                    spans.add(new long[]{j, now, f, b, pr});
                    return;
                }
            }
        }
        spans.add(new long[]{now, now, f, b, pr});
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean prune$lambda$2(long j, long[] it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return it[1] < j - KEEP_MS || it[0] > j + OffLock.BREAK_BLIND_MS;
    }

    public final void prune(List<long[]> spans, final long now) {
        Intrinsics.checkNotNullParameter(spans, "spans");
        CollectionsKt.removeAll((List) spans, new Function1() { // from class: com.mge.guard.Beat$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return Boolean.valueOf(Beat.prune$lambda$2(now, (long[]) obj));
            }
        });
        while (spans.size() > MAX) {
            spans.remove(0);
        }
    }

    public final void tick(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        if (Store.INSTANCE.registered(c)) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            Object systemService = c.getSystemService("power");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
            long j = (online(c) ? 1L : 0L) | (((PowerManager) systemService).isInteractive() ? 2L : 0L);
            long jBootCount = bootCount(c);
            if (jBootCount < 0) {
                jBootCount = INSTANCE.bootTime() / OffLock.BREAK_BLIND_MS;
            }
            long j2 = jBootCount;
            synchronized (lock) {
                Beat beat = INSTANCE;
                List<long[]> listLoad = beat.load(c);
                beat.advance(listLoad, jCurrentTimeMillis, j, j2, proc);
                beat.prune(listLoad, jCurrentTimeMillis);
                beat.save(c, listLoad);
                Unit unit = Unit.INSTANCE;
            }
        }
    }

    private final List<long[]> load(Context c) {
        String str = "[]";
        try {
            String string = p(c).getString("spans", "[]");
            if (string != null) {
                str = string;
            }
            JSONArray jSONArray = new JSONArray(str);
            int length = jSONArray.length();
            ArrayList arrayList = new ArrayList(length);
            for (int i = 0; i < length; i++) {
                JSONArray jSONArray2 = jSONArray.getJSONArray(i);
                long[] jArr = new long[5];
                for (int i2 = 0; i2 < 5; i2++) {
                    jArr[i2] = jSONArray2.optLong(i2);
                }
                arrayList.add(jArr);
            }
            return arrayList;
        } catch (Exception unused) {
            return new ArrayList();
        }
    }

    private final void save(Context c, List<long[]> s) {
        JSONArray jSONArray = new JSONArray();
        for (long[] jArr : s) {
            JSONArray jSONArray2 = new JSONArray();
            for (long j : jArr) {
                jSONArray2.put(j);
            }
            jSONArray.put(jSONArray2);
        }
        p(c).edit().putString("spans", jSONArray.toString()).apply();
    }

    public static /* synthetic */ JSONArray unsent$default(Beat beat, Context context, int i, int i2, Object obj) {
        if ((i2 & 2) != 0) {
            i = 300;
        }
        return beat.unsent(context, i);
    }

    public final JSONArray unsent(Context c, int max) {
        JSONArray jSONArray;
        Intrinsics.checkNotNullParameter(c, "c");
        synchronized (lock) {
            Beat beat = INSTANCE;
            long j = beat.p(c).getLong("acked_s", 0L);
            jSONArray = new JSONArray();
            List<long[]> listLoad = beat.load(c);
            ArrayList arrayList = new ArrayList();
            for (Object obj : listLoad) {
                if (((long[]) obj)[0] >= j) {
                    arrayList.add(obj);
                }
            }
            for (long[] jArr : CollectionsKt.take(arrayList, max)) {
                JSONArray jSONArray2 = new JSONArray();
                for (long j2 : jArr) {
                    jSONArray2.put(j2);
                }
                jSONArray.put(jSONArray2);
            }
        }
        return jSONArray;
    }

    public final void acked(Context c, long s) {
        Intrinsics.checkNotNullParameter(c, "c");
        synchronized (lock) {
            Beat beat = INSTANCE;
            if (s > beat.p(c).getLong("acked_s", 0L)) {
                beat.p(c).edit().putLong("acked_s", s).apply();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void forget(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        synchronized (lock) {
            INSTANCE.p(c).edit().remove("spans").remove("acked_s").apply();
            Unit unit = Unit.INSTANCE;
        }
    }

    /* JADX WARN: Code duplicated, block: B:103:0x0342  */
    /* JADX WARN: Type inference failed for: r1v29, types: [T, java.lang.String] */
    public final JSONObject evidence(Context c, long id, long from, long to) throws JSONException {
        JSONObject jSONObject;
        String message;
        int i;
        Ref.LongRef longRef;
        long j;
        JSONObject jSONObject2;
        HashMap map;
        String str;
        long j2;
        HashMap map2;
        int i2;
        Ref.LongRef longRef2;
        Ref.LongRef longRef3;
        UsageEvents usageEvents;
        UsageEvents.Event event;
        Ref.LongRef longRef4;
        Ref.ObjectRef objectRef;
        long j3;
        Ref.LongRef longRef5;
        long j4;
        Ref.ObjectRef objectRef2;
        Ref.LongRef longRef6;
        Ref.LongRef longRef7;
        Ref.BooleanRef booleanRef;
        Intrinsics.checkNotNullParameter(c, "c");
        if (!Collect.INSTANCE.usageAccess(c) || to <= from) {
            return null;
        }
        JSONObject jSONObjectPut = new JSONObject().put("id", id);
        try {
            Object systemService = c.getSystemService("usagestats");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.usage.UsageStatsManager");
            UsageEvents usageEventsQueryEvents = ((UsageStatsManager) systemService).queryEvents(from - 21600000, to);
            UsageEvents.Event event2 = new UsageEvents.Event();
            Ref.BooleanRef booleanRef2 = new Ref.BooleanRef();
            Ref.LongRef longRef8 = new Ref.LongRef();
            Ref.LongRef longRef9 = new Ref.LongRef();
            Ref.ObjectRef objectRef3 = new Ref.ObjectRef();
            Ref.LongRef longRef10 = new Ref.LongRef();
            HashMap map3 = new HashMap();
            HashMap map4 = new HashMap();
            int i3 = 0;
            long j5 = 0;
            long j6 = 0;
            try {
                while (true) {
                    jSONObjectPut = jSONObjectPut;
                    if (!usageEventsQueryEvents.hasNextEvent()) {
                        break;
                    }
                    try {
                        usageEventsQueryEvents.getNextEvent(event2);
                        long timeStamp = event2.getTimeStamp();
                        int eventType = event2.getEventType();
                        if (eventType != 1) {
                            if (eventType == 2) {
                                j2 = j5;
                                map2 = map4;
                                i2 = i3;
                                longRef2 = longRef10;
                                longRef3 = longRef9;
                                usageEvents = usageEventsQueryEvents;
                                event = event2;
                                longRef4 = longRef8;
                                objectRef = objectRef3;
                                if (Intrinsics.areEqual(event.getPackageName(), objectRef.element)) {
                                    evidence$closeApp(objectRef, longRef2, map3, from, to, timeStamp);
                                }
                            } else if (eventType != 15) {
                                if (eventType == 16) {
                                    j4 = j5;
                                    map2 = map4;
                                    i2 = i3;
                                    objectRef2 = objectRef3;
                                    longRef6 = longRef10;
                                    longRef3 = longRef9;
                                    longRef7 = longRef8;
                                    booleanRef = booleanRef2;
                                    usageEvents = usageEventsQueryEvents;
                                    event = event2;
                                    evidence$screenOff(booleanRef, longRef7, longRef3, from, to, objectRef2, longRef6, map3, timeStamp);
                                } else if (eventType == 26) {
                                    j4 = j5;
                                    map2 = map4;
                                    i2 = i3;
                                    objectRef2 = objectRef3;
                                    longRef6 = longRef10;
                                    longRef3 = longRef9;
                                    longRef7 = longRef8;
                                    booleanRef = booleanRef2;
                                    usageEvents = usageEventsQueryEvents;
                                    event = event2;
                                    evidence$screenOff(booleanRef, longRef7, longRef3, from, to, objectRef2, longRef6, map3, timeStamp);
                                } else if (eventType != 27) {
                                    j2 = j5;
                                    map2 = map4;
                                    i2 = i3;
                                    longRef2 = longRef10;
                                    longRef3 = longRef9;
                                    usageEvents = usageEventsQueryEvents;
                                    event = event2;
                                    objectRef = objectRef3;
                                    longRef4 = longRef8;
                                } else {
                                    j4 = j5;
                                    map2 = map4;
                                    i2 = i3;
                                    objectRef2 = objectRef3;
                                    longRef6 = longRef10;
                                    longRef3 = longRef9;
                                    longRef7 = longRef8;
                                    booleanRef = booleanRef2;
                                    usageEvents = usageEventsQueryEvents;
                                    event = event2;
                                    evidence$screenOff(booleanRef2, longRef8, longRef9, from, to, objectRef2, longRef6, map3, timeStamp);
                                    if (from <= timeStamp && timeStamp <= to) {
                                        i3 = i2 + 1;
                                        map4 = map2;
                                        usageEventsQueryEvents = usageEvents;
                                        j5 = j4;
                                        objectRef3 = objectRef2;
                                        longRef10 = longRef6;
                                        longRef9 = longRef3;
                                        longRef8 = longRef7;
                                        booleanRef2 = booleanRef;
                                        event2 = event;
                                    }
                                }
                                j3 = j4;
                                objectRef = objectRef2;
                                longRef5 = longRef6;
                                longRef4 = longRef7;
                                booleanRef2 = booleanRef;
                                map4 = map2;
                                j5 = j3;
                                longRef10 = longRef5;
                                longRef8 = longRef4;
                                objectRef3 = objectRef;
                                i3 = i2;
                                usageEventsQueryEvents = usageEvents;
                                longRef9 = longRef3;
                                event2 = event;
                            } else {
                                long j7 = j5;
                                map2 = map4;
                                i2 = i3;
                                Ref.ObjectRef objectRef4 = objectRef3;
                                longRef2 = longRef10;
                                longRef3 = longRef9;
                                Ref.LongRef longRef11 = longRef8;
                                usageEvents = usageEventsQueryEvents;
                                event = event2;
                                if (booleanRef2.element) {
                                    longRef4 = longRef11;
                                } else {
                                    booleanRef2.element = true;
                                    longRef4 = longRef11;
                                    longRef4.element = timeStamp;
                                }
                                j3 = j7;
                                objectRef = objectRef4;
                                longRef5 = longRef2;
                                map4 = map2;
                                j5 = j3;
                                longRef10 = longRef5;
                                longRef8 = longRef4;
                                objectRef3 = objectRef;
                                i3 = i2;
                                usageEventsQueryEvents = usageEvents;
                                longRef9 = longRef3;
                                event2 = event;
                            }
                            j3 = j2;
                            longRef5 = longRef2;
                            map4 = map2;
                            j5 = j3;
                            longRef10 = longRef5;
                            longRef8 = longRef4;
                            objectRef3 = objectRef;
                            i3 = i2;
                            usageEventsQueryEvents = usageEvents;
                            longRef9 = longRef3;
                            event2 = event;
                        } else {
                            long j8 = j5;
                            map2 = map4;
                            i2 = i3;
                            Ref.LongRef longRef12 = longRef10;
                            longRef3 = longRef9;
                            usageEvents = usageEventsQueryEvents;
                            event = event2;
                            objectRef = objectRef3;
                            longRef4 = longRef8;
                            evidence$closeApp(objectRef, longRef12, map3, from, to, timeStamp);
                            if (!booleanRef2.element && Build.VERSION.SDK_INT < 28) {
                                booleanRef2.element = true;
                                longRef4.element = timeStamp;
                            }
                            objectRef.element = event.getPackageName();
                            longRef5 = longRef12;
                            longRef5.element = timeStamp;
                            if (from > timeStamp || timeStamp > to) {
                                j3 = j8;
                                map4 = map2;
                                j5 = j3;
                                longRef10 = longRef5;
                                longRef8 = longRef4;
                                objectRef3 = objectRef;
                                i3 = i2;
                                usageEventsQueryEvents = usageEvents;
                                longRef9 = longRef3;
                                event2 = event;
                            } else {
                                HashMap map5 = map2;
                                String packageName = event.getPackageName();
                                Integer num = (Integer) map2.get(event.getPackageName());
                                map5.put(packageName, Integer.valueOf((num != null ? num.intValue() : 0) + 1));
                                j5 = j8 == 0 ? timeStamp : j8;
                                map4 = map2;
                                longRef10 = longRef5;
                                longRef8 = longRef4;
                                objectRef3 = objectRef;
                                j6 = timeStamp;
                                i3 = i2;
                                usageEventsQueryEvents = usageEvents;
                                longRef9 = longRef3;
                                event2 = event;
                            }
                        }
                    } catch (Exception e) {
                        e = e;
                        jSONObject = jSONObjectPut;
                    }
                    message = e.getMessage();
                    if (message == null) {
                        message = e.getClass().getSimpleName();
                    }
                    Intrinsics.checkNotNull(message);
                    jSONObject.put(NotificationCompat.CATEGORY_ERROR, StringsKt.take(message, 80));
                    return jSONObject;
                }
                jSONObject.put(DebugKt.DEBUG_PROPERTY_VALUE_ON, longRef.element).put("boots", i).put("apps", jSONObject2);
                if (j > 0) {
                    jSONObject.put("fu", j).put("lu", j6);
                }
            } catch (Exception e2) {
                e = e2;
                message = e.getMessage();
                if (message == null) {
                    message = e.getClass().getSimpleName();
                }
                Intrinsics.checkNotNull(message);
                jSONObject.put(NotificationCompat.CATEGORY_ERROR, StringsKt.take(message, 80));
            }
            HashMap map6 = map4;
            i = i3;
            longRef = longRef9;
            j = j5;
            evidence$screenOff(booleanRef2, longRef8, longRef, from, to, objectRef3, longRef10, map3, to);
            jSONObject2 = new JSONObject();
            Set setEntrySet = map3.entrySet();
            Intrinsics.checkNotNullExpressionValue(setEntrySet, "<get-entries>(...)");
            for (Map.Entry entry : CollectionsKt.take(CollectionsKt.sortedWith(setEntrySet, new Comparator() { // from class: com.mge.guard.Beat$evidence$$inlined$sortedByDescending$1
                @Override // java.util.Comparator
                public final int compare(T t, T t2) {
                    return ComparisonsKt.compareValues((Long) ((Map.Entry) t2).getValue(), (Long) ((Map.Entry) t).getValue());
                }
            }), 15)) {
                Intrinsics.checkNotNull(entry);
                Object key = entry.getKey();
                Intrinsics.checkNotNullExpressionValue(key, "component1(...)");
                String str2 = (String) key;
                Object value = entry.getValue();
                Intrinsics.checkNotNullExpressionValue(value, "component2(...)");
                Long l = (Long) value;
                if (l.longValue() >= 5000) {
                    map = map6;
                    int i4 = WhenMappings.$EnumSwitchMapping$0[Rules.INSTANCE.classify(c, str2).ordinal()];
                    if (i4 == 1) {
                        str = "b";
                    } else if (i4 == 2) {
                        str = "a";
                    } else if (i4 == 3) {
                        str = "t";
                    } else {
                        if (i4 != 4) {
                            throw new NoWhenBranchMatchedException();
                        }
                        str = "s";
                    }
                    JSONObject jSONObjectPut2 = new JSONObject().put("l", Rules.INSTANCE.label(c, str2)).put("fg", l.longValue());
                    Integer num2 = (Integer) map.get(str2);
                    jSONObject2.put(str2, jSONObjectPut2.put("o", num2 != null ? num2.intValue() : 0).put("k", str));
                } else {
                    map = map6;
                }
                map6 = map;
            }
            jSONObject = jSONObjectPut;
        } catch (Exception e3) {
            e = e3;
            jSONObject = jSONObjectPut;
        }
        return jSONObject;
    }

    private static final long evidence$clip(long j, long j2, long j3) {
        return RangesKt.coerceIn(j3, j, j2);
    }

    private static final void evidence$closeApp(Ref.ObjectRef<String> objectRef, Ref.LongRef longRef, HashMap<String, Long> map, long j, long j2, long j3) {
        String str = objectRef.element;
        if (str == null) {
            return;
        }
        long jEvidence$clip = evidence$clip(j, j2, longRef.element);
        long jEvidence$clip2 = evidence$clip(j, j2, j3);
        if (jEvidence$clip2 > jEvidence$clip) {
            HashMap<String, Long> map2 = map;
            Long l = map.get(str);
            map2.put(str, Long.valueOf((l != null ? l.longValue() : 0L) + (jEvidence$clip2 - jEvidence$clip)));
        }
        objectRef.element = null;
    }

    private static final void evidence$screenOff(Ref.BooleanRef booleanRef, Ref.LongRef longRef, Ref.LongRef longRef2, long j, long j2, Ref.ObjectRef<String> objectRef, Ref.LongRef longRef3, HashMap<String, Long> map, long j3) {
        if (booleanRef.element) {
            long jEvidence$clip = evidence$clip(j, j2, longRef.element);
            long jEvidence$clip2 = evidence$clip(j, j2, j3);
            if (jEvidence$clip2 > jEvidence$clip) {
                longRef2.element += jEvidence$clip2 - jEvidence$clip;
            }
        }
        booleanRef.element = false;
        evidence$closeApp(objectRef, longRef3, map, j, j2, j3);
    }
}
