package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ElasticConfig {

    @Bean
    public RestClient elasticRestClient(@Value("${config.elasticsearch.url}") String elasticsearchUrl) {
        return RestClient
                .builder(HttpHost.create(elasticsearchUrl))
                .build();
    }

    @Bean
    public ElasticsearchClient elasticsearchClient(RestClient elasticRestClient) {
        ElasticsearchTransport transport = new RestClientTransport(elasticRestClient, new JacksonJsonpMapper());
        return new ElasticsearchClient(transport);
    }
}
