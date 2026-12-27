# VM CardStudio (`वीएम कार्डस्टूडियो`)

Offline-first Android app (`Kotlin` + `Jetpack Compose` + `Material 3`) for bulk-generating institutional ID cards, certificates, marksheets, and visitor passes via Template + Excel/CSV Mail Merge.

- **Package ID**: `com.vmapps.cardstudio`
- **Version**: `0.7.0` (`versionCode = 7`, Phase 7 — Release)
- **ABI Split**: `arm64-v8a`
- **Languages**: Hindi (default) & English (`1:1` string parity)
- **Region**: India (`DD/MM/YYYY`, `Asia/Kolkata`, `mm`)
- **Restrictions**: No government ID templates (Aadhaar, PAN, Voter ID, Passport, Driving Licence) or government emblems.

## Implemented Phases
1. **Foundation (`v0.1.0`)** — 4-layer VM Design System, mm/px converter (`CR80 @ 300 DPI = 1011 × 638 px`), project storage, document setup, background import.
2. **Editor (`v0.2.0`)** — 14 element types, text/box styling, layers, lock, undo/redo, `.vmcard` single-file template export/import.
3. **Data (`v0.3.0`)** — `.xlsx` / CSV generation & import, column mapping, validation preview, `"0012"` ID preservation, case-insensitive photo matching.
4. **Core Export (`v0.4.0`)** — Native `PdfDocument` / `StaticLayout` Devanagari shaping, imposition (`50 CR80` on `5 A4` pages), duplex mirroring, PNG/JPG ZIP export.
5. **Advanced Documents (`v0.5.0`)** — Marksheet engine, conditional styles, issue register, auto serials, offline QR notes, 5 generic starter templates.
6. **Extra Formats (`v0.6.0`)** — `WebP`, offline `SVG`, and offline `HTML` exports with editable-format warning banner.
7. **Release (`v0.7.0`)** — Full JSON backup/restore with preview, erase-all with confirmation, stray `MainActivity.kt` bug fix, 500-record scale JUnit test.

## Build APK (GitHub Actions — Recommended)
1. Push this repo to GitHub.
2. Open the **Actions** tab and run the **Build APK** workflow.
3. For signed release builds, set repository secrets: `VM_KEYSTORE_PATH`, `VM_KEYSTORE_PASSWORD`, `VM_KEY_ALIAS`, `VM_KEY_PASSWORD` (keep release keys strictly outside public repos).
4. Download the generated `arm64-v8a` APK artifact.

## Build Locally (Android Studio)
1. Open the `vm-card-studio` folder in Android Studio (JDK 17, Android SDK 35).
2. Run unit tests: `./gradlew testDebugUnitTest`
3. Build debug APK: `./gradlew assembleDebug`

> **Note**: No APK is pre-built inside the source ZIP; build it via GitHub Actions or Android Studio.
