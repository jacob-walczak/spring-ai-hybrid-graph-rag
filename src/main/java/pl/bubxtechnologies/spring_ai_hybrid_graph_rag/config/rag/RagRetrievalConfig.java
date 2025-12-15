package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "rag.retrieval")
public class RagRetrievalConfig {
    private boolean enabled;
    private int bm25TopK;
    private int vectorTopK;
    private int fusedTopN;
}
