package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.dense;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.search.Hit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRetrievalConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.fusion.ScoredChunk;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class VectorRetriever {

    private final ElasticsearchClient client;
    private final EmbeddingService embeddingService;
    private final RagRetrievalConfig ragRetrievalConfig;

    public List<ScoredChunk> retrieve(String query) throws IOException {

        List<Float> queryEmbedding = embeddingService.embedList(query);

        var response = client.search(s -> s
                        .index("rag_chunks")
                        .knn(knn -> knn
                                .field("embedding")
                                .queryVector(queryEmbedding)
                                .k(ragRetrievalConfig.getVectorTopK())
                                .numCandidates(ragRetrievalConfig.getVectorTopK() * 2
                                )
                        ),
                Object.class
        );

        List<ScoredChunk> results = new ArrayList<>();
        int rank = 1;

        for (Hit<Object> hit : response.hits().hits()) {
            results.add(new ScoredChunk(hit.id(), rank++));
        }

        return results;
    }
}
