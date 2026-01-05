package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EphemeralSessionRegistry {

    private static final Duration TTL = Duration.ofMinutes(15);

    private final Map<String, EphemeralRagSession> sessions = new ConcurrentHashMap<>();

    public void put(EphemeralRagSession session) {
        sessions.put(session.sessionId(), session);
    }

    public Optional<EphemeralRagSession> get(String sessionId) {
        cleanup();
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public boolean exists(String sessionId) {
        return get(sessionId).isPresent();
    }

    private void cleanup() {
        Instant now = Instant.now();
        sessions.values().removeIf(
                s -> s.createdAt().plus(TTL).isBefore(now)
        );
    }
}

