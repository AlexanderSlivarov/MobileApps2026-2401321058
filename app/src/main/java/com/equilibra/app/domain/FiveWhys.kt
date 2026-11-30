package com.equilibra.app.domain

import com.equilibra.app.data.local.entity.FindingEntity
import com.equilibra.app.data.local.entity.FindingType

/** The "5 Whys" technique, kept free of Android classes so it can be unit-tested. */
object FiveWhys {
    /**
     * The deepest answer reached: the last "Why?" that was filled in. Null when no answer
     * was given yet.
     */
    fun rootCause(whys: List<String>): String? = whys.lastOrNull { it.isNotBlank() }?.trim()

    /** How many problems already have at least one "Why?" answer. */
    fun countAnalyzed(findings: List<FindingEntity>): Int =
        findings.count { it.type == FindingType.PROBLEM && rootCause(it.whys) != null }
}
