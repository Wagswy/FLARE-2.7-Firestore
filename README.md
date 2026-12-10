# FLARE 2.7 — Cloud Firestore Edition (Free Spark Plan)

Full Android Studio reconstruction of **FLARE 2.7** (`com.mge.guard`) migrated from Supabase to **Firebase Cloud Firestore (free Spark plan)**, complete with a lightweight HTML/JS Admin Dashboard.

## What Was Preserved (100% Feature Parity)
- All 25 original core modules: `GuardAccessibility`, `GuardService`, `Policy`, `Rules`, `ShieldClock`, `OffLock`, `DevWatch`, `DevLock`, `Web`, `Link`, `Collect`, `Beat`, `Reporter`, `Cmds`, `Updater`, `Store`, `MainActivity`, `LockActivity`, `RingActivity`, `MsgActivity`, `GuardScreen`, `AdminReceiver`, `BootReceiver`, `UpdateReceiver`, `Util`.
- Both methods that failed JADX decompilation (`Link.find` and `GuardAccessibility.pageTexts`) have been faithfully reconstructed from Smali bytecode, and the `Reporter.java` loop artifact has been fixed.
- All 11 original Supabase RPC endpoints (`etp_guard_setup_check`, `etp_guard_setup_students`, `etp_guard_register_code`, `etp_staff_login`, `etp_guard_register`, `etp_logout`, `etp_guard_report`, `etp_guard_poll`, `etp_guard_link`, `etp_guard_web`, `etp_guard_apk`) are now served directly by Cloud Firestore REST API in `Api.java`—no Cloud Functions or paid Blaze plan required.

## Quick Setup (5 Minutes)

### 1. Create a Free Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com/) and create a project on the **free Spark plan**.
2. Open **Build → Firestore Database → Create database** (choose your nearest region, e.g. `asia-south1`).
3. Open the **Rules** tab in Firestore and paste the contents of `firebase/firestore.rules`, then click **Publish**.
4. Go to **Project Settings → General**, register a Web App (to get your **Web API Key**), and copy your **Project ID** and **Web API Key**.

### 2. Configure & Build the Android App
1. Open this folder in **Android Studio**.
2. Edit `app/build.gradle` and replace:
   ```groovy
   buildConfigField "String", "FIREBASE_PROJECT_ID", "\"YOUR_FIREBASE_PROJECT_ID\""
   buildConfigField "String", "FIREBASE_API_KEY", "\"YOUR_FIREBASE_WEB_API_KEY\""
   ```
3. Sync Gradle and build the APK (**Build → Build Bundle(s) / APK(s) → Build APK(s)**).

### 3. Open the Free Admin Dashboard
1. Open `admin-dashboard/index.html` in any browser (or host it free on **GitHub Pages**).
2. Click **Firebase Setup**, enter your **Project ID** and **Web API Key**, and click **Connect & Load Data**.
3. Create your initial **Global Policy**, add **Students**, and create a **Setup Code** or **Staff Account** to register tablets.

### 4. Push to Your GitHub Account
```bash
git init
git add .
git commit -m "Initial commit: FLARE 2.7 migrated to Cloud Firestore"
git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/<YOUR_REPO_NAME>.git
git push -u origin main
```
