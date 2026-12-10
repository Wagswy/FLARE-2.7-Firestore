package com.mge.guard;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ShieldClock.kt */
/* JADX INFO: loaded from: classes.dex */
public final class ShieldClock {
    public static final long HARD_MIN_MS = 500;
    public static final long HARD_MS = 2500;
    public static final int MAX_TRIES = 4;
    public static final long QUIET_MAX_MS = 1200;
    public static final long SOFT_GAP_MS = 400;
    public static final long SOFT_MAX_MS = 3000;
    public static final long SOFT_MS = 450;
    public static final long SOFT_QUIET_MS = 300;
    public static final long VALVE_MS = 20000;
    private long gapUntil;
    private boolean hard;
    private long hardSince;
    private boolean showing;
    private long softAt;
    private long softSince;
    private int tries;
    private long until;
    private long valveUntil;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final long[] BURST = {0, 60, 130, 220, 320, 430, 600, 800, 1100, 1500};
    private static final long[] PANEL_LOOKS = {0, 80, 160, 300, 500, 900, 1800};

    /* JADX INFO: compiled from: ShieldClock.kt */
    public enum Tick {
        KEEP,
        HIDE,
        RETRY,
        GIVE_UP;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Tick> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: ShieldClock.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final long[] getBURST() {
            return ShieldClock.BURST;
        }

        public final long[] getPANEL_LOOKS() {
            return ShieldClock.PANEL_LOOKS;
        }
    }

    public final boolean getShowing() {
        return this.showing;
    }

    public final boolean getHard() {
        return this.hard;
    }

    public final long getUntil() {
        return this.until;
    }

    public final int getTries() {
        return this.tries;
    }

    public final long getValveUntil() {
        return this.valveUntil;
    }

    public final boolean soft(long now) {
        boolean z = this.showing;
        if (z && this.hard) {
            return false;
        }
        if (z) {
            this.softAt = now;
            this.until = Math.max(this.until, Math.min(now + 450, this.softSince + 3000));
            return true;
        }
        if (now < this.gapUntil) {
            return false;
        }
        this.showing = true;
        this.hard = false;
        this.softSince = now;
        this.softAt = now;
        this.until = now + 450;
        return true;
    }

    public final void quiet(long now) {
        if (!this.showing || this.hard) {
            return;
        }
        this.until = Math.max(this.until, Math.min(now + 300, Math.min(this.softAt + QUIET_MAX_MS, this.softSince + 3000)));
    }

    public final boolean lock(long now) {
        if (now < this.valveUntil) {
            return false;
        }
        if (!this.showing || !this.hard) {
            this.showing = true;
            this.hard = true;
            this.hardSince = now;
            this.tries = 0;
            this.until = now + HARD_MS;
        }
        return true;
    }

    public final Tick tick(long now, Function0<Boolean> still) {
        Intrinsics.checkNotNullParameter(still, "still");
        if (!this.showing) {
            return Tick.HIDE;
        }
        if (!this.hard) {
            long j = this.until;
            if (now < j) {
                return Tick.KEEP;
            }
            if (j >= this.softSince + 3000) {
                this.gapUntil = now + 400;
            }
            hide();
            return Tick.HIDE;
        }
        if (!still.invoke().booleanValue()) {
            if (now - this.hardSince < 500) {
                return Tick.KEEP;
            }
            hide();
            return Tick.HIDE;
        }
        if (now < this.until) {
            return Tick.KEEP;
        }
        int i = this.tries + 1;
        this.tries = i;
        if (i >= 4) {
            hide();
            this.valveUntil = now + VALVE_MS;
            return Tick.GIVE_UP;
        }
        this.until = now + HARD_MS;
        return Tick.RETRY;
    }

    public final void hide() {
        this.showing = false;
        this.hard = false;
    }
}
