package com.mge.guard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BootReceiver.kt */
/* JADX INFO: loaded from: classes.dex */
public final class BootReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context c, Intent i) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(i, "i");
        if (Store.INSTANCE.registered(c)) {
            if (Intrinsics.areEqual(i.getAction(), "android.intent.action.BOOT_COMPLETED")) {
                Store.INSTANCE.addEvent(c, "boot", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Tablet switched on / restarted");
            }
            GuardService.INSTANCE.start(c);
            Reporter.INSTANCE.soon(c, ShieldClock.VALVE_MS);
        }
    }
}
