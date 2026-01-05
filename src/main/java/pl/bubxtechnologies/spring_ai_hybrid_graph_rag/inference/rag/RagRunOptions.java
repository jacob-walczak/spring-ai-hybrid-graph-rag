package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag;

public record RagRunOptions(
        boolean graphEnabled,
        boolean rerankEnabled,
        int fusedTopN,
        int preRankChunkLimit,
        int topK
) {}