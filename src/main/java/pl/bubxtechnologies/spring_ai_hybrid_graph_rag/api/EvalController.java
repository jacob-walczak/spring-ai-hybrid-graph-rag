package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.EvalRunRequest;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.api.dto.EvalRunResponse;
import pl.bubxtechnologies.spring_ai_hybrid_graph_rag.evaluation.EvaluationService;

// api/EvalController.java
@RestController
@RequestMapping("/eval")
@RequiredArgsConstructor
public class EvalController {

    private final EvaluationService service;

    @PostMapping("/run")
    public EvalRunResponse run(@RequestBody EvalRunRequest req) throws Exception {
        return service.run(req.suites(), req.topK());
    }
}

