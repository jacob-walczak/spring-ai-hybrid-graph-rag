package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RagQueryRequest {
    private String query;
    private String sessionId;
}

