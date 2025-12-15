package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model;

public record Chunk(
        String id,
        String documentId,
        String content,
        int order,
        Metadata metadata
) {

    public String stableId() {
        return (String) metadata.get("chunk_ref");
    }
}
