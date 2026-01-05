package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.context.assembler;

import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.List;
import java.util.Locale;

@Component
public class ContextFocusFilter {

    public List<Chunk> filterByHardKeyword(String query, List<Chunk> chunks) {
        if (query == null || chunks == null) return chunks;

        String q = query.toLowerCase(Locale.ROOT);

        // prosty trigger - możesz rozszerzyć o inne rzadkie terminy
        boolean asksMcp = q.contains(" mcp") || q.contains("model context protocol") || q.endsWith("mcp");

        if (!asksMcp) return chunks;

        return chunks.stream()
                .filter(c -> containsMcp(c))
                .toList();
    }

    private boolean containsMcp(Chunk c) {
        String content = safe(c.content()).toLowerCase(Locale.ROOT);
        String anchor = safe((String) c.metadata().get("anchor")).toLowerCase(Locale.ROOT);
        String path = safe((String) c.metadata().get("breadcrumbs")).toLowerCase(Locale.ROOT);
        return content.contains("model context protocol")
                || content.contains(" mcp")
                || anchor.contains("mcp")
                || path.contains("mcp");
    }

    private String safe(String s) { return s == null ? "" : s; }
}

