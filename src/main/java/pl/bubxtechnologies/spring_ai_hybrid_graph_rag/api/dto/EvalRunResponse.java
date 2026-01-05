package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto;

import java.util.List;

public record EvalRunResponse(
        List<EvalResultItem> results,
        AggregateMetrics aggregate,
        int topK
) {

    public record EvalResultItem(
            String query,
            List<String> expectedConcepts,
            List<String> retrievedConcepts,
            List<ContextChunk> chunks,
            Metrics metrics
    ) {}

    public record ContextChunk(
            String chunkId,
            String documentId,
            String preview
    ) {}

    public record Metrics(
            double recall,
            double precision,
            double mrr,
            double ndcg,
            long latencyMs
    ) {}

    public record AggregateMetrics(
            double recallAvg,
            double precisionAvg,
            double mrrAvg,
            double ndcgAvg,
            long latencyAvg
    ) {}
}
