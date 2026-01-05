package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.contracts;

/**
 * NATS subjects for RAG tool calls.
 *
 * Request-Reply pattern:
 * - Gateway publishes request to RAG_CONTEXT_REQ with a reply-to inbox subject.
 * - RAG worker replies to the reply-to subject from the inbound message.
 *
 * NATS docs:
 * - Request-Reply semantics & inbox reply subjects.
 */
public final class RagSubjects {

    private RagSubjects() {}

    /** Gateway -> RAG worker (JetStream stream should include rag.context.*) */
    public static final String RAG_CONTEXT_REQ = "rag.context.req";

}
