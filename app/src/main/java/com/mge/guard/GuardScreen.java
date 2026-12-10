package com.mge.guard;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Cmds.kt */
/* JADX INFO: loaded from: classes.dex */
public abstract class GuardScreen extends Activity {
    private final int navy = Color.parseColor("#0F2A4A");
    private final int gold = Color.parseColor("#F5B323");

    protected final int getNavy() {
        return this.navy;
    }

    protected final int getGold() {
        return this.gold;
    }

    protected final int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(2621440);
        }
        getWindow().addFlags(128);
    }

    protected final LinearLayout page(View... views) {
        Intrinsics.checkNotNullParameter(views, "views");
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dp(28), dp(28), dp(28), dp(28));
        linearLayout.setBackgroundColor(this.navy);
        for (View view : views) {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(14);
            Unit unit = Unit.INSTANCE;
            linearLayout.addView(view, layoutParams);
        }
        setContentView(linearLayout);
        return linearLayout;
    }

    public static /* synthetic */ TextView label$default(GuardScreen guardScreen, String str, float f, int i, boolean z, int i2, Object obj) {
        if (obj != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: label");
        }
        if ((i2 & 4) != 0) {
            i = -1;
        }
        if ((i2 & 8) != 0) {
            z = false;
        }
        return guardScreen.label(str, f, i, z);
    }

    protected final TextView label(String s, float size, int color, boolean bold) {
        Intrinsics.checkNotNullParameter(s, "s");
        TextView textView = new TextView(this);
        textView.setText(s);
        textView.setTextSize(size);
        textView.setTextColor(color);
        textView.setGravity(17);
        if (bold) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return textView;
    }

    protected final Button btn(String s) {
        Intrinsics.checkNotNullParameter(s, "s");
        Button button = new Button(this);
        button.setText(s);
        button.setTextSize(18.0f);
        button.setAllCaps(false);
        button.setBackgroundColor(this.gold);
        button.setTextColor(this.navy);
        return button;
    }
}
