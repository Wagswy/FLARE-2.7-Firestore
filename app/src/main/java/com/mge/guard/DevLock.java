package com.mge.guard;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DevLock.kt */
/* JADX INFO: loaded from: classes.dex */
public final class DevLock {
    private final Context c;
    private TextView msg;
    private View view;

    private static final int up$px(float f, int i) {
        return (int) (i * f);
    }

    public DevLock(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        this.c = c;
    }

    private final WindowManager wm() {
        Object systemService = this.c.getSystemService("window");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.WindowManager");
        return (WindowManager) systemService;
    }

    public static /* synthetic */ void check$default(DevLock devLock, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            str = "timer";
        }
        devLock.check(str);
    }

    public final void check(String why) {
        boolean zIsInteractive;
        Intrinsics.checkNotNullParameter(why, "why");
        DevWatch.State stateCheck = DevWatch.INSTANCE.check(this.c, why);
        try {
            Object systemService = this.c.getSystemService("power");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
            zIsInteractive = ((PowerManager) systemService).isInteractive();
        } catch (Exception unused) {
            zIsInteractive = true;
        }
        if (!(zIsInteractive && Settings.canDrawOverlays(this.c) && DevWatch.INSTANCE.shouldCover(stateCheck, Store.INSTANCE.registered(this.c), Store.INSTANCE.isPaused(this.c), DevWatch.INSTANCE.coverMode(DevWatch.INSTANCE.devLockRule(this.c), Store.INSTANCE.mode(this.c)), MainActivity.INSTANCE.getOnTop()))) {
            down();
            return;
        }
        up();
        TextView textView = this.msg;
        if (textView != null) {
            textView.setText(text(stateCheck));
        }
    }

    private final String text(DevWatch.State s) {
        String strDescribe = DevWatch.INSTANCE.describe(s);
        if (strDescribe == null) {
            strDescribe = "Developer options are ON";
        }
        return strDescribe + " on this tablet.\nA computer could use it to switch FLARE off, so the tablet is locked until a staff member switches it off.\nIt has been reported to the Centre head.";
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
            linearLayout.setBackgroundColor(-97907186);
            linearLayout.setPadding(up$px(f, 32), up$px(f, 32), up$px(f, 32), up$px(f, 32));
            linearLayout.setClickable(true);
            linearLayout.setFocusable(true);
            TextView textView = new TextView(this.c);
            textView.setText("🔒  USB debugging / Developer options");
            textView.setTextColor(-1);
            textView.setTextSize(26.0f);
            textView.setGravity(17);
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            linearLayout.addView(textView);
            TextView textView2 = new TextView(this.c);
            textView2.setTextColor(-928042);
            textView2.setTextSize(17.0f);
            textView2.setGravity(17);
            textView2.setLineSpacing(0.0f, 1.25f);
            textView2.setPadding(0, up$px(f, 18), 0, up$px(f, 28));
            linearLayout.addView(textView2);
            this.msg = textView2;
            Button button = new Button(this.c);
            button.setText("Staff");
            button.setAllCaps(false);
            button.setTextSize(18.0f);
            button.setTextColor(-1);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(up$px(f, 12));
            gradientDrawable.setColor(872415231);
            button.setBackground(gradientDrawable);
            button.setPadding(up$px(f, 28), up$px(f, 14), up$px(f, 28), up$px(f, 14));
            button.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.DevLock$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    DevLock.up$lambda$5$lambda$4(this.f$0, view);
                }
            });
            linearLayout.addView(button, new LinearLayout.LayoutParams(-2, -2));
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, 2038, 768, -3);
            layoutParams.gravity = 8388659;
            layoutParams.setTitle("FLARE developer lock");
            wm().addView(linearLayout, layoutParams);
            this.view = linearLayout;
        } catch (Exception unused) {
            this.view = null;
            this.msg = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void up$lambda$5$lambda$4(DevLock devLock, View view) {
        try {
            devLock.c.startActivity(new Intent(devLock.c, (Class<?>) MainActivity.class).addFlags(268435456));
        } catch (Exception unused) {
        }
        devLock.down();
    }

    public final void down() {
        View view = this.view;
        if (view == null) {
            return;
        }
        this.view = null;
        this.msg = null;
        try {
            wm().removeViewImmediate(view);
        } catch (Exception unused) {
        }
    }
}
