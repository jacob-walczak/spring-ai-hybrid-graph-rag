package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model;

import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public class Metadata {
    private final Map<String, Object> attributes;

    public Object get(String key) {
        return attributes.get(key);
    }

    public Map<String, Object> asMap() {
        return attributes;
    }
}
