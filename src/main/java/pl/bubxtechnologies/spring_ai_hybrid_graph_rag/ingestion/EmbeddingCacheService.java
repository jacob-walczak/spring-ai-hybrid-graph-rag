package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ingestion;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EmbeddingCacheService {

    private static final String INDEX = "rag_chunks";

    private final ElasticsearchClient client;

    public Optional<float[]> findEmbeddingByHash(String contentHash) {
        try {
            SearchResponse<Map> response = client.search(s -> s
                            .index(INDEX)
                            .size(1)
                            .query(q -> q.term(t -> t.field("content_hash").value(contentHash))),
                    Map.class
            );

            if (response.hits().hits().isEmpty()) return Optional.empty();

            Map<String, Object> src = response.hits().hits().getFirst().source();
            if (src == null) return Optional.empty();

            Object embObj = src.get("embedding");
            if (!(embObj instanceof List<?> list) || list.isEmpty()) return Optional.empty();

            float[] embedding = new float[list.size()];
            for (int i = 0; i < list.size(); i++) {
                Object v = list.get(i);
                if (v instanceof Number n) embedding[i] = n.floatValue();
                else embedding[i] = 0.0f;
            }

            return Optional.of(embedding);

        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public void storeEmbedding(String chunkId, String contentHash, float[] embedding) {
        try {
            client.update(u -> u
                            .index(INDEX)
                            .id(chunkId)
                            .doc(Map.of(
                                    "embedding", embedding,
                                    "content_hash", contentHash
                            )),
                    Map.class
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to store embedding", e);
        }
    }
}
