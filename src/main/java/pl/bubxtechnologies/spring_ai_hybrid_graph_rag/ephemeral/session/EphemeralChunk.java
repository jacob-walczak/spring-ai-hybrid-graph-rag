package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session;

import java.util.Map;

public record EphemeralChunk(
        String chunkId,
        String documentId,
        String content,
        float[] embedding,
        Map<String, Object> metadata,
        int order
) {
    public String stableId() {
        return documentId + "#" + order;
    }
}

