package com.vmapps.cardstudio.core.data

import com.vmapps.cardstudio.core.engine.UnitConverter
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class PageSizePreset {
    CR80,
    A4,
    A5,
    CUSTOM
}

@Serializable
enum class Orientation {
    LANDSCAPE,
    PORTRAIT
}

@Serializable
enum class PageSide {
    FRONT,
    BACK
}

@Serializable
enum class BackgroundFitMode {
    FIT,
    FILL,
    STRETCH,
    CROP
}

@Serializable
data class BackgroundConfig(
    val localFileName: String? = null,
    val originalDisplayName: String? = null,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val fitMode: BackgroundFitMode = BackgroundFitMode.FILL,
    val opacity: Float = 1f,
    val locked: Boolean = true,
    val solidColorHex: String = "#FFFFFF"
) {
    val hasImage: Boolean get() = !localFileName.isNullOrBlank() && widthPx > 0 && heightPx > 0
}

@Serializable
data class DocumentSetup(
    val preset: PageSizePreset = PageSizePreset.CR80,
    val orientation: Orientation = Orientation.LANDSCAPE,
    val widthMm: Double = 85.6,
    val heightMm: Double = 54.0,
    val bleedMm: Double = 0.0,
    val safeMarginMm: Double = 3.0,
    val doubleSided: Boolean = false
) {
    val totalWidthMm: Double get() = widthMm + (bleedMm * 2.0)
    val totalHeightMm: Double get() = heightMm + (bleedMm * 2.0)
    val safeWidthMm: Double get() = (widthMm - (safeMarginMm * 2.0)).coerceAtLeast(0.0)
    val safeHeightMm: Double get() = (heightMm - (safeMarginMm * 2.0)).coerceAtLeast(0.0)

    fun widthPx(dpi: Int = UnitConverter.DEFAULT_PRINT_DPI): Int = UnitConverter.mmToPx(widthMm, dpi)
    fun heightPx(dpi: Int = UnitConverter.DEFAULT_PRINT_DPI): Int = UnitConverter.mmToPx(heightMm, dpi)
    fun totalWidthPx(dpi: Int = UnitConverter.DEFAULT_PRINT_DPI): Int = UnitConverter.mmToPx(totalWidthMm, dpi)
    fun totalHeightPx(dpi: Int = UnitConverter.DEFAULT_PRINT_DPI): Int = UnitConverter.mmToPx(totalHeightMm, dpi)
}

@Serializable
data class CardProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val setup: DocumentSetup = DocumentSetup(),
    val frontBackground: BackgroundConfig = BackgroundConfig(),
    val backBackground: BackgroundConfig = BackgroundConfig(),
    val frontElements: List<CardElement> = emptyList(),
    val backElements: List<CardElement> = emptyList(),
    val records: List<CardRecord> = emptyList(),
    val photoKeys: List<String> = emptyList(),
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
) {
    fun backgroundFor(side: PageSide): BackgroundConfig =
        when (side) {
            PageSide.FRONT -> frontBackground
            PageSide.BACK -> backBackground
        }

    fun withBackground(side: PageSide, config: BackgroundConfig): CardProject =
        when (side) {
            PageSide.FRONT -> copy(frontBackground = config.copy(locked = true), updatedAtEpochMs = System.currentTimeMillis())
            PageSide.BACK -> copy(backBackground = config.copy(locked = true), updatedAtEpochMs = System.currentTimeMillis())
        }

    fun elementsFor(side: PageSide): List<CardElement> =
        when (side) {
            PageSide.FRONT -> frontElements
            PageSide.BACK -> backElements
        }

    fun withElements(side: PageSide, elements: List<CardElement>): CardProject =
        when (side) {
            PageSide.FRONT -> copy(frontElements = elements, updatedAtEpochMs = System.currentTimeMillis())
            PageSide.BACK -> copy(backElements = elements, updatedAtEpochMs = System.currentTimeMillis())
        }
}

enum class SaveStatus {
    IDLE,
    SAVING,
    SAVED,
    UNSAVED,
    ERROR
}

data class AppPreferences(
    val languageCode: String = "hi",
    val themeModeKey: String = "system",
    val accentKey: String = "green",
    val amoledBlack: Boolean = false,
    val dynamicColor: Boolean = false,
    val authorityConfirmed: Boolean = false,
    val unitKey: String = "mm"
)
