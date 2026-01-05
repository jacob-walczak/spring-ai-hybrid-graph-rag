package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.RagQueryRequest;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.RagContextResponse;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.context.assembler.ContextRenderer;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.inference.EphemeralRagPipeline;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session.EphemeralSessionRegistry;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.inference.rag.RagPipeline;

@RestController
@RequestMapping("/rag")
@RequiredArgsConstructor
public class RagContextController {

    private final RagPipeline ragPipeline;
    private final EphemeralRagPipeline ephemeralPipeline;
    private final EphemeralSessionRegistry sessionRegistry;
    private final ContextRenderer renderer;

    @PostMapping("/context")
    public RagContextResponse context(@RequestBody RagQueryRequest req) throws Exception {

        String context;

        if (req.getSessionId() != null && sessionRegistry.exists(req.getSessionId())) {

            var session = sessionRegistry.get(req.getSessionId()).orElseThrow();

            var chunks = ephemeralPipeline.run(
                    req.getQuery(),
                    session,
                    4
            );

            context = renderer.renderFromEphemeral(chunks);

        } else {

            var response = ragPipeline.run(req.getQuery());
            context = renderer.renderFromGlobal(response.context());
        }

        return new RagContextResponse(context);
    }
}
