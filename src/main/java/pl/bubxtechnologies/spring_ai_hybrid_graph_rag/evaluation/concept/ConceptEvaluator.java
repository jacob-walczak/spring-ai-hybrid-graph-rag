package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Resolves ranked chunks into ranked concepts
 * and evaluates concept-level hits.
 */
@Component
public class ConceptEvaluator {

    private final ConceptRegistry registry;

    public ConceptEvaluator(ConceptRegistry registry) {
        this.registry = registry;
    }

    /**
     * Returns ordered list of concepts appearing in ranked chunks.
     * Order is preserved, duplicates removed.
     */
    public List<ConceptId> rankedConcepts(List<String> rankedChunkIds) {

        return rankedChunkIds.stream()
                .flatMap(chunkId -> registry.conceptsForChunk(chunkId).stream())
                .distinct()
                .toList();
    }

    public boolean isHit(String chunkId, Set<ConceptId> relevantConcepts) {
        return registry.conceptsForChunk(chunkId)
                .stream()
                .anyMatch(relevantConcepts::contains);
    }
}
