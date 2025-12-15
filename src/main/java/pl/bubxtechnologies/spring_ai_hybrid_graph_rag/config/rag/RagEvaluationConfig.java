package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "rag.evaluation")
public class RagEvaluationConfig {
    private boolean enabled;
    private int topK;
    private String testDocsCategory;
    private List<String> testSuites = List.of();
}
