package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ingestion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.dense.EmbeddingService;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.util.HashUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmbeddingIngestor {

    private final EmbeddingService embeddingService;
    private final EmbeddingCacheService cacheService;

    /**
     * Offline / batch embedding update with cache.
     */
    public void embedChunk(String chunkId, String content) {

        String contentHash = HashUtils.sha256(content);

        // 1️⃣ CACHE HIT
        var cached = cacheService.findEmbeddingByHash(contentHash);

        if (cached.isPresent()) {
            log.debug("[EMBED][CACHE_HIT] chunkId={}", chunkId);
            cacheService.storeEmbedding(chunkId, contentHash, cached.get());
            return;
        }

        log.debug("[EMBED][CACHE_MISS] chunkId={}", chunkId);

        // 2️⃣ CACHE MISS → compute
        float[] embedding = embeddingService.embed(content);

        // 3️⃣ store embedding + hash
        cacheService.storeEmbedding(chunkId, contentHash, embedding);


    }
}
