package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ingestion;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagIngestConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Metadata;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.util.IdGenerator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class Chunker {

    private final RagIngestConfig ragIngestConfig;

    public List<Chunk> chunk(String documentId, String text, Map<String, Object> baseMetadata) {

        List<Chunk> chunks = new ArrayList<>();
        int order = 0;
        int maxChars = ragIngestConfig.getChunkMaxChars();
        String fileName = baseMetadata.get("source_file").toString();

        for (int i = 0; i < text.length(); i += maxChars) {
            int end = Math.min(i + maxChars, text.length());
            String content = text.substring(i, end);
            Metadata metadata = addChunkRef(baseMetadata, fileName + "#" + order);

            chunks.add(new Chunk(
                    IdGenerator.newId(),
                    documentId,
                    content,
                    order++,
                    metadata
            ));
        }

        return chunks;
    }

    private Metadata addChunkRef(Map<String, Object> baseMetadata, Object newValue) {
        Map<String, Object> newMeta = new HashMap<>(baseMetadata);
        newMeta.put("chunk_ref", newValue);
        return new Metadata(newMeta);
    }
}
