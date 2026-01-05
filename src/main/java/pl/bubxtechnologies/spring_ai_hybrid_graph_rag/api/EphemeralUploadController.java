package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.ingest.EphemeralCorpusBuilder;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session.EphemeralSessionRegistry;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/rag/ephemeral")
@RequiredArgsConstructor
public class EphemeralUploadController {

    private final EphemeralCorpusBuilder builder;
    private final EphemeralSessionRegistry registry;

    @PostMapping("/load")
    public String load(
            @RequestParam String sessionId,
            @RequestBody List<String> files
    ) throws Exception {

        var paths = files.stream().map(Path::of).toList();

        var session = builder.build(sessionId, paths);
        registry.put(session);

        return "OK: loaded " + session.chunks().size() + " chunks";
    }
}
