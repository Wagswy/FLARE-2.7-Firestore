package com.mge.guard;

import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import kotlinx.coroutines.DebugKt;

/* JADX INFO: compiled from: OffLock.kt */
/* JADX INFO: loaded from: classes.dex */
public final class OffLock {
    public static final long BREAK_BLIND_MS = 60000;
    public static final long BREAK_MS = 90000;
    public static final long BREAK_WINDOW_MS = 900000;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final List<String> DANGER_CLS;
    public static final int MAX_BREAKS = 3;
    public static final long OTHER_GRACE_MS = 4000;
    private long breakAt;
    private long breakUntil;
    private final ArrayList<Long> breaks;
    private final Context c;
    private TextView hintView;
    private boolean reported;
    private boolean staffBreak;
    private String top;
    private long topAt;
    private String topCls;
    private View view;

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean takeBreak$lambda$1(long j, long j2) {
        return j - j2 >= BREAK_WINDOW_MS;
    }

    private static final int up$px(float f, int i) {
        return (int) (i * f);
    }

    /* JADX INFO: compiled from: OffLock.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final boolean dangerousPage(String cls) {
            String strReplace$default;
            if (cls == null) {
                return false;
            }
            String lowerCase = cls.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (lowerCase == null || (strReplace$default = StringsKt.replace$default(lowerCase, "$", ".", false, 4, (Object) null)) == null) {
                return false;
            }
            List list = OffLock.DANGER_CLS;
            if ((list instanceof Collection) && list.isEmpty()) {
                return false;
            }
            Iterator it = list.iterator();
            while (it.hasNext()) {
                if (StringsKt.contains$default((CharSequence) strReplace$default, (CharSequence) it.next(), false, 2, (Object) null)) {
                    return true;
                }
            }
            return false;
        }

        public final boolean breakAllowed(List<Long> breaks, long now) {
            int i;
            Intrinsics.checkNotNullParameter(breaks, "breaks");
            List<Long> list = breaks;
            if ((list instanceof Collection) && list.isEmpty()) {
                i = 0;
            } else {
                Iterator<T> it = list.iterator();
                i = 0;
                while (it.hasNext()) {
                    if ((now - ((Number) it.next()).longValue() < OffLock.BREAK_WINDOW_MS) && (i = i + 1) < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            return i < 3;
        }

        public final boolean shouldShow(boolean off, boolean blocked, long now, long breakUntil, long breakAt, String top, boolean topSeeable, Function1<? super String, Boolean> isSettingsOrOwn, String topCls, String own) {
            Intrinsics.checkNotNullParameter(isSettingsOrOwn, "isSettingsOrOwn");
            Intrinsics.checkNotNullParameter(own, "own");
            if (!off || !blocked) {
                return false;
            }
            if (now >= breakUntil) {
                return true;
            }
            if (!topSeeable || top == null) {
                return false;
            }
            if (Intrinsics.areEqual(top, own) || !dangerousPage(topCls)) {
                return !isSettingsOrOwn.invoke(top).booleanValue() && now - breakAt > OffLock.OTHER_GRACE_MS;
            }
            return true;
        }
    }

    public OffLock(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        this.c = c;
        this.breaks = new ArrayList<>();
    }

    static {
        String lowerCase = "myDeviceInfo".toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        DANGER_CLS = CollectionsKt.listOf((Object[]) new String[]{"development", "developer", "appinfo", "installedappdetails", "appdetails", "deviceadmin", "deviceadministrator", "overlay", "drawoverlay", "usageaccess", "manageapplications", "applicationsettings", "appmanager", "unknownsources", "installunknown", "resetdashboard", "factoryreset", "masterclear", "softwareinfo", "buildnumber", lowerCase, "deviceinfo", "aboutphone", "abouttablet"});
    }

    private final WindowManager wm() {
        Object systemService = this.c.getSystemService("window");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.WindowManager");
        return (WindowManager) systemService;
    }

    public final void check() {
        boolean zIsInteractive;
        boolean z;
        String strSubstringAfterLast$default;
        String strSubstringAfterLast$default2;
        long jCurrentTimeMillis = System.currentTimeMillis();
        boolean zRegistered = Store.INSTANCE.registered(this.c);
        boolean zShouldShow = false;
        boolean z2 = (!zRegistered || Reporter.INSTANCE.accessibilityOn(this.c) || GuardAccessibility.INSTANCE.getRunning()) ? false : true;
        if (!z2) {
            this.reported = false;
            this.breakUntil = 0L;
        }
        try {
            Object systemService = this.c.getSystemService("power");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
            zIsInteractive = ((PowerManager) systemService).isInteractive();
        } catch (Exception unused) {
            zIsInteractive = true;
        }
        boolean z3 = zRegistered && !Store.INSTANCE.isPaused(this.c) && !Intrinsics.areEqual(Store.INSTANCE.mode(this.c), "report") && zIsInteractive && Settings.canDrawOverlays(this.c);
        boolean zUsageAccess = Collect.INSTANCE.usageAccess(this.c);
        if (z2 && z3 && zUsageAccess) {
            readTop(jCurrentTimeMillis);
        }
        if (!this.staffBreak || jCurrentTimeMillis >= this.breakUntil) {
            Companion companion = INSTANCE;
            long j = this.breakUntil;
            long j2 = this.breakAt;
            String str = this.top;
            Function1<? super String, Boolean> function1 = new Function1() { // from class: com.mge.guard.OffLock$$ExternalSyntheticLambda2
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    return Boolean.valueOf(OffLock.check$lambda$0(this.f$0, (String) obj));
                }
            };
            String str2 = this.topCls;
            String packageName = this.c.getPackageName();
            Intrinsics.checkNotNullExpressionValue(packageName, "getPackageName(...)");
            z = true;
            zShouldShow = companion.shouldShow(z2, z3, jCurrentTimeMillis, j, j2, str, zUsageAccess, function1, str2, packageName);
        } else if (!z2 || !z3 || MainActivity.INSTANCE.getOnTop() || jCurrentTimeMillis - this.breakAt <= 1500) {
            z = true;
        } else {
            zShouldShow = true;
            z = true;
        }
        if (zShouldShow) {
            if (jCurrentTimeMillis < this.breakUntil) {
                if (!this.staffBreak && this.top != null && INSTANCE.dangerousPage(this.topCls)) {
                    Store store = Store.INSTANCE;
                    Context context = this.c;
                    String str3 = this.top;
                    Rules rules = Rules.INSTANCE;
                    Context context2 = this.c;
                    String str4 = this.top;
                    Intrinsics.checkNotNull(str4);
                    String strLabel = rules.label(context2, str4);
                    String str5 = this.topCls;
                    if (str5 == null || (strSubstringAfterLast$default2 = StringsKt.substringAfterLast$default(str5, '.', (String) null, 2, (Object) null)) == null || (strSubstringAfterLast$default = StringsKt.substringAfterLast$default(strSubstringAfterLast$default2, Typography.dollar, (String) null, 2, (Object) null)) == null) {
                        strSubstringAfterLast$default = "?";
                    }
                    store.addEvent(context, "tamper", str3, strLabel, "Opened “" + strSubstringAfterLast$default + "” while FLARE was off — tablet covered again");
                    Reporter.INSTANCE.soon(this.c, 1000L);
                }
                this.breakUntil = 0L;
            }
            up();
            if (this.reported) {
                return;
            }
            this.reported = z;
            Store.INSTANCE.addEvent(this.c, "guard_off", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Tablet covered until FLARE is turned back on");
            Reporter.INSTANCE.soon(this.c, 1000L);
            return;
        }
        down();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean check$lambda$0(OffLock offLock, String it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return offLock.isSettingsOrOwn(it);
    }

    private final boolean isSettingsOrOwn(String p) {
        if (!Intrinsics.areEqual(p, this.c.getPackageName()) && !Rules.INSTANCE.settingsPkgs(this.c).contains(p)) {
            String str = p;
            if (!StringsKt.contains$default((CharSequence) str, (CharSequence) "settings", false, 2, (Object) null) && !StringsKt.contains$default((CharSequence) str, (CharSequence) "accessibility", false, 2, (Object) null)) {
                return false;
            }
        }
        return true;
    }

    private final void readTop(long now) {
        try {
            Object systemService = this.c.getSystemService("usagestats");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.usage.UsageStatsManager");
            UsageEvents usageEventsQueryEvents = ((UsageStatsManager) systemService).queryEvents(Math.max(this.topAt, now - 15000), now);
            UsageEvents.Event event = new UsageEvents.Event();
            while (usageEventsQueryEvents.hasNextEvent()) {
                usageEventsQueryEvents.getNextEvent(event);
                if (event.getEventType() == 1) {
                    this.top = event.getPackageName();
                    this.topCls = event.getClassName();
                    this.topAt = event.getTimeStamp();
                }
            }
        } catch (Exception unused) {
        }
    }

    static /* synthetic */ boolean takeBreak$default(OffLock offLock, boolean z, boolean z2, int i, Object obj) {
        if ((i & 2) != 0) {
            z2 = false;
        }
        return offLock.takeBreak(z, z2);
    }

    private final boolean takeBreak(boolean blind, boolean staff) {
        final long jCurrentTimeMillis = System.currentTimeMillis();
        CollectionsKt.removeAll((List) this.breaks, new Function1() { // from class: com.mge.guard.OffLock$$ExternalSyntheticLambda4
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return Boolean.valueOf(OffLock.takeBreak$lambda$1(jCurrentTimeMillis, ((Long) obj).longValue()));
            }
        });
        if (!staff && !INSTANCE.breakAllowed(this.breaks, jCurrentTimeMillis)) {
            Store.INSTANCE.addEvent(this.c, "guard_off", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "Kept FLARE off through 3 “Turn back on” breaks — only staff can open the tablet now");
            Reporter.INSTANCE.soon(this.c, 1000L);
            refuse();
            return false;
        }
        if (!staff) {
            this.breaks.add(Long.valueOf(jCurrentTimeMillis));
        }
        this.staffBreak = staff;
        this.breakAt = jCurrentTimeMillis;
        this.breakUntil = (blind ? BREAK_BLIND_MS : BREAK_MS) + jCurrentTimeMillis;
        this.top = null;
        this.topCls = null;
        this.topAt = jCurrentTimeMillis;
        down();
        return true;
    }

    private final void refuse() {
        TextView textView = this.hintView;
        if (textView != null) {
            textView.setText("Too many tries. Ask a staff member to turn FLARE back on.");
        }
    }

    private final boolean open(Intent i) {
        try {
            this.c.startActivity(i.addFlags(268435456));
            return true;
        } catch (Exception unused) {
            return false;
        }
    }

    private final void turnBackOn() {
        if (takeBreak$default(this, !Collect.INSTANCE.usageAccess(this.c), false, 2, null)) {
            ComponentName componentName = new ComponentName(this.c, (Class<?>) GuardAccessibility.class);
            if (Build.VERSION.SDK_INT >= 30) {
                Intent intentPutExtra = new Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS").putExtra("android.intent.extra.COMPONENT_NAME", componentName.flattenToString());
                Intrinsics.checkNotNullExpressionValue(intentPutExtra, "putExtra(...)");
                if (open(intentPutExtra)) {
                    return;
                }
            }
            open(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
        }
    }

    private final void staff() {
        takeBreak(!Collect.INSTANCE.usageAccess(this.c), true);
        open(new Intent(this.c, (Class<?>) MainActivity.class));
    }

    private final void up() {
        if (this.view != null) {
            return;
        }
        try {
            float f = this.c.getResources().getDisplayMetrics().density;
            LinearLayout linearLayout = new LinearLayout(this.c);
            linearLayout.setOrientation(1);
            linearLayout.setGravity(17);
            linearLayout.setBackgroundColor(-149940190);
            linearLayout.setPadding(up$px(f, 32), up$px(f, 32), up$px(f, 32), up$px(f, 32));
            linearLayout.setClickable(true);
            linearLayout.setFocusable(true);
            TextView textView = new TextView(this.c);
            textView.setText("🔒  FLARE has been switched off");
            textView.setTextColor(-1);
            textView.setTextSize(26.0f);
            textView.setGravity(17);
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            linearLayout.addView(textView);
            TextView textView2 = new TextView(this.c);
            this.hintView = textView2;
            textView2.setText("This tablet can't be used until FLARE is turned back on.\nIt has been reported to the Centre head.\n\nTap the button, then switch FLARE on in Accessibility\n(or use the same accessibility shortcut again).");
            textView2.setTextColor(-3155741);
            textView2.setTextSize(17.0f);
            textView2.setGravity(17);
            textView2.setLineSpacing(0.0f, 1.25f);
            textView2.setPadding(0, up$px(f, 18), 0, up$px(f, 28));
            linearLayout.addView(textView2);
            linearLayout.addView(up$btn(this, f, "Turn FLARE back on", -678365, -15722462, new Function0() { // from class: com.mge.guard.OffLock$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    return OffLock.up$lambda$8(this.f$0);
                }
            }), new LinearLayout.LayoutParams(-2, -2));
            linearLayout.addView(new View(this.c), new LinearLayout.LayoutParams(1, up$px(f, 14)));
            linearLayout.addView(up$btn(this, f, "Staff", 872415231, -1, new Function0() { // from class: com.mge.guard.OffLock$$ExternalSyntheticLambda1
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    return OffLock.up$lambda$9(this.f$0);
                }
            }), new LinearLayout.LayoutParams(-2, -2));
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, 2038, 768, -3);
            layoutParams.gravity = 8388659;
            layoutParams.setTitle("FLARE off");
            wm().addView(linearLayout, layoutParams);
            this.view = linearLayout;
        } catch (Exception unused) {
            this.view = null;
        }
    }

    private static final Button up$btn(OffLock offLock, float f, String str, int i, int i2, final Function0<Unit> function0) {
        Button button = new Button(offLock.c);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextSize(18.0f);
        button.setTextColor(i2);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(up$px(f, 12));
        gradientDrawable.setColor(i);
        button.setBackground(gradientDrawable);
        button.setPadding(up$px(f, 28), up$px(f, 14), up$px(f, 28), up$px(f, 14));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.OffLock$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                function0.invoke();
            }
        });
        return button;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit up$lambda$8(OffLock offLock) {
        offLock.turnBackOn();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit up$lambda$9(OffLock offLock) {
        offLock.staff();
        return Unit.INSTANCE;
    }

    public final void down() {
        View view = this.view;
        if (view == null) {
            return;
        }
        this.view = null;
        this.hintView = null;
        try {
            wm().removeViewImmediate(view);
        } catch (Exception unused) {
        }
    }
}
