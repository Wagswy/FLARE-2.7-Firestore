package com.mge.guard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.Toast;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: Updater.kt */
/* JADX INFO: loaded from: classes.dex */
public final class UpdateReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context c, Intent i) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(i, "i");
        int intExtra = i.getIntExtra("android.content.pm.extra.STATUS", 1);
        if (intExtra == -1) {
            Intent intent = Build.VERSION.SDK_INT >= 33 ? (Intent) i.getParcelableExtra("android.intent.extra.INTENT", Intent.class) : (Intent) i.getParcelableExtra("android.intent.extra.INTENT");
            if (intent != null) {
                try {
                    c.startActivity(intent.addFlags(268435456));
                    return;
                } catch (Exception unused) {
                    return;
                }
            }
            return;
        }
        if (intExtra != 0) {
            String stringExtra = i.getStringExtra("android.content.pm.extra.STATUS_MESSAGE");
            if (stringExtra == null) {
                stringExtra = "status " + intExtra;
            }
            String str = stringExtra;
            Store.INSTANCE.addEvent(c, "update", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Update not installed: " + StringsKt.take(str, 120));
            Reporter.soon$default(Reporter.INSTANCE, c, 0L, 2, null);
            Toast.makeText(c, "FLARE update not installed: " + str, 1).show();
        }
    }
}
