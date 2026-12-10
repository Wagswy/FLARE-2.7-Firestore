package com.mge.guard;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.PowerManager;
import android.provider.Settings;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.os.EnvironmentCompat;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: Reporter.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Reporter {
    public static final Reporter INSTANCE = new Reporter();
    private static volatile Context appCtx;
    private static volatile Pair<String, String> current;
    private static final Handler h;
    private static volatile String lastError;
    private static volatile long lastPoll;
    private static final Runnable pending;
    private static final Runnable pollNow;
    private static final HandlerThread thread;

    private Reporter() {
    }

    static {
        HandlerThread handlerThread = new HandlerThread("guard-report");
        handlerThread.start();
        thread = handlerThread;
        h = new Handler(handlerThread.getLooper());
        pending = new Runnable() { // from class: com.mge.guard.Reporter$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                Reporter.pending$lambda$2();
            }
        };
        pollNow = new Runnable() { // from class: com.mge.guard.Reporter$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                Reporter.pollNow$lambda$15();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pending$lambda$2() {
        Context context = appCtx;
        if (context != null) {
            INSTANCE.sendNow(context);
        }
    }

    public final String getLastError() {
        return lastError;
    }

    public final void setLastError(String str) {
        lastError = str;
    }

    public final Pair<String, String> getCurrent() {
        return current;
    }

    public final void setCurrent(Pair<String, String> pair) {
        current = pair;
    }

    public static /* synthetic */ void soon$default(Reporter reporter, Context context, long j, int i, Object obj) {
        if ((i & 2) != 0) {
            j = OffLock.OTHER_GRACE_MS;
        }
        reporter.soon(context, j);
    }

    public final void soon(Context c, long delayMs) {
        Intrinsics.checkNotNullParameter(c, "c");
        appCtx = c.getApplicationContext();
        Handler handler = h;
        Runnable runnable = pending;
        handler.removeCallbacks(runnable);
        handler.postDelayed(runnable, delayMs);
    }

    public final void later(Context c, long delayMs, final Function0<Unit> block) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(block, "block");
        h.postDelayed(new Runnable() { // from class: com.mge.guard.Reporter$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                block.invoke();
            }
        }, delayMs);
    }

    public final synchronized boolean sendNow(Context c) {
        JSONArray jSONArray;
        boolean z;
        int i;
        int i2;
        JSONArray jSONArray2;
        JSONObject jSONObject;
        String str;
        JSONArray jSONArray3;
        JSONArray jSONArray4;
        boolean z2;
        String str2;
        HashSet hashSet;
        Intrinsics.checkNotNullParameter(c, "c");
        if (!Store.INSTANCE.registered(c)) {
            return false;
        }
        try {
            Beat.INSTANCE.tick(c);
            Pair<JSONObject, JSONObject> pair = Collect.INSTANCE.today(c);
            JSONObject jSONObjectComponent1 = pair.component1();
            JSONObject jSONObjectComponent2 = pair.component2();
            JSONArray jSONArrayQueue = Store.INSTANCE.queue(c);
            JSONArray jSONArray5 = new JSONArray();
            int iMin = Math.min(jSONArrayQueue.length(), 60);
            for (int i3 = 0; i3 < iMin; i3++) {
                jSONArray5.put(jSONArrayQueue.get(i3));
            }
            JSONArray jSONArray6 = new JSONArray();
            int length = jSONArray5.length();
            for (int i4 = 0; i4 < length; i4++) {
                JSONObject jSONObject2 = new JSONObject(jSONArray5.getJSONObject(i4).toString());
                jSONObject2.remove("t");
                jSONArray6.put(jSONObject2);
            }
            JSONObject jSONObjectPut = new JSONObject().put("v", BuildConfig.VERSION_NAME).put("day", Util.INSTANCE.today()).put("model", StringsKt.trim((CharSequence) (Build.MANUFACTURER + " " + Build.MODEL)).toString()).put("android", Build.VERSION.RELEASE).put("st", status(c)).put("apps", jSONObjectComponent1).put("tot", jSONObjectComponent2).put("ev", jSONArray6);
            String strListVersion = Web.INSTANCE.listVersion(c);
            if (strListVersion != null) {
                jSONObjectPut.put("wv", strListVersion);
            }
            Pair<String, String> pair2 = current;
            if (pair2 != null) {
                jSONObjectPut.put("cur", new JSONObject().put("p", pair2.component1()).put("l", pair2.component2()));
            }
            List<Pair<String, String>> listInstalled = Rules.INSTANCE.installed(c);
            String strSha256 = Util.INSTANCE.sha256(CollectionsKt.joinToString$default(listInstalled, "|", null, null, 0, null, new Function1() { // from class: com.mge.guard.Reporter$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    return Reporter.sendNow$lambda$7((Pair) obj);
                }
            }, 30, null));
            boolean z3 = !Intrinsics.areEqual(strSha256, Store.INSTANCE.instHash(c)) || System.currentTimeMillis() - Store.INSTANCE.instAt(c) > 21600000;
            if (z3) {
                JSONArray jSONArray7 = new JSONArray();
                Iterator<T> it = listInstalled.iterator();
                while (it.hasNext()) {
                    Pair pair3 = (Pair) it.next();
                    jSONArray7.put(new JSONObject().put("p", (String) pair3.component1()).put("l", (String) pair3.component2()));
                }
                Unit unit = Unit.INSTANCE;
                jSONObjectPut.put("inst", jSONArray7);
            }
            String str3 = null;
            JSONArray jSONArrayUnsent$default = Beat.unsent$default(Beat.INSTANCE, c, 0, 2, null);
            JSONObject jSONObjectPut2 = new JSONObject().put("id", Beat.INSTANCE.identity(c)).put("spans", jSONArrayUnsent$default);
            JSONArray jSONArray8 = new JSONArray();
            HashSet hashSet2 = new HashSet();
            JSONArray jSONArrayOptJSONArray = Store.INSTANCE.conf(c).optJSONArray("need");
            if (jSONArrayOptJSONArray != null) {
                int iMin2 = Math.min(jSONArrayOptJSONArray.length(), 5);
                int i5 = 0;
                while (i5 < iMin2) {
                    JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i5);
                    if (jSONObjectOptJSONObject == null) {
                        i = i5;
                        i2 = iMin2;
                        jSONArray2 = jSONArrayOptJSONArray;
                        jSONObject = jSONObjectPut2;
                        str2 = str3;
                        jSONArray4 = jSONArrayUnsent$default;
                        str = strSha256;
                        z2 = z3;
                        hashSet = hashSet2;
                        jSONArray3 = jSONArray8;
                    } else {
                        i = i5;
                        i2 = iMin2;
                        jSONArray2 = jSONArrayOptJSONArray;
                        jSONObject = jSONObjectPut2;
                        str = strSha256;
                        jSONArray3 = jSONArray8;
                        jSONArray4 = jSONArrayUnsent$default;
                        z2 = z3;
                        str2 = null;
                        hashSet = hashSet2;
                        JSONObject jSONObjectEvidence = Beat.INSTANCE.evidence(c, jSONObjectOptJSONObject.optLong("id"), jSONObjectOptJSONObject.optLong("f"), jSONObjectOptJSONObject.optLong("t"));
                        if (jSONObjectEvidence != null) {
                            jSONArray3.put(jSONObjectEvidence);
                            hashSet.add(Long.valueOf(jSONObjectOptJSONObject.optLong("id")));
                        }
                    }
                    i5 = i + 1;
                    jSONObjectPut2 = jSONObject;
                    jSONArray8 = jSONArray3;
                    hashSet2 = hashSet;
                    iMin2 = i2;
                    str3 = str2;
                    strSha256 = str;
                    jSONArrayUnsent$default = jSONArray4;
                    z3 = z2;
                    jSONArrayOptJSONArray = jSONArray2;
                }
            }
            JSONObject jSONObject3 = jSONObjectPut2;
            String str4 = str3;
            JSONArray jSONArray9 = jSONArrayUnsent$default;
            String str5 = strSha256;
            boolean z4 = z3;
            HashSet hashSet3 = hashSet2;
            JSONArray jSONArray10 = jSONArray8;
            if (jSONArray10.length() > 0) {
                jSONObject3.put("gx", jSONArray10);
            }
            jSONObjectPut.put("hb", jSONObject3);
            JSONArray jSONArrayPending = Cmds.INSTANCE.pending(c);
            if (jSONArrayPending.length() > 0) {
                jSONObjectPut.put("cmd", jSONArrayPending);
            }
            Api api = Api.INSTANCE;
            JSONObject jSONObjectPut3 = new JSONObject().put("p_device", Store.INSTANCE.device(c)).put("p_secret", Store.INSTANCE.secret(c)).put("p_r", jSONObjectPut);
            Intrinsics.checkNotNullExpressionValue(jSONObjectPut3, "put(...)");
            JSONObject jSONObjectRpc$default = Api.rpc$default(api, "etp_guard_report", jSONObjectPut3, 0, 4, null);
            if (!jSONObjectRpc$default.optBoolean("ok")) {
                String strOptString = jSONObjectRpc$default.optString("error");
                if (Intrinsics.areEqual(strOptString, "retired") || Intrinsics.areEqual(strOptString, EnvironmentCompat.MEDIA_UNKNOWN)) {
                    retire(c);
                }
                lastError = strOptString;
                return false;
            }
            Store.INSTANCE.saveConf(c, jSONObjectRpc$default);
            Store.INSTANCE.dropSent(c, jSONArray5);
            Cmds.INSTANCE.acked(c, jSONArrayPending.length());
            Cmds.INSTANCE.handle(c, jSONObjectRpc$default.optJSONArray("cmds"));
            if (z4) {
                Store.INSTANCE.setInstHash(c, str5);
            }
            if (jSONArray9.length() > 0) {
                jSONArray = jSONArray9;
                Beat.INSTANCE.acked(c, jSONArray.getJSONArray(jSONArray9.length() - 1).optLong(0));
            } else {
                jSONArray = jSONArray9;
            }
            Store.INSTANCE.setLastOk(c);
            lastError = str4;
            try {
                Web.flushSoon$default(Web.INSTANCE, c, 0L, 2, null);
            } catch (Exception unused) {
            }
            JSONArray jSONArrayOptJSONArray2 = jSONObjectRpc$default.optJSONArray("need");
            z = false;
            if (jSONArrayOptJSONArray2 != null) {
                for (int idxNeed = 0; idxNeed < jSONArrayOptJSONArray2.length(); idxNeed++) {
                    JSONObject jSONObjectOptJSONObject2 = jSONArrayOptJSONArray2.optJSONObject(idxNeed);
                    Long needId = jSONObjectOptJSONObject2 != null ? Long.valueOf(jSONObjectOptJSONObject2.optLong("id")) : null;
                    if (!hashSet3.contains(needId)) {
                        z = true;
                        break;
                    }
                }
            }
            if (jSONArray.length() >= 300 || (z && Collect.INSTANCE.usageAccess(c))) {
                soon(c, 5000L);
            }
            return true;
        } catch (Exception e) {
            String message = e.getMessage();
            if (message == null) {
                message = e.getClass().getSimpleName();
            }
            lastError = message;
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence sendNow$lambda$7(Pair it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return (CharSequence) it.getFirst();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pollNow$lambda$15() {
        Context context = appCtx;
        if (context != null) {
            INSTANCE.poll(context, true);
        }
    }

    public final void pollSoon(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        appCtx = c.getApplicationContext();
        Handler handler = h;
        Runnable runnable = pollNow;
        handler.removeCallbacks(runnable);
        handler.postDelayed(runnable, 2000L);
    }

    public final void pollMaybe(final Context c, boolean screenOn) {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONObject jSONObjectConf = Store.INSTANCE.conf(c);
        if (Store.INSTANCE.registered(c) && jSONObjectConf.has("poll")) {
            if (System.currentTimeMillis() - lastPoll < ((long) (screenOn ? RangesKt.coerceIn(jSONObjectConf.optInt("poll", 60), 30, 600) : 180)) * 1000) {
                return;
            }
            appCtx = c.getApplicationContext();
            h.post(new Runnable() { // from class: com.mge.guard.Reporter$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    Reporter.pollMaybe$lambda$16(c);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pollMaybe$lambda$16(Context context) {
        Reporter reporter = INSTANCE;
        Context applicationContext = context.getApplicationContext();
        Intrinsics.checkNotNullExpressionValue(applicationContext, "getApplicationContext(...)");
        reporter.poll(applicationContext, false);
    }

    private final void poll(Context c, boolean force) {
        if (Store.INSTANCE.registered(c)) {
            if (force || System.currentTimeMillis() - lastPoll >= 25000) {
                lastPoll = System.currentTimeMillis();
                try {
                    JSONArray jSONArrayPending = Cmds.INSTANCE.pending(c);
                    Api api = Api.INSTANCE;
                    JSONObject jSONObjectPut = new JSONObject().put("p_device", Store.INSTANCE.device(c)).put("p_secret", Store.INSTANCE.secret(c)).put("p_done", jSONArrayPending);
                    Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
                    JSONObject jSONObjectRpc = api.rpc("etp_guard_poll", jSONObjectPut, 10000);
                    if (jSONObjectRpc.optBoolean("ok")) {
                        Cmds.INSTANCE.acked(c, jSONArrayPending.length());
                        Cmds.INSTANCE.handle(c, jSONObjectRpc.optJSONArray("cmds"));
                        String strOptString = jSONObjectRpc.optString("v");
                        String str = Store.INSTANCE.str(c, "poll_v");
                        Store store = Store.INSTANCE;
                        Intrinsics.checkNotNull(strOptString);
                        store.setStr(c, "poll_v", strOptString);
                        if (StringsKt.isBlank(str) || Intrinsics.areEqual(strOptString, str)) {
                            return;
                        }
                        soon(c, 0L);
                    }
                } catch (Exception unused) {
                }
            }
        }
    }

    private final void retire(Context c) {
        Store.INSTANCE.clearRegistration(c);
        Beat.INSTANCE.forget(c);
        try {
            Object systemService = c.getSystemService("device_policy");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.admin.DevicePolicyManager");
            DevicePolicyManager devicePolicyManager = (DevicePolicyManager) systemService;
            ComponentName componentName = new ComponentName(c, (Class<?>) AdminReceiver.class);
            if (devicePolicyManager.isAdminActive(componentName)) {
                devicePolicyManager.removeActiveAdmin(componentName);
            }
        } catch (Exception unused) {
        }
    }

    public final JSONObject status(Context c) throws JSONException {
        DevWatch.State stateCheck;
        Intrinsics.checkNotNullParameter(c, "c");
        Intent intentRegisterReceiver = c.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        int intExtra = intentRegisterReceiver != null ? (intentRegisterReceiver.getIntExtra("level", -1) * 100) / Math.max(1, intentRegisterReceiver.getIntExtra("scale", 100)) : -1;
        boolean z = (intentRegisterReceiver != null ? intentRegisterReceiver.getIntExtra("plugged", 0) : 0) != 0;
        Object systemService = c.getSystemService("power");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
        PowerManager powerManager = (PowerManager) systemService;
        try {
            stateCheck = DevWatch.INSTANCE.check(c, "found with a report");
        } catch (Exception unused) {
            stateCheck = DevWatch.INSTANCE.read(c);
        }
        JSONObject jSONObjectPut = new JSONObject().put("dev", stateCheck.getDev()).put("adb", stateCheck.getAdb()).put("wadb", stateCheck.getWadb());
        String str = Store.INSTANCE.str(c, "usb_kind");
        boolean zIsBlank = StringsKt.isBlank(str);
        Object obj = str;
        if (zIsBlank) {
            obj = JSONObject.NULL;
        }
        JSONObject jSONObjectPut2 = jSONObjectPut.put("usb", obj).put("acc", accessibilityOn(c)).put("adm", adminOn(c)).put("usage", Collect.INSTANCE.usageAccess(c)).put("overlay", Settings.canDrawOverlays(c)).put("notif", NotificationManagerCompat.from(c).areNotificationsEnabled()).put("battery_opt", true ^ powerManager.isIgnoringBatteryOptimizations(c.getPackageName())).put("ign", Rules.INSTANCE.igniteInstalled(c)).put("paused", Store.INSTANCE.isPaused(c));
        Object objTag = Policy.INSTANCE.tag(Policy.now$default(Policy.INSTANCE, c, 0L, 2, null).getState());
        if (objTag == null) {
            objTag = JSONObject.NULL;
        }
        JSONObject jSONObjectPut3 = jSONObjectPut2.put("lk", objTag).put("web", Web.INSTANCE.mode(c).getTag()).put("bat", intExtra).put("chg", z).put("screen", powerManager.isInteractive());
        Object obj2 = lastError;
        if (obj2 == null) {
            obj2 = JSONObject.NULL;
        }
        JSONObject jSONObjectPut4 = jSONObjectPut3.put(NotificationCompat.CATEGORY_ERROR, obj2);
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut4, "put(...)");
        return jSONObjectPut4;
    }

    /* JADX WARN: Code duplicated, block: B:23:? A[RETURN, SYNTHETIC] */
    public final boolean accessibilityOn(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        String string = Settings.Secure.getString(c.getContentResolver(), "enabled_accessibility_services");
        if (string == null) {
            return false;
        }
        ComponentName componentName = new ComponentName(c, (Class<?>) GuardAccessibility.class);
        List listSplit$default = StringsKt.split$default((CharSequence) string, new char[]{':'}, false, 0, 6, (Object) null);
        if (!(listSplit$default instanceof Collection) || !listSplit$default.isEmpty()) {
            Iterator it = listSplit$default.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                if (Intrinsics.areEqual(ComponentName.unflattenFromString((String) it.next()), componentName)) {
                }
            }
            if (!GuardAccessibility.Companion.getRunning()) {
                return false;
            }
        } else if (!GuardAccessibility.Companion.getRunning()) {
            return false;
        }
        return true;
    }

    public final boolean adminOn(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            Object systemService = c.getSystemService("device_policy");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.admin.DevicePolicyManager");
            return ((DevicePolicyManager) systemService).isAdminActive(new ComponentName(c, (Class<?>) AdminReceiver.class));
        } catch (Exception unused) {
            return false;
        }
    }
}
