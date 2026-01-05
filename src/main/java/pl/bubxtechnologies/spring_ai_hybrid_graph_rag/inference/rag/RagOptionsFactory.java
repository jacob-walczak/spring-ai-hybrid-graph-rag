package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagGraphConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRerankConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRetrievalConfig;

@Component
@RequiredArgsConstructor
public class RagOptionsFactory {

    private final RagRetrievalConfig ragRetrievalConfig;
    private final RagGraphConfig ragGraphConfig;
    private final RagRerankConfig ragRerankConfig;


    public RagRunOptions forIntent(QueryIntent intent) {
        // default = jak masz w YAML
        RagRunOptions base = new RagRunOptions(
                ragGraphConfig.isEnabled(),
                ragRerankConfig.isEnabled(),
                ragRetrievalConfig.getFusedTopN(),
                ragRerankConfig.getPreRankChunkLimit(),
                ragRerankConfig.getTopK()
        );

        if (intent == QueryIntent.DEFINITION) {
            // kluczowe: definicje powinny być krótkie i precyzyjne
            return new RagRunOptions(
                    false,      // graph OFF
                    false,      // rerank OFF (często miesza i poszerza)
                    Math.min(base.fusedTopN(), 12),
                    Math.min(base.preRankChunkLimit(), 8),
                    Math.min(base.topK(), 4)
            );
        }

        return base;
    }
}

