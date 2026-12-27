# ARCHITECTURE.md — VM CardStudio

- **Size Tier:** **M — Medium** (single Gradle module with strict feature + core package separation)
- **Design System:** 4-Layer Single Design System v1.0 + Locked VM Tonal Spec v1.0

## Folder Map
```text
app/src/main/java/com/vmapps/cardstudio/
├── VmCardStudioApp.kt             (Manual DI root)
├── MainActivity.kt                (Single Activity, Edge-to-Edge, 4-tab NavHost, Locale sync)
├── MainViewModel.kt               (Unified reactive StateFlow state + actions)
├── core/
│   ├── common/DateFormatUtils.kt  (DD/MM/YYYY, Asia/Kolkata)
│   ├── design/
│   │   ├── VmTokens.kt            (Layer 1: Exact colors, sizes, radii, spacing, motion)
│   │   ├── VmTheme.kt             (Light / Dark / AMOLED / 6 accents / Dynamic Color)
│   │   ├── VmInputs.kt            (Layer 2: Notched VmTextField, 44.dp VmCompactField, VmSearchField)
│   │   ├── VmButtons.kt           (Layer 2: 38.dp VmPrimaryButton, borderless VmSecondaryButton)
│   │   ├── VmSelection.kt         (Layer 2: 34.dp VmChip, VmSegmentedControl, VmSwitchRow)
│   │   ├── VmContainers.kt        (Layer 2: VmScreenScaffold, VmSectionCard, VmListRow, VmDialog)
│   │   └── VmPatterns.kt          (Layer 3: VmEditorSaveBar, VmStatusBanner, VmValidators)
│   ├── engine/
│   │   ├── UnitConverter.kt       (Pure mm ↔ px ↔ pt math)
│   │   ├── DocumentPresets.kt     (CR80, A4, A5 dimensions in mm)
│   │   └── BackgroundAnalyzer.kt  (Effective DPI + aspect ratio mismatch detection)
│   └── data/
│       ├── Models.kt              (CardProject, DocumentSetup, BackgroundConfig, AppPreferences)
│       ├── PreferencesRepository.kt (DataStore preferences, Hindi default)
│       ├── ProjectStorage.kt      (Atomic JSON writes + SAF image copy to private filesDir)
│       └── CardProjectRepository.kt (Single reactive source of truth)
└── features/                      (Layer 4: 0 raw widgets, 0 hardcoded colors)
    ├── home/HomeScreen.kt
    ├── setup/DocumentSetupScreen.kt
    ├── canvas/CanvasPreviewScreen.kt
    └── settings/SettingsScreen.kt
```

## Data Flow
`Screen (Compose)` → sends event → `MainViewModel` → `CardProjectRepository` / `PreferencesRepository` → `ProjectStorage` / `DataStore` → emits updated immutable `StateFlow` → recomposes UI.
