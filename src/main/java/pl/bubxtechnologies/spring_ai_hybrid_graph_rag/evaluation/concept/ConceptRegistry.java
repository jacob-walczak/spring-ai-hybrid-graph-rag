package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.concept;

import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Central registry mapping document chunks to LOGICAL CONCEPTS.
 * This registry is:
 * - deterministic
 * - explicit
 * - research-grade
 * Chunk IDs are treated as CARRIERS of knowledge.
 * Concepts represent the KNOWLEDGE itself.
 */
@Component
public class ConceptRegistry {

    /* ============================================================
     * Internal mappings
     * ============================================================ */

    /** Exact (gold) chunk → concept mapping */
    private final Map<String, Set<ConceptId>> chunkToConcepts = new HashMap<>();

    /** Prefix / family-based mapping (covers majority of corpus) */
    private final Map<String, Set<ConceptId>> prefixToConcepts = new LinkedHashMap<>();

    /* ============================================================
     * Constructor – DEFINE THE ONTOLOGY HERE
     * ============================================================ */

    public ConceptRegistry() {

        /*
         * ========================================================
         * AI MODEL API
         * ========================================================
         */
        mapExact(
                "001_docs.spring.io_spring-ai_reference_concepts.html.xml#_ai_model_api#0",
                "010_docs.spring.io_spring-ai_reference_api_chatmodel.html.xml#_chat_model_api#0",
                "010_docs.spring.io_spring-ai_reference_api_chatmodel.html.xml#_api_overview#0"
        ).to("AI_MODEL_API");

        mapPrefix("docs.spring.io_spring-ai_reference_api_chat")
                .to("AI_MODEL_API");

        mapPrefix("docs.spring.io_spring-ai_reference_api_chatmodel")
                .to("AI_MODEL_API");

        /*
         * ========================================================
         * TOOL CALLING API
         * ========================================================
         */
        mapExact(
                "001_docs.spring.io_spring-ai_reference_concepts.html.xml#_tool_calling_api#0",
                "009_docs.spring.io_spring-ai_reference_api_index.html.xml#_tool_calling_api#0"
        ).to("TOOL_CALLING_API");

        mapPrefix("docs.spring.io_spring-ai_reference_api_tools")
                .to("TOOL_CALLING_API");

        mapPrefix("docs.spring.io_spring-ai_reference_api_chat_")
                .to("TOOL_CALLING_API");

        /*
         * ========================================================
         * VECTOR STORE / EMBEDDINGS / RAG
         * ========================================================
         */
        mapExact(
                "001_docs.spring.io_spring-ai_reference_concepts.html.xml#_vector_store_api#0"
        ).to("VECTOR_STORE_API");

        mapPrefix("docs.spring.io_spring-ai_reference_api_vectordbs")
                .to("VECTOR_STORE_API");

        mapPrefix("docs.spring.io_spring-ai_reference_api_embeddings")
                .to("VECTOR_STORE_API");

        mapPrefix("docs.spring.io_spring-ai_reference_api_etl")
                .to("VECTOR_STORE_API");

        mapPrefix("docs.spring.io_spring-ai_reference_api_retrieval-augmented-generation")
                .to("VECTOR_STORE_API");

        mapPrefix("docs.spring.io_spring-ai_reference_concepts.html.xml#concept-rag")
                .to("VECTOR_STORE_API");
    }

    /* ============================================================
     * Public API
     * ============================================================ */

    /**
     * Resolve all logical concepts associated with a chunk.
     * Order:
     * 1. exact chunk mapping
     * 2. prefix-based family mapping
     */
    public Set<ConceptId> conceptsForChunk(String stableChunkId) {

        // 1️⃣ Exact gold mapping
        Set<ConceptId> concepts = new LinkedHashSet<>(chunkToConcepts.getOrDefault(stableChunkId, Set.of()));

        // 2️⃣ Prefix / family mapping
        for (var entry : prefixToConcepts.entrySet()) {
            if (stableChunkId.contains(entry.getKey())) {
                concepts.addAll(entry.getValue());
            }
        }

        return concepts;
    }

    /* ============================================================
     * DSL – Exact mapping
     * ============================================================ */

    private ExactMapper mapExact(String... chunkIds) {
        return new ExactMapper(Set.of(chunkIds));
    }

    private class ExactMapper {
        private final Set<String> chunkIds;

        ExactMapper(Set<String> chunkIds) {
            this.chunkIds = chunkIds;
        }

        void to(String conceptName) {
            ConceptId concept = ConceptId.of(conceptName);
            for (String chunkId : chunkIds) {
                chunkToConcepts
                        .computeIfAbsent(chunkId, k -> new LinkedHashSet<>())
                        .add(concept);
            }
        }
    }

    /* ============================================================
     * DSL – Prefix / family mapping
     * ============================================================ */

    private PrefixMapper mapPrefix(String prefix) {
        return new PrefixMapper(prefix);
    }

    private class PrefixMapper {
        private final String prefix;

        PrefixMapper(String prefix) {
            this.prefix = prefix;
        }

        void to(String conceptName) {
            prefixToConcepts
                    .computeIfAbsent(prefix, k -> new LinkedHashSet<>())
                    .add(ConceptId.of(conceptName));
        }
    }
}
