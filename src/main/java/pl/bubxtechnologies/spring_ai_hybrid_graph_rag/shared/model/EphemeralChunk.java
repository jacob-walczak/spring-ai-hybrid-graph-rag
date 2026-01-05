package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model;

import java.util.Map;

record EphemeralChunk(
        String chunkId,
        String documentId,
        String content,
        Map<String,Object> metadata,
        float[] embedding
) {}

