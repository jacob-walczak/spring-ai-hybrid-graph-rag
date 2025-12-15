package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.rerank.crossencoder;

import java.util.List;

public interface Reranker {
    List<RerankResult> rerank(RerankRequest request);
}