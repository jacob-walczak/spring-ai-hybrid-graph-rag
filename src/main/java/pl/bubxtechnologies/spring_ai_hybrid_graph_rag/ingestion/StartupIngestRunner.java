package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ingestion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagIngestConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.initializer.ElasticsearchIndexInitializer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

@RequiredArgsConstructor
@Component
@Slf4j
public class StartupIngestRunner {

    private static final String LOCK_FILE = ".ingest.lock";
    private static final List<String> FILES_EXTENSIONS = List.of(".md", ".txt", ".xml", ".html", ".htm");

    private final IngestPipeline ingestPipeline;
    private final RagIngestConfig ragIngestConfig;
    private final ElasticsearchIndexInitializer elasticsearchIndexInitializer;
    private final ApplicationEventPublisher publisher;

    @EventListener(ApplicationReadyEvent.class)
    @Async
    public void runOnStartup() throws Exception {

        // 1️⃣ ES index MUSI być pierwszy
        elasticsearchIndexInitializer.createIndexIfMissing();

        if (!ragIngestConfig.isEnabled()) {
            publisher.publishEvent(new IngestCompletedEvent());
            return;
        }

        Path dataPath = Path.of(ragIngestConfig.getDataPath());
        Path lockFile = dataPath.resolve(LOCK_FILE);

        long docCount = elasticsearchIndexInitializer.countDocs();

        if (Files.exists(lockFile) && docCount > 0) {
            log.info("[INGEST] Lock file found and index not empty – skipping ingestion");
            publisher.publishEvent(new IngestCompletedEvent());
            return;
        }




        List<Path> paths = Files.list(dataPath)
                .filter(p -> FILES_EXTENSIONS.stream().anyMatch(ext -> p.toString().endsWith(ext)))
                .toList();

        IntStream.range(0, paths.size())
                .forEachOrdered(index -> {
                    try {
                        ingestPipeline.ingestFile(paths.get(index), ragIngestConfig.isEmbeddings());
                    } catch (Exception e) {
                        log.error("Ingest failed for element index {}", index, e);
                    }
                });

        Files.createFile(lockFile);
        log.info("[INGEST] Ingestion completed, lock file created");

        // 🚀 SYGNAŁ GOTOWOŚCI
        publisher.publishEvent(new IngestCompletedEvent());
    }
}
