package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.suite;

import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.EvalSample;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept.ConceptId;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class EvalSuiteSamples {

    private EvalSuiteSamples() {}

    public static Map<EvalSuite, List<EvalSample>> all() {
        return Map.of(
                EvalSuite.EASY, easy(),
                EvalSuite.MEDIUM, medium(),
                EvalSuite.HARD, hard(),

                EvalSuite.API_CHAT, apiChat(),
                EvalSuite.API_TOOLS, apiTools(),
                EvalSuite.API_VECTOR, apiVector(),

                EvalSuite.RAG, rag(),
                EvalSuite.CROSS_MODULE, crossModule()
        );
    }

    /* ============================================================
     * EASY – high level, oczywiste
     * ============================================================ */
    private static List<EvalSample> easy() {
        return List.of(
                new EvalSample(
                        "What is Spring AI?",
                        Set.of(
                                ConceptId.of("AI_MODEL_API"),
                                ConceptId.of("VECTOR_STORE_API")
                        )
                ),
                new EvalSample(
                        "What are the main APIs provided by Spring AI?",
                        Set.of(
                                ConceptId.of("AI_MODEL_API"),
                                ConceptId.of("TOOL_CALLING_API"),
                                ConceptId.of("VECTOR_STORE_API")
                        )
                )
        );
    }

    /* ============================================================
     * MEDIUM – konkretne komponenty
     * ============================================================ */
    private static List<EvalSample> medium() {
        return List.of(
                new EvalSample(
                        "What is the ChatModel interface in Spring AI?",
                        Set.of(ConceptId.of("AI_MODEL_API"))
                ),
                new EvalSample(
                        "How does Spring AI store embeddings?",
                        Set.of(ConceptId.of("VECTOR_STORE_API"))
                ),
                new EvalSample(
                        "How does tool calling work in Spring AI?",
                        Set.of(ConceptId.of("TOOL_CALLING_API"))
                )
        );
    }

    /* ============================================================
     * HARD – relacje, porównania
     * ============================================================ */
    private static List<EvalSample> hard() {
        return List.of(
                new EvalSample(
                        "What is the difference between ChatModel and StreamingChatModel?",
                        Set.of(ConceptId.of("AI_MODEL_API"))
                ),
                new EvalSample(
                        "How does retrieval augmented generation combine models and vector stores?",
                        Set.of(
                                ConceptId.of("AI_MODEL_API"),
                                ConceptId.of("VECTOR_STORE_API")
                        )
                )
        );
    }

    /* ============================================================
     * API – CHAT
     * ============================================================ */
    private static List<EvalSample> apiChat() {
        return List.of(
                new EvalSample(
                        "How do I send a prompt using ChatModel?",
                        Set.of(ConceptId.of("AI_MODEL_API"))
                ),
                new EvalSample(
                        "How does streaming responses work in Spring AI?",
                        Set.of(ConceptId.of("AI_MODEL_API"))
                )
        );
    }

    /* ============================================================
     * API – TOOLS
     * ============================================================ */
    private static List<EvalSample> apiTools() {
        return List.of(
                new EvalSample(
                        "How can a ChatModel call user-defined tools?",
                        Set.of(
                                ConceptId.of("TOOL_CALLING_API"),
                                ConceptId.of("AI_MODEL_API")
                        )
                ),
                new EvalSample(
                        "What annotations are used for tool calling in Spring AI?",
                        Set.of(ConceptId.of("TOOL_CALLING_API"))
                )
        );
    }

    /* ============================================================
     * API – VECTOR
     * ============================================================ */
    private static List<EvalSample> apiVector() {
        return List.of(
                new EvalSample(
                        "What is the VectorStore abstraction?",
                        Set.of(ConceptId.of("VECTOR_STORE_API"))
                ),
                new EvalSample(
                        "How does Spring AI retrieve similar documents?",
                        Set.of(ConceptId.of("VECTOR_STORE_API"))
                )
        );
    }

    /* ============================================================
     * RAG – Bring Your Data
     * ============================================================ */
    private static List<EvalSample> rag() {
        return List.of(
                new EvalSample(
                        "How can I bring my own data into Spring AI?",
                        Set.of(
                                ConceptId.of("VECTOR_STORE_API"),
                                ConceptId.of("AI_MODEL_API")
                        )
                ),
                new EvalSample(
                        "How does Spring AI support retrieval augmented generation?",
                        Set.of(
                                ConceptId.of("VECTOR_STORE_API"),
                                ConceptId.of("AI_MODEL_API")
                        )
                )
        );
    }

    /* ============================================================
     * CROSS MODULE – synteza
     * ============================================================ */
    private static List<EvalSample> crossModule() {
        return List.of(
                new EvalSample(
                        "How do ChatModels interact with vector stores in a RAG pipeline?",
                        Set.of(
                                ConceptId.of("AI_MODEL_API"),
                                ConceptId.of("VECTOR_STORE_API")
                        )
                ),
                new EvalSample(
                        "How does tool calling fit into a retrieval augmented generation workflow?",
                        Set.of(
                                ConceptId.of("TOOL_CALLING_API"),
                                ConceptId.of("VECTOR_STORE_API"),
                                ConceptId.of("AI_MODEL_API")
                        )
                )
        );
    }
}
