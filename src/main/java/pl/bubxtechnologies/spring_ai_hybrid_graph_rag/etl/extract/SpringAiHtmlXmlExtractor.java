package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.extract;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.etl.model.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class SpringAiHtmlXmlExtractor {

    public ExtractedDoc extract(Path file) throws Exception {
        String html = Files.readString(file);

        // Parser HTML, ale działa również na Twoim "XML" (to jest XHTML-like output)
        Document doc = Jsoup.parse(html);

        String pageTitle = textOrEmpty(doc.selectFirst("h1#page-title"));
        String breadcrumbs = extractBreadcrumbs(doc);

        List<DocUnit> units = extractUnits(doc);

        return new ExtractedDoc(
                file.getFileName().toString(),
                pageTitle,
                breadcrumbs,
                units
        );
    }

    private String extractBreadcrumbs(Document doc) {
        Elements items = doc.select("div.breadcrumbs-container nav.breadcrumbs ul li");
        if (items.isEmpty()) return "";
        List<String> parts = new ArrayList<>();
        for (Element li : items) {
            String t = li.text().trim();
            if (!t.isBlank()) parts.add(t);
        }
        return String.join(" > ", parts);
    }

    private List<DocUnit> extractUnits(Document doc) {
        List<DocUnit> units = new ArrayList<>();
        int ordinal = 0;

        // Track current section path & anchor
        String currentPath = "";
        String currentAnchor = "";

        // Bierzemy elementy, które faktycznie niosą treść dla Asciidoctor HTML:
        // sect*, paragraph, ulist/olist, listingblock, imageblock
        Elements content = doc.select("article.doc")
                .select("h2,h3,h4, div.paragraph, div.ulist, div.olist, div.listingblock, div.imageblock");

        for (Element el : content) {
            if (isHeading(el)) {
                String headingText = el.text().trim();
                String anchor = headingAnchor(el);
                currentAnchor = !anchor.isBlank() ? anchor : currentAnchor;

                currentPath = updatePath(currentPath, headingText, el.tagName());
                units.add(new DocUnit(ordinal++, DocUnitType.HEADING, headingText, currentAnchor, currentPath));
                continue;
            }

            if (el.hasClass("paragraph")) {
                Element p = el.selectFirst("p");
                String text = p != null ? normalizeText(p.text()) : normalizeText(el.text());
                if (!text.isBlank()) {
                    units.add(new DocUnit(ordinal++, DocUnitType.PARAGRAPH, text, currentAnchor, currentPath));
                }
                continue;
            }

            if (el.hasClass("ulist") || el.hasClass("olist")) {
                // zbij listę do jednego unit, z prefixami
                Elements lis = el.select("li");
                StringBuilder sb = new StringBuilder();
                for (Element li : lis) {
                    String t = normalizeText(li.text());
                    if (!t.isBlank()) sb.append("- ").append(t).append("\n");
                }
                String text = sb.toString().trim();
                if (!text.isBlank()) {
                    units.add(new DocUnit(ordinal++, DocUnitType.LIST, text, currentAnchor, currentPath));
                }
                continue;
            }

            if (el.hasClass("listingblock")) {
                Element code = el.selectFirst("pre code");
                String text = code != null ? code.wholeText() : el.text();
                text = normalizeCode(text);
                if (!text.isBlank()) {
                    units.add(new DocUnit(ordinal++, DocUnitType.CODE_BLOCK, text, currentAnchor, currentPath));
                }
                continue;
            }

            if (el.hasClass("imageblock")) {
                Element img = el.selectFirst("img");
                if (img != null) {
                    String alt = normalizeText(img.attr("alt"));
                    String title = normalizeText(img.attr("title"));
                    String src = normalizeText(img.attr("src"));

                    String text = ("IMAGE: " + alt +
                            (title.isBlank() ? "" : " | " + title) +
                            (src.isBlank() ? "" : " | src=" + src)).trim();

                    units.add(new DocUnit(ordinal++, DocUnitType.IMAGE, text, currentAnchor, currentPath));
                }
            }
        }

        return units;
    }

    private boolean isHeading(Element el) {
        return el.tagName().equalsIgnoreCase("h2")
                || el.tagName().equalsIgnoreCase("h3")
                || el.tagName().equalsIgnoreCase("h4");
    }

    // W Twoich danych anchor jest często w środku: <h2 id="..."><a class="anchor" href="#..."/>
    private String headingAnchor(Element heading) {
        String id = heading.id();
        if (!id.isBlank()) return id;

        Element a = heading.selectFirst("a.anchor[href]");
        if (a == null) return "";

        String href = a.attr("href"); // "#_api_overview" albo "#concept-rag"
        href = href.trim();
        if (href.startsWith("#")) href = href.substring(1);
        return href;
    }

    private String updatePath(String currentPath, String headingText, String tag) {
        // Proste, działające MVP:
        // h2 => reset do "PageTitle / h2"
        // h3 => "h2 / h3"
        // h4 => "h2 / h3 / h4"
        // Żeby to działało, przechowujemy lastH2/lastH3 w path stringu.
        // Najprościej: budujemy path “warstwowo” na podstawie separatorów.
        // W MVP użyjemy heurystyki: jeśli tag==h2, path = headingText, jeśli h3 dopisz, jeśli h4 dopisz.
        if (tag.equalsIgnoreCase("h2")) return headingText;
        if (tag.equalsIgnoreCase("h3")) return currentPath.isBlank() ? headingText : currentPath + " / " + headingText;
        if (tag.equalsIgnoreCase("h4")) return currentPath.isBlank() ? headingText : currentPath + " / " + headingText;
        return currentPath;
    }

    private String normalizeText(String s) {
        if (s == null) return "";
        return s.replaceAll("\\s+", " ").trim();
    }

    private String normalizeCode(String s) {
        if (s == null) return "";
        // zachowujemy nowe linie, ale przycinamy puste na początku/końcu
        return s.replaceAll("\\r\\n", "\n").trim();
    }

    private String textOrEmpty(Element el) {
        return el == null ? "" : el.text().trim();
    }
}

