package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.ingest;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class EphemeralStructuredHtmlExtractor {

    public List<String> extractBlocks(Path path) throws Exception {

        String html = Files.readString(path);
        Document doc = Jsoup.parse(html);

        List<String> blocks = new ArrayList<>();

        Elements elements = doc.select("h1, h2, h3, p, li");

        String currentHeader = null;

        for (Element el : elements) {

            switch (el.tagName()) {
                case "h1", "h2", "h3" -> {
                    currentHeader = el.text();
                }
                case "p", "li" -> {
                    if (currentHeader != null) {
                        blocks.add(currentHeader + "\n" + el.text());
                    } else {
                        blocks.add(el.text());
                    }
                }
            }
        }

        return blocks;
    }
}
