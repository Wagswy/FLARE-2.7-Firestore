package com.mge.guard;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Build;
import android.util.Base64;
import java.io.IOException;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.util.Arrays;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.json.JSONObject;

/* JADX INFO: compiled from: Updater.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Updater {
    public static final Updater INSTANCE = new Updater();
    private static final long WINDOW_MS = 360000;
    private static volatile boolean busy;

    private Updater() {
    }

    public final JSONObject available(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONObject jSONObjectOptJSONObject = Store.INSTANCE.conf(c).optJSONObject("app");
        if (jSONObjectOptJSONObject == null) {
            return null;
        }
        if (jSONObjectOptJSONObject.optInt("code", 0) <= 18 || jSONObjectOptJSONObject.optString("sha").length() != 64) {
            return null;
        }
        return jSONObjectOptJSONObject;
    }

    public final boolean newer(int code, String sha, int current) {
        Intrinsics.checkNotNullParameter(sha, "sha");
        if (code > current) {
            if (new Regex("[0-9a-f]{64}").matches(sha)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence sha256$lambda$0(byte b) {
        String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    public final String sha256(byte[] b) {
        Intrinsics.checkNotNullParameter(b, "b");
        byte[] bArrDigest = MessageDigest.getInstance("SHA-256").digest(b);
        Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
        return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, new Function1() { // from class: com.mge.guard.Updater$$ExternalSyntheticLambda2
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return Updater.sha256$lambda$0(((Byte) obj).byteValue());
            }
        }, 30, (Object) null);
    }

    public final boolean getBusy() {
        return busy;
    }

    public final void setBusy(boolean z) {
        busy = z;
    }

    public final boolean windowOpen(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return Store.INSTANCE.m69long(c, "upd_until") > System.currentTimeMillis();
    }

    private final void openWindow(Context c) {
        Store.INSTANCE.setLong(c, "upd_until", System.currentTimeMillis() + WINDOW_MS);
    }

    public final void start(final Activity a, final Function1<? super String, Unit> say) {
        Intrinsics.checkNotNullParameter(a, "a");
        Intrinsics.checkNotNullParameter(say, "say");
        Activity activity = a;
        final JSONObject jSONObjectAvailable = available(activity);
        if (jSONObjectAvailable == null) {
            say.invoke("FLARE is up to date.");
            return;
        }
        if (busy) {
            say.invoke("The update is already downloading…");
            return;
        }
        if (!a.getPackageManager().canRequestPackageInstalls()) {
            openWindow(activity);
            say.invoke("Allow FLARE to install its updates: turn on “Allow from this source”, come back and tap Update again.");
            try {
                a.startActivity(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + a.getPackageName())));
                return;
            } catch (Exception unused) {
                say.invoke("This tablet has no such settings page.");
                return;
            }
        }
        busy = true;
        openWindow(activity);
        Store.INSTANCE.addEvent(activity, "update", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Updating FLARE 2.7 → " + jSONObjectAvailable.optString("name") + " (tapped on the tablet)");
        say.invoke("Downloading FLARE " + jSONObjectAvailable.optString("name") + "…");
        new Thread(new Runnable() { // from class: com.mge.guard.Updater$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                Updater.start$lambda$3(a, jSONObjectAvailable, say);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$3(Activity activity, JSONObject jSONObject, final Function1 function1) {
        final String str = null;
        try {
            try {
                Api api = Api.INSTANCE;
                JSONObject jSONObjectPut = new JSONObject().put("p_device", Store.INSTANCE.device(activity)).put("p_secret", Store.INSTANCE.secret(activity)).put("p_code", jSONObject.optInt("code"));
                Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
                JSONObject jSONObjectRpc = api.rpc("etp_guard_apk", jSONObjectPut, 180000);
                if (!jSONObjectRpc.optBoolean("ok")) {
                    throw new IllegalStateException(jSONObjectRpc.optString("error", "not available"));
                }
                byte[] bArrDecode = Base64.decode(jSONObjectRpc.optString("data"), 0);
                Updater updater = INSTANCE;
                Intrinsics.checkNotNull(bArrDecode);
                String strSha256 = updater.sha256(bArrDecode);
                if (!Intrinsics.areEqual(strSha256, jSONObject.optString("sha")) || !Intrinsics.areEqual(strSha256, jSONObjectRpc.optString("sha"))) {
                    throw new IllegalStateException("the file arrived damaged");
                }
                updater.install(activity, bArrDecode);
                busy = false;
                Reporter.soon$default(Reporter.INSTANCE, activity, 0L, 2, null);
                if (str != null) {
                    activity.runOnUiThread(new Runnable() { // from class: com.mge.guard.Updater$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            function1.invoke(str);
                        }
                    });
                }
            } catch (Exception e) {
                Store store = Store.INSTANCE;
                Activity activity2 = activity;
                String message = e.getMessage();
                store.addEvent(activity2, "update", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Update failed: " + (message != null ? StringsKt.take(message, 120) : null));
                String message2 = e.getMessage();
                str = "Update failed: " + (message2 != null ? StringsKt.take(message2, 120) : null);
            }
        } catch (Throwable th) {
            busy = false;
            throw th;
        }
    }

    private final void install(Context c, byte[] bytes) throws IOException {
        PackageInstaller packageInstaller = c.getPackageManager().getPackageInstaller();
        Intrinsics.checkNotNullExpressionValue(packageInstaller, "getPackageInstaller(...)");
        PackageInstaller.SessionParams sessionParams = new PackageInstaller.SessionParams(1);
        sessionParams.setAppPackageName(c.getPackageName());
        sessionParams.setSize(bytes.length);
        int iCreateSession = packageInstaller.createSession(sessionParams);
        PackageInstaller.Session sessionOpenSession = packageInstaller.openSession(iCreateSession);
        try {
            PackageInstaller.Session session = sessionOpenSession;
            OutputStream outputStreamOpenWrite = session.openWrite("flare.apk", 0L, bytes.length);
            try {
                OutputStream outputStream = outputStreamOpenWrite;
                outputStream.write(bytes);
                session.fsync(outputStream);
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(outputStreamOpenWrite, null);
                session.commit(PendingIntent.getBroadcast(c, iCreateSession, new Intent(c, (Class<?>) UpdateReceiver.class).setPackage(c.getPackageName()), (Build.VERSION.SDK_INT >= 31 ? 33554432 : 0) | 134217728).getIntentSender());
                Unit unit2 = Unit.INSTANCE;
                CloseableKt.closeFinally(sessionOpenSession, null);
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(outputStreamOpenWrite, th);
                    throw th2;
                }
            }
        } catch (Throwable th3) {
            try {
                throw th3;
            } catch (Throwable th4) {
                CloseableKt.closeFinally(sessionOpenSession, th3);
                throw th4;
            }
        }
    }
}
