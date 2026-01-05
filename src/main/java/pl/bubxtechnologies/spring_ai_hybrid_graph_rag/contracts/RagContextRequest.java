package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.contracts;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request message for fetching RAG context.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RagContextRequest(
        @JsonProperty("requestId") String requestId,
        @JsonProperty("sessionId") String sessionId,
        @JsonProperty("query") String query,
        @JsonProperty("topK") Integer topK
) {}