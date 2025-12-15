package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation;

import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept.ConceptId;

import java.util.Set;

/**
 * One evaluation query with expected relevant CONCEPTS.
 */
public record EvalSample(
        String query,
        Set<ConceptId> relevantConcepts
) {
}
