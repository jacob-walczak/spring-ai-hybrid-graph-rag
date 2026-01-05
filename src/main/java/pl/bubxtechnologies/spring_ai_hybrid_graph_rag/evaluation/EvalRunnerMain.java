package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagEvaluationConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.suite.EvalSuiteRegistry;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EvalRunnerMain {

    private final EvaluationRunner evaluationRunner;
    private final EvalSuiteRegistry evalSuiteRegistry;
    private final RagEvaluationConfig ragEvaluationConfig;

    public void run() throws Exception {
        List<EvalSample> samples = evalSuiteRegistry.activeSamples();


        double recallSum = 0;
        double precisionSum = 0;
        double mrrSum = 0;
        double ndcgSum = 0;
        long latencySum = 0;

        for (EvalSample sample : samples) {
            EvalMetrics m = evaluationRunner.evaluate(sample, ragEvaluationConfig.getTopK());

            recallSum += m.recallAtK();
            precisionSum += m.precisionAtK();
            mrrSum += m.mrrAtK();
            ndcgSum += m.ndcgAtK();
            latencySum += m.latencyMs();
        }

        int n = samples.size();
        String topKString = String.valueOf(ragEvaluationConfig.getTopK());
        System.out.println("=== Evaluation Results ===");
        System.out.println("Recall@" + topKString + ":    " + recallSum / n);
        System.out.println("Precision@" + topKString + ": " + precisionSum / n + "  (diagnostic only)");
        System.out.println("MRR@" + topKString + ":       " + mrrSum / n);
        System.out.println("nDCG@" + topKString + ":      " + ndcgSum / n);
        System.out.println("Avg Latency:  " + latencySum / n + " ms");
    }
}
