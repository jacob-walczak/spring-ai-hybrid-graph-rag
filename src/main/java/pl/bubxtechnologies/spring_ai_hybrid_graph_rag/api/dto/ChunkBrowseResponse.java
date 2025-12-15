package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto;

import java.util.List;

public record ChunkBrowseResponse(
        long total,
        List<ChunkItem> items
) {

    public record ChunkItem(
            String chunkId,
            String documentId,
            String kind,
            String preview
    ) {}
}

