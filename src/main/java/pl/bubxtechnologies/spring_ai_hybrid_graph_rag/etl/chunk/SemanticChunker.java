package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.chunk;

import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagIngestConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.model.DocUnit;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.model.DocUnitType;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.model.ExtractedDoc;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Metadata;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.util.IdGenerator;

import java.util.*;

@Component
public class SemanticChunker {

    private static final int MIN_CHUNK_CHARS = 120;

    private final RagIngestConfig ragIngestConfig;

    public SemanticChunker(RagIngestConfig ragIngestConfig) {
        this.ragIngestConfig = ragIngestConfig;
    }

    public List<Chunk> chunk(String documentId, ExtractedDoc doc, Map<String, Object> baseMetadata) {

        int maxChars = ragIngestConfig.getChunkMaxChars();

        List<Chunk> out = new ArrayList<>();
        StringBuilder buf = new StringBuilder();
        int order = 0;

        String currentAnchor = "";
        int chunkIndexInAnchor = 0;

        for (DocUnit unit : doc.units()) {

            String anchor = safe(unit.anchor());

            // ─────────────────────────────────────────────
            // ZMIANA SEKCJI (ANCHOR)
            // ─────────────────────────────────────────────
            if (!anchor.equals(currentAnchor)) {

                // flush tylko jeśli bufor ma sensowną objętość
                if (buf.length() >= MIN_CHUNK_CHARS) {
                    out.add(buildChunk(
                            documentId, doc, baseMetadata,
                            order++, currentAnchor, chunkIndexInAnchor++, buf.toString()
                    ));
                    buf.setLength(0);
                }

                currentAnchor = anchor;
                chunkIndexInAnchor = 0;
            }

            // ─────────────────────────────────────────────
            // HEADING = kontekst, NIE treść
            // ─────────────────────────────────────────────
            if (unit.type() == DocUnitType.HEADING) {
                continue;
            }

            // ─────────────────────────────────────────────
            // CODE BLOCK: dołącz do poprzedniego chunku
            // ─────────────────────────────────────────────
            if (unit.type() == DocUnitType.CODE_BLOCK && buf.isEmpty() && !out.isEmpty()) {

                Chunk prev = out.removeLast();

                String merged = prev.content()
                        + "\n\n```java\n"
                        + unit.text().trim()
                        + "\n```";

                out.add(buildChunk(
                        documentId,
                        doc,
                        baseMetadata,
                        prev.order(),
                        currentAnchor,
                        chunkIndexInAnchor - 1,
                        merged
                ));
                continue;
            }

            String unitText = unit.text().trim();
            if (unitText.isBlank()) continue;

            // ─────────────────────────────────────────────
            // ZBYT DUŻY UNIT → osobny chunk
            // ─────────────────────────────────────────────
            if (unitText.length() > maxChars) {

                if (buf.length() >= MIN_CHUNK_CHARS) {
                    out.add(buildChunk(
                            documentId, doc, baseMetadata,
                            order++, currentAnchor, chunkIndexInAnchor++, buf.toString()
                    ));
                    buf.setLength(0);
                }

                out.add(buildChunk(
                        documentId, doc, baseMetadata,
                        order++, currentAnchor, chunkIndexInAnchor++, unitText
                ));
                continue;
            }

            // ─────────────────────────────────────────────
            // PRZEKROCZENIE LIMITU → flush
            // ─────────────────────────────────────────────
            if (!buf.isEmpty() && buf.length() + 2 + unitText.length() > maxChars) {

                out.add(buildChunk(
                        documentId, doc, baseMetadata,
                        order++, currentAnchor, chunkIndexInAnchor++, buf.toString()
                ));
                buf.setLength(0);
            }

            if (!buf.isEmpty()) buf.append("\n\n");
            buf.append(unitText);
        }

        // ─────────────────────────────────────────────
        // FLUSH KOŃCOWY
        // ─────────────────────────────────────────────
        if (buf.length() >= MIN_CHUNK_CHARS) {
            out.add(buildChunk(
                    documentId, doc, baseMetadata,
                    order++, currentAnchor, chunkIndexInAnchor, buf.toString()
            ));
        }

        return out;
    }

    // ─────────────────────────────────────────────
    // Chunk factory
    // ─────────────────────────────────────────────

    private Chunk buildChunk(String documentId,
                             ExtractedDoc doc,
                             Map<String, Object> base,
                             int order,
                             String anchor,
                             int chunkIdx,
                             String content) {

        String sourceFile = String.valueOf(base.getOrDefault("source_file", doc.sourceFile()));
        String chunkRef = makeChunkRef(sourceFile, anchor, chunkIdx);

        Map<String, Object> meta = new HashMap<>(base);
        meta.put("page_title", doc.pageTitle());
        meta.put("breadcrumbs", doc.breadcrumbs());
        meta.put("anchor", anchor);
        meta.put("chunk_ref", chunkRef);

        return new Chunk(
                IdGenerator.newId(),
                documentId,
                content,
                order,
                new Metadata(meta)
        );
    }

    private String makeChunkRef(String sourceFile, String anchor, int idx) {
        String a = (anchor == null || anchor.isBlank()) ? "no-anchor" : anchor;
        return sourceFile + "#" + a + "#" + idx;
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
