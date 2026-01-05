package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto;

import java.util.List;

public record EvalRunRequest(
        List<String> suites,
        int topK
) {}
