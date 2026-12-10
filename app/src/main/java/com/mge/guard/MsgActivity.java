package com.mge.guard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import kotlin.Deprecated;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: Cmds.kt */
/* JADX INFO: loaded from: classes.dex */
public final class MsgActivity extends GuardScreen {
    private long id;
    private boolean read;

    @Override // android.app.Activity
    @Deprecated(message = "Deprecated in Java")
    public void onBackPressed() {
    }

    @Override // com.mge.guard.GuardScreen, android.app.Activity
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        Intent intent = getIntent();
        Intrinsics.checkNotNullExpressionValue(intent, "getIntent(...)");
        show(intent);
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent i) {
        Intrinsics.checkNotNullParameter(i, "i");
        super.onNewIntent(i);
        show(i);
    }

    private final void show(Intent i) {
        this.id = i.getLongExtra("id", 0L);
        this.read = false;
        String stringExtra = i.getStringExtra("by");
        if (stringExtra == null) {
            stringExtra = "";
        }
        Button buttonBtn = btn("OK, I have read it");
        View[] viewArr = new View[4];
        MsgActivity msgActivity = this;
        viewArr[0] = GuardScreen.label$default(msgActivity, "💬", 56.0f, 0, false, 12, null);
        String str = stringExtra;
        if (StringsKt.isBlank(str)) {
            str = "MGE";
        }
        viewArr[1] = label("Message from " + ((Object) str), 20.0f, getGold(), true);
        String stringExtra2 = i.getStringExtra("t");
        viewArr[2] = GuardScreen.label$default(msgActivity, stringExtra2 == null ? "" : stringExtra2, 22.0f, 0, false, 12, null);
        viewArr[3] = buttonBtn;
        page(viewArr);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MsgActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MsgActivity.show$lambda$1(this.f$0, view);
            }
        });
        Cmds.INSTANCE.done(this, this.id, "shown");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void show$lambda$1(MsgActivity msgActivity, View view) {
        msgActivity.read = true;
        Cmds.INSTANCE.done(msgActivity, msgActivity.id, "seen");
        msgActivity.finish();
    }
}
