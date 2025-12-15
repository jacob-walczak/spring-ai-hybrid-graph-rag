package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.fusion;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RrfRankFusion implements RankFusion {

    private static final int K = 60;

    @Override
    public List<FusionResult> fuse(
            List<ScoredChunk> sparse,
            List<ScoredChunk> dense,
            int topN
    ) {
        Map<String, Double> scores = new HashMap<>();

        apply(scores, sparse);
        apply(scores, dense);

        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topN)
                .map(e -> new FusionResult(e.getKey(), e.getValue()))
                .toList();
    }

    private void apply(Map<String, Double> scores, List<ScoredChunk> chunks) {
        for (ScoredChunk chunk : chunks) {
            double rrfScore = 1.0 / (K + chunk.rank());
            scores.merge(chunk.chunkId(), rrfScore, Double::sum);
        }
    }
}
