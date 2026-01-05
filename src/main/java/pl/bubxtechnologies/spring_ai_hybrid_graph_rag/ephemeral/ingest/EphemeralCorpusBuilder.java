package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.ingest;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session.EphemeralChunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session.EphemeralRagSession;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.chunk.SemanticChunker;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.nio.file.Path;
import java.util.*;

@Component
@RequiredArgsConstructor
public class EphemeralCorpusBuilder {

    private final EphemeralStructuredHtmlExtractor structuredHtmlExtractor;
    private final SemanticChunker chunker;
    private final EmbeddingModel embeddingModel;

    public EphemeralRagSession build(
            String sessionId,
            List<Path> files
    ) throws Exception {

        List<EphemeralChunk> out = new ArrayList<>();

        for (Path file : files) {

            List<String> blocks = structuredHtmlExtractor.extractBlocks(file);

            int i = 0;
            for (String block : blocks) {

                var chunks = chunker.chunkFromText(
                        sessionId + "-" + i++,
                        file.getFileName().toString(),
                        block,
                        Map.of(
                                "source", "ephemeral",
                                "source_file", file.getFileName().toString()
                        ),
                        40,     // minChunkChars
                        true
                );

                for (Chunk c : chunks) {
                    float[] embedding = embeddingModel.embed(c.content());

                    out.add(new EphemeralChunk(
                            c.id(),
                            c.documentId(),
                            c.content(),
                            embedding,
                            c.metadata().asMap(),
                            c.order()
                    ));
                }
            }
        }

        return new EphemeralRagSession(
                sessionId,
                out,
                buildGraph(out)
        );
    }

    private Map<String, Set<String>> buildGraph(List<EphemeralChunk> chunks) {
        Map<String, Set<String>> g = new HashMap<>();

        for (int i = 0; i < chunks.size(); i++) {
            var c = chunks.get(i);
            g.putIfAbsent(c.chunkId(), new HashSet<>());

            if (i > 0) g.get(c.chunkId()).add(chunks.get(i - 1).chunkId());
            if (i < chunks.size() - 1) g.get(c.chunkId()).add(chunks.get(i + 1).chunkId());
        }
        return g;
    }
}
