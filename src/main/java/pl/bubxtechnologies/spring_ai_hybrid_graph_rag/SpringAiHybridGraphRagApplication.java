package pl.bubxtechnologies.spring_ai_hybrid_graph_rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagGraphConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRerankConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRetrievalConfig;

@EnableConfigurationProperties(value =
		{ RagRetrievalConfig.class, RagGraphConfig.class, RagRerankConfig.class })

@SpringBootApplication(
		exclude = {
				org.springframework.ai.vectorstore.elasticsearch.autoconfigure
						.ElasticsearchVectorStoreAutoConfiguration.class
		}
)
@EnableAsync
public class SpringAiHybridGraphRagApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringAiHybridGraphRagApplication.class, args);
	}

}
