package com.mge.guard;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import kotlin.Deprecated;

/* JADX INFO: compiled from: Cmds.kt */
/* JADX INFO: loaded from: classes.dex */
public final class LockActivity extends GuardScreen {
    private final Handler h = new Handler(Looper.getMainLooper());
    private final LockActivity$check$1 check = new Runnable() { // from class: com.mge.guard.LockActivity$check$1
        @Override // java.lang.Runnable
        public void run() {
            if (Policy.now$default(Policy.INSTANCE, this.this$0, 0L, 2, null).getState() == Policy.State.NIGHT_LOCK && !Store.INSTANCE.isPaused(this.this$0)) {
                this.this$0.h.postDelayed(this, ShieldClock.VALVE_MS);
            } else {
                this.this$0.finish();
            }
        }
    };

    @Override // android.app.Activity
    @Deprecated(message = "Deprecated in Java")
    public void onBackPressed() {
    }

    @Override // com.mge.guard.GuardScreen, android.app.Activity
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        Policy.Now nowNow$default = Policy.now$default(Policy.INSTANCE, this, 0L, 2, null);
        String str = nowNow$default.getUntil() > 0 ? new SimpleDateFormat("h:mm a", Locale.US).format(new Date(nowNow$default.getUntil())) : "the morning";
        Button buttonBtn = btn("📞 Phone call");
        LockActivity lockActivity = this;
        page(GuardScreen.label$default(lockActivity, "🌙", 64.0f, 0, false, 12, null), GuardScreen.label$default(lockActivity, "Tablet time is over", 26.0f, 0, true, 4, null), GuardScreen.label$default(lockActivity, "See you at " + str + ". Get some rest.", 18.0f, getGold(), false, 8, null), GuardScreen.label$default(lockActivity, "Calls and alarms still work.", 14.0f, Color.parseColor("#C9D3E0"), false, 8, null), buttonBtn);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.LockActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LockActivity.onCreate$lambda$0(this.f$0, view);
            }
        });
        this.h.postDelayed(this.check, ShieldClock.VALVE_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$0(LockActivity lockActivity, View view) {
        try {
            lockActivity.startActivity(new Intent("android.intent.action.DIAL").addFlags(268435456));
        } catch (Exception unused) {
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
