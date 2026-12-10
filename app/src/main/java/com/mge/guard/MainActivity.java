package com.mge.guard;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: MainActivity.kt */
/* JADX INFO: loaded from: classes.dex */
public final class MainActivity extends Activity {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static volatile boolean onTop;
    private LinearLayout box;
    private boolean reRegister;
    private String sc;
    private String scBatch;
    private JSONArray scBatches;
    private JSONArray scStudents;
    private boolean useLogin;
    private final int navy = Color.parseColor("#0F2A4A");
    private final int gold = Color.parseColor("#F5B323");
    private final int good = Color.parseColor("#1B7F3B");
    private final int bad = Color.parseColor("#B3261E");
    private final int SETUP_MIN = 20;
    private String scBy = "";
    private String scFilter = "";

    /* JADX INFO: compiled from: MainActivity.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final boolean getOnTop() {
            return MainActivity.onTop;
        }

        public final void setOnTop(boolean z) {
            MainActivity.onTop = z;
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        MainActivity mainActivity = this;
        ScrollView scrollView = new ScrollView(mainActivity);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(18), dp(18), dp(28));
        this.box = linearLayout;
        scrollView.addView(linearLayout);
        setContentView(scrollView);
        scrollView.setBackgroundColor(Color.parseColor("#F4F6FA"));
    }

    @Override // android.app.Activity
    protected void onResume() throws JSONException {
        super.onResume();
        onTop = true;
        MainActivity mainActivity = this;
        GuardService.INSTANCE.start(mainActivity);
        render();
        if (Store.INSTANCE.registered(mainActivity)) {
            new Thread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda33
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.onResume$lambda$2(this.f$0);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onResume$lambda$2(final MainActivity mainActivity) {
        Reporter.INSTANCE.sendNow(mainActivity);
        mainActivity.runOnUiThread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda35
            @Override // java.lang.Runnable
            public final void run() throws JSONException {
                MainActivity.onResume$lambda$2$lambda$1(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onResume$lambda$2$lambda$1(MainActivity mainActivity) throws JSONException {
        if (mainActivity.isFinishing()) {
            return;
        }
        mainActivity.render();
    }

    @Override // android.app.Activity
    protected void onPause() {
        onTop = false;
        GuardService.INSTANCE.poke();
        super.onPause();
    }

    private final void render() throws JSONException {
        LinearLayout linearLayout = this.box;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout = null;
        }
        linearLayout.removeAllViews();
        header();
        if (!Store.INSTANCE.registered(this) || this.reRegister) {
            setupForm();
        } else {
            registered();
        }
    }

    private final void header() {
        TextView textViewText = text("🛡  FLARE", 24.0f, -1, true);
        TextView textViewText$default = text$default(this, "Focus Lock And Response Engine · Maharishi Global Education, Sriperumbudur", 13.0f, this.gold, false, 8, null);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(16), dp(18), dp(16));
        linearLayout.setBackground(round(this.navy));
        linearLayout.addView(textViewText);
        linearLayout.addView(textViewText$default);
        LinearLayout linearLayout2 = this.box;
        if (linearLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout2 = null;
        }
        linearLayout2.addView(linearLayout, lp$default(this, 0, 14, 1, null));
    }

    private final void setupForm() throws JSONException {
        if (this.useLogin) {
            loginForm();
        } else {
            codeForm();
        }
        LinearLayout linearLayout = null;
        if (this.reRegister) {
            LinearLayout linearLayout2 = this.box;
            if (linearLayout2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("box");
                linearLayout2 = null;
            }
            Button buttonButton$default = button$default(this, "Cancel", false, 2, null);
            buttonButton$default.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda31
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) throws JSONException {
                    MainActivity.setupForm$lambda$5$lambda$4(this.f$0, view);
                }
            });
            linearLayout2.addView(buttonButton$default, lp(6, 6));
        }
        LinearLayout linearLayout3 = this.box;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
        } else {
            linearLayout = linearLayout3;
        }
        linearLayout.addView(text$default(this, "Installed by mistake on a staff phone? You can uninstall FLARE normally until it is registered.", 12.0f, -7829368, false, 8, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupForm$lambda$5$lambda$4(MainActivity mainActivity, View view) throws JSONException {
        mainActivity.reRegister = false;
        mainActivity.resetCode();
        mainActivity.render();
    }

    private final void resetCode() {
        this.sc = null;
        this.scBatches = null;
        this.scBatch = null;
        this.scStudents = null;
        this.scFilter = "";
    }

    private final void codeForm() throws JSONException {
        LinearLayout linearLayoutCard$default = card$default(this, 0, 1, null);
        linearLayoutCard$default.addView(text(this.reRegister ? "Change the student for this tablet" : "Set up this tablet (staff only)", 18.0f, this.navy, true));
        final TextView textViewText$default = text$default(this, "", 14.0f, this.bad, false, 8, null);
        final String str = this.sc;
        JSONArray jSONArray = this.scBatches;
        String str2 = this.scBatch;
        final JSONArray jSONArray2 = this.scStudents;
        if (str == null || jSONArray == null) {
            linearLayoutCard$default.addView(text$default(this, "Type the set-up code shown on Ignite → Centre → 📱 Tablets → ⚙️ Settings & set-up.", 14.0f, -12303292, false, 8, null), lp(6, 10));
            final EditText editTextInput$default = input$default(this, "Set-up code (6 digits)", false, 2, null);
            editTextInput$default.setInputType(2);
            editTextInput$default.setTextSize(24.0f);
            editTextInput$default.setLetterSpacing(0.2f);
            linearLayoutCard$default.addView(editTextInput$default);
            linearLayoutCard$default.addView(textViewText$default, lp$default(this, 8, 0, 2, null));
            final Button button = button("Next", true);
            linearLayoutCard$default.addView(button, lp$default(this, 8, 0, 2, null));
            button.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda36
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) throws IOException {
                    MainActivity.codeForm$lambda$10(editTextInput$default, textViewText$default, button, this, view);
                }
            });
            LinearLayout linearLayout = this.box;
            if (linearLayout == null) {
                Intrinsics.throwUninitializedPropertyAccessException("box");
                linearLayout = null;
            }
            linearLayout.addView(linearLayoutCard$default, lp$default(this, 0, 8, 1, null));
            LinearLayout linearLayout2 = this.box;
            if (linearLayout2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("box");
                linearLayout2 = null;
            }
            Button buttonButton$default = button$default(this, "Use staff sign-in instead", false, 2, null);
            buttonButton$default.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda37
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) throws JSONException {
                    MainActivity.codeForm$lambda$12$lambda$11(this.f$0, view);
                }
            });
            linearLayout2.addView(buttonButton$default, lp$default(this, 0, 12, 1, null));
            return;
        }
        if (str2 == null || jSONArray2 == null) {
            linearLayoutCard$default.addView(text$default(this, "Code " + str + " · from " + this.scBy + ". Which batch is this tablet for?", 14.0f, -12303292, false, 8, null), lp(6, 6));
            linearLayoutCard$default.addView(textViewText$default);
            int i = 0;
            for (int length = jSONArray.length(); i < length; length = length) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                final String strOptString = jSONObject.optString("b");
                final Button buttonButton$default2 = button$default(this, strOptString + "   ·   " + jSONObject.optInt("g") + " of " + jSONObject.optInt("n") + " set up", false, 2, null);
                buttonButton$default2.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda38
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.codeForm$lambda$15(buttonButton$default2, textViewText$default, strOptString, str, this, view);
                    }
                });
                linearLayoutCard$default.addView(buttonButton$default2, lp$default(this, 6, 0, 2, null));
                i++;
            }
            if (jSONArray.length() == 0) {
                linearLayoutCard$default.addView(text$default(this, "No batches found.", 14.0f, -7829368, false, 8, null));
            }
            LinearLayout linearLayout3 = this.box;
            if (linearLayout3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("box");
                linearLayout3 = null;
            }
            linearLayout3.addView(linearLayoutCard$default, lp$default(this, 0, 8, 1, null));
            LinearLayout linearLayout4 = this.box;
            if (linearLayout4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("box");
                linearLayout4 = null;
            }
            Button buttonButton$default3 = button$default(this, "Use another code", false, 2, null);
            buttonButton$default3.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda39
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) throws JSONException {
                    MainActivity.codeForm$lambda$17$lambda$16(this.f$0, view);
                }
            });
            linearLayout4.addView(buttonButton$default3, lp$default(this, 0, 12, 1, null));
            return;
        }
        linearLayoutCard$default.addView(text$default(this, str2 + " · tap the student who uses this tablet", 14.0f, -12303292, false, 8, null), lp(6, 6));
        EditText editTextInput$default2 = input$default(this, "Find by name or code", false, 2, null);
        editTextInput$default2.setText(this.scFilter);
        linearLayoutCard$default.addView(editTextInput$default2);
        linearLayoutCard$default.addView(textViewText$default, lp$default(this, 4, 0, 2, null));
        final LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        linearLayoutCard$default.addView(linearLayout5);
        codeForm$fill(linearLayout5, this, jSONArray2, textViewText$default);
        editTextInput$default2.addTextChangedListener(new TextWatcher() { // from class: com.mge.guard.MainActivity.codeForm.5
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence a, int b, int c2, int d) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence a, int b, int c2, int d) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable e) throws JSONException {
                String string;
                MainActivity mainActivity = MainActivity.this;
                if (e == null || (string = e.toString()) == null) {
                    string = "";
                }
                mainActivity.scFilter = string;
                MainActivity.codeForm$fill(linearLayout5, MainActivity.this, jSONArray2, textViewText$default);
            }
        });
        LinearLayout linearLayout6 = this.box;
        if (linearLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout6 = null;
        }
        linearLayout6.addView(linearLayoutCard$default, lp$default(this, 0, 8, 1, null));
        LinearLayout linearLayout7 = this.box;
        if (linearLayout7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout7 = null;
        }
        Button buttonButton$default4 = button$default(this, "Another batch", false, 2, null);
        buttonButton$default4.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda40
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) throws JSONException {
                MainActivity.codeForm$lambda$24$lambda$23(this.f$0, view);
            }
        });
        linearLayout7.addView(buttonButton$default4, lp$default(this, 0, 12, 1, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$10(EditText editText, final TextView textView, final Button button, final MainActivity mainActivity, View view) throws IOException {
        String string = editText.getText().toString();
        StringBuilder sb = new StringBuilder();
        int length = string.length();
        for (int i = 0; i < length; i++) {
            char cCharAt = string.charAt(i);
            if (Character.isDigit(cCharAt)) {
                sb.append(cCharAt);
            }
        }
        final String string2 = sb.toString();
        if (string2.length() != 6) {
            textView.setText("The code has 6 digits.");
            return;
        }
        button.setEnabled(false);
        textView.setTextColor(-12303292);
        textView.setText("Checking…");
        new Thread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.codeForm$lambda$10$lambda$9(string2, mainActivity, button, textView);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$10$lambda$9(String str, final MainActivity mainActivity, final Button button, final TextView textView) {
        final String string = null;
        try {
            Api api = Api.INSTANCE;
            JSONObject jSONObjectPut = new JSONObject().put("p_setup", str);
            Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
            JSONObject jSONObjectRpc$default = Api.rpc$default(api, "etp_guard_setup_check", jSONObjectPut, 0, 4, null);
            if (jSONObjectRpc$default.optBoolean("ok")) {
                mainActivity.sc = str;
                mainActivity.scBy = jSONObjectRpc$default.optString("by");
                JSONArray jSONArrayOptJSONArray = jSONObjectRpc$default.optJSONArray("batches");
                if (jSONArrayOptJSONArray == null) {
                    jSONArrayOptJSONArray = new JSONArray();
                }
                mainActivity.scBatches = jSONArrayOptJSONArray;
            } else {
                String strOptString = jSONObjectRpc$default.optString("error");
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                string = mainActivity.codeError(strOptString);
            }
        } catch (Api.ApiError e) {
            String message = e.getMessage();
            string = (message == null || !StringsKt.contains$default((CharSequence) message, (CharSequence) "404", false, 2, (Object) null)) ? e.getMessage() : "Set-up codes aren't switched on yet — use staff sign-in below.";
        } catch (Exception e2) {
            String message2 = e2.getMessage();
            if (message2 == null) {
                message2 = "";
            }
            string = StringsKt.trim((CharSequence) ("No internet? " + message2)).toString();
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() throws JSONException {
                MainActivity.codeForm$lambda$10$lambda$9$lambda$8(button, string, mainActivity, textView);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$10$lambda$9$lambda$8(Button button, String str, MainActivity mainActivity, TextView textView) throws JSONException {
        button.setEnabled(true);
        if (str == null) {
            mainActivity.render();
        } else {
            textView.setTextColor(mainActivity.bad);
            textView.setText(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$12$lambda$11(MainActivity mainActivity, View view) throws JSONException {
        mainActivity.useLogin = true;
        mainActivity.render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$15(final Button button, final TextView textView, final String str, final String str2, final MainActivity mainActivity, View view) {
        button.setEnabled(false);
        textView.setTextColor(-12303292);
        textView.setText("Loading " + str + "…");
        new Thread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda41
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.codeForm$lambda$15$lambda$14(str2, str, mainActivity, button, textView);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$15$lambda$14(String str, String str2, final MainActivity mainActivity, final Button button, final TextView textView) {
        final String string;
        try {
            Api api = Api.INSTANCE;
            JSONObject jSONObjectPut = new JSONObject().put("p_setup", str).put("p_batch", str2);
            Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
            JSONObject jSONObjectRpc$default = Api.rpc$default(api, "etp_guard_setup_students", jSONObjectPut, 0, 4, null);
            if (jSONObjectRpc$default.optBoolean("ok")) {
                mainActivity.scBatch = str2;
                JSONArray jSONArrayOptJSONArray = jSONObjectRpc$default.optJSONArray("students");
                if (jSONArrayOptJSONArray == null) {
                    jSONArrayOptJSONArray = new JSONArray();
                }
                mainActivity.scStudents = jSONArrayOptJSONArray;
                mainActivity.scFilter = "";
                string = null;
            } else {
                String strOptString = jSONObjectRpc$default.optString("error");
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                string = mainActivity.codeError(strOptString);
            }
        } catch (Exception e) {
            String message = e.getMessage();
            string = StringsKt.trim((CharSequence) ("No internet? " + (message != null ? message : ""))).toString();
        }
        mainActivity.runOnUiThread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda24
            @Override // java.lang.Runnable
            public final void run() throws JSONException {
                MainActivity.codeForm$lambda$15$lambda$14$lambda$13(button, string, mainActivity, textView);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$15$lambda$14$lambda$13(Button button, String str, MainActivity mainActivity, TextView textView) throws JSONException {
        button.setEnabled(true);
        if (str != null) {
            textView.setTextColor(mainActivity.bad);
            textView.setText(str);
            if (mainActivity.sc != null) {
                return;
            }
        }
        mainActivity.render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$17$lambda$16(MainActivity mainActivity, View view) throws JSONException {
        mainActivity.resetCode();
        mainActivity.render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$fill(LinearLayout linearLayout, final MainActivity mainActivity, JSONArray jSONArray, final TextView textView) throws JSONException {
        int i;
        linearLayout.removeAllViews();
        String lowerCase = StringsKt.trim((CharSequence) mainActivity.scFilter).toString().toLowerCase(Locale.ROOT);
        String str = "toLowerCase(...)";
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        int length = jSONArray.length();
        int i2 = 0;
        int i3 = 0;
        while (i3 < length) {
            JSONObject jSONObject = jSONArray.getJSONObject(i3);
            final String strOptString = jSONObject.optString("c");
            String str2 = "";
            final String strOptString2 = jSONObject.optString("n", "");
            if (Intrinsics.areEqual(strOptString2, "null")) {
                strOptString2 = "";
            }
            String str3 = lowerCase;
            if (str3.length() > 0) {
                Intrinsics.checkNotNull(strOptString);
                String lowerCase2 = strOptString.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, str);
                i = length;
                if (!StringsKt.contains$default((CharSequence) lowerCase2, (CharSequence) str3, false, 2, (Object) null)) {
                    Intrinsics.checkNotNull(strOptString2);
                    String lowerCase3 = strOptString2.toLowerCase(Locale.ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase3, str);
                    if (StringsKt.contains$default((CharSequence) lowerCase3, (CharSequence) str3, false, 2, (Object) null)) {
                    }
                }
                i3++;
                length = i;
                str = str;
            } else {
                i = length;
            }
            int i4 = i2 + 1;
            final boolean zOptBoolean = jSONObject.optBoolean("g");
            String strOptString3 = jSONObject.optString("m", "");
            String str4 = Intrinsics.areEqual(strOptString3, "null") ? "" : strOptString3;
            Intrinsics.checkNotNull(strOptString2);
            String str5 = strOptString2.length() > 0 ? "  ·  " + strOptString2 : "";
            if (zOptBoolean) {
                Intrinsics.checkNotNull(str4);
                str2 = "   ✓ has FLARE" + (str4.length() > 0 ? " (" + str4 + ")" : "");
            }
            final Button buttonButton$default = button$default(mainActivity, strOptString + str5 + str2, false, 2, null);
            final String str6 = str4;
            buttonButton$default.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda30
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.codeForm$fill$lambda$22(this.f$0, strOptString, strOptString2, zOptBoolean, str6, buttonButton$default, textView, view);
                }
            });
            linearLayout.addView(buttonButton$default, lp$default(mainActivity, 6, 0, 2, null));
            i2 = i4;
            i3++;
            length = i;
            str = str;
        }
        if (i2 == 0) {
            linearLayout.addView(text$default(mainActivity, lowerCase.length() == 0 ? "No students in this batch." : "No student matches “" + lowerCase + "”.", 14.0f, -7829368, false, 8, null), lp$default(mainActivity, 6, 0, 2, null));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$fill$lambda$22(MainActivity mainActivity, String str, String str2, boolean z, String str3, Button button, TextView textView, View view) {
        Intrinsics.checkNotNull(str);
        Intrinsics.checkNotNull(str2);
        Intrinsics.checkNotNull(str3);
        mainActivity.confirmStudent(str, str2, z, str3, button, textView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void codeForm$lambda$24$lambda$23(MainActivity mainActivity, View view) throws JSONException {
        mainActivity.scBatch = null;
        mainActivity.scStudents = null;
        mainActivity.scFilter = "";
        mainActivity.render();
    }

    private final void confirmStudent(final String code, String name, boolean has, String model, final Button btn, final TextView msg) {
        String str;
        AlertDialog.Builder title = new AlertDialog.Builder(this).setTitle("Set up this tablet for " + (code + (name.length() > 0 ? " · " + name : "")) + "?");
        if (has) {
            str = code + " already has FLARE on another tablet" + (model.length() > 0 ? " (" + model + ")" : "") + ". Set up this one for them too? (Ignite links it if it is the same tablet.)";
        } else {
            str = "FLARE will report this tablet's use for " + code + ".";
        }
        title.setMessage(str).setPositiveButton("Set up", new DialogInterface.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda26
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.confirmStudent$lambda$27(btn, msg, this, code, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void confirmStudent$lambda$27(final Button button, final TextView textView, final MainActivity mainActivity, final String str, DialogInterface dialogInterface, int i) {
        button.setEnabled(false);
        textView.setTextColor(-12303292);
        textView.setText("Registering…");
        new Thread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda23
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.confirmStudent$lambda$27$lambda$26(this.f$0, str, button, textView);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void confirmStudent$lambda$27$lambda$26(final MainActivity mainActivity, final String str, final Button button, final TextView textView) {
        String str2 = mainActivity.sc;
        if (str2 == null) {
            str2 = "";
        }
        final String strRegisterCode = mainActivity.registerCode(str2, str);
        mainActivity.runOnUiThread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda29
            @Override // java.lang.Runnable
            public final void run() throws JSONException {
                MainActivity.confirmStudent$lambda$27$lambda$26$lambda$25(button, strRegisterCode, mainActivity, str, textView);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void confirmStudent$lambda$27$lambda$26$lambda$25(Button button, String str, MainActivity mainActivity, String str2, TextView textView) throws JSONException {
        button.setEnabled(true);
        if (str == null) {
            mainActivity.reRegister = false;
            mainActivity.resetCode();
            Toast.makeText(mainActivity, "Registered for " + str2 + ". Now turn on each switch below.", 1).show();
            mainActivity.render();
            return;
        }
        textView.setTextColor(mainActivity.bad);
        textView.setText(str);
        if (mainActivity.sc == null) {
            mainActivity.render();
        }
    }

    private final String codeError(String e) {
        int iHashCode = e.hashCode();
        if (iHashCode != 1573447101) {
            if (iHashCode != 1897152963) {
                if (iHashCode == 2048892684 && e.equals("setup_locked")) {
                    return "Too many wrong codes were tried — wait 10 minutes and try again.";
                }
            } else if (e.equals("bad_setup")) {
                resetCode();
                return "That code isn't working — it may have ended. Check the code on Ignite → 📱 Tablets.";
            }
        } else if (e.equals("no_student")) {
            return "That student is no longer active.";
        }
        return "Could not register: " + e;
    }

    private final JSONObject deviceInfo() throws JSONException {
        JSONObject jSONObjectPut = new JSONObject().put("model", Build.MANUFACTURER + " " + Build.MODEL).put("android", Build.VERSION.RELEASE).put("ver", BuildConfig.VERSION_NAME);
        JSONObject jSONObjectIdentity = Beat.INSTANCE.identity(this);
        Iterator<String> itKeys = jSONObjectIdentity.keys();
        Intrinsics.checkNotNullExpressionValue(itKeys, "keys(...)");
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            jSONObjectPut.put(next, jSONObjectIdentity.get(next));
        }
        Intrinsics.checkNotNull(jSONObjectPut);
        return jSONObjectPut;
    }

    private final void saved(JSONObject r) throws JSONException {
        Store store = Store.INSTANCE;
        MainActivity mainActivity = this;
        String string = r.getString("device");
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        String string2 = r.getString("secret");
        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
        store.saveRegistration(mainActivity, string, string2, r);
        Store.INSTANCE.setSetupUntil(mainActivity, System.currentTimeMillis() + (((long) this.SETUP_MIN) * OffLock.BREAK_BLIND_MS));
        Store.INSTANCE.setLocalPause(mainActivity, 0L);
        GuardService.INSTANCE.start(mainActivity);
    }

    private final String registerCode(String setup, String code) {
        try {
            JSONObject jSONObjectPut = new JSONObject().put("p_setup", setup).put("p_code", code).put("p_info", deviceInfo());
            String strDevice = Store.INSTANCE.device(this);
            if (strDevice != null) {
                jSONObjectPut.put("p_device", strDevice);
            }
            Api api = Api.INSTANCE;
            Intrinsics.checkNotNull(jSONObjectPut);
            JSONObject jSONObjectRpc$default = Api.rpc$default(api, "etp_guard_register_code", jSONObjectPut, 0, 4, null);
            if (jSONObjectRpc$default.optBoolean("ok")) {
                saved(jSONObjectRpc$default);
                return null;
            }
            String strOptString = jSONObjectRpc$default.optString("error");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            return codeError(strOptString);
        } catch (Api.ApiError e) {
            String message = e.getMessage();
            return message == null ? "Server error" : message;
        } catch (Exception e2) {
            String message2 = e2.getMessage();
            if (message2 == null) {
                message2 = "";
            }
            return StringsKt.trim((CharSequence) ("No internet? " + message2)).toString();
        }
    }

    private final void loginForm() {
        LinearLayout linearLayoutCard$default = card$default(this, 0, 1, null);
        linearLayoutCard$default.addView(text(this.reRegister ? "Change the student for this tablet" : "Set up this tablet (staff only)", 18.0f, this.navy, true));
        linearLayoutCard$default.addView(text$default(this, "Sign in with your own Ignite staff account and type the code of the student who uses this tablet. Owner, admins, academic operators, the AO manager and the exam team can do this.", 14.0f, -12303292, false, 8, null), lp(6, 10));
        final EditText editTextInput$default = input$default(this, "Ignite username", false, 2, null);
        final EditText editTextInput = input("Password", true);
        final EditText editTextInput$default2 = input$default(this, "Student code (e.g. E014)", false, 2, null);
        editTextInput$default2.setInputType(4097);
        if (this.reRegister) {
            editTextInput$default2.setText(Store.INSTANCE.code(this));
        }
        linearLayoutCard$default.addView(editTextInput$default);
        linearLayoutCard$default.addView(editTextInput, lp$default(this, 8, 0, 2, null));
        linearLayoutCard$default.addView(editTextInput$default2, lp$default(this, 8, 0, 2, null));
        final TextView textViewText$default = text$default(this, "", 14.0f, this.bad, false, 8, null);
        linearLayoutCard$default.addView(textViewText$default, lp$default(this, 8, 0, 2, null));
        final Button button = button("Register this tablet", true);
        linearLayoutCard$default.addView(button, lp$default(this, 8, 0, 2, null));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda27
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.loginForm$lambda$34(editTextInput$default, editTextInput, editTextInput$default2, textViewText$default, button, this, view);
            }
        });
        LinearLayout linearLayout = this.box;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout = null;
        }
        linearLayout.addView(linearLayoutCard$default, lp$default(this, 0, 8, 1, null));
        LinearLayout linearLayout2 = this.box;
        if (linearLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout2 = null;
        }
        Button buttonButton$default = button$default(this, "Use a set-up code instead", false, 2, null);
        buttonButton$default.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda28
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) throws JSONException {
                MainActivity.loginForm$lambda$36$lambda$35(this.f$0, view);
            }
        });
        linearLayout2.addView(buttonButton$default, lp$default(this, 0, 12, 1, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void loginForm$lambda$34(EditText editText, EditText editText2, EditText editText3, final TextView textView, final Button button, final MainActivity mainActivity, View view) {
        final String string = StringsKt.trim((CharSequence) editText.getText().toString()).toString();
        final String string2 = editText2.getText().toString();
        final String upperCase = StringsKt.trim((CharSequence) editText3.getText().toString()).toString().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        if (string.length() == 0 || string2.length() == 0 || upperCase.length() == 0) {
            textView.setText("Fill in all three.");
            return;
        }
        button.setEnabled(false);
        textView.setTextColor(-12303292);
        textView.setText("Registering…");
        new Thread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.loginForm$lambda$34$lambda$33(this.f$0, string, string2, upperCase, button, textView);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void loginForm$lambda$34$lambda$33(final MainActivity mainActivity, String str, String str2, final String str3, final Button button, final TextView textView) {
        final String strRegister = mainActivity.register(str, str2, str3);
        mainActivity.runOnUiThread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda21
            @Override // java.lang.Runnable
            public final void run() throws JSONException {
                MainActivity.loginForm$lambda$34$lambda$33$lambda$32(button, strRegister, mainActivity, str3, textView);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void loginForm$lambda$34$lambda$33$lambda$32(Button button, String str, MainActivity mainActivity, String str2, TextView textView) throws JSONException {
        button.setEnabled(true);
        if (str == null) {
            mainActivity.reRegister = false;
            Toast.makeText(mainActivity, "Registered for " + str2 + ". Now turn on each switch below.", 1).show();
            mainActivity.render();
        } else {
            textView.setTextColor(mainActivity.bad);
            textView.setText(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void loginForm$lambda$36$lambda$35(MainActivity mainActivity, View view) throws JSONException {
        mainActivity.useLogin = false;
        mainActivity.render();
    }

    private final String register(String user, String pass, String code) {
        String string;
        StringBuilder sbAppend;
        try {
            try {
                Api api = Api.INSTANCE;
                JSONObject jSONObjectPut = new JSONObject().put("p_username", user).put("p_password", pass);
                Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
                JSONObject jSONObjectRpc$default = Api.rpc$default(api, "etp_staff_login", jSONObjectPut, 0, 4, null);
                if (!jSONObjectRpc$default.optBoolean("ok")) {
                    return Intrinsics.areEqual(jSONObjectRpc$default.optString("error"), "locked") ? "Too many wrong tries — wait 10 minutes." : "Wrong username or password.";
                }
                String strOptString = jSONObjectRpc$default.optString("token");
                try {
                    JSONObject jSONObjectPut2 = new JSONObject().put("p_token", strOptString).put("p_code", code).put("p_info", deviceInfo());
                    String strDevice = Store.INSTANCE.device(this);
                    if (strDevice != null) {
                        jSONObjectPut2.put("p_device", strDevice);
                    }
                    Api api2 = Api.INSTANCE;
                    Intrinsics.checkNotNull(jSONObjectPut2);
                    JSONObject jSONObjectRpc$default2 = Api.rpc$default(api2, "etp_guard_register", jSONObjectPut2, 0, 4, null);
                    if (jSONObjectRpc$default2.optBoolean("ok")) {
                        saved(jSONObjectRpc$default2);
                        string = null;
                    } else {
                        if (Intrinsics.areEqual(jSONObjectRpc$default2.optString("error"), "no_student")) {
                            sbAppend = new StringBuilder("No active student with the code ").append(code).append(".");
                        } else {
                            sbAppend = new StringBuilder("Could not register: ").append(jSONObjectRpc$default2.optString("error"));
                        }
                        string = sbAppend.toString();
                    }
                    try {
                        return string;
                    } catch (Exception unused) {
                        return string;
                    }
                } finally {
                    try {
                        JSONObject jSONObjectPut3 = new JSONObject().put("p_token", strOptString);
                        Intrinsics.checkNotNullExpressionValue(jSONObjectPut3, "put(...)");
                        Api.rpc$default(Api.INSTANCE, "etp_logout", jSONObjectPut3, 0, 4, null);
                    } catch (Exception unused2) {
                    }
                }
            } catch (Api.ApiError e) {
                if (StringsKt.contains$default((CharSequence) e.getCode(), (CharSequence) "not_allowed", false, 2, (Object) null)) {
                    return "This staff account can't register tablets.";
                }
                String message = e.getMessage();
                return message == null ? "Server error" : message;
            }
        } catch (Exception e2) {
            String message2 = e2.getMessage();
            if (message2 == null) {
                message2 = "";
            }
            return StringsKt.trim((CharSequence) ("No internet? " + message2)).toString();
        }
    }

    private final void registered() {
        char c;
        int i;
        int i2;
        String str;
        Object obj;
        int i3;
        String str2;
        long jCurrentTimeMillis = System.currentTimeMillis();
        boolean z = true;
        LinearLayout linearLayoutCard$default = card$default(this, 0, 1, null);
        linearLayoutCard$default.addView(text("This tablet is monitored", 18.0f, this.navy, true));
        MainActivity mainActivity = this;
        linearLayoutCard$default.addView(text("Student: " + Store.INSTANCE.code(mainActivity), 15.0f, -12303292, true), lp$default(this, 4, 0, 2, null));
        linearLayoutCard$default.addView(text$default(this, "This MGE tablet is for study. Only Ignite and the apps MGE approves can be used. Any other app — games, YouTube, browsers — is closed and you are taken back to Ignite. The apps you open, screen time and mobile data used are reported to the Centre head.".concat(Web.INSTANCE.mode(mainActivity) != Web.Mode.OFF ? " Edge is allowed for study: the sites you open in it (address only) are reported to your class mentor and the Centre head, and blocked sites are closed." : ""), 14.0f, -12303292, false, 8, null), lp$default(this, 8, 0, 2, null));
        Button button = button("Open " + Rules.INSTANCE.homeName(mainActivity), true);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.registered$lambda$39(this.f$0, view);
            }
        });
        linearLayoutCard$default.addView(button, lp$default(this, 12, 0, 2, null));
        LinearLayout linearLayout = this.box;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout = null;
        }
        linearLayout.addView(linearLayoutCard$default, lp$default(this, 0, 12, 1, null));
        JSONObject jSONObjectAvailable = Updater.INSTANCE.available(mainActivity);
        if (jSONObjectAvailable != null) {
            LinearLayout linearLayoutCard = card(Color.parseColor("#E6F4EA"));
            linearLayoutCard.addView(text("Update ready: FLARE " + jSONObjectAvailable.optString("name"), 16.0f, this.navy, true));
            double dOptLong = jSONObjectAvailable.optLong("bytes", 0L) / 1048576.0d;
            if (dOptLong > 0.0d) {
                str2 = String.format(" Download about %.1f MB.", Arrays.copyOf(new Object[]{Double.valueOf(dOptLong)}, 1));
                Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            } else {
                str2 = "";
            }
            i = 4;
            linearLayoutCard.addView(text$default(this, "This tablet has 2.7." + str2 + " Tap Update, then tap Update / Install when Android asks. FLARE keeps its settings and student.", 13.0f, -12303292, false, 8, null), lp$default(this, 4, 0, 2, null));
            Button button2 = button(Updater.INSTANCE.getBusy() ? "Downloading…" : "Update FLARE", true);
            button2.setEnabled(!Updater.INSTANCE.getBusy());
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda12
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.registered$lambda$43$lambda$42(this.f$0, view);
                }
            });
            c = '\n';
            linearLayoutCard.addView(button2, lp$default(this, 10, 0, 2, null));
            LinearLayout linearLayout2 = this.box;
            if (linearLayout2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("box");
                linearLayout2 = null;
            }
            linearLayout2.addView(linearLayoutCard, lp$default(this, 0, 12, 1, null));
        } else {
            c = '\n';
            i = 4;
        }
        long j = Store.INSTANCE.setupUntil(mainActivity);
        long jPausedUntil = Store.INSTANCE.pausedUntil(mainActivity);
        if (jPausedUntil > jCurrentTimeMillis) {
            LinearLayout linearLayoutCard2 = card(Color.parseColor("#FFF4D6"));
            linearLayoutCard2.addView(text((j > jCurrentTimeMillis ? "Setup mode" : "Paused") + " — not closing apps until " + hm(jPausedUntil), 15.0f, this.navy, true));
            i2 = i;
            linearLayoutCard2.addView(text$default(this, "Usage and data are still reported.", 13.0f, -12303292, false, 8, null), lp$default(this, i2, 0, 2, null));
            LinearLayout linearLayout3 = new LinearLayout(mainActivity);
            linearLayout3.setOrientation(0);
            Button button3 = button(j > jCurrentTimeMillis ? "Start guarding now" : "Resume guarding now", true);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda13
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) throws JSONException {
                    MainActivity.registered$lambda$45(this.f$0, view);
                }
            });
            linearLayout3.addView(button3);
            linearLayoutCard2.addView(linearLayout3, lp$default(this, 10, 0, 2, null));
            LinearLayout linearLayout4 = this.box;
            if (linearLayout4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("box");
                linearLayout4 = null;
            }
            linearLayout4.addView(linearLayoutCard2, lp$default(this, 0, 12, 1, null));
        } else {
            i2 = i;
        }
        LinearLayout linearLayoutCard$default2 = card$default(this, 0, 1, null);
        linearLayoutCard$default2.addView(text("FLARE switches", 16.0f, this.navy, true));
        boolean z2 = Store.INSTANCE.isPaused(mainActivity) || !Reporter.INSTANCE.accessibilityOn(mainActivity);
        if (!z2) {
            linearLayoutCard$default2.addView(text$default(this, "All changes need a staff pause first (Staff → Pause with PIN).", 12.0f, -7829368, false, 8, null), lp$default(this, 2, 0, 2, null));
        }
        Object systemService = getSystemService("device_policy");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.admin.DevicePolicyManager");
        final ComponentName componentName = new ComponentName(mainActivity, (Class<?>) AdminReceiver.class);
        Object systemService2 = getSystemService("power");
        Intrinsics.checkNotNull(systemService2, "null cannot be cast to non-null type android.os.PowerManager");
        Triple[] tripleArr = new Triple[7];
        tripleArr[0] = new Triple("1. Usage access — screen time and mobile data", Boolean.valueOf(Collect.INSTANCE.usageAccess(mainActivity)), new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda14
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$46(this.f$0);
            }
        });
        tripleArr[1] = new Triple("2. Accessibility → FLARE — closes other apps", Boolean.valueOf(Reporter.INSTANCE.accessibilityOn(mainActivity)), new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda15
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$47(this.f$0);
            }
        });
        tripleArr[2] = new Triple("3. Device admin — blocks uninstalling", Boolean.valueOf(((DevicePolicyManager) systemService).isAdminActive(componentName)), new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda16
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$48(this.f$0, componentName);
            }
        });
        tripleArr[3] = new Triple("4. Display over other apps — backup closing", Boolean.valueOf(Settings.canDrawOverlays(mainActivity)), new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda17
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$49(this.f$0);
            }
        });
        tripleArr[i2] = new Triple("5. Notifications", Boolean.valueOf(NotificationManagerCompat.from(mainActivity).areNotificationsEnabled()), new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda18
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$50(this.f$0);
            }
        });
        tripleArr[5] = new Triple("6. Battery: unrestricted (keeps reporting)", Boolean.valueOf(((PowerManager) systemService2).isIgnoringBatteryOptimizations(getPackageName())), new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda19
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$51(this.f$0);
            }
        });
        tripleArr[6] = new Triple(Rules.INSTANCE.homeName(mainActivity) + " installed", Boolean.valueOf(Rules.INSTANCE.homeInstalled(mainActivity)), (Function0) TypeIntrinsics.beforeCheckcastToFunctionOfArity(null, 0));
        for (Triple triple : CollectionsKt.listOf((Object[]) tripleArr)) {
            String str3 = (String) triple.component1();
            boolean zBooleanValue = ((Boolean) triple.component2()).booleanValue();
            final Function0 function0 = (Function0) triple.component3();
            LinearLayout linearLayout5 = new LinearLayout(mainActivity);
            linearLayout5.setOrientation(0);
            linearLayout5.setGravity(16);
            linearLayout5.addView(text(zBooleanValue ? "✓" : "✗", 18.0f, zBooleanValue ? this.good : this.bad, z), new LinearLayout.LayoutParams(dp(28), -2));
            linearLayout5.addView(text$default(this, str3, 14.0f, -12303292, false, 8, null), new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (zBooleanValue || function0 == null) {
                obj = null;
                i3 = 2;
            } else {
                obj = null;
                i3 = 2;
                Button buttonButton$default = button$default(this, "Turn on", false, 2, null);
                buttonButton$default.setEnabled(z2);
                buttonButton$default.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda20
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        function0.invoke();
                    }
                });
                linearLayout5.addView(buttonButton$default);
            }
            linearLayoutCard$default2.addView(linearLayout5, lp$default(this, 8, 0, i3, obj));
            z = true;
        }
        if (Build.VERSION.SDK_INT >= 33 && !Reporter.INSTANCE.accessibilityOn(mainActivity)) {
            linearLayoutCard$default2.addView(text$default(this, "If Accessibility says “Restricted setting”: open App info, tap ⋮ (top right) → “Allow restricted settings”, then try again.", 12.0f, -7829368, false, 8, null), lp$default(this, 10, 0, 2, null));
            Button buttonButton$default2 = button$default(this, "App info", false, 2, null);
            buttonButton$default2.setEnabled(z2);
            buttonButton$default2.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda7
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.registered$lambda$56$lambda$55(this.f$0, view);
                }
            });
            linearLayoutCard$default2.addView(buttonButton$default2, lp$default(this, 6, 0, 2, null));
        }
        LinearLayout linearLayout6 = this.box;
        if (linearLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout6 = null;
        }
        linearLayout6.addView(linearLayoutCard$default2, lp$default(this, 0, 12, 1, null));
        LinearLayout linearLayoutCard$default3 = card$default(this, 0, 1, null);
        linearLayoutCard$default3.addView(text("Staff", 16.0f, this.navy, true));
        Button buttonButton$default3 = button$default(this, "Pause with PIN", false, 2, null);
        buttonButton$default3.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.registered$lambda$58(this.f$0, view);
            }
        });
        Button buttonButton$default4 = button$default(this, "Change student", false, 2, null);
        buttonButton$default4.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.registered$lambda$60(this.f$0, view);
            }
        });
        final Button buttonButton$default5 = button$default(this, "Send report now", false, 2, null);
        buttonButton$default5.setOnClickListener(new View.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.registered$lambda$63(buttonButton$default5, this, view);
            }
        });
        linearLayoutCard$default3.addView(buttonButton$default3, lp$default(this, 8, 0, 2, null));
        linearLayoutCard$default3.addView(buttonButton$default4, lp$default(this, 6, 0, 2, null));
        linearLayoutCard$default3.addView(buttonButton$default5, lp$default(this, 6, 0, 2, null));
        long jLastOk = Store.INSTANCE.lastOk(mainActivity);
        String str4 = jLastOk > 0 ? new SimpleDateFormat("d MMM, h:mm a", Locale.US).format(new Date(jLastOk)) : "not yet";
        String lastError = Reporter.INSTANCE.getLastError();
        if (lastError == null || (str = " · last try failed (" + lastError + ")") == null) {
            str = "";
        }
        linearLayoutCard$default3.addView(text$default(this, "Last report: " + str4 + str + " · waiting alerts: " + Store.INSTANCE.queue(mainActivity).length() + " · mode: " + (Intrinsics.areEqual(Store.INSTANCE.mode(mainActivity), "report") ? "report only" : "close + report") + " · v2.7", 12.0f, -7829368, false, 8, null), lp$default(this, 10, 0, 2, null));
        LinearLayout linearLayout7 = this.box;
        if (linearLayout7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("box");
            linearLayout7 = null;
        }
        linearLayout7.addView(linearLayoutCard$default3, lp$default(this, 0, 12, 1, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$39(MainActivity mainActivity, View view) {
        MainActivity mainActivity2 = mainActivity;
        Intent intentHomeIntent = Rules.INSTANCE.homeIntent(mainActivity2);
        if (intentHomeIntent != null) {
            mainActivity.startActivity(intentHomeIntent);
        } else {
            Toast.makeText(mainActivity2, Rules.INSTANCE.homeName(mainActivity2) + " is not installed on this tablet.", 1).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$43$lambda$42(final MainActivity mainActivity, View view) {
        new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda4
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$43$lambda$42$lambda$41(this.f$0);
            }
        }.invoke();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$43$lambda$42$lambda$41(final MainActivity mainActivity) throws JSONException {
        Updater.INSTANCE.start(mainActivity, new Function1() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return MainActivity.registered$lambda$43$lambda$42$lambda$41$lambda$40(this.f$0, (String) obj);
            }
        });
        mainActivity.render();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$43$lambda$42$lambda$41$lambda$40(MainActivity mainActivity, String m) throws JSONException {
        Intrinsics.checkNotNullParameter(m, "m");
        Toast.makeText(mainActivity, m, 1).show();
        mainActivity.render();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$45(MainActivity mainActivity, View view) throws JSONException {
        MainActivity mainActivity2 = mainActivity;
        Store.INSTANCE.setSetupUntil(mainActivity2, 0L);
        Store.INSTANCE.setLocalPause(mainActivity2, 0L);
        if (Store.INSTANCE.serverPauseUntil(mainActivity2) > System.currentTimeMillis()) {
            Toast.makeText(mainActivity2, "Still paused from the Tablets page until " + mainActivity.hm(Store.INSTANCE.serverPauseUntil(mainActivity2)) + ".", 1).show();
        }
        Store.INSTANCE.addEvent(mainActivity2, "resumed", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "on the tablet");
        Reporter.INSTANCE.soon(mainActivity2, 500L);
        mainActivity.render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$46(MainActivity mainActivity) {
        mainActivity.go(new Intent("android.settings.USAGE_ACCESS_SETTINGS"));
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$47(MainActivity mainActivity) {
        mainActivity.go(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$48(MainActivity mainActivity, ComponentName componentName) {
        Intent intentPutExtra = new Intent("android.app.action.ADD_DEVICE_ADMIN").putExtra("android.app.extra.DEVICE_ADMIN", componentName).putExtra("android.app.extra.ADD_EXPLANATION", "Stops students from uninstalling FLARE.");
        Intrinsics.checkNotNullExpressionValue(intentPutExtra, "putExtra(...)");
        mainActivity.go(intentPutExtra);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$49(MainActivity mainActivity) {
        mainActivity.go(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + mainActivity.getPackageName())));
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$50(MainActivity mainActivity) {
        if (Build.VERSION.SDK_INT >= 33) {
            mainActivity.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        } else {
            Intent intentPutExtra = new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", mainActivity.getPackageName());
            Intrinsics.checkNotNullExpressionValue(intentPutExtra, "putExtra(...)");
            mainActivity.go(intentPutExtra);
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$51(MainActivity mainActivity) {
        mainActivity.go(new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + mainActivity.getPackageName())));
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$56$lambda$55(MainActivity mainActivity, View view) {
        mainActivity.go(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + mainActivity.getPackageName())));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$58(final MainActivity mainActivity, View view) {
        pinThen$default(mainActivity, false, new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda25
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$58$lambda$57(this.f$0);
            }
        }, 1, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$58$lambda$57(MainActivity mainActivity) {
        mainActivity.pauseDialog();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$60(final MainActivity mainActivity, View view) {
        mainActivity.pinThen(true, new Function0() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda11
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.registered$lambda$60$lambda$59(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit registered$lambda$60$lambda$59(MainActivity mainActivity) throws JSONException {
        mainActivity.reRegister = true;
        mainActivity.render();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$63(Button button, final MainActivity mainActivity, View view) {
        button.setEnabled(false);
        new Thread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda22
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.registered$lambda$63$lambda$62(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$63$lambda$62(final MainActivity mainActivity) {
        final boolean zSendNow = Reporter.INSTANCE.sendNow(mainActivity);
        mainActivity.runOnUiThread(new Runnable() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda32
            @Override // java.lang.Runnable
            public final void run() throws JSONException {
                MainActivity.registered$lambda$63$lambda$62$lambda$61(this.f$0, zSendNow);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void registered$lambda$63$lambda$62$lambda$61(MainActivity mainActivity, boolean z) throws JSONException {
        String str;
        MainActivity mainActivity2 = mainActivity;
        if (z) {
            str = "Report sent.";
        } else {
            String lastError = Reporter.INSTANCE.getLastError();
            if (lastError == null) {
                lastError = "no internet";
            }
            str = "Not sent: " + lastError;
        }
        Toast.makeText(mainActivity2, str, 1).show();
        mainActivity.render();
    }

    static /* synthetic */ void pinThen$default(MainActivity mainActivity, boolean z, Function0 function0, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        mainActivity.pinThen(z, function0);
    }

    private final void pinThen(boolean allowInSetup, final Function0<Unit> then) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (allowInSetup && Store.INSTANCE.setupUntil(this) > jCurrentTimeMillis) {
            then.invoke();
            return;
        }
        MainActivity mainActivity = this;
        if (!Store.INSTANCE.pinSet(mainActivity)) {
            new AlertDialog.Builder(mainActivity).setTitle("No FLARE PIN yet").setMessage("The Centre head sets the staff PIN on Ignite → Centre → 📱 Tablets. Then tap “Send report now” here so the tablet gets it.").setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
            return;
        }
        if (Store.INSTANCE.pinLockedUntil(mainActivity) > jCurrentTimeMillis) {
            Toast.makeText(mainActivity, "Too many wrong PINs. Try again at " + hm(Store.INSTANCE.pinLockedUntil(mainActivity)) + ".", 1).show();
            return;
        }
        final EditText editTextInput = input("FLARE PIN", true);
        editTextInput.setInputType(18);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setPadding(dp(20), dp(8), dp(20), 0);
        linearLayout.addView(editTextInput, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(mainActivity).setTitle("Staff PIN").setView(linearLayout).setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.pinThen$lambda$67(this.f$0, editTextInput, then, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pinThen$lambda$67(MainActivity mainActivity, EditText editText, Function0 function0, DialogInterface dialogInterface, int i) {
        MainActivity mainActivity2 = mainActivity;
        if (Store.INSTANCE.pinOk(mainActivity2, editText.getText().toString())) {
            Store.INSTANCE.setPinFails(mainActivity2, 0);
            function0.invoke();
            return;
        }
        int iPinFails = Store.INSTANCE.pinFails(mainActivity2) + 1;
        Store.INSTANCE.setPinFails(mainActivity2, iPinFails);
        if (iPinFails >= 5) {
            Store.INSTANCE.setPinFails(mainActivity2, 0);
            Store.INSTANCE.setPinLockedUntil(mainActivity2, System.currentTimeMillis() + 300000);
            Store.INSTANCE.addEvent(mainActivity2, "unlock_fail", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "5 wrong staff PINs on the tablet");
            Reporter.soon$default(Reporter.INSTANCE, mainActivity2, 0L, 2, null);
        }
        Toast.makeText(mainActivity2, "Wrong PIN.", 0).show();
    }

    private final void pauseDialog() {
        final String[] strArr = {"15 minutes", "30 minutes", "1 hour", "2 hours"};
        final int[] iArr = {15, 30, 60, 120};
        new AlertDialog.Builder(this).setTitle("Pause guarding for").setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.mge.guard.MainActivity$$ExternalSyntheticLambda34
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) throws JSONException {
                MainActivity.pauseDialog$lambda$68(this.f$0, iArr, strArr, dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pauseDialog$lambda$68(MainActivity mainActivity, int[] iArr, String[] strArr, DialogInterface dialogInterface, int i) throws JSONException {
        MainActivity mainActivity2 = mainActivity;
        Store.INSTANCE.setLocalPause(mainActivity2, System.currentTimeMillis() + (((long) iArr[i]) * OffLock.BREAK_BLIND_MS));
        Store.INSTANCE.addEvent(mainActivity2, "paused", (12 & 4) != 0 ? null : null, (12 & 8) != 0 ? null : null, (12 & 16) != 0 ? null : "staff PIN on the tablet, " + strArr[i]);
        Reporter.INSTANCE.soon(mainActivity2, 500L);
        mainActivity.render();
    }

    private final void go(Intent i) {
        try {
            startActivity(i);
        } catch (Exception unused) {
            Toast.makeText(this, "This tablet has no such settings page.", 1).show();
        }
    }

    private final String hm(long t) {
        return new SimpleDateFormat("h:mm a", Locale.US).format(new Date(t));
    }

    private final int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private final LinearLayout.LayoutParams lp(int top, int bottom) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(top);
        layoutParams.bottomMargin = dp(bottom);
        return layoutParams;
    }

    static /* synthetic */ LinearLayout.LayoutParams lp$default(MainActivity mainActivity, int i, int i2, int i3, Object obj) {
        if ((i3 & 1) != 0) {
            i = 0;
        }
        if ((i3 & 2) != 0) {
            i2 = 0;
        }
        return mainActivity.lp(i, i2);
    }

    private final GradientDrawable round(int color) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(color);
        gradientDrawable.setCornerRadius(dp(14));
        return gradientDrawable;
    }

    private final LinearLayout card(int color) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.setBackground(round(color));
        return linearLayout;
    }

    static /* synthetic */ LinearLayout card$default(MainActivity mainActivity, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = -1;
        }
        return mainActivity.card(i);
    }

    private final TextView text(String s, float size, int color, boolean bold) {
        TextView textView = new TextView(this);
        textView.setText(s);
        textView.setTextSize(size);
        textView.setTextColor(color);
        if (bold) {
            textView.setTypeface(textView.getTypeface(), 1);
        }
        return textView;
    }

    static /* synthetic */ TextView text$default(MainActivity mainActivity, String str, float f, int i, boolean z, int i2, Object obj) {
        if ((i2 & 8) != 0) {
            z = false;
        }
        return mainActivity.text(str, f, i, z);
    }

    private final EditText input(String hint, boolean password) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setTextSize(16.0f);
        editText.setSingleLine(true);
        editText.setInputType(password ? 129 : 1);
        return editText;
    }

    static /* synthetic */ EditText input$default(MainActivity mainActivity, String str, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = false;
        }
        return mainActivity.input(str, z);
    }

    private final Button button(String s, boolean primary) {
        Button button = new Button(this);
        button.setText(s);
        button.setAllCaps(false);
        button.setTextSize(15.0f);
        if (primary) {
            button.setTextColor(-1);
            button.setBackground(round(this.navy));
            button.setPadding(dp(16), dp(10), dp(16), dp(10));
        }
        return button;
    }

    static /* synthetic */ Button button$default(MainActivity mainActivity, String str, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = false;
        }
        return mainActivity.button(str, z);
    }

    private final void gone(View view) {
        view.setVisibility(8);
    }
}
