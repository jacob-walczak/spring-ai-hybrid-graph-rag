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

    // dotychczas było na sztywno 120 :contentReference[oaicite:4]{index=4}
    private static final int DEFAULT_MIN_CHUNK_CHARS = 120;

    private final RagIngestConfig ragIngestConfig;

    public SemanticChunker(RagIngestConfig ragIngestConfig) {
        this.ragIngestConfig = ragIngestConfig;
    }

    /** CORE: chunkowanie na bazie ExtractedDoc (SpringAiHtmlXmlExtractor) */
    public List<Chunk> chunk(String documentId, ExtractedDoc doc, Map<String, Object> baseMetadata) {
        return chunk(documentId, doc, baseMetadata, false, DEFAULT_MIN_CHUNK_CHARS);
    }

    /**
     * EPHEMERAL: chunkowanie z plain text. Użyteczne dla “dowolnego HTML” po konwersji do text.
     * allowSmallFinalChunk = true, minChunkChars niżej (np. 1..40), żeby krótkie pliki nie dawały 0 chunków.
     */
    public List<Chunk> chunkFromText(
            String documentId,
            String sourceFileName,
            String text,
            Map<String, Object> baseMetadata,
            int minChunkChars,
            boolean allowSmallFinalChunk
    ) {
        String normalized = (text == null) ? "" : text.trim();

        // bardzo prosta segmentacja: akapity po pustych liniach
        List<DocUnit> units = new ArrayList<>();
        int ord = 0;
        String[] blocks = normalized.split("\\n\\s*\\n");
        for (String b : blocks) {
            String t = b.replaceAll("\\s+", " ").trim();
            if (t.isBlank()) continue;
            units.add(new DocUnit(ord++, DocUnitType.PARAGRAPH, t, "ephemeral", "ephemeral"));
        }

        ExtractedDoc doc = new ExtractedDoc(
                sourceFileName,
                "",     // pageTitle
                "",     // breadcrumbs
                units
        );

        return chunk(documentId, doc, baseMetadata, allowSmallFinalChunk, minChunkChars);
    }

    /** Wspólny silnik z parametrami */
    public List<Chunk> chunk(
            String documentId,
            ExtractedDoc doc,
            Map<String, Object> baseMetadata,
            boolean allowSmallFinalChunk,
            int minChunkChars
    ) {

        int maxChars = ragIngestConfig.getChunkMaxChars();

        List<Chunk> out = new ArrayList<>();
        StringBuilder buf = new StringBuilder();
        int order = 0;

        String currentAnchor = "";
        int chunkIndexInAnchor = 0;

        for (DocUnit unit : doc.units()) {

            String anchor = safe(unit.anchor());

            // zmiana sekcji
            if (!anchor.equals(currentAnchor)) {

                if (buf.length() >= minChunkChars) {
                    out.add(buildChunk(
                            documentId, doc, baseMetadata,
                            order++, currentAnchor, chunkIndexInAnchor++, buf.toString()
                    ));
                    buf.setLength(0);
                }

                currentAnchor = anchor;
                chunkIndexInAnchor = 0;
            }

            // heading = kontekst, nie treść
            if (unit.type() == DocUnitType.HEADING) {
                continue;
            }

            // code block: dołącz do poprzedniego chunku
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
                        Math.max(0, chunkIndexInAnchor - 1),
                        merged
                ));
                continue;
            }

            String unitText = unit.text().trim();
            if (unitText.isBlank()) continue;

            // zbyt duży unit → osobny chunk
            if (unitText.length() > maxChars) {

                if (buf.length() >= minChunkChars) {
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

            // przekroczenie limitu → flush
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

        // flush końcowy: CORE jak wcześniej (>=120), EPHEMERAL może dopuścić mniejsze
        if (buf.length() >= minChunkChars || (allowSmallFinalChunk && !buf.isEmpty())) {
            out.add(buildChunk(
                    documentId, doc, baseMetadata,
                    order++, currentAnchor, chunkIndexInAnchor, buf.toString()
            ));
        }

        return out;
    }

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
