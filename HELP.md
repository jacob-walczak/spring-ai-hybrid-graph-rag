# Spring AI Hybrid Graph RAG

Production-grade **Hybrid Retrieval-Augmented Generation (RAG)** system implemented in **Spring Boot + Spring AI**.

Projekt łączy:
- **BM25 (sparse retrieval)**
- **Vector search (dense retrieval, embeddings)**
- **Rank fusion (RRF)**
- **Graph-based context expansion (Neo4j)**
- **Optional LLM / cross-encoder reranking**
- **Research-grade retrieval evaluation (concept-level)**

Repozytorium jest **referencyjną implementacją architektury RAG**, a nie prostym demo.

---

## 🎯 Design Goals

- deterministyczny, audytowalny retrieval
- separacja **retrieval** od **generation**
- odporność na błędy (fallbacki)
- możliwość **uczciwej ewaluacji jakości retrieval**
- architektura gotowa do:
  - ablation studies
  - eksperymentów badawczych
  - produkcyjnego hardeningu

---

## 🧠 High-Level Architecture

```

```
      ┌────────────┐
      │   Query    │
      └─────┬──────┘
            │
    ┌───────▼────────┐
    │  Sparse (BM25) │
    └───────┬────────┘
            │
    ┌───────▼────────┐
    │ Dense (Vector) │
    └───────┬────────┘
            │
    ┌───────▼────────┐
    │ Rank Fusion    │  (RRF)
    └───────┬────────┘
            │
    ┌───────▼────────┐
    │ Graph Expansion│  (Neo4j)
    └───────┬────────┘
            │
    ┌───────▼────────┐
    │ Reranking      │  (LLM / heuristic)
    └───────┬────────┘
            │
    ┌───────▼────────┐
    │ Context Chunks │
    └────────────────┘
```

````

---

## 🧩 Core Components

### Retrieval
- **BM25** (Elasticsearch)
- **Vector search** (Elasticsearch dense_vector)
- **Rank Fusion**: Reciprocal Rank Fusion (RRF)

### Graph
- **Neo4j** graph of chunks and documents
- Relations:
  - `NEXT`, `PREVIOUS`
  - `PART_OF`
  - semantic edges (`REFERENCES`, `IMPLEMENTS`, etc.)
- K-hop expansion with safety limits

### Reranking
- Optional **LLM-based reranker** (strict JSON contract)
- Heuristic baseline reranker
- Hard fallbacks (reranker failure never breaks pipeline)

### Ingestion / ETL
- HTML / XML (Asciidoctor) semantic extraction
- Section-aware chunking
- Stable chunk identifiers (`chunk_ref`)
- Offline / cached embedding ingestion

---

## 📦 Tech Stack

- **Java 21**
- **Spring Boot 3.5**
- **Spring AI 1.1**
- **Elasticsearch 8.x**
- **Neo4j 5**
- **Ollama** (local LLM + embeddings)

---

## 🚀 Running the Project

### 1️⃣ Infrastructure

```bash
docker compose up -d
````

Services:

* Elasticsearch → `localhost:9200`
* Neo4j → `localhost:7687`
* Neo4j UI → `http://localhost:7474`

---

### 2️⃣ Configure application

Key config (`application.yaml`):

```yaml
rag:
  ingest:
    enabled: true
    dataPath: "./data/docs/test"
    embeddings: true

  retrieval:
    bm25TopK: 20
    vectorTopK: 20
    fusedTopN: 30

  graph:
    enabled: true
    maxHops: 2
    maxExpandedNodes: 50

  rerank:
    enabled: true
    preRankChunkLimit: 15
    topK: 10

  evaluation:
    enabled: true
    topK: 10
```

---

### 3️⃣ Start application

```bash
./gradlew bootRun
```

On startup:

1. Elasticsearch index is created (if missing)
2. Documents are ingested
3. Graph is built
4. Embeddings are generated (optional)
5. **Evaluation runs automatically**

---

## 🔍 API Endpoints

### Query RAG

```http
POST /rag/query
Content-Type: application/json

{
  "query": "How does Spring AI support retrieval augmented generation?"
}
```

Response:

```json
{
  "query": "...",
  "context": [
    {
      "chunkId": "...",
      "content": "...",
      "documentId": "..."
    }
  ]
}
```

---

### Browse Indexed Chunks

```http
GET /chunks?size=20
```

Useful for:

* debugging ingestion
* inspecting concept mapping
* sanity-checking chunking quality

---

## 🧪 Evaluation Methodology (IMPORTANT)

### Why **Concept-Level Evaluation**

Traditional RAG evaluation (chunk-level relevance) is:

* brittle
* unfair for structured documentation
* biased by chunking strategy

This project evaluates **LOGICAL CONCEPTS**, not raw chunks.

### Core idea

* **Chunks are carriers of knowledge**
* **Concepts represent knowledge itself**

A hit occurs when:

> *any retrieved chunk maps to any expected logical concept*

---

### Concepts

Examples:

* `AI_MODEL_API`
* `TOOL_CALLING_API`
* `VECTOR_STORE_API`

Defined **explicitly and manually** in `ConceptRegistry`.

This ensures:

* no leakage
* no automatic heuristics
* full auditability

---

### Metrics

Computed at **concept level**:

* `Recall@K` – primary metric
* `MRR@K`
* `nDCG@K`
* `Precision@K` (diagnostic only)
* latency

Binary relevance, no score inflation.

---

### Example Results

```
Recall@10:    ~0.94
MRR@10:       ~0.82
nDCG@10:      ~0.80
Precision@10: ~0.70 (diagnostic)
Avg Latency:  ~7s
```

These results were obtained on:

* real Spring AI documentation
* hybrid retrieval
* graph expansion
* no fine-tuning
* no benchmark leakage

---

## 🧪 Evaluation Suites

Defined in `EvalSuiteSamples`:

* EASY
* MEDIUM
* HARD
* API_CHAT
* API_TOOLS
* API_VECTOR
* RAG
* CROSS_MODULE

Suites can be enabled selectively via config.

---

## 🔬 What This Project Is (and Is Not)

### ✅ This project IS:

* a **research-grade RAG architecture**
* a testbed for retrieval strategies
* a reference for Spring AI + RAG design
* intentionally explicit and verbose

### ❌ This project is NOT:

* a chatbot UI
* a prompt-engineering playground
* a benchmark-optimized leaderboard hack

---

## 🛠 Future Work

* ablation studies (graph / rerank / fusion)
* answer-level evaluation (LLM-judge)
* latency optimization
* learned cross-encoder reranker
* online feedback loops

---

## 📜 License

MIT (or your choice)

---

## ✨ Final Note

If you care about **retrieval correctness**, **evaluation honesty**
and **system design** more than demos — this repo is for you.

---
