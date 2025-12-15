package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model;

public record Document(
        String id,
        String title,
        String framework,
        String version,
        String url
) {
}
