package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.retrieval.dense;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Component
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public float[] embed(String text) {
        return embeddingModel.embed(text);
    }

    public List<Float> embedList(String text) {
        float[] arr = embed(text);
        return new ArrayList<>(
                IntStream.range(0, arr.length)
                        .mapToObj(i -> arr[i])
                        .toList()
        );
    }
}
