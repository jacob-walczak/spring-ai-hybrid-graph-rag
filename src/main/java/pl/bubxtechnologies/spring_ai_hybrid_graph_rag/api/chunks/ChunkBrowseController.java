package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.chunks;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.ChunkBrowseResponse;

@RestController
@RequiredArgsConstructor
public class ChunkBrowseController {

    private final ChunkBrowseService service;

    /**
     * Browse chunks stored in Elasticsearch.
     * Example:
     * GET /chunks?size=20
     */
    @GetMapping("/chunks")
    public ChunkBrowseResponse browse(
            @RequestParam(defaultValue = "20") int size
    ) throws Exception {

        // bezpiecznik
        int safeSize = Math.min(size, 100);

        return service.browse(safeSize);
    }
}

