package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.sparse;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import org.springframework.stereotype.Component;

import static co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders.match;

@Component
public class Bm25QueryBuilder {

    public Query build(String queryText) {
        return match(m -> m
                .field("content")
                .query(queryText)
        );
    }
}
