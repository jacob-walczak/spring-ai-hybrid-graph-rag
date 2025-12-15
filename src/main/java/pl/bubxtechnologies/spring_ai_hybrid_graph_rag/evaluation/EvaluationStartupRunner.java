package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.config.rag.RagEvaluationConfig;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.ingestion.IngestCompletedEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class EvaluationStartupRunner {

    private final EvalRunnerMain evalRunnerMain;
    private final RagEvaluationConfig ragEvaluationConfig;

    @EventListener(IngestCompletedEvent.class)
    @Async
    public void runEvaluation() {

        if (!ragEvaluationConfig.isEnabled()) {
            log.info("[EVAL] Evaluation disabled");
            return;
        }

        try {
            log.info("[EVAL] Starting evaluation...");
            evalRunnerMain.run();
            log.info("[EVAL] Evaluation finished");
        } catch (Exception e) {
            log.error("[EVAL] Evaluation failed", e);
        }
    }
}
