package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.model;

public record DocUnit(
        int ordinal,
        DocUnitType type,
        String text,
        String anchor,       // np. "_embeddingmodel" albo "concept-rag"
        String sectionPath   // np. "Embeddings Model API / API Overview / EmbeddingModel"
) {}

