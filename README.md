# Physics Practical — Kerala State DHSE Plus Two (40 Marks)

An **offline-first**, native Android application built with **Kotlin**, **Jetpack Compose Foundation** (zero Material 3 overhead), **Room SQLite**, and native **Android `PdfDocument`** for conducting, grading, and exporting **Kerala State DHSE Plus Two Physics Practical Examinations** as single-page **A4 vector PDFs**.

Designed with a **Braun / Swiss Laboratory Instrument** aesthetic—crisp `1 dp` hairlines, tabular monospace readouts, dark mode enabled by default, and color-coded tactile integer keypads—for fast, zero-glare bench supervision during practical lab examinations.

---

## Features

### Examination & Batch Management
- **Multi-Batch SQLite Storage:** Create, edit (batch name, institution/school name, exam date), and delete practical exam batches stored locally on-device with cascading Room foreign keys.
- **Flexible Batch Cloning:** Clone any existing exam batch as:
  - **Metadata only** (empty roster with auto-incremented batch naming, e.g., `Batch A` → `Batch B`), or
  - **With Student Roster (no marks)** — copies student names and roll order into a new batch with blank `0/11` evaluations and reset attendance flags.
- **Post-Creation Editing:** Edit exam details (name, institution, date) from either the Exam Projects list or by tapping the Exam Dashboard title bar, and rename students or toggle attendance from either the Dashboard or the Student Grader.

### Kerala DHSE 40-Mark Rubric Engine
Every student is tracked strictly by auto-incremented Roll/Sl. No (`01`, `02`, `03`…) and Full Name across **11 integer-only rubric slots**:

| Section | Rubric Slot | Max Marks |
| :--- | :--- | :---: |
| **Experiment 1** *(18)* | Formula & Principle (`F`) | 5 |
| | Setting up of Apparatus (`A`) | 2 |
| | Performance & Recording Observations (`P`) | 6 |
| | Calculation & Result in SI Unit (`C`) | 4 |
| | Viva Voce (`V`) | 1 |
| **Experiment 2** *(18)* | Formula & Principle (`F`) | 5 |
| | Setting up of Apparatus (`A`) | 2 |
| | Performance & Recording Observations (`P`) | 6 |
| | Calculation & Result in SI Unit (`C`) | 4 |
| | Viva Voce (`V`) | 1 |
| **Record** *(4)* | Certified Record Book (`Rec`) | 4 |
| **Grand Total** | **Exp 1 (18) + Exp 2 (18) + Record (4)** | **40** |

- **Absentee Locking:** Mark absent students as `ABS`; rubric cells lock automatically and absent candidates are excluded from batch average calculations.
- **Unambiguous Grading State:** Every slot stores `Int?` (`null` = ungraded, `0` = graded zero) so completion counts (`0/11` to `11/11`) stay accurate.

### Live Lab Floor Dashboard & Non-Linear Grader
- **Instant Bench Entry Dock:** Pinned bottom quick-add input for rapid roll-call entry with auto-assigned serial numbers.
- **Inline Quick-Grade Popups:** Tap any of the 11 color-coded geometric rubric icons directly on a student's dashboard card to assign marks from an anchored min-to-max color-coded tactile keypad without leaving the dashboard.
- **Next-to-Evaluate Frontier Indicator:** Highlights the next ungraded rubric slot in signal Vermilion so examiners can see each student's stage at a glance.
- **Floor Triage Filters & Live Search:** Filter by `ALL`, `PENDING`, `EXP 1`, `EXP 2`, `VIVA`, or `RECORD`, search by name or roll number, and switch between **Detailed Cards** and **Compact At-a-Glance Ledger** view.
- **Non-Linear Student Grader:** Jump between students via `PREV` / `NEXT` or the student switcher dropdown, switch freely between `EXP 1`, `EXP 2`, and `RECORD` tabs, and return instantly via the pinned bottom `DASHBOARD` bar.
- **Lab Ergonomics:** `FLAG_KEEP_SCREEN_ON` keeps the display awake on the active Exam Dashboard; toggle Dark / Light instrument themes anytime.

### Single-Page A4 Vector PDF Export (5 Templates)
Powered by Android's native `android.graphics.pdf.PdfDocument` and shared via `FileProvider` (zero network or storage permissions required):
1. **Official DHSE Summary Sheet** (Portrait A4 — Sl. No, Name, Exp 1, Exp 2, Record, Total /40, Marks in Words)
2. **Full 11-Slot Audit Matrix** (Landscape A4 — all 11 individual rubric slots + totals)
3. **Exam-Floor Compact Ledger** (Portrait A4 — high-density multi-column sheet for large batches)
4. **Examiner Sign-Off Roster** (Portrait A4 — totals + verification/signature columns)
5. **Dual-Examiner Split Audit** (Landscape A4 — Internal / External examiner audit columns)

All templates dynamically scale typography and row height to fit batches on a single A4 page with batch metrics footer and dual examiner signature blocks.

---

## Installation (GitHub Releases)

1. Open the [**Releases**](../../releases) page of this repository.
2. Download the latest `physics-practical-v*-release.apk` (recommended) and optionally `SHA256SUMS.txt` to verify integrity.
3. On your Android device (Android 7.0 / API 24 or higher), open the downloaded `.apk` and allow installation from your browser/files app if prompted.

> **Verify APK checksum (optional):**
> ```bash
> sha256sum -c SHA256SUMS.txt
> ```

---

## Tech Stack & Build Environment

| Component | Version |
| :--- | :--- |
| **Language** | Kotlin `2.4.21` |
| **UI Toolkit** | Jetpack Compose (`foundation` + `ui`, BOM `2024.09.00`, zero Material 3) |
| **Persistence** | Room SQLite `2.7.0` with KSP `2.3.14` & Kotlin Coroutines / Flow |
| **Android Gradle Plugin** | `9.1.1` |
| **Gradle Wrapper** | `9.3.1` |
| **JDK** | JDK `21` (Temurin; minimum JDK 17) |
| **Compile / Target / Min SDK** | `compileSdk 36.1` (`platforms;android-36.1`) / `targetSdk 36` / `minSdk 24` |
| **Unit Testing** | JUnit 4 + Robolectric `4.16.1` + Kotlin Coroutines Test |

---

## Local Development

### Prerequisites
- **JDK 21** (or JDK 17+)
- **Android SDK** with `platforms;android-36.1`, `build-tools;36.1.0` (or `36.0.0`), and `platform-tools`

### Run Unit Tests
```bash
./gradlew :app:testDebugUnitTest
```

### Build Debug APK
Ensure `debug.keystore` exists in the repository root (or decode `debug.keystore.base64`):
```bash
base64 -d debug.keystore.base64 > debug.keystore
./gradlew :app:assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk` (also copied to `Generated APKs/`).

### Build Signed Release APK Locally
Generate a persistent upload keystore once (keep it private and **never** commit it to Git):
```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA -keysize 2048 \
  -validity 10000
```
Build the signed release APK by providing environment variables:
```bash
KEYSTORE_PATH="$(pwd)/my-upload-key.jks" \
STORE_PASSWORD="your-store-password" \
KEY_PASSWORD="your-key-password" \
./gradlew :app:assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk`.

---

## GitHub Actions CI/CD & Publishing Releases

This repository includes two ready-to-use GitHub Actions workflows tested for **JDK 21**, **Gradle 9.3.1**, **AGP 9.1.1**, and **Android SDK 36.1**:

1. **`.github/workflows/android-ci.yml`** — Runs on every push/PR to `main`/`master` and on manual dispatch. Runs JVM/Robolectric unit tests, builds both **Debug** and **Release** APKs, calculates SHA-256 checksums, and uploads them as workflow artifacts.
2. **`.github/workflows/release.yml`** — Runs on pushing a version tag (`v*`, e.g., `v1.0.0`) or via manual `workflow_dispatch`. Builds & tests both APKs, generates `SHA256SUMS.txt`, and publishes a **GitHub Release** with attached versioned APKs and auto-generated release notes.

### Setting Up Persistent Release Signing on GitHub (Recommended)
By default, if signing secrets are not set, the workflows generate an ephemeral RSA-2048 keystore so builds succeed immediately with zero setup. However, **for seamless in-place APK upgrades across releases**, configure persistent signing secrets once:

1. Encode your `.jks` keystore (with alias `upload`) to base64:
   ```bash
   base64 -w 0 my-upload-key.jks > keystore.b64
   ```
   *(On macOS use `base64 -i my-upload-key.jks | tr -d '\n' > keystore.b64`.)*
2. In your GitHub repository, open **Settings → Secrets and variables → Actions → New repository secret** and add:
   - `RELEASE_KEYSTORE_BASE64`: contents of `keystore.b64`
   - `STORE_PASSWORD`: your keystore password
   - `KEY_PASSWORD`: your `upload` key password
3. Delete `keystore.b64` locally and store `my-upload-key.jks` safely in a password manager / encrypted backup.

### Cutting a New GitHub Release
1. Bump `versionCode` and `versionName` in `app/build.gradle.kts` and update `CHANGELOG.md`.
2. Commit and push to `main`:
   ```bash
   git add app/build.gradle.kts CHANGELOG.md
   git commit -m "chore: bump version to 1.0.0"
   git push origin main
   ```
3. Create and push a version tag:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
4. GitHub Actions will automatically run tests, sign and build both APKs, compute `SHA256SUMS.txt`, and publish the release under **Releases**.

---

## Privacy & Offline Guarantee
- **100% Offline:** All exam batches, student rosters, and rubric marks are stored strictly in the device's private Room SQLite database.
- **Zero Permissions Required:** Exported PDFs are written to app cache and shared via Android's `FileProvider` without requesting storage, camera, location, or network permissions.

---

## License
Distributed under the **MIT License**. See [`LICENSE`](LICENSE) for details.
