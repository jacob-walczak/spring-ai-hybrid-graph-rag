package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.context.assembler;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.MgetResponse;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Metadata;

import java.io.IOException;
import java.util.*;

@Component
public class ChunkFetcher {

    private final ElasticsearchClient client;

    public ChunkFetcher(ElasticsearchClient client) {
        this.client = client;
    }

    public List<Chunk> fetchByIds(Collection<String> chunkIds) throws IOException {
        if (chunkIds.isEmpty()) {
            return List.of();
        }

        MgetResponse<Map> response = client.mget(m -> m
                        .index("rag_chunks")
                        .ids(new ArrayList<>(chunkIds)),
                Map.class
        );

        List<Chunk> chunks = new ArrayList<>();

        for (var doc : response.docs()) {
            if (!doc.result().found()) {
                continue;
            }

            Map<String, Object> src = doc.result().source();

            String chunkId = (String) Objects.requireNonNull(src).get("chunk_id");
            String documentId = (String) src.get("document_id");
            String content = (String) src.get("content");
            int order = ((Number) src.getOrDefault("order", 0)).intValue();

            // ✅ ZACHOWUJEMY chunk_ref i całą semantyczną metadane
            Map<String, Object> meta = new HashMap<>(src);
            meta.remove("chunk_id");
            meta.remove("document_id");
            meta.remove("content");
            meta.remove("order");
            meta.remove("embedding");

            chunks.add(new Chunk(
                    chunkId,
                    documentId,
                    content,
                    order,
                    new Metadata(meta)
            ));
        }

        // kolejność dokumentowa (NIE ranking retrievalu)
        return chunks.stream()
                .sorted(Comparator.comparingInt(Chunk::order))
                .toList();
    }
}
