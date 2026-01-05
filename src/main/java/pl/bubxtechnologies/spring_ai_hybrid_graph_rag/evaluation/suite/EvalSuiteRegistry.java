package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.suite;

import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagEvaluationConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.EvalSample;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class EvalSuiteRegistry {

    private final RagEvaluationConfig config;
    private final Map<EvalSuite, List<EvalSample>> allSuites =
            EvalSuiteSamples.all();

    public EvalSuiteRegistry(RagEvaluationConfig config) {
        this.config = config;
    }

    public List<EvalSample> activeSamples() {

        if (config.getTestSuites() == null || config.getTestSuites().isEmpty()) {
            // fallback: wszystkie
            return allSuites.values().stream()
                    .flatMap(List::stream)
                    .toList();
        }

        List<EvalSample> result = new ArrayList<>();

        for (String suiteName : config.getTestSuites()) {
            EvalSuite suite = EvalSuite.valueOf(suiteName);
            result.addAll(allSuites.getOrDefault(suite, List.of()));
        }

        return result;
    }

    public List<EvalSample> samplesForSuites(List<String> suites) {

        if (suites == null || suites.isEmpty()) {
            return allSuites.values().stream()
                    .flatMap(List::stream)
                    .toList();
        }

        return suites.stream()
                .map(EvalSuite::valueOf)
                .flatMap(suite -> allSuites.getOrDefault(suite, List.of()).stream())
                .toList();
    }

}
