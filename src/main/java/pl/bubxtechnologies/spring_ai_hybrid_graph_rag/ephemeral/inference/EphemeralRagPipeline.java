package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.inference;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.retrieval.EphemeralRetriever;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session.EphemeralChunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session.EphemeralRagSession;

import java.util.List;

@Component
public class EphemeralRagPipeline {

    private final EmbeddingModel embeddingModel;
    private final EphemeralRetriever retriever = new EphemeralRetriever();

    public EphemeralRagPipeline(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public List<EphemeralChunk> run(
            String query,
            EphemeralRagSession session,
            int topK
    ) {
        return retriever.vectorSearch(
                embeddingModel.embed(query),
                session.chunks(),
                topK
        );
    }
}
