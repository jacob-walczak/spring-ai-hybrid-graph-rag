package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.context.assembler;

import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session.EphemeralChunk;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.model.Chunk;

import java.util.List;

@Component
public class ContextRenderer {

    public String renderFromGlobal(List<Chunk> chunks) {
        StringBuilder sb = new StringBuilder("### CONTEXT\n\n");
        int i = 1;
        for (Chunk c : chunks) {
            sb.append("[").append(i++).append("]\n")
                    .append(c.content())
                    .append("\n\n");
        }
        return sb.toString();
    }

    public String renderFromEphemeral(List<EphemeralChunk> chunks) {
        StringBuilder sb = new StringBuilder("### CONTEXT\n\n");
        int i = 1;
        for (EphemeralChunk c : chunks) {
            sb.append("[").append(i++).append("]\n")
                    .append(c.content())
                    .append("\n\n");
        }
        return sb.toString();
    }
}
