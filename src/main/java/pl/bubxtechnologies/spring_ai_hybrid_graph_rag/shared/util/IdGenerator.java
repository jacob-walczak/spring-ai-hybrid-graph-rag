package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.util;

import java.util.UUID;

public final class IdGenerator {

    private IdGenerator() {
    }

    public static String newId() {
        return UUID.randomUUID().toString();
    }
}
