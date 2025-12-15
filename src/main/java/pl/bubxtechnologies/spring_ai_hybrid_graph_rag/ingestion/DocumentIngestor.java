package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ingestion;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DocumentIngestor {

    private final ElasticsearchClient elasticsearchClient;

    public void ingest(List<Chunk> chunks) throws IOException {
        for (Chunk chunk : chunks) {

            Map<String, Object> doc = new HashMap<>();
            doc.put("chunk_id", chunk.id());
            doc.put("document_id", chunk.documentId());
            doc.put("content", chunk.content());
            doc.put("order", chunk.order());
            doc.putAll(chunk.metadata().asMap());

            elasticsearchClient.index(i -> i
                    .index("rag_chunks")
                    .id(chunk.id())
                    .document(doc)
            );
        }
    }
}
