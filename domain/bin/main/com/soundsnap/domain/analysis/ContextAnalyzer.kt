package com.soundsnap.domain.analysis

import com.soundsnap.domain.model.ContextAnalysis

/**
 * FR-002: On-device NLP context analysis engine.
 *
 * Must return in <500ms for a 30-word segment and perform zero remote calls.
 */
interface ContextAnalyzer {
    suspend fun analyze(text: String, language: String): ContextAnalysis
}
