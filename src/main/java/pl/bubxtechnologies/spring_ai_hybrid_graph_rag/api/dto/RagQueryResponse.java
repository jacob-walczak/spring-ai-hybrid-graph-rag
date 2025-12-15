package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class RagQueryResponse {

    private final String query;
    private final List<ContextChunk> context;

    public record ContextChunk(String chunkId,
                               String content,
                               String documentId) { }
}

