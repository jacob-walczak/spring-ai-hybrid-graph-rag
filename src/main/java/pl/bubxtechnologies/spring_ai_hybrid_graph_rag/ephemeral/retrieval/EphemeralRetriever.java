package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.retrieval;

import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ephemeral.session.EphemeralChunk;

import java.util.Comparator;
import java.util.List;

public class EphemeralRetriever {

    public List<EphemeralChunk> vectorSearch(
            float[] queryEmbedding,
            List<EphemeralChunk> chunks,
            int topK
    ) {
        return chunks.stream()
                .sorted(Comparator.comparingDouble(
                        c -> -cosine(queryEmbedding, c.embedding())
                ))
                .limit(topK)
                .toList();
    }

    private double cosine(float[] a, float[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb) + 1e-8);
    }
}
