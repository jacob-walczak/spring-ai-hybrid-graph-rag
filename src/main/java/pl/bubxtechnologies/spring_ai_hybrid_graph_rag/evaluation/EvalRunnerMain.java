package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.suite.EvalSuiteRegistry;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EvalRunnerMain {

    private final EvaluationRunner evaluationRunner;
    private final EvalSuiteRegistry evalSuiteRegistry;

    public void run() throws Exception {
        List<EvalSample> samples = evalSuiteRegistry.activeSamples();


        double recallSum = 0;
        double precisionSum = 0;
        double mrrSum = 0;
        double ndcgSum = 0;
        long latencySum = 0;

        for (EvalSample sample : samples) {
            EvalMetrics m = evaluationRunner.evaluate(sample, 10);

            recallSum += m.recallAtK();
            precisionSum += m.precisionAtK();
            mrrSum += m.mrrAtK();
            ndcgSum += m.ndcgAtK();
            latencySum += m.latencyMs();
        }

        int n = samples.size();

        System.out.println("=== Evaluation Results ===");
        System.out.println("Recall@10:    " + recallSum / n);
        System.out.println("Precision@10: " + precisionSum / n + "  (diagnostic only)");
        System.out.println("MRR@10:       " + mrrSum / n);
        System.out.println("nDCG@10:      " + ndcgSum / n);
        System.out.println("Avg Latency:  " + latencySum / n + " ms");
    }
}
