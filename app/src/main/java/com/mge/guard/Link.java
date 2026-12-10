package com.mge.guard;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: Link.kt */
/* JADX INFO: loaded from: classes.dex */
public final class Link {
    private static final int MAX_NODES = 400;
    private static final long RESEND_MS = 600000;
    private static volatile boolean busy;
    private static volatile String lastError;
    private static volatile String lastFound;
    private static volatile long lastLook;
    public static final Link INSTANCE = new Link();
    private static final Regex RX = new Regex("ignite-link ([0-9a-f]{12})\\b");

    /* JADX INFO: renamed from: h$delegate, reason: from kotlin metadata */
    private static final Lazy h = LazyKt.lazy(new Function0() { // from class: com.mge.guard.Link$$ExternalSyntheticLambda1
        @Override // kotlin.jvm.functions.Function0
        public final Object invoke() {
            return Link.h_delegate$lambda$1();
        }
    });
    private static final HashMap<String, Long> sentAt = new HashMap<>();
    private static final LinkedHashMap<String, JSONObject> pending = new LinkedHashMap<>();

    private Link() {
    }

    public final String parse(CharSequence text) {
        MatchResult matchResultFind$default;
        List<String> groupValues;
        if (text == null || text.length() == 0 || (matchResultFind$default = Regex.find$default(RX, text, 0, 2, null)) == null || (groupValues = matchResultFind$default.getGroupValues()) == null) {
            return null;
        }
        return groupValues.get(1);
    }

    public final boolean worthReading(Rules.Kind kind) {
        Intrinsics.checkNotNullParameter(kind, "kind");
        return kind == Rules.Kind.ALLOWED || kind == Rules.Kind.BLOCKED;
    }

    public final boolean due(Long lastSentAt, long now) {
        return lastSentAt == null || now - lastSentAt.longValue() >= RESEND_MS;
    }

    private final Handler getH() {
        return (Handler) h.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Handler h_delegate$lambda$1() {
        HandlerThread handlerThread = new HandlerThread("flare-link");
        handlerThread.start();
        return new Handler(handlerThread.getLooper());
    }

    public final String getLastFound() {
        return lastFound;
    }

    public final String getLastError() {
        return lastError;
    }

    public final void look(final AccessibilityService svc, long minGapMs) {
        Intrinsics.checkNotNullParameter(svc, "svc");
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (busy || jElapsedRealtime - lastLook < minGapMs || !Store.INSTANCE.registered(svc)) {
            return;
        }
        lastLook = jElapsedRealtime;
        busy = true;
        getH().post(new Runnable() { // from class: com.mge.guard.Link$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                Link.look$lambda$2(svc);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void look$lambda$2(AccessibilityService accessibilityService) {
        try {
            try {
                INSTANCE.scan(accessibilityService);
            } catch (Exception e) {
                lastError = e.getMessage();
            }
        } finally {
            busy = false;
        }
    }

    private final void scan(AccessibilityService svc) {
        String string;
        String strFind;
        AccessibilityNodeInfo root;
        Context applicationContext = svc.getApplicationContext();
        ArrayList arrayList = new ArrayList();
        try {
            for (AccessibilityWindowInfo accessibilityWindowInfo : svc.getWindows()) {
                if (accessibilityWindowInfo.getType() == 1 && (root = accessibilityWindowInfo.getRoot()) != null) {
                    arrayList.add(root);
                }
            }
        } catch (Exception unused) {
        }
        if (arrayList.isEmpty()) {
            try {
                AccessibilityNodeInfo rootInActiveWindow = svc.getRootInActiveWindow();
                if (rootInActiveWindow != null) {
                    arrayList.add(rootInActiveWindow);
                }
            } catch (Exception unused2) {
            }
        }
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        Iterator it = arrayList.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (it.hasNext()) {
            Object next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            AccessibilityNodeInfo accessibilityNodeInfo = (AccessibilityNodeInfo) next;
            CharSequence packageName = accessibilityNodeInfo.getPackageName();
            if (packageName != null && (string = packageName.toString()) != null && !Intrinsics.areEqual(string, applicationContext.getPackageName())) {
                Rules rules = Rules.INSTANCE;
                Intrinsics.checkNotNull(applicationContext);
                if (worthReading(rules.classify(applicationContext, string)) && (strFind = find(accessibilityNodeInfo)) != null) {
                    lastFound = strFind;
                    if (due(sentAt.get(strFind), jElapsedRealtime)) {
                        LinkedHashMap<String, JSONObject> linkedHashMap = pending;
                        if (!linkedHashMap.containsKey(strFind)) {
                            linkedHashMap.put(strFind, new JSONObject().put("t", strFind).put("p", string).put("at", System.currentTimeMillis()));
                        }
                    }
                }
            }
        }
        Intrinsics.checkNotNull(applicationContext);
        send(applicationContext);
    }

    /*  JADX ERROR: NullPointerException in pass: BlockProcessor
        java.lang.NullPointerException: Cannot invoke "jadx.core.dex.nodes.BlockNode.getPredecessors()" because "to" is null
        	at jadx.core.dex.visitors.blocks.BlockSplitter.connect(BlockSplitter.java:159)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.connectSplittersAndHandlers(BlockExceptionHandler.java:501)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.wrapBlocksWithTryCatch(BlockExceptionHandler.java:382)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.connectExcHandlers(BlockExceptionHandler.java:91)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.process(BlockExceptionHandler.java:62)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.independentBlockTreeMod(BlockProcessor.java:422)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.processBlocksTree(BlockProcessor.java:57)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.visit(BlockProcessor.java:50)
        */
    private final String find(android.view.accessibility.AccessibilityNodeInfo root) {
        if (root == null) {
            return null;
        }
        try {
            List<android.view.accessibility.AccessibilityNodeInfo> found = root.findAccessibilityNodeInfosByText("ignite-link");
            if (found != null) {
                for (android.view.accessibility.AccessibilityNodeInfo node : found) {
                    String parsed = parse(node.getText());
                    if (parsed == null) {
                        parsed = parse(node.getContentDescription());
                    }
                    if (parsed != null) {
                        return parsed;
                    }
                }
            }
        } catch (Exception unused) {
        }
        kotlin.collections.ArrayDeque<android.view.accessibility.AccessibilityNodeInfo> stack = new kotlin.collections.ArrayDeque<>();
        stack.addLast(root);
        int visited = 0;
        while (!stack.isEmpty() && visited < 400) {
            android.view.accessibility.AccessibilityNodeInfo node = stack.removeLast();
            visited++;
            String parsed = parse(node.getText());
            if (parsed == null) {
                parsed = parse(node.getContentDescription());
            }
            if (parsed != null) {
                return parsed;
            }
            for (int i = node.getChildCount() - 1; i >= 0; i--) {
                try {
                    android.view.accessibility.AccessibilityNodeInfo child = node.getChild(i);
                    if (child != null) {
                        stack.addLast(child);
                    }
                } catch (Exception unused) {
                }
            }
        }
        return null;
    }

    private final void send(Context c) {
        String strDevice;
        String strSecret;
        LinkedHashMap<String, JSONObject> linkedHashMap = pending;
        if (linkedHashMap.isEmpty() || (strDevice = Store.INSTANCE.device(c)) == null || (strSecret = Store.INSTANCE.secret(c)) == null) {
            return;
        }
        Collection<JSONObject> collectionValues = linkedHashMap.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        List listTake = CollectionsKt.take(collectionValues, 20);
        try {
            Api api = Api.INSTANCE;
            JSONObject jSONObjectPut = new JSONObject().put("p_device", strDevice).put("p_secret", strSecret).put("p_ln", new JSONArray((Collection) listTake));
            Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
            JSONObject jSONObjectRpc = api.rpc("etp_guard_link", jSONObjectPut, 10000);
            if (jSONObjectRpc.optBoolean("ok")) {
                long jElapsedRealtime = SystemClock.elapsedRealtime();
                Iterator it = listTake.iterator();
                while (it.hasNext()) {
                    String strOptString = ((JSONObject) it.next()).optString("t");
                    pending.remove(strOptString);
                    sentAt.put(strOptString, Long.valueOf(jElapsedRealtime));
                }
                HashMap<String, Long> map = sentAt;
                if (map.size() > 50) {
                    Set<Map.Entry<String, Long>> setEntrySet = map.entrySet();
                    Intrinsics.checkNotNullExpressionValue(setEntrySet, "<get-entries>(...)");
                    Iterator it2 = CollectionsKt.take(CollectionsKt.sortedWith(setEntrySet, new Comparator() { // from class: com.mge.guard.Link$send$$inlined$sortedBy$1
                        @Override // java.util.Comparator
                        public final int compare(T t, T t2) {
                            return ComparisonsKt.compareValues((Long) ((Map.Entry) t).getValue(), (Long) ((Map.Entry) t2).getValue());
                        }
                    }), map.size() - 50).iterator();
                    while (it2.hasNext()) {
                        sentAt.remove(((Map.Entry) it2.next()).getKey());
                    }
                }
                lastError = null;
                return;
            }
            lastError = jSONObjectRpc.optString("error");
        } catch (Exception e) {
            lastError = e.getMessage();
            while (true) {
                LinkedHashMap<String, JSONObject> linkedHashMap2 = pending;
                if (linkedHashMap2.size() <= 20) {
                    return;
                }
                Set<String> setKeySet = linkedHashMap2.keySet();
                Intrinsics.checkNotNullExpressionValue(setKeySet, "<get-keys>(...)");
                linkedHashMap2.remove(CollectionsKt.first(setKeySet));
            }
        }
    }
}
