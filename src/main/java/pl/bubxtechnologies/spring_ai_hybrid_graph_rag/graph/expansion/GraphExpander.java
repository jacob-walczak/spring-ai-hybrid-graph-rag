package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.graph.expansion;

import java.util.Collection;
import java.util.Set;

public interface GraphExpander {

    Set<String> expand(
            Collection<String> seedChunkIds,
            ExpansionPolicy policy
    );
}
