package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.ingest;

import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class EphemeralPlainTextExtractor {

    public String extract(Path path) throws Exception {

        String raw = Files.readString(path);

        // Jeśli to HTML → wyciągamy text
        if (path.toString().endsWith(".html") || path.toString().endsWith(".htm")) {
            return Jsoup.parse(raw).text();
        }

        // W innym przypadku traktuj jako plain text
        return raw;
    }
}
