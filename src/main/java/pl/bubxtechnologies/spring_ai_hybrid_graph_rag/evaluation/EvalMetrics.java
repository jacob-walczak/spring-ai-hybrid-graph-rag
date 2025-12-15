package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation;

/**
 * Retrieval-level evaluation metrics.
 * All metrics are computed with binary relevance.
 */
public record EvalMetrics(
        double recallAtK,
        double precisionAtK,
        double mrrAtK,
        double ndcgAtK,
        long latencyMs
) {
}
