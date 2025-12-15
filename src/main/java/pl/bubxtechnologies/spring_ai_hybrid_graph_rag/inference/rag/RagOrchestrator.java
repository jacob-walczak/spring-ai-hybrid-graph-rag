package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * W praktyce:
 * tu dodasz logging
 * metrics
 * retry / fallback
 * REST / GraphQL / messaging
 */
@Component
@RequiredArgsConstructor
public class RagOrchestrator {

    private final RagPipeline pipeline;

    public RagResponse answer(String query) {
        try {
            return pipeline.run(query);
        } catch (Exception e) {
            throw new RuntimeException("RAG pipeline failed", e);
        }
    }
}
