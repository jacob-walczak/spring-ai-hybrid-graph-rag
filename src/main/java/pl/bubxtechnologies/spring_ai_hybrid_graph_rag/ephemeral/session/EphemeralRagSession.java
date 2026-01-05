package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EphemeralRagSession {

    private final String sessionId;
    private final List<EphemeralChunk> chunks;
    private final Map<String, Set<String>> graph;
    private final Instant createdAt = Instant.now();

    public EphemeralRagSession(
            String sessionId,
            List<EphemeralChunk> chunks,
            Map<String, Set<String>> graph
    ) {
        this.sessionId = sessionId;
        this.chunks = chunks;
        this.graph = graph;
    }

    public String sessionId() { return sessionId; }
    public List<EphemeralChunk> chunks() { return chunks; }
    public Map<String, Set<String>> graph() { return graph; }
    public Instant createdAt() { return createdAt; }
}

