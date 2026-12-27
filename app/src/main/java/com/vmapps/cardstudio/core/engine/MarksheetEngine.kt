package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.ConditionalStyleRule
import java.util.Locale

data class SubjectSpec(
    val key: String,
    val name: String,
    val maxMarks: Double = 50.0,
    val passMarks: Double = 17.0
)

data class GradeBand(
    val grade: String,
    val minPercent: Double
)

enum class PassRule {
    ALL_SUBJECTS_PASS,
    MIN_OVERALL_PERCENT
}

data class MarksheetResult(
    val totalObtained: Double,
    val totalMax: Double,
    val percentage: Double,
    val formattedPercentage: String,
    val grade: String,
    val status: String,
    val absentSubjects: List<String>,
    val errors: List<String>
)

/**
 * Pure Kotlin marksheet calculator & conditional style evaluator.
 * - `45/50` and `30/50` -> `totalObtained = 75.0`, `totalMax = 100.0`, `formattedPercentage = "75.00%"`.
 * - Absent ("AB"/"A"/blank) is NOT counted as zero unless `treatAbsentAsZero = true`.
 * - Marks exceeding `maxMarks` are always reported as errors.
 */
object MarksheetEngine {

    val DEFAULT_GRADE_BANDS = listOf(
        GradeBand("A+", 90.0),
        GradeBand("A", 75.0),
        GradeBand("B", 60.0),
        GradeBand("C", 45.0),
        GradeBand("D", 33.0),
        GradeBand("F", 0.0)
    )

    fun calculate(
        subjects: List<SubjectSpec>,
        rawMarks: Map<String, String>,
        gradeBands: List<GradeBand> = DEFAULT_GRADE_BANDS,
        passRule: PassRule = PassRule.ALL_SUBJECTS_PASS,
        minOverallPercent: Double = 33.0,
        treatAbsentAsZero: Boolean = false
    ): MarksheetResult {
        var obtainedSum = 0.0
        var maxSum = 0.0
        var allPassed = true
        val absent = mutableListOf<String>()
        val errors = mutableListOf<String>()

        subjects.forEach { subj ->
            val raw = rawMarks[subj.key]?.trim().orEmpty()
            val isAbsent = raw.equals("AB", true) || raw.equals("A", true) || raw.isEmpty()

            if (isAbsent) {
                absent.add(subj.name)
                if (treatAbsentAsZero) {
                    maxSum += subj.maxMarks
                    allPassed = false
                } else {
                    allPassed = false
                }
                return@forEach
            }

            val score = raw.toDoubleOrNull()
            if (score == null || score < 0.0) {
                errors.add("${subj.name}: Invalid mark '$raw'")
                allPassed = false
                return@forEach
            }
            if (score > subj.maxMarks) {
                errors.add("${subj.name}: $score exceeds max ${subj.maxMarks}")
            }
            obtainedSum += score
            maxSum += subj.maxMarks
            if (score < subj.passMarks) allPassed = false
        }

        val pct = if (maxSum > 0.0) (obtainedSum / maxSum) * 100.0 else 0.0
        val pctFormatted = String.format(Locale.ENGLISH, "%.2f%%", pct)
        val sortedBands = gradeBands.sortedByDescending { it.minPercent }
        val grade = sortedBands.firstOrNull { pct >= it.minPercent }?.grade ?: "F"

        val passed = when (passRule) {
            PassRule.ALL_SUBJECTS_PASS -> allPassed && errors.isEmpty()
            PassRule.MIN_OVERALL_PERCENT -> pct >= minOverallPercent && errors.isEmpty()
        }

        return MarksheetResult(
            totalObtained = obtainedSum,
            totalMax = maxSum,
            percentage = pct,
            formattedPercentage = pctFormatted,
            grade = grade,
            status = if (passed) "Pass" else "Fail",
            absentSubjects = absent,
            errors = errors
        )
    }

    /** Matches conditional style rules (e.g. "Fail" -> red text). */
    fun resolveConditionalStyle(
        value: String,
        rules: List<ConditionalStyleRule>
    ): ConditionalStyleRule? =
        rules.firstOrNull { it.equalsValue.equals(value.trim(), ignoreCase = true) }
}
