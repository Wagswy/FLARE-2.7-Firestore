package com.mge.guard;

import android.content.Context;
import android.content.Intent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: Cmds.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Cmds {
    public static final Cmds INSTANCE = new Cmds();
    private static final Object lock = new Object();

    private Cmds() {
    }

    public final void handle(Context c, JSONArray cmds) {
        Intrinsics.checkNotNullParameter(c, "c");
        if (cmds == null || cmds.length() == 0) {
            return;
        }
        synchronized (lock) {
            Set<Long> setSeen = INSTANCE.seen(c);
            int length = cmds.length();
            for (int i = 0; i < length; i++) {
                JSONObject jSONObjectOptJSONObject = cmds.optJSONObject(i);
                if (jSONObjectOptJSONObject != null) {
                    long jOptLong = jSONObjectOptJSONObject.optLong("id");
                    if (jOptLong > 0 && !setSeen.contains(Long.valueOf(jOptLong))) {
                        setSeen.add(Long.valueOf(jOptLong));
                        String strOptString = jSONObjectOptJSONObject.optString("k");
                        String strOptString2 = jSONObjectOptJSONObject.optString("t", "");
                        if (Intrinsics.areEqual(strOptString2, "null")) {
                            strOptString2 = "";
                        }
                        String strOptString3 = jSONObjectOptJSONObject.optString("by", "");
                        if (Intrinsics.areEqual(strOptString3, "null")) {
                            strOptString3 = "";
                        }
                        try {
                            c.startActivity(new Intent(c, (Class<?>) (Intrinsics.areEqual(strOptString, "ring") ? RingActivity.class : MsgActivity.class)).addFlags(335544320).putExtra("id", jOptLong).putExtra("t", strOptString2).putExtra("by", strOptString3));
                        } catch (Exception unused) {
                            INSTANCE.done(c, jOptLong, "failed");
                        }
                    }
                }
            }
            Store.INSTANCE.setStr(c, "cmd_seen", CollectionsKt.joinToString$default(CollectionsKt.takeLast(CollectionsKt.toList(setSeen), 60), ",", null, null, 0, null, null, 62, null));
            Unit unit = Unit.INSTANCE;
        }
    }

    private final Set<Long> seen(Context c) {
        List listSplit$default = StringsKt.split$default((CharSequence) Store.INSTANCE.str(c, "cmd_seen"), new char[]{','}, false, 0, 6, (Object) null);
        ArrayList arrayList = new ArrayList();
        Iterator it = listSplit$default.iterator();
        while (it.hasNext()) {
            Long longOrNull = StringsKt.toLongOrNull(StringsKt.trim((CharSequence) it.next()).toString());
            if (longOrNull != null) {
                arrayList.add(longOrNull);
            }
        }
        return CollectionsKt.toMutableSet(arrayList);
    }

    public final void done(Context c, long id, String r) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(r, "r");
        synchronized (lock) {
            JSONArray jSONArrayPending = INSTANCE.pending(c);
            jSONArrayPending.put(new JSONObject().put("id", id).put("r", r).put("at", Util.INSTANCE.iso(System.currentTimeMillis())));
            Store store = Store.INSTANCE;
            String string = jSONArrayPending.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            store.setStr(c, "cmd_q", string);
            Unit unit = Unit.INSTANCE;
        }
        Reporter.INSTANCE.pollSoon(c);
    }

    public final JSONArray pending(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        try {
            String str = Store.INSTANCE.str(c, "cmd_q");
            if (StringsKt.isBlank(str)) {
                str = "[]";
            }
            return new JSONArray(str);
        } catch (Exception unused) {
            return new JSONArray();
        }
    }

    public final void acked(Context c, int n) {
        Intrinsics.checkNotNullParameter(c, "c");
        if (n <= 0) {
            return;
        }
        synchronized (lock) {
            JSONArray jSONArrayPending = INSTANCE.pending(c);
            JSONArray jSONArray = new JSONArray();
            int length = jSONArrayPending.length();
            while (n < length) {
                jSONArray.put(jSONArrayPending.get(n));
                n++;
            }
            Store store = Store.INSTANCE;
            String string = jSONArray.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            store.setStr(c, "cmd_q", string);
            Unit unit = Unit.INSTANCE;
        }
    }
}
