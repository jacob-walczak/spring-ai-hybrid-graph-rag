package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.EvalRunResponse;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.suite.EvalSuiteRegistry;

import java.util.ArrayList;
import java.util.List;


@Component
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationRunner runner;
    private final EvalSuiteRegistry suiteRegistry;

    public EvalRunResponse run(List<String> suites, int topK) throws Exception {

        var samples = suiteRegistry.samplesForSuites(suites);

        double r=0,p=0,m=0,n=0;
        long l=0;

        List<EvalRunResponse.EvalResultItem> items = new ArrayList<>();

        for (var sample : samples) {
            var metrics = runner.evaluate(sample, topK);

            r += metrics.recallAtK();
            p += metrics.precisionAtK();
            m += metrics.mrrAtK();
            n += metrics.ndcgAtK();
            l += metrics.latencyMs();

            items.add(new EvalRunResponse.EvalResultItem(
                    sample.query(),
                    sample.relevantConcepts().stream().map(Object::toString).toList(),
                    List.of(),
                    List.of(),
                    new EvalRunResponse.Metrics(
                            metrics.recallAtK(),
                            metrics.precisionAtK(),
                            metrics.mrrAtK(),
                            metrics.ndcgAtK(),
                            metrics.latencyMs()
                    )
            ));
        }

        int nSamples = Math.max(1, samples.size());

        return new EvalRunResponse(
                items,
                new EvalRunResponse.AggregateMetrics(
                        r/nSamples,
                        p/nSamples,
                        m/nSamples,
                        n/nSamples,
                        l/nSamples
                ),
                topK
        );
    }

}

