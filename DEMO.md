# R&D Evaluation Walkthrough

This walkthrough focuses on **running controlled retrieval experiments**
and evaluating trade-offs in a **production-oriented RAG architecture**.

It is **not** a user-facing demo or chatbot tutorial.

---

## 1. Prepare test data

Test documentation files are located in:

```

data/docs/test

````

They contain short excerpts from Spring AI documentation and are
automatically ingested on application startup.

The dataset is intentionally small and explicit to enable:
- reproducible experiments
- fair retrieval evaluation
- fast iteration

---

## 2. Start infrastructure dependencies

Start Elasticsearch and Neo4j locally:

- **Elasticsearch** (BM25 + vector search)
- **Neo4j** (graph-based context expansion)

Both are required for the full hybrid retrieval pipeline.

---

## 3. Configure ingestion

Enable ingestion in `application.yml`:

```yaml
rag:
  ingest:
    enabled: true
    data-path: ./data/docs
    embeddings: true
````

On first startup:

* documents are semantically chunked
* chunks are indexed into Elasticsearch
* document–chunk relationships are written to Neo4j
* embeddings are generated (optional)
* a `.ingest.lock` file is created to prevent accidental re-ingestion

---

## 4. Run the application

```bash
./gradlew bootRun
```

After startup, the system is ready to execute
**retrieval-only and retrieval+generation experiments**.

---

## 5. Execute a RAG query

Example request:

```bash
curl -X POST http://localhost:8080/rag/query \
  -H "Content-Type: application/json" \
  -d '{
    "query": "Why combine BM25 and vector search?"
  }'
```

Expected pipeline behavior:

* BM25 retrieves lexical keyword matches
* Vector search retrieves semantic matches
* Results are fused using **Reciprocal Rank Fusion (RRF)**
* Graph expansion adds structurally related context
* Optional reranking selects the final context set

The response returns **context chunks**, not a conversational UI output.

---

## 6. Run offline evaluation (core R&D step)

The project includes an **offline evaluation harness**
designed to measure retrieval quality under controlled conditions.

Example metrics:

* `Recall@K` (primary metric)
* `Precision@K` (diagnostic)
* `MRR@K`
* `nDCG@K`
* end-to-end latency

The goal is **not** to maximize a single score,
but to understand **trade-offs between retrieval strategies**.

You can compare:

* vector-only vs hybrid retrieval
* with and without graph expansion
* with and without reranking

All evaluations run on the same fixed dataset and concept registry.

---

## 6a. Evaluation UI (interactive R&D tool)

The project includes a lightweight **Evaluation UI** designed for
interactive inspection of retrieval quality and fast experimentation.

The UI is intentionally minimal and focuses on **evaluation correctness**
rather than user-facing experience.

It allows:

- selecting evaluation suites (EASY / MEDIUM / HARD / API / RAG / CROSS_MODULE)
- configuring experiment parameters (e.g. `topK`)
- manually triggering evaluation runs
- inspecting **aggregate metrics** and **per-query results**
- verifying expected logical concepts (gold concepts) per query

---

### Evaluation parameters (Top-K)

The `topK` value is treated as an **experiment parameter**, not a static system configuration.

- `topK` is configured directly in the UI
- default value is `10`
- the selected value is sent with each evaluation run:
  
```json
{
  "suites": ["EASY", "MEDIUM"],
  "topK": 10
}
````

All reported metrics (`Recall@K`, `MRR@K`, `nDCG@K`, etc.)
correspond exactly to the `topK` value used in the experiment.

This enables fast comparison of retrieval quality across different `K` values
without restarting the application.

---

### Aggregate metrics view

After an evaluation run, the UI displays aggregated metrics:

* `Recall@K` (primary signal)
* `Precision@K` (diagnostic)
* `MRR@K`
* `nDCG@K`
* average end-to-end latency

Metrics are computed over the selected evaluation suites
using a fixed dataset and concept registry.

---

### Per-query inspection and gold concepts

Each evaluation query includes explicitly defined **expected logical concepts**
(gold concepts), for example:

* `AI_MODEL_API`
* `VECTOR_STORE_API`
* `TOOL_CALLING_API`

A retrieval is considered correct when **any retrieved chunk maps
to any expected concept**.

The UI allows inspection of:

* per-query recall / MRR / nDCG
* retrieved chunks
* expected concepts

This makes evaluation results **auditable and explainable**,
rather than opaque numeric scores.

---

### Automatic evaluation on startup

Evaluation can also be executed automatically on application startup
when enabled via configuration:

```yaml
evaluation:
  enabled: true
```

When enabled:

* evaluation runs after ingestion is completed
* the same gold concept registry is used
* results are immediately available in the UI and logs

This supports fast regression detection when modifying:

* retrieval strategies
* graph expansion rules
* reranking configuration
* chunking logic

---

### Design intent

The Evaluation UI is designed as an **R&D instrument**, not a product feature.

Its primary goals are:

* reproducible experiments
* honest retrieval evaluation
* fast iteration on system design trade-offs

---

## 7. Experiment with feature flags (ablation studies)

Individual pipeline stages can be enabled or disabled:

```yaml
rag:
  graph:
    enabled: false
  rerank:
    enabled: false
```

This allows:

* controlled ablation studies
* isolation of quality improvements
* analysis of latency vs relevance trade-offs

---

## 8. Reset ingestion (optional)

To re-run ingestion from scratch:

1. Stop the application
2. Delete the `.ingest.lock` file
3. Restart the application

This ensures a clean and reproducible ingestion cycle.

---

## Notes

This walkthrough is intentionally **explicit and verbose**.

The project is designed as an **R&D testbed**, not a polished product demo.
Its primary focus is:

* retrieval correctness
* evaluation honesty
* system design trade-offs