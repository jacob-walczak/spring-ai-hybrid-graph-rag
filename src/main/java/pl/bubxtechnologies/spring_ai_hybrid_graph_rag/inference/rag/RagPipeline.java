package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagGraphConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRerankConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRetrievalConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.context.assembler.ChunkFetcher;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.graph.expansion.ExpansionPolicy;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.graph.expansion.GraphExpander;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.graph.model.RelationTypes;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.rerank.crossencoder.RerankRequest;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.rerank.crossencoder.RerankResult;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.rerank.crossencoder.Reranker;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.dense.VectorRetriever;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.fusion.FusionResult;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.fusion.RankFusion;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.fusion.ScoredChunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.sparse.Bm25Retriever;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Component
@RequiredArgsConstructor
public class RagPipeline {


    private final Bm25Retriever bm25Retriever;
    private final VectorRetriever vectorRetriever;
    private final RankFusion rankFusion;
    private final GraphExpander graphExpander;
    private final ChunkFetcher chunkFetcher;
    private final Reranker llmReranker;

    private final RagRetrievalConfig ragRetrievalConfig;
    private final RagGraphConfig ragGraphConfig;
    private final RagRerankConfig ragRerankConfig;

    public RagResponse run(String query) throws Exception {
        log.info("[RAG][QUERY] {}", query);

        /* ============================================================
         * 1. Sparse + Dense retrieval
         * ============================================================ */
        List<ScoredChunk> bm25Results = bm25Retriever.retrieve(query);
        List<ScoredChunk> vectorResults = vectorRetriever.retrieve(query);

        log.info("[RAG][RETRIEVAL] bm25={} vector={}", bm25Results.size(), vectorResults.size());

        /* ============================================================
         * 2. Rank fusion (RRF)
         * ============================================================ */
        List<FusionResult> fused = rankFusion.fuse(
                bm25Results,
                vectorResults,
                ragRetrievalConfig.getFusedTopN()
        );

        log.info("[RAG][FUSION] fusedTopN={}", fused.size());

        if (fused.isEmpty()) {
            return new RagResponse(query, List.of());
        }

        /* ============================================================
         * 3. Zapamiętaj ranking z retrieval (seed rank)
         * ============================================================ */
        Map<String, Integer> retrievalRank = IntStream.range(0, fused.size())
                .boxed()
                .collect(Collectors.toMap(
                        i -> fused.get(i).chunkId(),
                        i -> i
                ));

        Set<String> seedChunkIds = fused.stream()
                .map(FusionResult::chunkId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        /* ============================================================
         * 4. Graph expansion
         * ============================================================ */
        Set<String> expandedChunkIds;

        if (ragGraphConfig.isEnabled()) {
            ExpansionPolicy policy = new ExpansionPolicy(
                    ragGraphConfig.getMaxHops(),
                    Set.of(
                            RelationTypes.NEXT,
                            RelationTypes.PREVIOUS,
                            RelationTypes.REFERENCES,
                            RelationTypes.IMPLEMENTS
                    ),
                    ragGraphConfig.getMaxExpandedNodes()
            );
            expandedChunkIds = graphExpander.expand(seedChunkIds, policy);
        } else {
            expandedChunkIds = seedChunkIds;
        }

        log.info("[RAG][GRAPH] enabled={} hops={} expanded={}",
                ragGraphConfig.isEnabled(),
                ragGraphConfig.getMaxHops(),
                expandedChunkIds.size()
        );

        /* ============================================================
         * 5. Fetch chunk content (ES)
         * ============================================================ */
        List<Chunk> chunks = chunkFetcher.fetchByIds(expandedChunkIds);

        /* ============================================================
         * 6. Przywróć ranking po fetch + graph
         * ============================================================ */
        List<Chunk> rankedChunks = chunks.stream()
                .sorted(Comparator.comparingInt(
                        c -> retrievalRank.getOrDefault(c.id(), Integer.MAX_VALUE)
                ))
                .limit(ragRerankConfig.getPreRankChunkLimit())
                .toList();

        /* ============================================================
         * 7. Reranking (opcjonalnie, z fallbackiem)
         * ============================================================ */
        List<Chunk> finalContext;

        if (ragRerankConfig.isEnabled()) {
            try {
                log.info("[RAG][RERANK] enabled=true inputChunks={}", rankedChunks.size());

                List<RerankResult> reranked = llmReranker.rerank(new RerankRequest(query, rankedChunks));

                Map<String, Chunk> byId = rankedChunks.stream()
                        .collect(Collectors.toMap(Chunk::id, c -> c));

                finalContext = reranked.stream()
                        .map(r -> byId.get(r.chunkId()))
                        .filter(Objects::nonNull)
                        .limit(ragRerankConfig.getTopK())
                        .toList();

            } catch (Exception e) {
                // 🔥 klucz: eval i runtime NIE MAJĄ padać przez reranker
                log.warn("[RAG][RERANK][FALLBACK] rerank failed, using retrieval ranking. cause={}", e.toString());
                finalContext = rankedChunks.stream()
                        .limit(ragRerankConfig.getTopK())
                        .toList();
            }
        } else {
            finalContext = rankedChunks.stream()
                    .limit(ragRerankConfig.getTopK())
                    .toList();
        }

        log.info("[RAG][FINAL] contextSize={}", finalContext.size());
        return new RagResponse(query, finalContext);
    }
}
