package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept.ConceptEvaluator;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept.ConceptId;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag.RagPipeline;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.util.Timer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Runs retrieval evaluation using CONCEPT-LEVEL relevance.
 * A hit occurs when ANY retrieved chunk maps to
 * ANY of the expected logical concepts.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EvaluationRunner {

    private final RagPipeline pipeline;
    private final ConceptEvaluator conceptEvaluator;

    /**
     * Evaluate a single query.
     *
     * @param sample evaluation sample (query + expected concepts)
     * @param topK   how many chunks are considered
     */
    public EvalMetrics evaluate(EvalSample sample, int topK) throws Exception {

        // ─────────────────────────────────────────────────────────────
        // 1. Run RAG pipeline
        // ─────────────────────────────────────────────────────────────
        Timer timer = Timer.start();

        var response = pipeline.run(sample.query());

        long latencyMs = timer.elapsedMs();

        // ─────────────────────────────────────────────────────────────
        // 2. Extract ranked chunk stableIds
        // ─────────────────────────────────────────────────────────────
        List<String> rankedChunkIds = response.context().stream()
                .limit(topK)
                .map(Chunk::stableId)
                .toList();

        Set<ConceptId> relevantConcepts = sample.relevantConcepts();

        // ─────────────────────────────────────────────────────────────
        // 3. Compute metrics (CONCEPT-LEVEL)
        // ─────────────────────────────────────────────────────────────
        double recall = computeRecall(rankedChunkIds, relevantConcepts);
        double precision = computePrecision(rankedChunkIds, relevantConcepts);
        double mrr = computeMrr(rankedChunkIds, relevantConcepts);
        double ndcg = computeNdcg(rankedChunkIds, relevantConcepts, topK);

        // ─────────────────────────────────────────────────────────────
        // 4. Logging (extremely important during research)
        // ─────────────────────────────────────────────────────────────
        log.info("[EVAL][QUERY] {}", sample.query());
        log.info("[EVAL][RANKED_CHUNKS] {}", rankedChunkIds);
        log.info("[EVAL][RANKED_CONCEPTS] {}",
                conceptEvaluator.rankedConcepts(rankedChunkIds));
        log.info("[EVAL][RELEVANT_CONCEPTS] {}", relevantConcepts);
        log.info(
                "[EVAL][METRICS] recall@{}={} precision@{}={} mrr@{}={} ndcg@{}={} latency={}ms",
                topK, recall,
                topK, precision,
                topK, mrr,
                topK, ndcg,
                latencyMs
        );

        return new EvalMetrics(
                recall,
                precision,
                mrr,
                ndcg,
                latencyMs
        );
    }

    /* ============================================================
     * Metric implementations (CONCEPT AWARE)
     * ============================================================ */

    /**
     * Recall@K:
     * How many of the expected CONCEPTS
     * appear at least once in top-K chunks.
     */
    private double computeRecall(
            List<String> rankedChunkIds,
            Set<ConceptId> relevantConcepts
    ) {
        if (relevantConcepts.isEmpty()) return 0.0;

        long hitConcepts = relevantConcepts.stream()
                .filter(concept ->
                        rankedChunkIds.stream().anyMatch(
                                chunkId ->
                                        conceptEvaluator.isHit(
                                                chunkId,
                                                Set.of(concept)
                                        )
                        )
                )
                .count();

        return (double) hitConcepts / relevantConcepts.size();
    }

    /**
     * Precision@K:
     * How many retrieved chunks are relevant
     * to ANY expected concept.
     * Diagnostic only.
     */
    private double computePrecision(
            List<String> rankedChunkIds,
            Set<ConceptId> relevantConcepts
    ) {
        if (rankedChunkIds.isEmpty()) return 0.0;

        long relevantChunks = rankedChunkIds.stream()
                .filter(chunkId ->
                        conceptEvaluator.isHit(chunkId, relevantConcepts)
                )
                .count();

        return (double) relevantChunks / rankedChunkIds.size();
    }

    /**
     * MRR@K:
     * Reciprocal rank of the FIRST chunk
     * that satisfies ANY expected concept.
     */
    private double computeMrr(
            List<String> rankedChunkIds,
            Set<ConceptId> relevantConcepts
    ) {
        for (int i = 0; i < rankedChunkIds.size(); i++) {
            if (conceptEvaluator.isHit(
                    rankedChunkIds.get(i),
                    relevantConcepts
            )) {
                return 1.0 / (i + 1);
            }
        }
        return 0.0;
    }

    /**
     * nDCG@K with binary relevance on CONCEPT match.
     */
    private double computeNdcg(
            List<String> rankedChunkIds,
            Set<ConceptId> relevantConcepts,
            int k
    ) {
        if (relevantConcepts.isEmpty()) return 0.0;

        Set<ConceptId> alreadyCounted = new HashSet<>();
        double dcg = 0.0;

        for (int i = 0; i < rankedChunkIds.size(); i++) {
            String chunkId = rankedChunkIds.get(i);

            for (ConceptId concept : relevantConcepts) {
                if (!alreadyCounted.contains(concept)
                        && conceptEvaluator.isHit(chunkId, Set.of(concept))) {

                    int rank = i + 1;
                    dcg += 1.0 / log2(rank + 1);
                    alreadyCounted.add(concept);
                    break; // jeden concept per chunk max
                }
            }
        }

        // Ideal DCG: all concepts hit in perfect order
        double idcg = 0.0;
        int idealHits = Math.min(relevantConcepts.size(), k);

        for (int i = 0; i < idealHits; i++) {
            int rank = i + 1;
            idcg += 1.0 / log2(rank + 1);
        }

        return idcg == 0.0 ? 0.0 : dcg / idcg;
    }

    private double log2(double x) {
        return Math.log(x) / Math.log(2);
    }
}
