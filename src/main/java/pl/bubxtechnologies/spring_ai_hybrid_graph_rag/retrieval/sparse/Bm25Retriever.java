package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.sparse;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRetrievalConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.fusion.ScoredChunk;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class Bm25Retriever {

    private final ElasticsearchClient client;
    private final Bm25QueryBuilder queryBuilder;
    private final RagRetrievalConfig ragRetrievalConfig;

    public List<ScoredChunk> retrieve(String query) throws IOException {

        var response = client.search(s -> s
                        .index("rag_chunks")
                        .size(ragRetrievalConfig.getBm25TopK())
                        .query(queryBuilder.build(query)),
                Object.class
        );

        List<ScoredChunk> results = new ArrayList<>();
        int rank = 1;

        for (var hit : response.hits().hits()) {
            String chunkId = hit.id();
            results.add(new ScoredChunk(chunkId, rank++));
        }

        return results;
    }
}
