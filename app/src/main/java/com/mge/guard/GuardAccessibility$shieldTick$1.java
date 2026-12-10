package com.mge.guard;

import android.os.SystemClock;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.functions.Function0;

/* JADX INFO: compiled from: GuardAccessibility.kt */
/* JADX INFO: loaded from: classes.dex */
public final class GuardAccessibility$shieldTick$1 implements Runnable {
    final /* synthetic */ GuardAccessibility this$0;

    /* JADX INFO: compiled from: GuardAccessibility.kt */
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ShieldClock.Tick.values().length];
            try {
                iArr[ShieldClock.Tick.KEEP.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[ShieldClock.Tick.HIDE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[ShieldClock.Tick.RETRY.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[ShieldClock.Tick.GIVE_UP.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    GuardAccessibility$shieldTick$1(GuardAccessibility guardAccessibility) {
        this.this$0 = guardAccessibility;
    }

    @Override // java.lang.Runnable
    public void run() {
        ShieldClock.Tick tick;
        String strLabel;
        if (!this.this$0.clock.getShowing()) {
            this.this$0.shieldDown();
            return;
        }
        if (this.this$0.paused() || !this.this$0.screenOn()) {
            this.this$0.shieldDown();
            return;
        }
        try {
            ShieldClock shieldClock = this.this$0.clock;
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            final GuardAccessibility guardAccessibility = this.this$0;
            tick = shieldClock.tick(jElapsedRealtime, new Function0() { // from class: com.mge.guard.GuardAccessibility$shieldTick$1$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    return Boolean.valueOf(GuardAccessibility$shieldTick$1.run$lambda$0(guardAccessibility));
                }
            });
        } catch (Exception unused) {
            tick = ShieldClock.Tick.HIDE;
        }
        int i = WhenMappings.$EnumSwitchMapping$0[tick.ordinal()];
        if (i == 1) {
            this.this$0.main.postDelayed(this, 150L);
            return;
        }
        if (i == 2) {
            this.this$0.shieldDown();
            return;
        }
        if (i == 3) {
            if (this.this$0.lockPanel) {
                this.this$0.closePanel();
            } else {
                GuardAccessibility guardAccessibility2 = this.this$0;
                String str = guardAccessibility2.lockPkg;
                Rules rules = Rules.INSTANCE;
                GuardAccessibility guardAccessibility3 = this.this$0;
                GuardAccessibility.bounce$default(guardAccessibility2, str, rules.label(guardAccessibility3, guardAccessibility3.lockPkg), "tamper", null, null, true, 16, null);
            }
            this.this$0.main.postDelayed(this, 150L);
            return;
        }
        if (i == 4) {
            this.this$0.shieldDown();
            if (!this.this$0.lockPanel) {
                GuardAccessibility guardAccessibility4 = this.this$0;
                guardAccessibility4.coversOn(guardAccessibility4.lockPkg);
            }
            Store store = Store.INSTANCE;
            GuardAccessibility guardAccessibility5 = this.this$0;
            GuardAccessibility guardAccessibility6 = guardAccessibility5;
            String str2 = guardAccessibility5.lockPanel ? "com.android.systemui" : this.this$0.lockPkg;
            if (this.this$0.lockPanel) {
                strLabel = "Quick panel";
            } else {
                Rules rules2 = Rules.INSTANCE;
                GuardAccessibility guardAccessibility7 = this.this$0;
                strLabel = rules2.label(guardAccessibility7, guardAccessibility7.lockPkg);
            }
            store.addEvent(guardAccessibility6, "tamper", str2, strLabel, "FLARE could not close this page after 4 tries — touch lock lifted for 20 s; the page stays covered (a floating DeX window whole, otherwise its stop / uninstall / switch buttons)");
            Reporter.soon$default(Reporter.INSTANCE, this.this$0, 0L, 2, null);
            return;
        }
        throw new NoWhenBranchMatchedException();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean run$lambda$0(GuardAccessibility guardAccessibility) {
        if (guardAccessibility.lockPanel) {
            return guardAccessibility.panelFound();
        }
        return guardAccessibility.scanFind(guardAccessibility.lockPkg) != null;
    }
}
