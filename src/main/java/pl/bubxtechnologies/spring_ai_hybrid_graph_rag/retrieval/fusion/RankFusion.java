package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.fusion;

import java.util.List;

public interface RankFusion {

    List<FusionResult> fuse(
            List<ScoredChunk> sparseResults,
            List<ScoredChunk> denseResults,
            int topN
    );
}
