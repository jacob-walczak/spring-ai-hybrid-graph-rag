package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.initializer;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.DenseVectorSimilarity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ElasticsearchIndexInitializer {

    private static final String INDEX_NAME = "rag_chunks";

    private final ElasticsearchClient esClient;

    public void createIndexIfMissing() {
        waitForElasticsearch();

        try {
            boolean exists = esClient.indices()
                    .exists(e -> e.index(INDEX_NAME))
                    .value();

            if (exists) {
                log.info("[ES] Index '{}' already exists", INDEX_NAME);
                return;
            }

            log.info("[ES] Creating index '{}'", INDEX_NAME);

            esClient.indices().create(c -> c
                    .index(INDEX_NAME)
                    .settings(s -> s
                            .numberOfShards("1")
                            .numberOfReplicas("0")
                    )
                    .mappings(m -> m
                            .properties("content", p -> p
                                    .text(t -> t
                                            .analyzer("english")
                                    )
                            )
                            .properties("content_hash", p -> p.keyword(k -> k))
                            .properties("embedding", p -> p
                                    .denseVector(v -> v
                                            .dims(1024)
                                            .index(true)
                                            .similarity(DenseVectorSimilarity.Cosine)
                                    )
                            )
                            .properties("document_id", p -> p.keyword(k -> k))
                            .properties("chunk_id", p -> p.keyword(k -> k))
                            .properties("order", p -> p.integer(i -> i))
                            .properties("source_file", p -> p.keyword(k -> k))
                            .properties("chunk_ref", p -> p.keyword(k -> k))
                            .properties("page_title", p -> p.keyword(k -> k))
                            .properties("breadcrumbs", p -> p.text(t -> t))
                            .properties("anchor", p -> p.keyword(k -> k))
                    )
            );

            log.info("[ES] Index '{}' created", INDEX_NAME);

        } catch (Exception e) {
            log.error("[ES] Failed to create index '{}'", INDEX_NAME, e);
        }
    }

    private void waitForElasticsearch() {
        for (int i = 0; i < 30; i++) {
            try {
                if (esClient.ping().value()) {
                    log.info("[ES] reachable");
                    return;
                }
            } catch (Exception e) {
                log.info("[ES] waiting...");
            }
            sleep(1000);
        }
        throw new IllegalStateException("Elasticsearch not available");
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    public long countDocs() {
        try {
            return esClient.count(c -> c.index(INDEX_NAME)).count();
        } catch (Exception e) {
            return 0;
        }
    }
}
