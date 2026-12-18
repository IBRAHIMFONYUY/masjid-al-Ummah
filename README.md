# Masjid Umar (`Masjidul Umar`)

An official Android community, worship, Islamic education, and Baitul Mal stewardship application built for **Masjidul Umar** in the **Nkozoa Lac area, Yaoundé, Cameroon**, under the leadership of **Ameer Alhadji Joro Tume Mobtaru Fonyuy**.

---

## Community Details

- **Location:** Nkozoa Lac area, Yaoundé, Cameroon (Plus Code: `XG7Q+5J3`)
- **Hours:** Open 24 hours daily (Peak: Maghrib, Isha & Jumu'ah · Quietest: Wednesday mornings)
- **Facilities:** Separate dedicated prayer halls for men and women, family-friendly worship environment, and clean on-site restrooms
- **Contact:** `+237 6 78 17 80 63` · `info@almidrar.com` · Masjid Al-Ummah Facebook Page

---

## Key Features

### 1. Role-Aware Portal & Admin Approval Queue
- **Dual Portal Entry:** Members and Mosque Admins choose their portal on sign-in with **Google Sign-In** via Jetpack **Credential Manager** (`GetSignInWithGoogleOption`).
- **Database Approval Workflow:** New admin applicants submit a request to `/adminRequests/{uid}`, wait on an in-app approval status screen, and gain full management privileges once verified leadership approves and promotes their record to `/admins/{uid}`.

### 2. Worship, Live Prayer Times & Qibla Compass
- **Live Prayer Schedule:** Real-time Aladhan API prayer & Iqamah times with DataStore offline caching, configurable city/country, and live countdown timer.
- **Sensor-Based Qibla Compass:** Uses `SensorManager` (`TYPE_ROTATION_VECTOR` with accelerometer/magnetometer fallback and `GeomagneticField` declination correction) and Aladhan city coordinates to show live alignment with the Kaaba (`21.4225° N, 39.8262° E`), distance in kilometers, calibration prompts, and a clean static bearing fallback when magnetometer hardware is absent.
- **Reboot-Safe Prayer Alarms:** Scheduled exact/inexact prayer notifications auto-reschedule daily via `PrayerAlarmReceiver` and survive device restarts, clock adjustments, and timezone shifts via `PrayerBootReceiver`.

### 3. Community Feed & Moderation
- **Islamic Social Feed:** Members share reflections, reminders, images, and YouTube/video links, and interact via likes, comments, and shares.
- **Admin Content Lifecycle & Member Reporting:** Admins can create, edit, pin/unpin, close/archive, and delete announcements, events, campaigns, programs, and Academy questions. Members can flag posts to the Admin **Post Moderation Queue**.

### 4. Noble Qur'an & Islamic Academy
- **Qur'an Reader & Streaming Audio:** Browse all 114 Surahs with Arabic text and Sahih International translation, stream ayah recitations across multiple reciters with a persistent mini-player (seek, speed `0.75x`/`1x`/`1.25x`, repeat modes), and save synced **Ayah Bookmarks** with personal Tajweed/reflection notes.
- **Islamic Academy & AI Assistant:** Interactive MCQs, real-life scenarios, XP/progress tracking per topic, and **Firebase AI Logic (Gemini)** study & Khutbah/ceremony preparation assistance.
- **Programs & Ceremonies:** Manage Madarassatu L-Ummah classes, An-Nur Women's Group circles, and Nikah / Aqiqah / counseling requests.

### 5. Baitul Mal & USSD/SMS Receipt Stewardship
- **Zakat & Nisab Calculator:** Supports `XAF` (`FCFA`) and `USD` with live Gold/Silver Nisab spot fetching or admin-configured manual benchmarks.
- **Mobile Money & Bank Receipt Flow:** Admins configure MTN MoMo, Orange Money, USSD codes, and bank details in `/settings/paymentConfig`. Members follow payment instructions, paste their USSD/SMS transaction receipt message, and submit `PENDING_REVIEW` contributions for admin verification on the live dashboard.

### 6. Closed-App Push Notifications (FCM)
- **FCM Topic & Direct Triggers:** `MasjidMessagingService` + `FcmTokenManager` register device tokens and topic subscriptions (`masjid_announcements`, `masjid_community`, `masjid_admins`), paired with Cloud Functions v2 triggers in `functions/index.js` for broadcasts, admin approvals, donation review alerts, and moderation notifications.

---

## Tech Stack

- **UI:** Kotlin, Jetpack Compose, Material Design 3, Edge-to-Edge + adaptive `NavigationBar` / `NavigationRail`
- **Architecture:** MVVM with `ViewModel`, `StateFlow`, Jetpack DataStore, and `MasjidRepository`
- **Backend:** Firebase Authentication (Google Sign-In), Cloud Firestore (named database with offline persistence & zero-trust `firestore.rules`), Firebase App Check (Debug + Release reCAPTCHA), Firebase AI Logic, Firebase Cloud Messaging, Cloud Functions for Firebase (Node 20)
- **Networking & Media:** OkHttp, MediaPlayer audio streaming, WebP-optimized bundled drawables

---

## Project Structure

```text
├── app/
│   ├── src/main/java/com/example/
│   │   ├── data/          # Models, MasjidRepository, Prayer/Nisab/Quran/Qibla services, FCM & Alarms
│   │   └── ui/
│   │       ├── components/# Shared M3 components, moderation menus, payment settings
│   │       ├── screens/   # Home, QiblaCompassSheet, Feed, Programs, Quran, Academy, Give, Manage, Auth
│   │       └── theme/     # ColorScheme, Typography, Shapes
│   ├── src/main/res/      # WebP drawables, adaptive launcher icon, strings, backup/data extraction rules
│   └── src/test/          # JVM unit tests & Robolectric tests
├── functions/             # Cloud Functions v2 FCM triggers (announcements, approvals, donations, reports)
├── firestore.rules        # Zero-trust Firestore security rules
├── firestore.test.js      # Automated Firebase Rules Unit Testing suite
└── firebase.json          # Firestore & Cloud Functions emulator/deploy configuration
```

---

## Testing & Verification

### Android Unit & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```

### Firestore Security Rules Tests (Local Emulator)
Requires `firebase-tools` and `@firebase/rules-unit-testing`:
```bash
firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"
```

### Deploy Security Rules & Cloud Functions
```bash
firebase deploy --only firestore:rules,functions
```
