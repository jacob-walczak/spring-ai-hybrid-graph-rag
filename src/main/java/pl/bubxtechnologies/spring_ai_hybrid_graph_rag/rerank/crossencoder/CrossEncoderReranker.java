package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.rerank.crossencoder;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRerankConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Baseline reranker.
 * Stub logic – ready for replacement with a real cross-encoder or LLM scorer.
 */
@Component
@RequiredArgsConstructor
public class CrossEncoderReranker implements Reranker {

    private final RagRerankConfig ragRerankConfig;

    public List<RerankResult> rerank(RerankRequest request) {

        List<RerankResult> results = new ArrayList<>();

        for (Chunk chunk : request.chunks()) {
            double score = relevanceHeuristic(request.query(), chunk.content());
            results.add(new RerankResult(chunk.id(), score));
        }

        return results.stream()
                .sorted(Comparator.comparingDouble(RerankResult::score).reversed())
                .limit(ragRerankConfig.getTopK())
                .toList();
    }

    private double relevanceHeuristic(String query, String content) {
        Set<String> queryTokens = tokenize(query);
        Set<String> contentTokens = tokenize(content);

        if (queryTokens.isEmpty() || contentTokens.isEmpty()) {
            return 0.0;
        }

        long overlap = queryTokens.stream()
                .filter(contentTokens::contains)
                .count();

        double coverage = (double) overlap / queryTokens.size();
        double lengthNorm = Math.log(1 + contentTokens.size());

        return coverage / lengthNorm;
    }

    private Set<String> tokenize(String text) {
        return Arrays.stream(text.toLowerCase()
                        .replaceAll("[^a-z0-9 ]", " ")
                        .split("\\s+"))
                .filter(t -> t.length() > 2)
                .collect(Collectors.toSet());
    }
}
