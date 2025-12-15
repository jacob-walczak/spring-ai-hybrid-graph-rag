package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.initializer;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "rag.graph",
        name = "enabled",
        havingValue = "true"
)
public class Neo4jIndexInitializer {

    private final Driver driver;

    public Neo4jIndexInitializer(Driver driver) {
        this.driver = driver;
    }

    @PostConstruct
    public void init() {
        try (Session session = driver.session()) {
            session.run("CREATE INDEX chunk_id IF NOT EXISTS FOR (c:Chunk) ON (c.id)");
            session.run("CREATE INDEX doc_id IF NOT EXISTS FOR (d:Document) ON (d.id)");
            session.run("CREATE INDEX concept_name IF NOT EXISTS FOR (c:Concept) ON (c.name)");
        } catch (Exception e) {
            log.warn("[Neo4j] Not available – graph features disabled", e);
        }
    }
}

