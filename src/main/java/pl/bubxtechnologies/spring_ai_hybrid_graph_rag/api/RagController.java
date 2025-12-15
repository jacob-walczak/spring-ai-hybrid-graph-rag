package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api;

import org.springframework.web.bind.annotation.*;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.RagQueryRequest;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.RagQueryResponse;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag.RagOrchestrator;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.List;

@RestController
@RequestMapping("/rag")
public class RagController {

    private final RagOrchestrator orchestrator;

    public RagController(RagOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/query")
    public RagQueryResponse query(@RequestBody RagQueryRequest request) {

        var response = orchestrator.answer(request.getQuery());

        List<RagQueryResponse.ContextChunk> context =
                response.context().stream()
                        .map(this::toDto)
                        .toList();

        return new RagQueryResponse(request.getQuery(), context);
    }

    private RagQueryResponse.ContextChunk toDto(Chunk chunk) {
        return new RagQueryResponse.ContextChunk(
                chunk.id(),
                chunk.content(),
                chunk.documentId()
        );
    }
}

