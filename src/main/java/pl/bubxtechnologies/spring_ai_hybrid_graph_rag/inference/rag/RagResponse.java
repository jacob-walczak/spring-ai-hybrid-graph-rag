package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag;

import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.List;

public record RagResponse(String query,
                          List<Chunk> context) {
}
