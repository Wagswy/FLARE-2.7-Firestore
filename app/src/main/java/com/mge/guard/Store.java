package com.mge.guard;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: Store.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Store {
    private static final int MAX_QUEUE = 400;
    public static final Store INSTANCE = new Store();
    private static final Object lock = new Object();

    private Store() {
    }

    private final SharedPreferences p(Context c) {
        SharedPreferences sharedPreferences = c.getApplicationContext().getSharedPreferences("guard", 0);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        return sharedPreferences;
    }

    public final String device(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return p(c).getString("device", null);
    }

    public final String secret(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return p(c).getString("secret", null);
    }

    public final boolean registered(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return (device(c) == null || secret(c) == null) ? false : true;
    }

    public final String code(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String string = p(c).getString("code", "");
        return string == null ? "" : string;
    }

    public final void saveRegistration(Context c, String device, String secret, JSONObject conf) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(device, "device");
        Intrinsics.checkNotNullParameter(secret, "secret");
        Intrinsics.checkNotNullParameter(conf, "conf");
        if (!Intrinsics.areEqual(device(c), device)) {
            Beat.INSTANCE.forget(c);
        }
        p(c).edit().putString("device", device).putString("secret", secret).apply();
        saveConf(c, conf);
    }

    public final void clearRegistration(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        p(c).edit().remove("device").remove("secret").remove("code").remove("conf").remove("queue").remove("inst_hash").remove("setup_until").remove("local_pause").remove("cmd_q").remove("cmd_seen").remove("poll_v").remove("web_q").apply();
    }

    public final JSONObject conf(Context c) {
        String str = "{}";
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            String string = p(c).getString("conf", "{}");
            if (string != null) {
                str = string;
            }
            return new JSONObject(str);
        } catch (Exception unused) {
            return new JSONObject();
        }
    }

    public final void saveConf(Context c, JSONObject conf) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(conf, "conf");
        try {
            Web.INSTANCE.mergeLists(conf(c), conf);
        } catch (Exception unused) {
        }
        SharedPreferences.Editor editorPutLong = p(c).edit().putString("conf", conf.toString()).putLong("conf_at", System.currentTimeMillis());
        if (conf.has("code") && !conf.isNull("code")) {
            editorPutLong.putString("code", conf.optString("code"));
        }
        editorPutLong.apply();
    }

    public final Set<String> allowPkgs(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONArray jSONArrayOptJSONArray = conf(c).optJSONArray("allow");
        if (jSONArrayOptJSONArray == null) {
            return SetsKt.emptySet();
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
        return CollectionsKt.toSet(arrayList2);
    }

    public final List<String> allowNames(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONArray jSONArrayOptJSONArray = conf(c).optJSONArray("allow_names");
        if (jSONArrayOptJSONArray == null) {
            return CollectionsKt.listOf((Object[]) new String[]{"Ignite", "Meritova"});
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
            if (!StringsKt.isBlank((String) obj)) {
                arrayList2.add(obj);
            }
        }
        return arrayList2;
    }

    public final String home(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String strOptString = conf(c).optString("home", "");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        String string = StringsKt.trim((CharSequence) strOptString).toString();
        if (StringsKt.isBlank(string) || Intrinsics.areEqual(string, "null")) {
            return null;
        }
        return string;
    }

    public final String homeLabel(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String strOptString = conf(c).optString("home_label", "");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        String string = StringsKt.trim((CharSequence) strOptString).toString();
        if (StringsKt.isBlank(string) || Intrinsics.areEqual(string, "null")) {
            return null;
        }
        return string;
    }

    public final String mode(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String strOptString = conf(c).optString("mode", "bounce");
        return StringsKt.isBlank(strOptString) ? "bounce" : strOptString;
    }

    public final int reportEverySec(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return RangesKt.coerceIn(conf(c).optInt("every", 300), 60, 3600);
    }

    public final long setupUntil(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return p(c).getLong("setup_until", 0L);
    }

    public final void setSetupUntil(Context c, long t) {
        Intrinsics.checkNotNullParameter(c, "c");
        p(c).edit().putLong("setup_until", t).apply();
    }

    public final long localPause(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return p(c).getLong("local_pause", 0L);
    }

    public final void setLocalPause(Context c, long t) {
        Intrinsics.checkNotNullParameter(c, "c");
        p(c).edit().putLong("local_pause", t).apply();
    }

    public final long serverPauseUntil(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String strOptString = conf(c).optString("pause_until", "");
        Intrinsics.checkNotNull(strOptString);
        if (StringsKt.isBlank(strOptString) || Intrinsics.areEqual(strOptString, "null")) {
            return 0L;
        }
        return Util.INSTANCE.parseIso(strOptString);
    }

    public final long pausedUntil(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return Math.max(setupUntil(c), Math.max(localPause(c), serverPauseUntil(c)));
    }

    public final boolean isPaused(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return !registered(c) || pausedUntil(c) > System.currentTimeMillis();
    }

    public final boolean pinSet(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String strOptString = conf(c).optString("pin_sha", "");
        Intrinsics.checkNotNull(strOptString);
        return (StringsKt.isBlank(strOptString) || Intrinsics.areEqual(strOptString, "null")) ? false : true;
    }

    public final boolean pinOk(Context c, String pin) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(pin, "pin");
        JSONObject jSONObjectConf = conf(c);
        String strOptString = jSONObjectConf.optString("pin_salt", "");
        String strOptString2 = jSONObjectConf.optString("pin_sha", "");
        Intrinsics.checkNotNull(strOptString);
        if (StringsKt.isBlank(strOptString)) {
            return false;
        }
        Intrinsics.checkNotNull(strOptString2);
        if (StringsKt.isBlank(strOptString2) || Intrinsics.areEqual(strOptString, "null")) {
            return false;
        }
        return StringsKt.equals(Util.INSTANCE.sha256(strOptString + StringsKt.trim((CharSequence) pin).toString()), strOptString2, true);
    }

    public final int pinFails(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return p(c).getInt("pin_fails", 0);
    }

    public final void setPinFails(Context c, int n) {
        Intrinsics.checkNotNullParameter(c, "c");
        p(c).edit().putInt("pin_fails", n).apply();
    }

    public final long pinLockedUntil(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return p(c).getLong("pin_locked", 0L);
    }

    public final void setPinLockedUntil(Context c, long t) {
        Intrinsics.checkNotNullParameter(c, "c");
        p(c).edit().putLong("pin_locked", t).apply();
    }

    public final void addEvent(Context c, String kind, String pkg, String label, String detail) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(kind, "kind");
        synchronized (lock) {
            Store store = INSTANCE;
            JSONArray jSONArrayQueue = store.queue(c);
            long jCurrentTimeMillis = System.currentTimeMillis();
            if (jSONArrayQueue.length() > 0) {
                JSONObject jSONObject = jSONArrayQueue.getJSONObject(jSONArrayQueue.length() - 1);
                if (Intrinsics.areEqual(jSONObject.optString("k"), kind)) {
                    if (Intrinsics.areEqual(jSONObject.optString("p", ""), pkg == null ? "" : pkg) && jCurrentTimeMillis - jSONObject.optLong("t", 0L) < 120000) {
                        if (Intrinsics.areEqual(jSONObject.optString("d", ""), detail == null ? "" : detail)) {
                            jSONObject.put("n", jSONObject.optInt("n", 1) + 1).put("t", jCurrentTimeMillis);
                            store.p(c).edit().putString("queue", jSONArrayQueue.toString()).apply();
                            return;
                        }
                    }
                }
            }
            JSONObject jSONObjectPut = new JSONObject().put("at", Util.INSTANCE.iso(jCurrentTimeMillis)).put("t", jCurrentTimeMillis).put("k", kind).put("n", 1);
            if (pkg != null) {
                jSONObjectPut.put("p", pkg);
            }
            if (label != null) {
                jSONObjectPut.put("l", label);
            }
            if (detail != null) {
                jSONObjectPut.put("d", detail);
            }
            jSONArrayQueue.put(jSONObjectPut);
            if (jSONArrayQueue.length() > MAX_QUEUE) {
                JSONArray jSONArray = new JSONArray();
                int length = jSONArrayQueue.length();
                for (int length2 = jSONArrayQueue.length() - MAX_QUEUE; length2 < length; length2++) {
                    jSONArray.put(jSONArrayQueue.get(length2));
                }
                jSONArrayQueue = jSONArray;
            }
            INSTANCE.p(c).edit().putString("queue", jSONArrayQueue.toString()).apply();
            Unit unit = Unit.INSTANCE;
        }
    }

    public final JSONArray queue(Context c) {
        String str = "[]";
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            String string = p(c).getString("queue", "[]");
            if (string != null) {
                str = string;
            }
            return new JSONArray(str);
        } catch (Exception unused) {
            return new JSONArray();
        }
    }

    public final void dropSent(Context c, JSONArray sent) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(sent, "sent");
        synchronized (lock) {
            JSONArray jSONArrayQueue = INSTANCE.queue(c);
            JSONArray jSONArray = new JSONArray();
            int length = jSONArrayQueue.length();
            for (int i = 0; i < length; i++) {
                JSONObject jSONObject = jSONArrayQueue.getJSONObject(i);
                if (i < sent.length()) {
                    int iOptInt = jSONObject.optInt("n", 1) - sent.getJSONObject(i).optInt("n", 1);
                    if (iOptInt > 0) {
                        jSONArray.put(new JSONObject(jSONObject.toString()).put("n", iOptInt).put("at", Util.INSTANCE.iso(jSONObject.optLong("t"))));
                    }
                } else {
                    jSONArray.put(jSONObject);
                }
            }
            INSTANCE.p(c).edit().putString("queue", jSONArray.toString()).apply();
            Unit unit = Unit.INSTANCE;
        }
    }

    public final String instHash(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String string = p(c).getString("inst_hash", "");
        return string == null ? "" : string;
    }

    public final void setInstHash(Context c, String h) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(h, "h");
        p(c).edit().putString("inst_hash", h).putLong("inst_at", System.currentTimeMillis()).apply();
    }

    public final long instAt(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return p(c).getLong("inst_at", 0L);
    }

    public final long lastOk(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return p(c).getLong("last_ok", 0L);
    }

    public final void setLastOk(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        p(c).edit().putLong("last_ok", System.currentTimeMillis()).apply();
    }

    public final String str(Context c, String k) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(k, "k");
        String string = p(c).getString(k, "");
        return string == null ? "" : string;
    }

    public final void setStr(Context c, String k, String v) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(k, "k");
        Intrinsics.checkNotNullParameter(v, "v");
        p(c).edit().putString(k, v).apply();
    }

    /* JADX INFO: renamed from: long, reason: not valid java name */
    public final long m69long(Context c, String k) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(k, "k");
        return p(c).getLong(k, 0L);
    }

    public final void setLong(Context c, String k, long v) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(k, "k");
        p(c).edit().putLong(k, v).apply();
    }

    public static /* synthetic */ boolean flag$default(Store store, Context context, String str, boolean z, int i, Object obj) {
        if ((i & 4) != 0) {
            z = false;
        }
        return store.flag(context, str, z);
    }

    public final boolean flag(Context c, String k, boolean def) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(k, "k");
        return p(c).getBoolean(k, def);
    }

    public final void setFlag(Context c, String k, boolean v) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(k, "k");
        p(c).edit().putBoolean(k, v).apply();
    }
}
