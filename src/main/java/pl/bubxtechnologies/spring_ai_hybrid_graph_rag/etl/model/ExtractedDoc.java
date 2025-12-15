package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.model;

import java.util.List;

public record ExtractedDoc(
        String sourceFile,           // embeddings.html
        String pageTitle,            // h1#page-title
        String breadcrumbs,          // "Spring AI > Reference > ..."
        List<DocUnit> units
) {}
