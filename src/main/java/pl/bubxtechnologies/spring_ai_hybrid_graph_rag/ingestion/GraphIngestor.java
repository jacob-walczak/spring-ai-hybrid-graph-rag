package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ingestion;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Values;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.List;

@Component
public class GraphIngestor {

    private final Driver driver;

    public GraphIngestor(Driver driver) {
        this.driver = driver;
    }

    public void ingest(String documentId, List<Chunk> chunks) {

        try (Session session = driver.session()) {

            session.run("""
                MERGE (d:Document {id: $docId})
                """, Values.parameters("docId", documentId));

            for (int i = 0; i < chunks.size(); i++) {
                Chunk chunk = chunks.get(i);

                session.run("""
                    MERGE (c:Chunk {id: $id})
                    SET c.order = $order
                    WITH c
                    MATCH (d:Document {id: $docId})
                    MERGE (c)-[:PART_OF]->(d)
                    """,
                        Values.parameters(
                                "id", chunk.id(),
                                "order", chunk.order(),
                                "docId", documentId
                        )
                );

                if (i > 0) {
                    session.run("""
                        MATCH (a:Chunk {id: $a})
                        MATCH (b:Chunk {id: $b})
                        MERGE (a)-[:NEXT]->(b)
                        MERGE (b)-[:PREVIOUS]->(a)
                        """,
                            Values.parameters(
                                    "a", chunks.get(i - 1).id(),
                                    "b", chunk.id()
                            )
                    );
                }

                String content = chunk.content().toLowerCase();

                if (content.contains("vector")) {
                    createConcept(session, chunk.id(), "vector-search");
                }
                if (content.contains("bm25")) {
                    createConcept(session, chunk.id(), "bm25");
                }
                if (content.contains("retrieval")) {
                    createConcept(session, chunk.id(), "retrieval");
                }
                if (content.contains("rag")) {
                    createConcept(session, chunk.id(), "rag");
                }
            }
        }
    }

    private void createConcept(Session session, String chunkId, String concept) {
        session.run("""
            MERGE (c:Concept {name: $concept})
            WITH c
            MATCH (ch:Chunk {id: $chunkId})
            MERGE (ch)-[:REFERENCES]->(c)
            """,
                Values.parameters(
                        "concept", concept,
                        "chunkId", chunkId
                )
        );
    }
}
