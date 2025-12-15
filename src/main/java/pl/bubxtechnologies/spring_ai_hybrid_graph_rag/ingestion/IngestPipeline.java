package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ingestion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagGraphConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.chunk.SemanticChunker;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.extract.SpringAiHtmlXmlExtractor;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.model.ExtractedDoc;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Document;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.util.IdGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class IngestPipeline {

    private final Chunker chunker;                       // legacy: md / txt
    private final SemanticChunker semanticChunker;       // xml / html
    private final SpringAiHtmlXmlExtractor xmlExtractor;

    private final DocumentIngestor documentIngestor;
    private final GraphIngestor graphIngestor;
    private final EmbeddingIngestor embeddingIngestor;
    private final RagGraphConfig ragGraphConfig;

    public void ingestFile(Path file, boolean withEmbeddings) throws IOException {

        String fileName = file.getFileName().toString();
        String lower = fileName.toLowerCase();

        boolean isXmlLike =
                lower.endsWith(".xml") ||
                        lower.endsWith(".html") ||
                        lower.endsWith(".htm");

        // 1️⃣ Tworzymy Document (1 plik = 1 dokument logiczny)
        Document document = new Document(
                IdGenerator.newId(),
                fileName,
                "spring-ai",
                "reference",
                file.toUri().toString()
        );

        Map<String, Object> baseMetadata = Map.of(
                "title", document.title(),
                "framework", document.framework(),
                "version", document.version(),
                "url", document.url(),
                "source_file", fileName
        );

        List<Chunk> chunks;

        try {
            // 2️⃣ ŚCIEŻKA ETL: XML / HTML (Asciidoctor)
            if (isXmlLike) {

                ExtractedDoc extracted = xmlExtractor.extract(file);

                chunks = semanticChunker.chunk(
                        document.id(),
                        extracted,
                        baseMetadata
                );

            }
            // 3️⃣ ŚCIEŻKA LEGACY: MD / TXT
            else {

                String content = Files.readString(file);

                chunks = chunker.chunk(
                        document.id(),
                        content,
                        baseMetadata
                );
            }

        } catch (Exception e) {
            throw new IOException("Failed to ingest file: " + fileName, e);
        }

        // 4️⃣ Zapis do Elasticsearch (bez embeddingów)
        documentIngestor.ingest(chunks);

        // 5️⃣ Graf (Chunk / NEXT / PREVIOUS / Document)
        if (ragGraphConfig.isEnabled()) {
            graphIngestor.ingest(document.id(), chunks);
        }

        // 6️⃣ Embeddingi (opcjonalnie, batch / offline)
        if (withEmbeddings) {
            for (Chunk chunk : chunks) {
                embeddingIngestor.embedChunk(
                        chunk.id(),
                        chunk.content()
                );
            }
        }

        log.info("[INGEST][FILE] {}", file.getFileName());
        log.info("[INGEST][CHUNKS] count={}", chunks.size());

        if (withEmbeddings) {
            log.info("[INGEST][EMBEDDINGS] enabled");
        }

    }
}
