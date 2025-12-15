package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.rerank.crossencoder;

import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.List;

public record RerankRequest(String query,
                            List<Chunk> chunks) {
}