package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag;

import org.springframework.stereotype.Component;

@Component
public class QueryIntentClassifier {

    public QueryIntent classify(String q) {
        if (q == null) return QueryIntent.OTHER;

        String s = q.trim().toLowerCase();

        if (s.startsWith("what is") || s.startsWith("describe") || s.startsWith("define")) {
            return QueryIntent.DEFINITION;
        }
        if (s.startsWith("how do i") || s.startsWith("how to") || s.contains("implement")) {
            return QueryIntent.HOW_TO;
        }
        if (s.contains("api") || s.contains("interface") || s.contains("method")) {
            return QueryIntent.API;
        }
        if (s.contains("difference between") || s.contains("compare")) {
            return QueryIntent.COMPARISON;
        }
        return QueryIntent.OTHER;
    }
}

