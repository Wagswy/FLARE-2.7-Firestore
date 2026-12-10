package com.mge.guard;

import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: Cmds.kt */
/* JADX INFO: loaded from: classes.dex */
public final class RingActivity extends GuardScreen {
    private long id;
    private MediaPlayer mp;
    private boolean stopped;
    private int oldVol = -1;
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override // com.mge.guard.GuardScreen, android.app.Activity
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        this.id = getIntent().getLongExtra("id", 0L);
        String stringExtra = getIntent().getStringExtra("by");
        if (stringExtra == null) {
            stringExtra = "";
        }
        Button buttonBtn = btn("Stop");
        View[] viewArr = new View[4];
        RingActivity ringActivity = this;
        viewArr[0] = GuardScreen.label$default(ringActivity, "🔔", 64.0f, 0, false, 12, null);
        viewArr[1] = GuardScreen.label$default(ringActivity, "MGE is looking for this tablet", 24.0f, 0, true, 4, null);
        viewArr[2] = GuardScreen.label$default(ringActivity, !StringsKt.isBlank(stringExtra) ? "Rung from Ignite by " + stringExtra + ". Please take it to the office." : "Please take it to the office.", 16.0f, getGold(), false, 8, null);
        viewArr[3] = buttonBtn;
        page(viewArr);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.RingActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.finish();
            }
        });
        start();
        Cmds.INSTANCE.done(this, this.id, "rang");
        this.h.postDelayed(new Runnable() { // from class: com.mge.guard.RingActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.finish();
            }
        }, OffLock.BREAK_BLIND_MS);
    }

    private final void start() {
        try {
            Object systemService = getSystemService("audio");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
            AudioManager audioManager = (AudioManager) systemService;
            this.oldVol = audioManager.getStreamVolume(4);
            audioManager.setStreamVolume(4, audioManager.getStreamMaxVolume(4), 0);
        } catch (Exception unused) {
        }
        try {
            Uri defaultUri = RingtoneManager.getDefaultUri(4);
            if (defaultUri == null) {
                defaultUri = RingtoneManager.getDefaultUri(1);
                Intrinsics.checkNotNullExpressionValue(defaultUri, "getDefaultUri(...)");
            }
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(4).setContentType(4).build());
            mediaPlayer.setDataSource(this, defaultUri);
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();
            this.mp = mediaPlayer;
        } catch (Exception unused2) {
        }
        try {
            Object systemService2 = getSystemService("vibrator");
            Intrinsics.checkNotNull(systemService2, "null cannot be cast to non-null type android.os.Vibrator");
            ((Vibrator) systemService2).vibrate(VibrationEffect.createWaveform(new long[]{0, 600, 400}, 0));
        } catch (Exception unused3) {
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.h.removeCallbacksAndMessages(null);
        try {
            MediaPlayer mediaPlayer = this.mp;
            if (mediaPlayer != null) {
                mediaPlayer.stop();
            }
            MediaPlayer mediaPlayer2 = this.mp;
            if (mediaPlayer2 != null) {
                mediaPlayer2.release();
            }
        } catch (Exception unused) {
        }
        try {
            Object systemService = getSystemService("vibrator");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.Vibrator");
            ((Vibrator) systemService).cancel();
        } catch (Exception unused2) {
        }
        try {
            if (this.oldVol >= 0) {
                Object systemService2 = getSystemService("audio");
                Intrinsics.checkNotNull(systemService2, "null cannot be cast to non-null type android.media.AudioManager");
                ((AudioManager) systemService2).setStreamVolume(4, this.oldVol, 0);
            }
        } catch (Exception unused3) {
        }
        if (!this.stopped) {
            this.stopped = true;
            Cmds.INSTANCE.done(this, this.id, "stopped");
        }
        super.onDestroy();
    }
}
