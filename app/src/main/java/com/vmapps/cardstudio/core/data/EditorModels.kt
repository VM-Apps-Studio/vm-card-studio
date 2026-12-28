package com.vmapps.cardstudio.core.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ElementType {
    STATIC_TEXT,
    DYNAMIC_FIELD,
    LABEL_VALUE,
    LOGO,
    SEAL,
    SIGNATURE,
    PHOTO,
    QR_CODE,
    BARCODE_128,
    AUTO_SERIAL,
    ISSUE_DATE,
    TABLE,
    LINE,
    RECTANGLE
}

@Serializable
enum class HorizontalAlign {
    START,
    CENTER,
    END,
    JUSTIFY
}

@Serializable
enum class VerticalAlign {
    TOP,
    CENTER,
    BOTTOM
}

@Serializable
enum class OverflowMode {
    SHRINK_TO_FIT,
    WRAP_LINES,
    FLAG_OVERFLOW
}

@Serializable
enum class PhotoShape {
    RECTANGLE,
    ROUNDED,
    CIRCLE
}

@Serializable
enum class FieldType {
    TEXT,
    NUMBER,
    DATE,
    DROPDOWN,
    IMAGE
}

@Serializable
data class TextStyleConfig(
    val fontFamily: String = "sans",
    val fontSizePt: Float = 9f,
    val colorHex: String = "#14161A",
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val horizontalAlign: HorizontalAlign = HorizontalAlign.START,
    val verticalAlign: VerticalAlign = VerticalAlign.CENTER,
    val lineSpacing: Float = 1.2f,
    val letterSpacing: Float = 0f,
    val overflowMode: OverflowMode = OverflowMode.SHRINK_TO_FIT,
    val minFontSizePt: Float = 5f,
    val maxLines: Int = 2,
    val curveAngleDeg: Float = 0f
)

@Serializable
data class BoxStyleConfig(
    val borderEnabled: Boolean = false,
    val borderWidthMm: Double = 0.25,
    val borderColorHex: String = "#14161A",
    val borderStyle: String = "solid",
    val radiusMm: Double = 0.0,
    val fillEnabled: Boolean = false,
    val fillColorHex: String = "#EEF0F4",
    val opacity: Float = 1f,
    val paddingMm: Double = 1.0
)

@Serializable
data class FieldMeta(
    val key: String = "",
    val label: String = "",
    val type: FieldType = FieldType.TEXT,
    val required: Boolean = false,
    val defaultValue: String = "",
    val format: String = ""
)

@Serializable
data class ConditionalStyleRule(
    val equalsValue: String,
    val textColorHex: String? = null,
    val fillColorHex: String? = null,
    val bold: Boolean? = null
)


@Serializable
data class CellSpan(
    val row: Int,
    val col: Int,
    val rowSpan: Int = 1,
    val colSpan: Int = 1
)

@Serializable
data class TableConfig(
    val rows: Int = 4,
    val cols: Int = 3,
    val headerRow: Boolean = true,
    val borderEnabled: Boolean = true,
    val borderColorHex: String = "#14161A",
    val headerBgHex: String = "#EEF0F4",
    val cells: List<List<String>> = listOf(
        listOf("Subject", "Max", "Obtained"),
        listOf("Hindi", "100", "{{hindi}}"),
        listOf("English", "100", "{{english}}"),
        listOf("Math", "100", "{{math}}")
    ),
    val colWeights: List<Float> = listOf(2f, 1f, 1f),
    val rowWeights: List<Float> = listOf(1f, 1f, 1f, 1f),
    val cellAlign: HorizontalAlign = HorizontalAlign.CENTER,
    val spans: List<CellSpan> = emptyList(),
    val selectedRow: Int = 0,
    val selectedCol: Int = 0
)

@Serializable
data class CardElement(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: ElementType,
    val xMm: Double = 6.0,
    val yMm: Double = 6.0,
    val widthMm: Double = 32.0,
    val heightMm: Double = 8.0,
    val rotationDeg: Float = 0f,
    val zIndex: Int = 0,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val text: String = "",
    val labelPrefix: String = "",
    val textStyle: TextStyleConfig = TextStyleConfig(),
    val boxStyle: BoxStyleConfig = BoxStyleConfig(),
    val photoShape: PhotoShape = PhotoShape.ROUNDED,
    val fieldMeta: FieldMeta = FieldMeta(),
    val conditionalRules: List<ConditionalStyleRule> = emptyList(),
    val tableConfig: TableConfig? = null,
    val groupId: String? = null,
    val groupName: String? = null
)

@Serializable
data class TemplateBundle(
    val schemaVersion: Int = 1,
    val project: CardProject,
    val frontBackgroundBase64: String? = null,
    val frontBackgroundExt: String? = null,
    val backBackgroundBase64: String? = null,
    val backBackgroundExt: String? = null
)
