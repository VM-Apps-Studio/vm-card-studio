package com.vmapps.cardstudio.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Layer 1 — Single Source of Truth for ALL colors, sizes, radii, spacing, stroke, elevation, and motion.
 * Locked to VM Universal UI & Tonal Design System v1.0 (Zero-Range Spec).
 */
object VmTokens {

    object Palette {
        // Light 5-Layer Neutrals
        val LightCanvas = Color(0xFFF5F6F8)
        val LightSheetShell = Color(0xFFE7E9EE)
        val LightGroupCard = Color(0xFFEEF0F4)
        val LightElevatedInput = Color(0xFFFFFFFF)
        val LightUtilityControl = Color(0xFFE7E9EE)
        val LightOnSurface = Color(0xFF14161A)
        val LightOnSurfaceVariant = Color(0xFF5D636E)
        val LightOutline = Color(0xFF9AA0AA)
        val LightOutlineVariant = Color(0xFFD5D9E0)
        val LightError = Color(0xFFC5221F)
        val LightOnError = Color(0xFFFFFFFF)

        // Dark 5-Layer Neutrals (Neutral)
        val DarkCanvas = Color(0xFF0D0E10)
        val DarkSheetShell = Color(0xFF22242A)
        val DarkGroupCard = Color(0xFF1C1D22)
        val DarkElevatedInput = Color(0xFF2A2D34)
        val DarkUtilityControl = Color(0xFF22242A)
        val DarkOnSurface = Color(0xFFECEDF0)
        val DarkOnSurfaceVariant = Color(0xFF9FA4AE)
        val DarkOutline = Color(0xFF525660)
        val DarkOutlineVariant = Color(0xFF2E3138)
        val DarkError = Color(0xFFFF8A80)
        val DarkOnError = Color(0xFF4D0A0A)

        // AMOLED Pure Black Overrides
        val AmoledCanvas = Color(0xFF000000)
        val AmoledSheetShell = Color(0xFF1B1C1F)
        val AmoledGroupCard = Color(0xFF141416)
        val AmoledElevatedInput = Color(0xFF242529)
        val AmoledUtilityControl = Color(0xFF1B1C1F)

        // Warning tint (for DPI / aspect ratio alerts)
        val WarningLight = Color(0xFFC8640B)
        val WarningContainerLight = Color(0xFFFFEBD6)
        val WarningDark = Color(0xFFFF9F43)
        val WarningContainerDark = Color(0xFF3B2714)

        // Success tint (for Saved badge)
        val SuccessLight = Color(0xFF1A7A43)
        val SuccessContainerLight = Color(0xFFDDF5E6)
        val SuccessDark = Color(0xFF4AC97E)
        val SuccessContainerDark = Color(0xFF163322)
    }

    enum class Accent(
        val key: String,
        val lightPrimary: Color,
        val lightContainer: Color,
        val lightOnContainer: Color,
        val darkPrimary: Color,
        val darkOnPrimary: Color,
        val darkContainer: Color,
        val darkOnContainer: Color
    ) {
        GREEN(
            key = "green",
            lightPrimary = Color(0xFF1A7A43),
            lightContainer = Color(0xFFDDF5E6),
            lightOnContainer = Color(0xFF0E532B),
            darkPrimary = Color(0xFF4AC97E),
            darkOnPrimary = Color(0xFF072916),
            darkContainer = Color(0xFF163322),
            darkOnContainer = Color(0xFF66DC96)
        ),
        BLUE(
            key = "blue",
            lightPrimary = Color(0xFF1D6FE2),
            lightContainer = Color(0xFFE1EEFF),
            lightOnContainer = Color(0xFF0E4FA8),
            darkPrimary = Color(0xFF4D9EFF),
            darkOnPrimary = Color(0xFF061B33),
            darkContainer = Color(0xFF172C47),
            darkOnContainer = Color(0xFF6EB0FF)
        ),
        TEAL(
            key = "teal",
            lightPrimary = Color(0xFF007B7B),
            lightContainer = Color(0xFFD8F3F2),
            lightOnContainer = Color(0xFF005252),
            darkPrimary = Color(0xFF3CC4C2),
            darkOnPrimary = Color(0xFF042626),
            darkContainer = Color(0xFF133333),
            darkOnContainer = Color(0xFF62D6D4)
        ),
        PURPLE(
            key = "purple",
            lightPrimary = Color(0xFF6B4EFF),
            lightContainer = Color(0xFFECE7FF),
            lightOnContainer = Color(0xFF452DB8),
            darkPrimary = Color(0xFF9C86FF),
            darkOnPrimary = Color(0xFF1F1254),
            darkContainer = Color(0xFF282047),
            darkOnContainer = Color(0xFFB5A3FF)
        ),
        SAFFRON(
            key = "saffron",
            lightPrimary = Color(0xFFC8640B),
            lightContainer = Color(0xFFFFEBD6),
            lightOnContainer = Color(0xFF873E00),
            darkPrimary = Color(0xFFFF9F43),
            darkOnPrimary = Color(0xFF381900),
            darkContainer = Color(0xFF3B2714),
            darkOnContainer = Color(0xFFFFB56B)
        ),
        ROSE(
            key = "rose",
            lightPrimary = Color(0xFFC92C63),
            lightContainer = Color(0xFFFFE3ED),
            lightOnContainer = Color(0xFF8A133F),
            darkPrimary = Color(0xFFFF6B9E),
            darkOnPrimary = Color(0xFF3D061B),
            darkContainer = Color(0xFF3D1A28),
            darkOnContainer = Color(0xFFFF8DB4)
        );

        companion object {
            fun fromKey(key: String): Accent =
                entries.firstOrNull { it.key == key } ?: GREEN
        }
    }

    object Space {
        val xxs = 2.dp
        val xs = 4.dp
        val sm = 8.dp
        val gap = 6.dp
        val cardGap = 10.dp
        val md = 12.dp
        val lg = 16.dp
        val xl = 20.dp
        val xxl = 24.dp
        val rowDividerInset = 70.dp
    }

    object Radius {
        val sm = 8.dp
        val md = 12.dp
        val lg = 16.dp
        val xl = 24.dp
        val pill = 99.dp
    }

    object Size {
        val micro = 30.dp
        val handlePillW = 5.dp
        val handlePillH = 18.dp
        val handleCornerDot = 11.dp
        val handleTouchBox = 28.dp
        val handleOutset = 14.dp
        val denseChip = 32.dp
        val chip = 34.dp
        val iconBtn = 36.dp
        val primaryBtn = 38.dp
        val iconBadge = 40.dp
        val compactInput = 44.dp
        val touchTarget = 44.dp
        val switchWidth = 44.dp
        val switchHeight = 24.dp
        val switchThumb = 18.dp
        val iconSm = 16.dp
        val iconMd = 18.dp
        val iconLg = 22.dp
        val primaryBtnHPad = 24.dp
        val chipHPad = 14.dp
        val previewCardHeight = 180.dp
        val swatchSize = 36.dp
    }

    object Alpha {
        const val selectedPillLight = 0.16f
        const val selectedPillDark = 0.20f
        const val iconBadge = 0.14f
        const val divider = 0.30f
        const val focusBorder = 0.70f
        const val placeholder = 0.65f
        const val helper = 0.85f
        const val sectionHeader = 0.88f
    }

    object Stroke {
        val hairline = 1.dp
        val focus = 1.dp
        val cardGuide = 1.5.dp
    }

    object Elevation {
        val none = 0.dp
        val card = 0.5.dp
        val inputUnfocused = 0.5.dp
        val inputFocused = 1.5.dp
        val primaryBtn = 1.5.dp
    }

    object Motion {
        const val fastMs = 150
        const val normalMs = 220
        const val sheetMs = 280
    }
}
