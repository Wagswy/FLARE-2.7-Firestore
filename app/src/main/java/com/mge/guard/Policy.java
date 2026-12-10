package com.mge.guard;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.DebugKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: Policy.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Policy {
    public static final Policy INSTANCE = new Policy();
    private static final ZoneId IST;

    /* JADX INFO: compiled from: Policy.kt */
    public enum State {
        NORMAL,
        TEST,
        NIGHT_ONLY,
        NIGHT_LOCK,
        NIGHT_REPORT;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<State> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: Policy.kt */
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[State.values().length];
            try {
                iArr[State.TEST.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[State.NIGHT_ONLY.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[State.NIGHT_LOCK.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[State.NIGHT_REPORT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[State.NORMAL.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public final boolean inWindow(int minute, int from, int to) {
        if (from == to) {
            return false;
        }
        if (from < to) {
            if (from > minute || minute >= to) {
                return false;
            }
        } else if (minute < from && minute >= to) {
            return false;
        }
        return true;
    }

    private Policy() {
    }

    static {
        ZoneId zoneIdOf = ZoneId.of("Asia/Kolkata");
        Intrinsics.checkNotNullExpressionValue(zoneIdOf, "of(...)");
        IST = zoneIdOf;
    }

    public final ZoneId getIST() {
        return IST;
    }

    /* JADX INFO: compiled from: Policy.kt */
    public static final class Now {
        private final State state;
        private final String title;
        private final long until;

        public Now(State state, long j, String str) {
            Intrinsics.checkNotNullParameter(state, "state");
            this.state = state;
            this.until = j;
            this.title = str;
        }

        public final State getState() {
            return this.state;
        }

        public final String getTitle() {
            return this.title;
        }

        public final long getUntil() {
            return this.until;
        }
    }

    public final Integer hm(String s) {
        String string;
        MatchResult matchResultFind$default;
        Regex regex = new Regex("^([01]\\d|2[0-3]):([0-5]\\d)$");
        if (s == null || (string = StringsKt.trim((CharSequence) s).toString()) == null || (matchResultFind$default = Regex.find$default(regex, string, 0, 2, null)) == null) {
            return null;
        }
        return Integer.valueOf((Integer.parseInt(matchResultFind$default.getGroupValues().get(1)) * 60) + Integer.parseInt(matchResultFind$default.getGroupValues().get(2)));
    }

    public final long nightEnd(long t, int to) {
        Instant instantOfEpochMilli = Instant.ofEpochMilli(t);
        ZoneId zoneId = IST;
        ZonedDateTime zonedDateTimeAtZone = instantOfEpochMilli.atZone(zoneId);
        ZonedDateTime zonedDateTimePlusMinutes = zonedDateTimeAtZone.toLocalDate().atStartOfDay(zoneId).plusMinutes(to);
        if (!zonedDateTimePlusMinutes.toInstant().isAfter(zonedDateTimeAtZone.toInstant())) {
            zonedDateTimePlusMinutes = zonedDateTimePlusMinutes.plusDays(1L);
        }
        return zonedDateTimePlusMinutes.toInstant().toEpochMilli();
    }

    public final Now decide(long t, List<Triple<Long, Long, String>> tests, int preMin, JSONObject night) {
        Intrinsics.checkNotNullParameter(tests, "tests");
        for (Triple<Long, Long, String> triple : tests) {
            long jLongValue = triple.component1().longValue();
            long jLongValue2 = triple.component2().longValue();
            String strComponent3 = triple.component3();
            if (t >= jLongValue - (((long) preMin) * OffLock.BREAK_BLIND_MS) && t < jLongValue2) {
                return new Now(State.TEST, jLongValue2, strComponent3);
            }
        }
        if (night != null && night.optBoolean(DebugKt.DEBUG_PROPERTY_VALUE_ON)) {
            Integer numHm = hm(night.optString("from"));
            Integer numHm2 = hm(night.optString("to"));
            if (numHm != null && numHm2 != null) {
                ZonedDateTime zonedDateTimeAtZone = Instant.ofEpochMilli(t).atZone(IST);
                if (inWindow((zonedDateTimeAtZone.getHour() * 60) + zonedDateTimeAtZone.getMinute(), numHm.intValue(), numHm2.intValue())) {
                    String strOptString = night.optString("mode");
                    return new Now(Intrinsics.areEqual(strOptString, "lock") ? State.NIGHT_LOCK : Intrinsics.areEqual(strOptString, "report") ? State.NIGHT_REPORT : State.NIGHT_ONLY, nightEnd(t, numHm2.intValue()), null);
                }
            }
        }
        return new Now(State.NORMAL, 0L, null);
    }

    public final List<Triple<Long, Long, String>> tests(JSONObject conf) {
        Intrinsics.checkNotNullParameter(conf, "conf");
        JSONArray jSONArrayOptJSONArray = conf.optJSONArray("lock");
        if (jSONArrayOptJSONArray == null) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        int length = jSONArrayOptJSONArray.length();
        for (int i = 0; i < length; i++) {
            JSONArray jSONArrayOptJSONArray2 = jSONArrayOptJSONArray.optJSONArray(i);
            if (jSONArrayOptJSONArray2 != null) {
                Util util = Util.INSTANCE;
                String strOptString = jSONArrayOptJSONArray2.optString(0);
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                long iso = util.parseIso(strOptString);
                Util util2 = Util.INSTANCE;
                String strOptString2 = jSONArrayOptJSONArray2.optString(1);
                Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                long iso2 = util2.parseIso(strOptString2);
                if (iso > 0 && iso2 > iso) {
                    arrayList.add(new Triple(Long.valueOf(iso), Long.valueOf(iso2), jSONArrayOptJSONArray2.optString(2, "Ignite test")));
                }
            }
        }
        return arrayList;
    }

    public static /* synthetic */ Now now$default(Policy policy, Context context, long j, int i, Object obj) {
        if ((i & 2) != 0) {
            j = System.currentTimeMillis();
        }
        return policy.now(context, j);
    }

    public final Now now(Context c, long t) {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONObject jSONObjectConf = Store.INSTANCE.conf(c);
        return decide(t, tests(jSONObjectConf), RangesKt.coerceIn(jSONObjectConf.optInt("lock_pre", 5), 0, 30), jSONObjectConf.optJSONObject("night"));
    }

    public final Map<String, Integer> limits(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return limitsOf(Store.INSTANCE.conf(c).optJSONArray("limits"));
    }

    public final Map<String, Integer> limitsOf(JSONArray a) {
        if (a == null) {
            return MapsKt.emptyMap();
        }
        HashMap map = new HashMap();
        int length = a.length();
        for (int i = 0; i < length; i++) {
            JSONObject jSONObjectOptJSONObject = a.optJSONObject(i);
            if (jSONObjectOptJSONObject != null) {
                String strOptString = jSONObjectOptJSONObject.optString("p");
                int iOptInt = jSONObjectOptJSONObject.optInt("min", 0);
                Intrinsics.checkNotNull(strOptString);
                if (!StringsKt.isBlank(strOptString) && iOptInt > 0) {
                    map.put(strOptString, Integer.valueOf(iOptInt));
                }
            }
        }
        return map;
    }

    public final List<String> lockNames(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONArray jSONArrayOptJSONArray = Store.INSTANCE.conf(c).optJSONArray("lock_names");
        if (jSONArrayOptJSONArray == null) {
            return CollectionsKt.listOf("Ignite");
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            arrayList.add(jSONArrayOptJSONArray.optString(((IntIterator) it).nextInt()));
        }
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            String str = (String) obj;
            Intrinsics.checkNotNull(str);
            if (!StringsKt.isBlank(str)) {
                arrayList2.add(obj);
            }
        }
        ArrayList arrayListListOf = arrayList2;
        if (arrayListListOf.isEmpty()) {
            arrayListListOf = CollectionsKt.listOf("Ignite");
        }
        return arrayListListOf;
    }

    public final boolean isLockApp(String label, String pkg, List<String> names) {
        Intrinsics.checkNotNullParameter(label, "label");
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(names, "names");
        String lowerCase = StringsKt.trim((CharSequence) label).toString().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (!Intrinsics.areEqual(pkg, "com.mge.ignite")) {
            List<String> list = names;
            if ((list instanceof Collection) && list.isEmpty()) {
                return false;
            }
            for (String str : list) {
                if (!StringsKt.isBlank(str)) {
                    String lowerCase2 = StringsKt.trim((CharSequence) str).toString().toLowerCase(Locale.ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                    if (StringsKt.startsWith$default(lowerCase, lowerCase2, false, 2, (Object) null)) {
                    }
                }
            }
            return false;
        }
        return true;
    }

    public final String tag(State s) {
        Intrinsics.checkNotNullParameter(s, "s");
        int i = WhenMappings.$EnumSwitchMapping$0[s.ordinal()];
        if (i == 1) {
            return "test";
        }
        if (i == 2) {
            return "night_only";
        }
        if (i == 3) {
            return "night_lock";
        }
        if (i == 4) {
            return "night_report";
        }
        if (i == 5) {
            return null;
        }
        throw new NoWhenBranchMatchedException();
    }
}
