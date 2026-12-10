package com.mge.guard;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.SparseArray;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.net.IDN;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlinx.coroutines.DebugKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: Web.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Web {
    public static final String EDGE = "com.microsoft.emmx";
    private static final int MAX_NODES = 250;
    private static final int MAX_Q = 400;
    private static final long SEND_MS = 60000;
    public static final long TICK_MS = 3000;
    private static long blkAt;
    private static int blkN;
    private static JSONObject cur;
    private static long curStart;
    private static volatile String lastError;
    private static long lastSave;
    private static long lastSend;
    private static volatile String lastUrl;
    private static long lastVid;
    private static volatile Function4<? super String, ? super Url, ? super String, ? super Boolean, Unit> onBlock;
    private static List<JSONObject> q;
    private static volatile boolean running;
    private static volatile AccessibilityService svc;
    public static final Web INSTANCE = new Web();
    private static final Regex HOST_RX = new Regex("^[^./:@\\s]+(\\.[^./:@\\s]+)+$");
    private static final Regex TLD_RX = new Regex("\\.([a-z]{2,63}|xn--[a-z0-9-]+)$");
    private static final Regex IP_RX = new Regex("^\\d{1,3}(\\.\\d{1,3}){3}$");
    private static final Regex INTERNAL_RX = new Regex("^(edge|chrome)://([a-z0-9_-]{1,40})", RegexOption.IGNORE_CASE);
    private static final Regex WEB_RX = new Regex("^https?://", RegexOption.IGNORE_CASE);
    private static final Regex NOT_WEB = new Regex("^(about|data|javascript|file|content|intent|blob|mailto|tel|sms|view-source|chrome-extension|edge-extension|ftp|ws|wss):", RegexOption.IGNORE_CASE);

    /* JADX INFO: renamed from: h$delegate, reason: from kotlin metadata */
    private static final Lazy h = LazyKt.lazy(new Function0() { // from class: com.mge.guard.Web$$ExternalSyntheticLambda3
        @Override // kotlin.jvm.functions.Function0
        public final Object invoke() {
            return Web.h_delegate$lambda$21();
        }
    });
    private static String curPkg = "";
    private static String blkHost = "";
    private static final HashMap<String, Long> reported = new HashMap<>();
    private static final HashSet<String> xblock = new HashSet<>();
    private static final Runnable tick = new Runnable() { // from class: com.mge.guard.Web$$ExternalSyntheticLambda4
        @Override // java.lang.Runnable
        public final void run() {
            Web.tick$lambda$23();
        }
    };
    private static final List<String> BAR_IDS = CollectionsKt.listOf((Object[]) new String[]{"url_bar", "location_bar_edit_text", "url_field", "omnibox_text", "address_bar_text", "search_box_text"});
    private static final List<String> BAR_WORDS = CollectionsKt.listOf((Object[]) new String[]{"url", "location", "omnibox", "address"});

    private Web() {
    }

    /* JADX INFO: compiled from: Web.kt */
    public enum Mode {
        OFF(DebugKt.DEBUG_PROPERTY_VALUE_OFF),
        BLOCK("block"),
        ALLOW("allow");

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
        private final String tag;

        public static EnumEntries<Mode> getEntries() {
            return $ENTRIES;
        }

        Mode(String str) {
            this.tag = str;
        }

        public final String getTag() {
            return this.tag;
        }
    }

    /* JADX INFO: compiled from: Web.kt */
    public static final /* data */ class Url {
        private final String host;
        private final String path;

        public static /* synthetic */ Url copy$default(Url url, String str, String str2, int i, Object obj) {
            if ((i & 1) != 0) {
                str = url.host;
            }
            if ((i & 2) != 0) {
                str2 = url.path;
            }
            return url.copy(str, str2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getHost() {
            return this.host;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getPath() {
            return this.path;
        }

        public final Url copy(String host, String path) {
            Intrinsics.checkNotNullParameter(host, "host");
            Intrinsics.checkNotNullParameter(path, "path");
            return new Url(host, path);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Url)) {
                return false;
            }
            Url url = (Url) other;
            return Intrinsics.areEqual(this.host, url.host) && Intrinsics.areEqual(this.path, url.path);
        }

        public int hashCode() {
            return (this.host.hashCode() * 31) + this.path.hashCode();
        }

        public Url(String host, String path) {
            Intrinsics.checkNotNullParameter(host, "host");
            Intrinsics.checkNotNullParameter(path, "path");
            this.host = host;
            this.path = path;
        }

        public final String getHost() {
            return this.host;
        }

        public final String getPath() {
            return this.path;
        }

        public String toString() {
            return this.host + this.path;
        }
    }

    public final Url parse(CharSequence text) {
        String string;
        String string2;
        String strSubstring;
        String strSubstring2;
        if (text == null || (string = text.toString()) == null || (string2 = StringsKt.trim((CharSequence) string).toString()) == null) {
            return null;
        }
        String str = string2;
        if (str.length() == 0 || string2.length() > 4000) {
            return null;
        }
        for (int i = 0; i < str.length(); i++) {
            if (CharsKt.isWhitespace(str.charAt(i))) {
                return null;
            }
        }
        MatchResult matchResultFind$default = Regex.find$default(INTERNAL_RX, str, 0, 2, null);
        if (matchResultFind$default != null) {
            String lowerCase = matchResultFind$default.getGroupValues().get(2).toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            return new Url("edge://" + lowerCase, "");
        }
        if (WEB_RX.containsMatchIn(str)) {
            string2 = string2.substring(StringsKt.indexOf$default((CharSequence) str, "://", 0, false, 6, (Object) null) + 3);
            Intrinsics.checkNotNullExpressionValue(string2, "substring(...)");
        } else if (NOT_WEB.containsMatchIn(str) || StringsKt.contains$default((CharSequence) str, (CharSequence) "://", false, 2, (Object) null)) {
            return null;
        }
        String str2 = string2;
        int length = str2.length();
        int i2 = 0;
        while (true) {
            if (i2 >= length) {
                i2 = -1;
                break;
            }
            char cCharAt = str2.charAt(i2);
            if (cCharAt == '/' || cCharAt == '?' || cCharAt == '#') {
                break;
            }
            i2++;
        }
        if (i2 < 0) {
            strSubstring = string2;
        } else {
            strSubstring = string2.substring(0, i2);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        }
        if (i2 < 0) {
            strSubstring2 = "";
        } else {
            strSubstring2 = string2.substring(i2);
            Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
        }
        String strHost = host(new Regex(":\\d{1,5}$").replace(StringsKt.substringAfterLast$default(strSubstring, '@', (String) null, 2, (Object) null), ""));
        if (strHost == null) {
            return null;
        }
        return new Url(strHost, shortPath(strSubstring2));
    }

    public final String host(String raw) {
        String string;
        if (raw != null && (string = StringsKt.trim((CharSequence) raw).toString()) != null) {
            String lowerCase = string.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (lowerCase != null) {
                if (StringsKt.startsWith$default(lowerCase, "edge://", false, 2, (Object) null)) {
                    if (new Regex("^edge://[a-z0-9_-]{1,40}$").matches(lowerCase)) {
                        return lowerCase;
                    }
                    return null;
                }
                String strTrimEnd = StringsKt.trimEnd(lowerCase, '.');
                String str = strTrimEnd;
                for (int i = 0; i < str.length(); i++) {
                    if (str.charAt(i) > 127) {
                        try {
                            String ascii = IDN.toASCII(strTrimEnd);
                            Intrinsics.checkNotNullExpressionValue(ascii, "toASCII(...)");
                            strTrimEnd = ascii.toLowerCase(Locale.ROOT);
                            Intrinsics.checkNotNullExpressionValue(strTrimEnd, "toLowerCase(...)");
                            break;
                        } catch (Exception unused) {
                            return null;
                        }
                    }
                }
                if (StringsKt.startsWith$default(strTrimEnd, "www.", false, 2, (Object) null)) {
                    strTrimEnd = strTrimEnd.substring(4);
                    Intrinsics.checkNotNullExpressionValue(strTrimEnd, "substring(...)");
                }
                if (strTrimEnd.length() <= 120) {
                    String str2 = strTrimEnd;
                    if (HOST_RX.matches(str2)) {
                        if (TLD_RX.containsMatchIn(str2) || IP_RX.matches(str2)) {
                            return strTrimEnd;
                        }
                        return null;
                    }
                }
            }
        }
        return null;
    }

    public final String shortPath(String rest) {
        if (rest == null) {
            rest = "";
        }
        List listSplit$default = StringsKt.split$default((CharSequence) StringsKt.substringBefore$default(StringsKt.substringBefore$default(rest, '?', (String) null, 2, (Object) null), '#', (String) null, 2, (Object) null), new char[]{'/'}, false, 0, 6, (Object) null);
        ArrayList arrayList = new ArrayList();
        for (Object obj : listSplit$default) {
            if (((String) obj).length() > 0) {
                arrayList.add(obj);
            }
        }
        List listTake = CollectionsKt.take(arrayList, 2);
        ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(listTake, 10));
        Iterator it = listTake.iterator();
        while (it.hasNext()) {
            String lowerCase = StringsKt.take((String) it.next(), 40).toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            arrayList2.add(lowerCase);
        }
        ArrayList arrayList3 = arrayList2;
        return arrayList3.isEmpty() ? "" : StringsKt.take("/" + CollectionsKt.joinToString$default(arrayList3, "/", null, null, 0, null, null, 62, null), 60);
    }

    private final Regex glob(String p) {
        return new Regex(CollectionsKt.joinToString$default(StringsKt.split$default((CharSequence) p, new char[]{'*'}, false, 0, 6, (Object) null), ".*", null, null, 0, null, new Function1() { // from class: com.mge.guard.Web$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return Web.glob$lambda$6((String) obj);
            }
        }, 30, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence glob$lambda$6(String it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return Regex.INSTANCE.escape(it);
    }

    public final boolean matches(String rule, Url u) {
        String strSubstring;
        String strSubstring2;
        boolean zMatches;
        Intrinsics.checkNotNullParameter(rule, "rule");
        Intrinsics.checkNotNullParameter(u, "u");
        String lowerCase = StringsKt.trim((CharSequence) rule).toString().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String str = lowerCase;
        if (str.length() == 0) {
            return false;
        }
        if (StringsKt.startsWith$default(lowerCase, "edge://", false, 2, (Object) null)) {
            return Intrinsics.areEqual(u.getHost(), lowerCase) || StringsKt.startsWith$default(u.getHost(), new StringBuilder().append(lowerCase).append("/").toString(), false, 2, (Object) null);
        }
        if (StringsKt.startsWith$default(u.getHost(), "edge://", false, 2, (Object) null)) {
            return false;
        }
        int iIndexOf$default = StringsKt.indexOf$default((CharSequence) str, '/', 0, false, 6, (Object) null);
        if (iIndexOf$default >= 0) {
            strSubstring = lowerCase.substring(0, iIndexOf$default);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        } else {
            strSubstring = lowerCase;
        }
        if (iIndexOf$default >= 0) {
            strSubstring2 = lowerCase.substring(iIndexOf$default + 1);
            Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
        } else {
            strSubstring2 = null;
        }
        if (StringsKt.contains$default((CharSequence) strSubstring, '*', false, 2, (Object) null)) {
            zMatches = glob(strSubstring).matches(u.getHost());
        } else {
            zMatches = Intrinsics.areEqual(u.getHost(), strSubstring) || StringsKt.endsWith$default(u.getHost(), new StringBuilder(".").append(strSubstring).toString(), false, 2, (Object) null);
        }
        if (!zMatches) {
            return false;
        }
        if (strSubstring2 == null) {
            return true;
        }
        return new Regex("^/" + glob(strSubstring2).getPattern()).containsMatchIn(u.getPath());
    }

    public final String verdict(Mode mode, Url u, Collection<String> block, Collection<String> allow) {
        Intrinsics.checkNotNullParameter(mode, "mode");
        Intrinsics.checkNotNullParameter(u, "u");
        Intrinsics.checkNotNullParameter(block, "block");
        Intrinsics.checkNotNullParameter(allow, "allow");
        if (mode == Mode.OFF) {
            return null;
        }
        Collection<String> collection = block;
        if (!collection.isEmpty()) {
            Iterator<T> it = collection.iterator();
            while (it.hasNext()) {
                if (INSTANCE.matches((String) it.next(), u)) {
                    return "block";
                }
            }
        }
        if (mode == Mode.ALLOW && !StringsKt.startsWith$default(u.getHost(), "edge://", false, 2, (Object) null)) {
            Collection<String> collection2 = allow;
            if (!collection2.isEmpty()) {
                Iterator<T> it2 = collection2.iterator();
                while (it2.hasNext()) {
                    if (INSTANCE.matches((String) it2.next(), u)) {
                    }
                }
            }
            return "allow";
        }
        return null;
    }

    public final Mode modeOf(JSONObject conf) {
        Intrinsics.checkNotNullParameter(conf, "conf");
        JSONObject jSONObjectOptJSONObject = conf.optJSONObject("web");
        String strOptString = jSONObjectOptJSONObject != null ? jSONObjectOptJSONObject.optString("mode", DebugKt.DEBUG_PROPERTY_VALUE_OFF) : null;
        if (Intrinsics.areEqual(strOptString, "block")) {
            return Mode.BLOCK;
        }
        return Intrinsics.areEqual(strOptString, "allow") ? Mode.ALLOW : Mode.OFF;
    }

    public final Set<String> pkgsOf(JSONObject conf) {
        JSONArray jSONArrayOptJSONArray;
        Intrinsics.checkNotNullParameter(conf, "conf");
        JSONObject jSONObjectOptJSONObject = conf.optJSONObject("web");
        if (jSONObjectOptJSONObject == null || (jSONArrayOptJSONArray = jSONObjectOptJSONObject.optJSONArray("pkgs")) == null) {
            return SetsKt.setOf(EDGE);
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            String strOptString = jSONArrayOptJSONArray.optString(((IntIterator) it).nextInt());
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            arrayList.add(StringsKt.trim((CharSequence) strOptString).toString());
        }
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            if (!StringsKt.isBlank((String) obj)) {
                arrayList2.add(obj);
            }
        }
        Set<String> set = CollectionsKt.toSet(arrayList2);
        if (set.isEmpty()) {
            set = SetsKt.setOf(EDGE);
        }
        return set;
    }

    public final List<String> rules(JSONObject conf, String key) {
        JSONArray jSONArrayOptJSONArray;
        Intrinsics.checkNotNullParameter(conf, "conf");
        Intrinsics.checkNotNullParameter(key, "key");
        JSONObject jSONObjectOptJSONObject = conf.optJSONObject("web");
        if (jSONObjectOptJSONObject == null || (jSONArrayOptJSONArray = jSONObjectOptJSONObject.optJSONArray(key)) == null) {
            return CollectionsKt.emptyList();
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            String strOptString = jSONArrayOptJSONArray.optString(((IntIterator) it).nextInt());
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String lowerCase = StringsKt.trim((CharSequence) strOptString).toString().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            arrayList.add(lowerCase);
        }
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : arrayList) {
            if (!StringsKt.isBlank((String) obj)) {
                arrayList2.add(obj);
            }
        }
        return arrayList2;
    }

    public final JSONObject mergeLists(JSONObject old, JSONObject jSONObject) {
        Intrinsics.checkNotNullParameter(jSONObject, "new");
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("web");
        if (jSONObjectOptJSONObject == null || !jSONObjectOptJSONObject.optBoolean("same")) {
            return jSONObject;
        }
        JSONObject jSONObjectOptJSONObject2 = old != null ? old.optJSONObject("web") : null;
        if (jSONObjectOptJSONObject2 != null && Intrinsics.areEqual(jSONObjectOptJSONObject2.optString("v"), jSONObjectOptJSONObject.optString("v"))) {
            JSONArray jSONArrayOptJSONArray = jSONObjectOptJSONObject2.optJSONArray("block");
            if (jSONArrayOptJSONArray != null) {
                jSONObjectOptJSONObject.put("block", jSONArrayOptJSONArray);
            }
            JSONArray jSONArrayOptJSONArray2 = jSONObjectOptJSONObject2.optJSONArray("allow");
            if (jSONArrayOptJSONArray2 != null) {
                jSONObjectOptJSONObject.put("allow", jSONArrayOptJSONArray2);
            }
            jSONObjectOptJSONObject.remove("same");
        } else {
            jSONObjectOptJSONObject.remove("v");
        }
        return jSONObject;
    }

    public final String detail(Url u, String why) {
        Intrinsics.checkNotNullParameter(u, "u");
        Intrinsics.checkNotNullParameter(why, "why");
        return StringsKt.take(u.toString(), 90) + (Intrinsics.areEqual(why, "allow") ? " — not on the study list" : " — blocked site");
    }

    public final Mode mode(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return modeOf(Store.INSTANCE.conf(c));
    }

    public final Set<String> pkgs(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        return pkgsOf(Store.INSTANCE.conf(c));
    }

    public final Set<String> allowedPkgs(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONObject jSONObjectConf = Store.INSTANCE.conf(c);
        Web web = INSTANCE;
        return web.modeOf(jSONObjectConf) == Mode.OFF ? SetsKt.emptySet() : web.pkgsOf(jSONObjectConf);
    }

    public final boolean watches(Context c, String pkg) {
        Intrinsics.checkNotNullParameter(c, "c");
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        JSONObject jSONObjectConf = Store.INSTANCE.conf(c);
        Web web = INSTANCE;
        return web.modeOf(jSONObjectConf) != Mode.OFF && web.pkgsOf(jSONObjectConf).contains(pkg);
    }

    public final String listVersion(Context c) {
        Intrinsics.checkNotNullParameter(c, "c");
        JSONObject jSONObjectOptJSONObject = Store.INSTANCE.conf(c).optJSONObject("web");
        if (jSONObjectOptJSONObject == null) {
            return null;
        }
        String strOptString = jSONObjectOptJSONObject.optString("v", "");
        Intrinsics.checkNotNull(strOptString);
        if (StringsKt.isBlank(strOptString) || !jSONObjectOptJSONObject.has("block")) {
            return null;
        }
        return strOptString;
    }

    private final Handler getH() {
        return (Handler) h.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Handler h_delegate$lambda$21() {
        HandlerThread handlerThread = new HandlerThread("flare-web");
        handlerThread.start();
        return new Handler(handlerThread.getLooper());
    }

    public final Function4<String, Url, String, Boolean, Unit> getOnBlock() {
        return onBlock;
    }

    public final void setOnBlock(Function4<? super String, ? super Url, ? super String, ? super Boolean, Unit> function4) {
        onBlock = function4;
    }

    public final String getLastUrl() {
        return lastUrl;
    }

    public final String getLastError() {
        return lastError;
    }

    public final void start(AccessibilityService s) {
        Intrinsics.checkNotNullParameter(s, "s");
        svc = s;
        if (running) {
            return;
        }
        running = true;
        Handler h2 = getH();
        Runnable runnable = tick;
        h2.removeCallbacks(runnable);
        getH().postDelayed(runnable, 700L);
    }

    public static /* synthetic */ void flushSoon$default(Web web, Context context, long j, int i, Object obj) {
        if ((i & 2) != 0) {
            j = 2000;
        }
        web.flushSoon(context, j);
    }

    public final void flushSoon(Context c, long delayMs) {
        Intrinsics.checkNotNullParameter(c, "c");
        final Context applicationContext = c.getApplicationContext();
        getH().postDelayed(new Runnable() { // from class: com.mge.guard.Web$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                Web.flushSoon$lambda$22(applicationContext);
            }
        }, delayMs);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void flushSoon$lambda$22(Context context) {
        try {
            Web web = INSTANCE;
            Intrinsics.checkNotNull(context);
            web.send(context, true);
        } catch (Exception e) {
            lastError = e.getMessage();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void tick$lambda$23() {
        try {
            INSTANCE.step();
        } catch (Exception e) {
            lastError = e.getMessage();
            running = false;
        }
    }

    private final void step() throws JSONException {
        String string;
        Url url;
        String strVerdict;
        AccessibilityService accessibilityService = svc;
        if (accessibilityService == null) {
            running = false;
            return;
        }
        Context applicationContext = accessibilityService.getApplicationContext();
        Store store = Store.INSTANCE;
        Intrinsics.checkNotNull(applicationContext);
        JSONObject jSONObjectConf = store.conf(applicationContext);
        Mode modeModeOf = modeOf(jSONObjectConf);
        Set<String> setPkgsOf = pkgsOf(jSONObjectConf);
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        AccessibilityNodeInfo accessibilityNodeInfoEdgeRoot = (modeModeOf != Mode.OFF && Store.INSTANCE.registered(applicationContext) && screenOn(applicationContext)) ? edgeRoot(accessibilityService, setPkgsOf) : null;
        if (accessibilityNodeInfoEdgeRoot == null) {
            close(applicationContext);
            running = false;
            send(applicationContext, true);
            return;
        }
        CharSequence packageName = accessibilityNodeInfoEdgeRoot.getPackageName();
        if (packageName == null || (string = packageName.toString()) == null) {
            string = EDGE;
        }
        String str = string;
        Read read = read(accessibilityNodeInfoEdgeRoot, str);
        if (read instanceof Read.At) {
            see(applicationContext, str, ((Read.At) read).getU(), jElapsedRealtime);
        } else if (Intrinsics.areEqual(read, Read.Empty.INSTANCE)) {
            close(applicationContext);
        } else if (!Intrinsics.areEqual(read, Read.NotFound.INSTANCE)) {
            throw new NoWhenBranchMatchedException();
        }
        JSONObject jSONObject = cur;
        if (jSONObject != null) {
            jSONObject.put("s", (jElapsedRealtime - curStart) / ((long) 1000));
        }
        JSONObject jSONObject2 = cur;
        if (jSONObject2 != null) {
            String strOptString = jSONObject2.optString("h");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String strOptString2 = jSONObject2.optString("p");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            url = new Url(strOptString, strOptString2);
        } else {
            url = null;
        }
        if (url != null && (strVerdict = verdict(modeModeOf, url, CollectionsKt.plus((Collection) rules(jSONObjectConf, "block"), (Iterable) xblock), rules(jSONObjectConf, "allow"))) != null) {
            blocked(applicationContext, str, url, strVerdict, jElapsedRealtime);
        }
        if (jElapsedRealtime - lastSave > 30000) {
            save(applicationContext);
        }
        if (jElapsedRealtime - lastSend >= 60000) {
            send(applicationContext, false);
        }
        getH().postDelayed(tick, 3000L);
    }

    private final void blocked(Context c, String pkg, Url u, String why, long now) throws JSONException {
        JSONObject jSONObject = cur;
        if (jSONObject != null) {
            jSONObject.put("b", why);
        }
        if (Store.INSTANCE.isPaused(c)) {
            return;
        }
        if (Intrinsics.areEqual(Store.INSTANCE.mode(c), "report")) {
            String host = u.getHost();
            HashMap<String, Long> map = reported;
            Long l = map.get(host);
            if (now - (l != null ? l.longValue() : -600000L) < 600000) {
                return;
            }
            map.put(host, Long.valueOf(now));
            Store.INSTANCE.addEvent(c, "web_block", pkg, Rules.INSTANCE.label(c, pkg), detail(u, why) + " (not closed)");
            Reporter.soon$default(Reporter.INSTANCE, c, 0L, 2, null);
            return;
        }
        if (!Intrinsics.areEqual(u.getHost(), blkHost) || now - blkAt >= OffLock.OTHER_GRACE_MS) {
            int i = 0;
            boolean z = Intrinsics.areEqual(u.getHost(), blkHost) && now - blkAt < ShieldClock.VALVE_MS && blkN >= 1;
            if (Intrinsics.areEqual(u.getHost(), blkHost) && now - blkAt < ShieldClock.VALVE_MS) {
                i = blkN + 1;
            }
            blkN = i;
            blkHost = u.getHost();
            blkAt = now;
            Function4<? super String, ? super Url, ? super String, ? super Boolean, Unit> function4 = onBlock;
            if (function4 != null) {
                function4.invoke(pkg, u, why, Boolean.valueOf(z));
            }
        }
    }

    private final void see(Context c, String pkg, Url u, long now) throws JSONException {
        lastUrl = u.toString();
        JSONObject jSONObject = cur;
        if (jSONObject != null && Intrinsics.areEqual(jSONObject.optString("h"), u.getHost()) && Intrinsics.areEqual(curPkg, pkg)) {
            if (Intrinsics.areEqual(u.getPath(), jSONObject.optString("p"))) {
                return;
            }
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("pp");
            if (jSONArrayOptJSONArray == null) {
                jSONArrayOptJSONArray = new JSONArray();
                jSONObject.put("pp", jSONArrayOptJSONArray);
            }
            Iterable iterableUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
            if (!(iterableUntil instanceof Collection) || !((Collection) iterableUntil).isEmpty()) {
                Iterator it = iterableUntil.iterator();
                while (it.hasNext()) {
                    if (Intrinsics.areEqual(jSONArrayOptJSONArray.optString(((IntIterator) it).nextInt()), u.getPath())) {
                        return;
                    }
                }
            }
            if (jSONArrayOptJSONArray.length() < 5) {
                jSONArrayOptJSONArray.put(u.getPath());
                jSONObject.put("d", true);
                return;
            }
            return;
        }
        close(c);
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = lastVid;
        if (jCurrentTimeMillis <= j) {
            jCurrentTimeMillis = 1 + j;
        }
        lastVid = jCurrentTimeMillis;
        JSONObject jSONObjectPut = new JSONObject().put("i", jCurrentTimeMillis).put("h", u.getHost()).put("p", u.getPath()).put("at", System.currentTimeMillis()).put("s", 0).put("o", true).put("d", true);
        cur = jSONObjectPut;
        curPkg = pkg;
        curStart = now;
        List<JSONObject> listQueue = queue(c);
        Intrinsics.checkNotNull(jSONObjectPut);
        listQueue.add(jSONObjectPut);
        trim(c);
        save(c);
        lastSend = Math.min(lastSend, now - 55000);
    }

    private final void close(Context c) throws JSONException {
        JSONObject jSONObject = cur;
        if (jSONObject == null) {
            return;
        }
        jSONObject.put("s", (SystemClock.elapsedRealtime() - curStart) / ((long) 1000)).put("o", false).put("d", true);
        cur = null;
        save(c);
    }

    private final List<JSONObject> queue(Context c) {
        JSONArray jSONArray;
        List<JSONObject> list = q;
        if (list != null) {
            return list;
        }
        try {
            String str = Store.INSTANCE.str(c, "web_q");
            if (StringsKt.isBlank(str)) {
                str = "[]";
            }
            jSONArray = new JSONArray(str);
        } catch (Exception unused) {
            jSONArray = new JSONArray();
        }
        ArrayList arrayList = new ArrayList();
        int length = jSONArray.length();
        for (int i = 0; i < length; i++) {
            JSONObject jSONObjectOptJSONObject = jSONArray.optJSONObject(i);
            if (jSONObjectOptJSONObject != null) {
                arrayList.add(jSONObjectOptJSONObject.put("o", false));
            }
        }
        ArrayList arrayList2 = arrayList;
        q = arrayList2;
        return arrayList2;
    }

    private final void trim(Context c) {
        List<JSONObject> listQueue = queue(c);
        while (listQueue.size() > MAX_Q) {
            Iterator<JSONObject> it = listQueue.iterator();
            int i = 0;
            while (true) {
                if (!it.hasNext()) {
                    i = -1;
                    break;
                } else if (it.next() != cur) {
                    break;
                } else {
                    i++;
                }
            }
            if (i < 0) {
                return;
            } else {
                listQueue.remove(i);
            }
        }
    }

    private final void save(Context c) {
        lastSave = SystemClock.elapsedRealtime();
        JSONArray jSONArray = new JSONArray();
        Iterator<T> it = queue(c).iterator();
        while (it.hasNext()) {
            jSONArray.put((JSONObject) it.next());
        }
        Store store = Store.INSTANCE;
        String string = jSONArray.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        store.setStr(c, "web_q", string);
    }

    private final void send(Context c, boolean force) {
        String strSecret;
        String strOptString;
        String str = "";
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (force || jElapsedRealtime - lastSend >= 60000) {
            lastSend = jElapsedRealtime;
            String strDevice = Store.INSTANCE.device(c);
            if (strDevice == null || (strSecret = Store.INSTANCE.secret(c)) == null) {
                return;
            }
            List<JSONObject> listQueue = queue(c);
            ArrayList arrayList = new ArrayList();
            for (Object obj : listQueue) {
                JSONObject jSONObject = (JSONObject) obj;
                if (jSONObject.optBoolean("d") || jSONObject == cur) {
                    arrayList.add(obj);
                }
            }
            List listTake = CollectionsKt.take(arrayList, 50);
            if (listTake.isEmpty()) {
                return;
            }
            List list = listTake;
            ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            Iterator it = list.iterator();
            while (it.hasNext()) {
                arrayList2.add(((JSONObject) it.next()).toString());
            }
            ArrayList arrayList3 = arrayList2;
            JSONArray jSONArray = new JSONArray();
            Iterator it2 = list.iterator();
            while (it2.hasNext()) {
                JSONObject jSONObject2 = new JSONObject(((JSONObject) it2.next()).toString());
                jSONObject2.remove("d");
                jSONArray.put(jSONObject2);
            }
            try {
                Api api = Api.INSTANCE;
                JSONObject jSONObjectPut = new JSONObject().put("p_device", strDevice).put("p_secret", strSecret).put("p_v", jSONArray);
                Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
                JSONObject jSONObjectRpc = api.rpc("etp_guard_web", jSONObjectPut, 15000);
                if (!jSONObjectRpc.optBoolean("ok")) {
                    lastError = jSONObjectRpc.optString("error");
                    return;
                }
                int i = 0;
                for (Object obj2 : listTake) {
                    int i2 = i + 1;
                    if (i < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    JSONObject jSONObject3 = (JSONObject) obj2;
                    if (Intrinsics.areEqual(jSONObject3.toString(), arrayList3.get(i))) {
                        jSONObject3.put("d", false);
                    }
                    i = i2;
                }
                CollectionsKt.removeAll((List) listQueue, new Function1() { // from class: com.mge.guard.Web$$ExternalSyntheticLambda1
                    @Override // kotlin.jvm.functions.Function1
                    public final Object invoke(Object obj3) {
                        return Boolean.valueOf(Web.send$lambda$39((JSONObject) obj3));
                    }
                });
                JSONArray jSONArrayOptJSONArray = jSONObjectRpc.optJSONArray("block");
                if (jSONArrayOptJSONArray != null) {
                    int length = jSONArrayOptJSONArray.length();
                    for (int i3 = 0; i3 < length; i3++) {
                        String strOptString2 = jSONArrayOptJSONArray.optString(i3);
                        Intrinsics.checkNotNull(strOptString2);
                        if (StringsKt.isBlank(strOptString2)) {
                            strOptString2 = null;
                        }
                        if (strOptString2 != null) {
                            xblock.add(strOptString2);
                        }
                    }
                }
                String strOptString3 = jSONObjectRpc.optString("v", "");
                JSONObject jSONObjectOptJSONObject = Store.INSTANCE.conf(c).optJSONObject("web");
                if (jSONObjectOptJSONObject != null && (strOptString = jSONObjectOptJSONObject.optString("v", "")) != null) {
                    str = strOptString;
                }
                Intrinsics.checkNotNull(strOptString3);
                if (!StringsKt.isBlank(strOptString3) && !Intrinsics.areEqual(strOptString3, str)) {
                    xblock.clear();
                    Reporter.INSTANCE.soon(c, 1000L);
                }
                lastError = null;
                save(c);
            } catch (Exception e) {
                String message = e.getMessage();
                if (message == null) {
                    message = e.getClass().getSimpleName();
                }
                lastError = message;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean send$lambda$39(JSONObject it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return (it == cur || it.optBoolean("d") || it.optBoolean("o")) ? false : true;
    }

    /* JADX INFO: compiled from: Web.kt */
    public static abstract class Read {
        public /* synthetic */ Read(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        /* JADX INFO: compiled from: Web.kt */
        public static final /* data */ class At extends Read {
            private final Url u;

            public static /* synthetic */ At copy$default(At at, Url url, int i, Object obj) {
                if ((i & 1) != 0) {
                    url = at.u;
                }
                return at.copy(url);
            }

            /* JADX INFO: renamed from: component1, reason: from getter */
            public final Url getU() {
                return this.u;
            }

            public final At copy(Url u) {
                Intrinsics.checkNotNullParameter(u, "u");
                return new At(u);
            }

            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                return (other instanceof At) && Intrinsics.areEqual(this.u, ((At) other).u);
            }

            public int hashCode() {
                return this.u.hashCode();
            }

            public String toString() {
                return "At(u=" + this.u + ")";
            }

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            public At(Url u) {
                super(null);
                Intrinsics.checkNotNullParameter(u, "u");
                this.u = u;
            }

            public final Url getU() {
                return this.u;
            }
        }

        /* JADX INFO: compiled from: Web.kt */
        public static final class Empty extends Read {
            public static final Empty INSTANCE = new Empty();

            private Empty() {
                super(null);
            }
        }

        /* JADX INFO: compiled from: Web.kt */
        public static final class NotFound extends Read {
            public static final NotFound INSTANCE = new NotFound();

            private NotFound() {
                super(null);
            }
        }

        private Read() {
        }
    }

    private final AccessibilityNodeInfo edgeRoot(AccessibilityService s, Set<String> pkgs) {
        ArrayList windows;
        AccessibilityNodeInfo root;
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                SparseArray<List<AccessibilityWindowInfo>> windowsOnAllDisplays = s.getWindowsOnAllDisplays();
                Intrinsics.checkNotNullExpressionValue(windowsOnAllDisplays, "getWindowsOnAllDisplays(...)");
                IntRange intRangeUntil = RangesKt.until(0, windowsOnAllDisplays.size());
                ArrayList arrayList = new ArrayList();
                Iterator<Integer> it = intRangeUntil.iterator();
                while (it.hasNext()) {
                    List<AccessibilityWindowInfo> listValueAt = windowsOnAllDisplays.valueAt(((IntIterator) it).nextInt());
                    Intrinsics.checkNotNullExpressionValue(listValueAt, "valueAt(...)");
                    CollectionsKt.addAll(arrayList, listValueAt);
                }
                windows = arrayList;
            } else {
                windows = s.getWindows();
            }
            AccessibilityNodeInfo accessibilityNodeInfo = null;
            for (AccessibilityWindowInfo accessibilityWindowInfo : windows) {
                if (accessibilityWindowInfo.getType() == 1) {
                    try {
                        root = accessibilityWindowInfo.getRoot();
                    } catch (Exception unused) {
                        root = null;
                    }
                    if (root == null) {
                        continue;
                    } else {
                        Set<String> set = pkgs;
                        CharSequence packageName = root.getPackageName();
                        if (!CollectionsKt.contains(set, packageName != null ? packageName.toString() : null)) {
                            continue;
                        } else {
                            if (accessibilityWindowInfo.isActive() || accessibilityWindowInfo.isFocused()) {
                                return root;
                            }
                            if (accessibilityNodeInfo == null) {
                                accessibilityNodeInfo = root;
                            }
                        }
                    }
                }
            }
            if (accessibilityNodeInfo != null) {
                return accessibilityNodeInfo;
            }
        } catch (Exception unused2) {
        }
        try {
            AccessibilityNodeInfo rootInActiveWindow = s.getRootInActiveWindow();
            if (rootInActiveWindow == null) {
                return null;
            }
            Set<String> set2 = pkgs;
            CharSequence packageName2 = rootInActiveWindow.getPackageName();
            if (CollectionsKt.contains(set2, packageName2 != null ? packageName2.toString() : null)) {
                return rootInActiveWindow;
            }
            return null;
        } catch (Exception unused3) {
            return null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:27:0x0077  */
    /* JADX WARN: Code duplicated, block: B:98:0x007f A[SYNTHETIC] */
    private final Read read(AccessibilityNodeInfo root, String pkg) {
        String string;
        List<AccessibilityNodeInfo> listFindAccessibilityNodeInfosByViewId;
        Url url;
        boolean z = false;
        for (String str : BAR_IDS) {
            Intrinsics.checkNotNullExpressionValue(str, "next(...)");
            try {
                listFindAccessibilityNodeInfosByViewId = root.findAccessibilityNodeInfosByViewId(pkg + ":id/" + str);
            } catch (Exception unused) {
                listFindAccessibilityNodeInfosByViewId = null;
            }
            if (listFindAccessibilityNodeInfosByViewId != null) {
                for (AccessibilityNodeInfo accessibilityNodeInfo : listFindAccessibilityNodeInfosByViewId) {
                    if (accessibilityNodeInfo.isVisibleToUser()) {
                        if (accessibilityNodeInfo.isFocused()) {
                            return Read.NotFound.INSTANCE;
                        }
                        CharSequence text = accessibilityNodeInfo.getText();
                        String string2 = text != null ? text.toString() : null;
                        if (string2 != null) {
                            Intrinsics.checkNotNull(accessibilityNodeInfo);
                            if (!Intrinsics.areEqual(string2, hint(accessibilityNodeInfo))) {
                                url = parse(string2);
                                if (url != null) {
                                    return new Read.At(url);
                                }
                            }
                        } else {
                            url = parse(string2);
                            if (url != null) {
                                return new Read.At(url);
                            }
                        }
                        z = true;
                    }
                }
            }
        }
        ArrayDeque arrayDeque = new ArrayDeque();
        arrayDeque.addLast(root);
        int i = 0;
        Url url2 = null;
        while (!arrayDeque.isEmpty() && i < MAX_NODES) {
            AccessibilityNodeInfo accessibilityNodeInfo2 = (AccessibilityNodeInfo) arrayDeque.removeLast();
            i++;
            CharSequence className = accessibilityNodeInfo2.getClassName();
            String str2 = "";
            if (className == null || (string = className.toString()) == null) {
                string = "";
            }
            if (!StringsKt.contains$default((CharSequence) string, (CharSequence) "WebView", false, 2, (Object) null)) {
                String viewIdResourceName = accessibilityNodeInfo2.getViewIdResourceName();
                if (viewIdResourceName != null) {
                    String lowerCase = viewIdResourceName.toLowerCase(Locale.ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                    if (lowerCase != null) {
                        str2 = lowerCase;
                    }
                }
                List<String> list = BAR_WORDS;
                if (!(list instanceof Collection) || !list.isEmpty()) {
                    Iterator<T> it = list.iterator();
                    while (true) {
                        if (it.hasNext()) {
                            if (StringsKt.contains$default((CharSequence) str2, (CharSequence) it.next(), false, 2, (Object) null)) {
                                if (accessibilityNodeInfo2.isFocused()) {
                                    return Read.NotFound.INSTANCE;
                                }
                                Url url3 = parse(accessibilityNodeInfo2.getText());
                                if (url3 != null) {
                                    return new Read.At(url3);
                                }
                                z = true;
                            }
                        } else if (url2 == null && StringsKt.endsWith$default(string, "EditText", false, 2, (Object) null) && !accessibilityNodeInfo2.isFocused()) {
                            url2 = parse(accessibilityNodeInfo2.getText());
                        }
                    }
                } else if (url2 == null) {
                    url2 = parse(accessibilityNodeInfo2.getText());
                }
                for (int childCount = accessibilityNodeInfo2.getChildCount() - 1; -1 < childCount; childCount--) {
                    try {
                        AccessibilityNodeInfo child = accessibilityNodeInfo2.getChild(childCount);
                        if (child != null) {
                            arrayDeque.addLast(child);
                        }
                    } catch (Exception unused2) {
                    }
                }
            }
        }
        if (url2 != null) {
            return new Read.At(url2);
        }
        return z ? Read.Empty.INSTANCE : Read.NotFound.INSTANCE;
    }

    private final String hint(AccessibilityNodeInfo n) {
        CharSequence hintText = n.getHintText();
        if (hintText != null) {
            return hintText.toString();
        }
        return null;
    }

    private final boolean screenOn(Context c) {
        try {
            Object systemService = c.getSystemService("power");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
            return ((PowerManager) systemService).isInteractive();
        } catch (Exception unused) {
            return true;
        }
    }
}
