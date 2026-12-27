package com.vmapps.cardstudio.core.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class DataFieldDef(
    val key: String,
    val label: String,
    val type: FieldType = FieldType.TEXT,
    val required: Boolean = false,
    val isIdField: Boolean = false,
    val maxRecommendedChars: Int = 40
)

@Serializable
data class CardRecord(
    val recordId: String = UUID.randomUUID().toString(),
    val uniqueKey: String = "",
    val values: Map<String, String> = emptyMap(),
    val photoKey: String? = null,
    val excluded: Boolean = false
)

enum class ValidationIssueType {
    MISSING_REQUIRED,
    DUPLICATE_ID,
    MISSING_PHOTO,
    OVERFLOW_RISK
}

data class ValidationIssue(
    val rowIndex: Int,
    val recordId: String,
    val type: ValidationIssueType,
    val fieldKey: String,
    val detail: String
)

data class ValidationSummary(
    val totalRows: Int,
    val validRows: Int,
    val errorRows: Int,
    val duplicateCount: Int,
    val missingPhotoCount: Int,
    val issues: List<ValidationIssue>,
    val issuesByRecordId: Map<String, List<ValidationIssue>>
)

data class ParsedTable(
    val headers: List<String>,
    val rows: List<List<String>>
)
