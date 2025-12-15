package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.graph.expansion;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Values;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Component
public class KHopsExpander implements GraphExpander {

    private final Driver driver;

    public KHopsExpander(Driver driver) {
        this.driver = driver;
    }

    @Override
    public Set<String> expand(
            Collection<String> seedChunkIds,
            ExpansionPolicy policy
    ) {
        if (seedChunkIds.isEmpty()) {
            return Set.of();
        }

        String rels = String.join("|", policy.relationTypes());

        String cypher = """
            MATCH (c:Chunk)
            WHERE c.id IN $ids
            CALL {
                WITH c
                MATCH (c)-[:%s*1..%d]-(n:Chunk)
                RETURN DISTINCT n.id AS id
                LIMIT $limit
            }
            RETURN DISTINCT id
            """.formatted(rels, policy.maxHops());

        Set<String> result = new HashSet<>(seedChunkIds);

        try (Session session = driver.session()) {
            var records = session.run(
                    cypher,
                    Values.parameters(
                            "ids", seedChunkIds,
                            "limit", policy.maxNodes()
                    )
            );

            records.stream()
                    .map(r -> r.get("id").asString())
                    .forEach(result::add);
        }

        return result;
    }
}

