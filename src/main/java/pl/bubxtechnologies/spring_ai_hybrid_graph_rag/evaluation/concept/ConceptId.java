package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept;

import lombok.NonNull;

/**
 * Logical knowledge concept used for evaluation.
 * Examples:
 * - AI_MODEL_API
 * - TOOL_CALLING_API
 * - VECTOR_STORE_API
 */
public record ConceptId(String value) {

    public static ConceptId of(String value) {
        return new ConceptId(value.toUpperCase());
    }

    @Override
    @NonNull
    public String toString() {
        return value;
    }
}
