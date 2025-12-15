package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config;

import org.elasticsearch.client.RestClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStoreOptions;
import org.springframework.ai.vectorstore.elasticsearch.SimilarityFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration
public class VectorStoreConfig {
    @Bean
    @Lazy // 🔥 bardzo ważne
    public VectorStore vectorStore(RestClient elasticRestClient, EmbeddingModel embeddingModel) {
        var elasticOptions = new ElasticsearchVectorStoreOptions();
        elasticOptions.setDimensions(1024);
        elasticOptions.setSimilarity(SimilarityFunction.cosine);
        elasticOptions.setIndexName("rag_chunks");

        return ElasticsearchVectorStore.builder(elasticRestClient, embeddingModel)
                .initializeSchema(false)
                .options(elasticOptions)
                .build();
    }
}
