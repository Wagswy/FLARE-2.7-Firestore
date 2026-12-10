package com.mge.guard;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Cloud Firestore REST API backend adapter for FLARE 2.7 (Free Spark Plan).
 *
 * Replaces the original Supabase RPC client while preserving the exact
 * Api.INSTANCE.rpc(fn, body, timeoutMs) interface used by all 25 app classes.
 */
public final class Api {
    public static final Api INSTANCE = new Api();

    public static final class ApiError extends IOException {
        private final String code;

        public ApiError(String code, String msg) {
            super(msg);
            this.code = code != null ? code : "error";
        }

        public final String getCode() {
            return this.code;
        }
    }

    private Api() {
    }

    public static JSONObject rpc$default(Api api, String fn, JSONObject body, int timeoutMs, int mask, Object obj) throws IOException {
        if ((mask & 4) != 0) {
            timeoutMs = 20000;
        }
        return api.rpc(fn, body, timeoutMs);
    }

    private String baseUrl() throws ApiError {
        String pid = BuildConfig.FIREBASE_PROJECT_ID;
        if (pid == null || pid.trim().isEmpty() || pid.contains("YOUR_FIREBASE_PROJECT_ID")) {
            throw new ApiError("not_configured", "Set FIREBASE_PROJECT_ID and FIREBASE_API_KEY in app/build.gradle first.");
        }
        return "https://firestore.googleapis.com/v1/projects/" + pid.trim() + "/databases/(default)/documents";
    }

    private String withKey(String url) {
        String key = BuildConfig.FIREBASE_API_KEY;
        if (key == null || key.trim().isEmpty() || key.contains("YOUR_FIREBASE_WEB_API_KEY")) {
            return url;
        }
        return url + (url.contains("?") ? "&key=" : "?key=") + key.trim();
    }

    public final JSONObject rpc(String fn, JSONObject body, int timeoutMs) throws IOException {
        if (timeoutMs <= 0) {
            timeoutMs = 20000;
        }
        try {
            switch (fn) {
                case "etp_guard_setup_check":
                    return handleSetupCheck(body, timeoutMs);
                case "etp_guard_setup_students":
                    return handleSetupStudents(body, timeoutMs);
                case "etp_guard_register_code":
                    return handleRegisterCode(body, timeoutMs);
                case "etp_staff_login":
                    return handleStaffLogin(body, timeoutMs);
                case "etp_guard_register":
                    return handleRegisterStaff(body, timeoutMs);
                case "etp_logout":
                    return new JSONObject().put("ok", true);
                case "etp_guard_report":
                    return handleReport(body, timeoutMs);
                case "etp_guard_poll":
                    return handlePoll(body, timeoutMs);
                case "etp_guard_link":
                    return handleLink(body, timeoutMs);
                case "etp_guard_web":
                    return handleWeb(body, timeoutMs);
                case "etp_guard_apk":
                    return handleApk(body, timeoutMs);
                default:
                    return new JSONObject().put("ok", false).put("error", "unknown_rpc:" + fn);
            }
        } catch (ApiError e) {
            throw e;
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName(), e);
        }
    }

    // -------------------------------------------------------------------------
    // 1. Setup Code Flow
    // -------------------------------------------------------------------------
    private JSONObject handleSetupCheck(JSONObject body, int timeoutMs) throws Exception {
        String setup = body.optString("p_setup", "").trim().toUpperCase();
        JSONObject codeDoc = fsGetDoc("setup_codes/" + enc(setup), timeoutMs);
        if (codeDoc == null || !codeDoc.optBoolean("active", true)) {
            return new JSONObject().put("ok", false).put("error", "bad_code");
        }
        List<JSONObject> students = fsListCollection("students", timeoutMs);
        Map<String, int[]> batchCounts = new HashMap<>();
        for (JSONObject st : students) {
            if (!st.optBoolean("active", true)) continue;
            String batch = st.optString("batch", "General");
            if (batch.trim().isEmpty()) batch = "General";
            int[] counts = batchCounts.get(batch);
            if (counts == null) {
                counts = new int[]{0, 0};
                batchCounts.put(batch, counts);
            }
            counts[0]++;
            if (!st.optString("device_id", "").trim().isEmpty()) {
                counts[1]++;
            }
        }
        JSONArray batches = new JSONArray();
        for (Map.Entry<String, int[]> entry : batchCounts.entrySet()) {
            batches.put(new JSONObject()
                    .put("b", entry.getKey())
                    .put("n", entry.getValue()[0])
                    .put("g", entry.getValue()[1]));
        }
        return new JSONObject()
                .put("ok", true)
                .put("by", codeDoc.optString("by", "Admin"))
                .put("batches", batches);
    }

    private JSONObject handleSetupStudents(JSONObject body, int timeoutMs) throws Exception {
        String setup = body.optString("p_setup", "").trim().toUpperCase();
        String batch = body.optString("p_batch", "");
        JSONObject codeDoc = fsGetDoc("setup_codes/" + enc(setup), timeoutMs);
        if (codeDoc == null || !codeDoc.optBoolean("active", true)) {
            return new JSONObject().put("ok", false).put("error", "bad_code");
        }
        List<JSONObject> students = fsListCollection("students", timeoutMs);
        JSONArray arr = new JSONArray();
        for (JSONObject st : students) {
            if (!st.optBoolean("active", true)) continue;
            if (!batch.equals(st.optString("batch", "General"))) continue;
            arr.put(new JSONObject()
                    .put("c", st.optString("code", st.optString("_id", "")))
                    .put("n", st.optString("name", ""))
                    .put("g", !st.optString("device_id", "").trim().isEmpty()));
        }
        return new JSONObject().put("ok", true).put("students", arr);
    }

    private JSONObject handleRegisterCode(JSONObject body, int timeoutMs) throws Exception {
        String setup = body.optString("p_setup", "").trim().toUpperCase();
        String studentCode = body.optString("p_code", "").trim().toUpperCase();
        JSONObject codeDoc = fsGetDoc("setup_codes/" + enc(setup), timeoutMs);
        if (codeDoc == null || !codeDoc.optBoolean("active", true)) {
            return new JSONObject().put("ok", false).put("error", "bad_code");
        }
        return registerDeviceForStudent(studentCode, body.optString("p_device", ""), body.optJSONObject("p_info"), timeoutMs);
    }

    // -------------------------------------------------------------------------
    // 2. Staff Login & Registration Flow
    // -------------------------------------------------------------------------
    private JSONObject handleStaffLogin(JSONObject body, int timeoutMs) throws Exception {
        String username = body.optString("p_username", "").trim().toLowerCase();
        String password = body.optString("p_password", "");
        if (username.isEmpty() || password.isEmpty()) {
            return new JSONObject().put("ok", false).put("error", "invalid");
        }
        JSONObject staff = fsGetDoc("staff/" + enc(username), timeoutMs);
        if (staff == null || !staff.optBoolean("active", true)) {
            return new JSONObject().put("ok", false).put("error", "invalid");
        }
        String expectedSha = staff.optString("password_sha256", "");
        String expectedPlain = staff.optString("password", "");
        boolean match = (!expectedSha.isEmpty() && expectedSha.equalsIgnoreCase(sha256Hex(password)))
                || (!expectedPlain.isEmpty() && expectedPlain.equals(password));
        if (!match) {
            return new JSONObject().put("ok", false).put("error", "invalid");
        }
        return new JSONObject()
                .put("ok", true)
                .put("token", username + ":" + randomHex(16));
    }

    private JSONObject handleRegisterStaff(JSONObject body, int timeoutMs) throws Exception {
        String token = body.optString("p_token", "");
        if (token.isEmpty() || !token.contains(":")) {
            throw new ApiError("not_allowed", "Staff session invalid");
        }
        String studentCode = body.optString("p_code", "").trim().toUpperCase();
        return registerDeviceForStudent(studentCode, body.optString("p_device", ""), body.optJSONObject("p_info"), timeoutMs);
    }

    private JSONObject registerDeviceForStudent(String studentCode, String existingDeviceId, JSONObject info, int timeoutMs) throws Exception {
        JSONObject student = fsGetDoc("students/" + enc(studentCode), timeoutMs);
        if (student == null || !student.optBoolean("active", true)) {
            return new JSONObject().put("ok", false).put("error", "no_student");
        }
        String deviceId = (existingDeviceId != null && !existingDeviceId.trim().isEmpty())
                ? existingDeviceId.trim()
                : UUID.randomUUID().toString();
        String secret = randomHex(24);
        String nowIso = Util.INSTANCE.iso(System.currentTimeMillis());

        JSONObject devDoc = new JSONObject();
        devDoc.put("device_id", deviceId);
        devDoc.put("secret", secret);
        devDoc.put("code", studentCode);
        devDoc.put("student_name", student.optString("name", ""));
        devDoc.put("batch", student.optString("batch", ""));
        devDoc.put("status", "active");
        devDoc.put("registered_at", nowIso);
        devDoc.put("last_seen", nowIso);
        if (info != null) {
            devDoc.put("info", info);
        }
        fsPatchDoc("devices/" + enc(deviceId), devDoc, timeoutMs);

        JSONObject studentUpdate = new JSONObject().put("device_id", deviceId);
        fsPatchDoc("students/" + enc(studentCode), studentUpdate, timeoutMs);

        JSONObject conf = buildMergedConfig(devDoc, timeoutMs);
        conf.put("ok", true);
        conf.put("device", deviceId);
        conf.put("secret", secret);
        conf.put("code", studentCode);
        return conf;
    }

    // -------------------------------------------------------------------------
    // 3. Telemetry Report & Command Polling
    // -------------------------------------------------------------------------
    private JSONObject handleReport(JSONObject body, int timeoutMs) throws Exception {
        String deviceId = body.optString("p_device", "");
        String secret = body.optString("p_secret", "");
        JSONObject report = body.optJSONObject("p_r");
        JSONObject devDoc = verifyDevice(deviceId, secret, timeoutMs);
        if (devDoc == null) {
            return new JSONObject().put("ok", false).put("error", "unknown");
        }
        if ("retired".equalsIgnoreCase(devDoc.optString("status", "active"))) {
            return new JSONObject().put("ok", false).put("error", "retired");
        }

        String nowIso = Util.INSTANCE.iso(System.currentTimeMillis());
        JSONObject update = new JSONObject();
        update.put("last_seen", nowIso);
        if (report != null) {
            update.put("last_report", report);
            // Acknowledge completed commands if any
            JSONArray cmdDone = report.optJSONArray("cmd");
            ackCommands(deviceId, cmdDone, timeoutMs);
            // Store queued events in subcollection
            JSONArray evs = report.optJSONArray("ev");
            if (evs != null && evs.length() > 0) {
                JSONObject evBatch = new JSONObject()
                        .put("at", nowIso)
                        .put("items", evs);
                fsCreateDoc("devices/" + enc(deviceId) + "/events", evBatch, timeoutMs);
            }
        }
        fsPatchDoc("devices/" + enc(deviceId), update, timeoutMs);

        JSONArray pendingCmds = fetchPendingCommands(deviceId, timeoutMs);
        JSONObject conf = buildMergedConfig(devDoc, timeoutMs);
        conf.put("ok", true);
        conf.put("cmds", pendingCmds);
        return conf;
    }

    private JSONObject handlePoll(JSONObject body, int timeoutMs) throws Exception {
        String deviceId = body.optString("p_device", "");
        String secret = body.optString("p_secret", "");
        JSONObject devDoc = verifyDevice(deviceId, secret, timeoutMs);
        if (devDoc == null) {
            return new JSONObject().put("ok", false).put("error", "unknown");
        }
        ackCommands(deviceId, body.optJSONArray("p_done"), timeoutMs);
        JSONArray pendingCmds = fetchPendingCommands(deviceId, timeoutMs);
        JSONObject global = fsGetDoc("config/global", timeoutMs);
        String v = (global != null ? global.optString("poll_v", "1") : "1") + ":" + devDoc.optString("poll_v", "1");
        return new JSONObject()
                .put("ok", true)
                .put("cmds", pendingCmds)
                .put("v", v);
    }

    // -------------------------------------------------------------------------
    // 4. Web Logs, Ignite Links & OTA APK Updates
    // -------------------------------------------------------------------------
    private JSONObject handleLink(JSONObject body, int timeoutMs) throws Exception {
        String deviceId = body.optString("p_device", "");
        String secret = body.optString("p_secret", "");
        if (verifyDevice(deviceId, secret, timeoutMs) == null) {
            return new JSONObject().put("ok", false).put("error", "unknown");
        }
        JSONArray links = body.optJSONArray("p_ln");
        if (links != null && links.length() > 0) {
            JSONObject doc = new JSONObject()
                    .put("at", Util.INSTANCE.iso(System.currentTimeMillis()))
                    .put("items", links);
            fsCreateDoc("devices/" + enc(deviceId) + "/links", doc, timeoutMs);
        }
        return new JSONObject().put("ok", true);
    }

    private JSONObject handleWeb(JSONObject body, int timeoutMs) throws Exception {
        String deviceId = body.optString("p_device", "");
        String secret = body.optString("p_secret", "");
        if (verifyDevice(deviceId, secret, timeoutMs) == null) {
            return new JSONObject().put("ok", false).put("error", "unknown");
        }
        JSONArray visits = body.optJSONArray("p_v");
        if (visits != null && visits.length() > 0) {
            JSONObject doc = new JSONObject()
                    .put("at", Util.INSTANCE.iso(System.currentTimeMillis()))
                    .put("items", visits);
            fsCreateDoc("devices/" + enc(deviceId) + "/web_logs", doc, timeoutMs);
        }
        JSONObject global = fsGetDoc("config/global", timeoutMs);
        JSONObject webConf = global != null ? global.optJSONObject("web") : null;
        JSONArray block = webConf != null && webConf.optJSONArray("block") != null
                ? webConf.optJSONArray("block") : new JSONArray();
        String v = webConf != null ? webConf.optString("v", "1") : "1";
        return new JSONObject()
                .put("ok", true)
                .put("block", block)
                .put("v", v);
    }

    private JSONObject handleApk(JSONObject body, int timeoutMs) throws Exception {
        String deviceId = body.optString("p_device", "");
        String secret = body.optString("p_secret", "");
        if (verifyDevice(deviceId, secret, timeoutMs) == null) {
            return new JSONObject().put("ok", false).put("error", "unknown");
        }
        int code = body.optInt("p_code", 0);
        JSONObject rel = fsGetDoc("apk_releases/" + code, timeoutMs);
        if (rel == null || rel.optString("data", "").isEmpty()) {
            return new JSONObject().put("ok", false).put("error", "not_available");
        }
        return new JSONObject()
                .put("ok", true)
                .put("data", rel.optString("data"))
                .put("sha", rel.optString("sha"));
    }

    // -------------------------------------------------------------------------
    // Helpers: Device Auth, Commands, Config Merge
    // -------------------------------------------------------------------------
    private JSONObject verifyDevice(String deviceId, String secret, int timeoutMs) throws Exception {
        if (deviceId == null || deviceId.isEmpty() || secret == null || secret.isEmpty()) {
            return null;
        }
        JSONObject dev = fsGetDoc("devices/" + enc(deviceId), timeoutMs);
        if (dev == null) return null;
        if (!secret.equals(dev.optString("secret", ""))) return null;
        return dev;
    }

    private void ackCommands(String deviceId, JSONArray doneArr, int timeoutMs) {
        if (doneArr == null || doneArr.length() == 0) return;
        for (int i = 0; i < doneArr.length(); i++) {
            JSONObject item = doneArr.optJSONObject(i);
            if (item == null) continue;
            long id = item.optLong("id", 0L);
            if (id <= 0L) continue;
            try {
                JSONObject patch = new JSONObject()
                        .put("done", true)
                        .put("result", item.optString("r", "ok"))
                        .put("done_at", item.optString("at", Util.INSTANCE.iso(System.currentTimeMillis())));
                fsPatchDoc("devices/" + enc(deviceId) + "/commands/" + id, patch, timeoutMs);
            } catch (Exception unused) {
            }
        }
    }

    private JSONArray fetchPendingCommands(String deviceId, int timeoutMs) {
        JSONArray out = new JSONArray();
        try {
            List<JSONObject> docs = fsListCollection("devices/" + enc(deviceId) + "/commands", timeoutMs);
            for (JSONObject d : docs) {
                if (!d.optBoolean("done", false)) {
                    out.put(new JSONObject()
                            .put("id", d.optLong("id", 0L))
                            .put("k", d.optString("k", "msg"))
                            .put("t", d.optString("t", ""))
                            .put("by", d.optString("by", "Admin")));
                }
            }
        } catch (Exception unused) {
        }
        return out;
    }

    private JSONObject buildMergedConfig(JSONObject devDoc, int timeoutMs) throws Exception {
        JSONObject conf = fsGetDoc("config/global", timeoutMs);
        if (conf == null) {
            conf = new JSONObject()
                    .put("mode", "monitor")
                    .put("every", 60)
                    .put("home", "com.mge.ignite")
                    .put("home_label", "Ignite")
                    .put("allow", new JSONArray())
                    .put("dev_lock", false);
        }
        conf.remove("_id");
        if (devDoc != null) {
            conf.put("code", devDoc.optString("code", ""));
            JSONObject ov = devDoc.optJSONObject("override");
            if (ov != null) {
                Iterator<String> keys = ov.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    conf.put(k, ov.get(k));
                }
            }
        }
        return conf;
    }

    // -------------------------------------------------------------------------
    // Low-Level Cloud Firestore REST API Client
    // -------------------------------------------------------------------------
    private JSONObject fsGetDoc(String path, int timeoutMs) throws Exception {
        String resp = httpRequest("GET", withKey(baseUrl() + "/" + path), null, timeoutMs, true);
        if (resp == null) return null;
        return fromFirestoreDoc(new JSONObject(resp));
    }

    private List<JSONObject> fsListCollection(String path, int timeoutMs) throws Exception {
        List<JSONObject> out = new ArrayList<>();
        String resp = httpRequest("GET", withKey(baseUrl() + "/" + path + "?pageSize=300"), null, timeoutMs, true);
        if (resp == null) return out;
        JSONObject root = new JSONObject(resp);
        JSONArray docs = root.optJSONArray("documents");
        if (docs != null) {
            for (int i = 0; i < docs.length(); i++) {
                out.add(fromFirestoreDoc(docs.getJSONObject(i)));
            }
        }
        return out;
    }

    private void fsPatchDoc(String path, JSONObject data, int timeoutMs) throws Exception {
        StringBuilder mask = new StringBuilder();
        Iterator<String> keys = data.keys();
        while (keys.hasNext()) {
            String k = keys.next();
            mask.append(mask.length() == 0 ? "?" : "&")
                .append("updateMask.fieldPaths=")
                .append(URLEncoder.encode(k, "UTF-8"));
        }
        JSONObject payload = new JSONObject().put("fields", toFirestoreFields(data));
        httpRequest("PATCH", withKey(baseUrl() + "/" + path + mask), payload.toString(), timeoutMs, false);
    }

    private void fsCreateDoc(String collectionPath, JSONObject data, int timeoutMs) throws Exception {
        JSONObject payload = new JSONObject().put("fields", toFirestoreFields(data));
        httpRequest("POST", withKey(baseUrl() + "/" + collectionPath), payload.toString(), timeoutMs, false);
    }

    private String httpRequest(String method, String urlStr, String jsonBody, int timeoutMs, boolean allow404) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            if ("PATCH".equals(method)) {
                conn.setRequestMethod("POST");
                conn.setRequestProperty("X-HTTP-Method-Override", "PATCH");
            } else {
                conn.setRequestMethod(method);
            }
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setRequestProperty("Accept", "application/json");
            if (jsonBody != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                }
            }
            int code = conn.getResponseCode();
            if (code == 404 && allow404) {
                return null;
            }
            InputStream stream = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            String body = "";
            if (stream != null) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                    body = sb.toString();
                }
            }
            if (code < 200 || code >= 300) {
                throw new ApiError("http_" + code, "Firestore error (" + code + "): " + body.substring(0, Math.min(body.length(), 180)));
            }
            return body;
        } finally {
            conn.disconnect();
        }
    }

    // -------------------------------------------------------------------------
    // Firestore JSON Value Codec
    // -------------------------------------------------------------------------
    private static JSONObject toFirestoreFields(JSONObject obj) throws JSONException {
        JSONObject fields = new JSONObject();
        Iterator<String> it = obj.keys();
        while (it.hasNext()) {
            String k = it.next();
            fields.put(k, toFirestoreValue(obj.get(k)));
        }
        return fields;
    }

    private static JSONObject toFirestoreValue(Object val) throws JSONException {
        JSONObject v = new JSONObject();
        if (val == null || val == JSONObject.NULL) {
            v.put("nullValue", JSONObject.NULL);
        } else if (val instanceof Boolean) {
            v.put("booleanValue", val);
        } else if (val instanceof Integer || val instanceof Long) {
            v.put("integerValue", String.valueOf(val));
        } else if (val instanceof Double || val instanceof Float) {
            v.put("doubleValue", ((Number) val).doubleValue());
        } else if (val instanceof String) {
            v.put("stringValue", val);
        } else if (val instanceof JSONObject) {
            v.put("mapValue", new JSONObject().put("fields", toFirestoreFields((JSONObject) val)));
        } else if (val instanceof JSONArray) {
            JSONArray arr = (JSONArray) val;
            JSONArray values = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                values.put(toFirestoreValue(arr.get(i)));
            }
            v.put("arrayValue", new JSONObject().put("values", values));
        } else {
            v.put("stringValue", String.valueOf(val));
        }
        return v;
    }

    private static JSONObject fromFirestoreDoc(JSONObject doc) throws JSONException {
        JSONObject out = new JSONObject();
        String name = doc.optString("name", "");
        if (!name.isEmpty()) {
            int slash = name.lastIndexOf('/');
            if (slash >= 0) {
                out.put("_id", name.substring(slash + 1));
            }
        }
        JSONObject fields = doc.optJSONObject("fields");
        if (fields != null) {
            Iterator<String> it = fields.keys();
            while (it.hasNext()) {
                String k = it.next();
                out.put(k, fromFirestoreValue(fields.getJSONObject(k)));
            }
        }
        return out;
    }

    private static Object fromFirestoreValue(JSONObject v) throws JSONException {
        if (v.has("stringValue")) return v.getString("stringValue");
        if (v.has("booleanValue")) return v.getBoolean("booleanValue");
        if (v.has("integerValue")) return Long.parseLong(v.getString("integerValue"));
        if (v.has("doubleValue")) return v.getDouble("doubleValue");
        if (v.has("timestampValue")) return v.getString("timestampValue");
        if (v.has("nullValue")) return JSONObject.NULL;
        if (v.has("mapValue")) {
            JSONObject map = v.getJSONObject("mapValue");
            JSONObject fields = map.optJSONObject("fields");
            JSONObject out = new JSONObject();
            if (fields != null) {
                Iterator<String> it = fields.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    out.put(k, fromFirestoreValue(fields.getJSONObject(k)));
                }
            }
            return out;
        }
        if (v.has("arrayValue")) {
            JSONObject arrObj = v.getJSONObject("arrayValue");
            JSONArray values = arrObj.optJSONArray("values");
            JSONArray out = new JSONArray();
            if (values != null) {
                for (int i = 0; i < values.length(); i++) {
                    out.put(fromFirestoreValue(values.getJSONObject(i)));
                }
            }
            return out;
        }
        return JSONObject.NULL;
    }

    private static String enc(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
    }

    private static String randomHex(int bytes) {
        byte[] b = new byte[bytes];
        new SecureRandom().nextBytes(b);
        StringBuilder sb = new StringBuilder(bytes * 2);
        for (byte x : b) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }

    private static String sha256Hex(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte x : digest) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }
}
