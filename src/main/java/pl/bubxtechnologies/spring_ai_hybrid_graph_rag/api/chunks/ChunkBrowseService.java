package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.chunks;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.ChunkBrowseResponse;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept.ConceptEvaluator;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept.ConceptId;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ChunkBrowseService {

    private static final String INDEX = "rag_chunks";
    private static final int PREVIEW_CHARS = 200;

    private final ElasticsearchClient client;
    private final ConceptEvaluator conceptEvaluator;

    public ChunkBrowseResponse browse(int size) throws Exception {

        SearchResponse<Map> response = client.search(s -> s
                        .index(INDEX)
                        .size(size)
                        .source(src -> src
                                .filter(f -> f
                                        .includes(
                                                "chunk_id",
                                                "document_id",
                                                "content",
                                                "chunk_ref"
                                        )
                                )
                        ),
                Map.class
        );

        List<ChunkBrowseResponse.ChunkItem> items =
                response.hits().hits().stream()
                        .map(hit -> {
                            Map<String, Object> src = hit.source();

                            String chunkId = (String) Objects.requireNonNull(src).get("chunk_id");
                            String documentId = (String) src.get("document_id");
                            String content = (String) src.get("content");
                            String stableId = (String) src.get("chunk_ref");

                            Set<ConceptId> concepts =
                                    stableId != null
                                            ? new HashSet<>(conceptEvaluator
                                            .rankedConcepts(List.of(stableId)))
                                            : Set.of();

                            String kind = concepts.isEmpty()
                                    ? "UNMAPPED"
                                    : concepts.iterator().next().value();

                            return new ChunkBrowseResponse.ChunkItem(
                                    chunkId,
                                    documentId,
                                    kind,
                                    preview(content)
                            );
                        })
                        .toList();

        return new ChunkBrowseResponse(
                response.hits().total() != null
                        ? response.hits().total().value()
                        : items.size(),
                items
        );
    }

    private String preview(String content) {
        if (content == null) return "";
        String normalized = content.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= PREVIEW_CHARS) return normalized;
        return normalized.substring(0, PREVIEW_CHARS) + "…";
    }
}

