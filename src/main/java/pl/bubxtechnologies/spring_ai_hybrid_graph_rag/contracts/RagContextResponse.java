package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.contracts;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RagContextResponse(
        @JsonProperty("requestId") String requestId,
        @JsonProperty("context") String context,
        @JsonProperty("chunkCount") Integer chunkCount,
        @JsonProperty("latencyMs") Long latencyMs,
        @JsonProperty("error") String error
) {
    public static RagContextResponse empty(String error) {
        return new RagContextResponse(
                null,
                "",
                0,
                null,
                error
        );
    }
}
