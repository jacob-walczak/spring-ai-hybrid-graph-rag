package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.rerank.crossencoder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagRerankConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class LlmReranker implements Reranker {

    // twarde bezpieczniki (chronią prompt / latency / halucynacje formatu)
    private static final int MAX_INPUT_CHUNKS = 15;          // maks ile chunków wysyłamy do LLM
    private static final int MAX_CHUNK_CHARS_IN_PROMPT = 1200; // ile znaków contentu z chunku wrzucamy do promptu
    private static final double MIN_SCORE = 0.0;
    private static final double MAX_SCORE = 1.0;

    private final ChatClient chatClient;
    private final RagRerankConfig ragRerankConfig;
    private final ObjectMapper objectMapper;

    public LlmReranker(ChatClient.Builder builder, RagRerankConfig ragRerankConfig, ObjectMapper objectMapper) {
        this.chatClient = builder
                .defaultAdvisors(SimpleLoggerAdvisor.builder()
                        .requestToString(req -> String.format(
                                "\n## LLM Request:\n# Prompt: %s\n# Context: %s",
                                req.prompt(), req.context()
                        ))
                        .responseToString(resp -> String.format(
                                "\n## LLM Response: %s",
                                resp.getResult().getOutput().getText()
                        ))
                        .build())
                .build();

        this.ragRerankConfig = ragRerankConfig;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<RerankResult> rerank(RerankRequest request) {
        List<Chunk> input = request.chunks();
        if (input == null || input.isEmpty()) return List.of();

        // 1) twardy limit wejścia
        List<Chunk> limited = input.stream()
                .limit(MAX_INPUT_CHUNKS)
                .toList();

        // 2) prompt
        String userPrompt = buildPrompt(request.query(), limited);

        String raw = chatClient.prompt()
                .system(systemPrompt())
                .user(userPrompt)
                .call()
                .content();

        // 3) parse + sanitize + uzupełnij brakujące
        List<RerankResult> parsed = parseJsonArray(raw);

        Map<String, Double> scoreById = new HashMap<>();
        for (RerankResult r : parsed) {
            if (r == null || r.chunkId() == null) continue;
            // clamp score do 0..1
            double s = clamp(r.score(), MIN_SCORE, MAX_SCORE);
            scoreById.put(r.chunkId(), s);
        }

        // 4) jeśli LLM nie zwrócił wszystkich id, dopisujemy brakujące z niskim score (stabilność)
        for (Chunk c : limited) {
            scoreById.putIfAbsent(c.id(), 0.0);
        }

        // 5) sort desc, limit topK
        return scoreById.entrySet().stream()
                .map(e -> new RerankResult(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingDouble(RerankResult::score).reversed())
                .limit(ragRerankConfig.getTopK())
                .toList();
    }

    private String systemPrompt() {
        // twardy kontrakt formatu + brak “gadania”
        return """
                You are a strict relevance ranking function.

                You MUST output ONLY valid JSON.
                DO NOT output markdown, explanations, or extra text.

                Output MUST be a JSON array of objects with this shape:
                [
                  {"chunkId":"<id>", "score":0.0},
                  ...
                ]

                Rules:
                - score must be a number between 0.0 and 1.0
                - use ONLY chunkId values that appear in the input
                - do NOT invent ids
                - rank by relevance to answering the query (higher score = more relevant)
                - return at most TOP_K items
                """;
    }

    private String buildPrompt(String query, List<Chunk> chunks) {
        StringBuilder sb = new StringBuilder();
        sb.append("TOP_K=").append(ragRerankConfig.getTopK()).append("\n");
        sb.append("Query:\n").append(query).append("\n\n");
        sb.append("Chunks:\n");

        for (Chunk c : chunks) {
            sb.append("- chunkId: ").append(c.id()).append("\n");
            sb.append("  content: ").append(escapeAndTrim(c.content())).append("\n\n");
        }

        return sb.toString();
    }

    private String escapeAndTrim(String s) {
        if (s == null) return "";
        String trimmed = s.length() > MAX_CHUNK_CHARS_IN_PROMPT
                ? s.substring(0, MAX_CHUNK_CHARS_IN_PROMPT) + "…"
                : s;

        // minimalne “odszumienie”, żeby LLM nie popsuł JSON-a cytatami itp.
        return trimmed
                .replace("\r", "")
                .replace("\t", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private List<RerankResult> parseJsonArray(String raw) {
        String json = extractJsonArray(raw);

        try {
            List<Map<String, Object>> arr = objectMapper.readValue(
                    json,
                    new TypeReference<>() {}
            );

            return arr.stream()
                    .map(m -> new RerankResult(
                            String.valueOf(m.get("chunkId")),
                            toDouble(m.get("score"))
                    ))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("[RERANK][PARSE_FAIL] rawResponse=\n{}", raw);
            throw new RuntimeException("Failed to parse rerank output", e);
        }
    }

    /**
     * Wyciąga pierwszą sensowną tablicę JSON z odpowiedzi.
     * Jeśli model doda tekst przed/po, nadal zadziała.
     */
    private String extractJsonArray(String raw) {
        if (raw == null) return "[]";
        int start = raw.indexOf('[');
        int end = raw.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return raw.substring(start, end + 1);
        }
        // ostateczny fallback
        return "[]";
    }

    private double toDouble(Object o) {
        if (o == null) return 0.0;
        if (o instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(o));
        } catch (Exception e) {
            return 0.0;
        }
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
