package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.graph.expansion;

import java.util.Set;

/**
 * Example:
 * ExpansionPolicy policy = new ExpansionPolicy(
 *         2,
 *         Set.of(
 *             RelationTypes.NEXT,
 *             RelationTypes.PREVIOUS,
 *             RelationTypes.REFERENCES,
 *             RelationTypes.IMPLEMENTS
 *         ),
 *         50
 * );
 */
public record ExpansionPolicy(
        int maxHops,
        Set<String> relationTypes,
        int maxNodes) {
}