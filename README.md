# Spring AI Hybrid Graph RAG (R&D)

A **research-grade Hybrid Retrieval-Augmented Generation (RAG)** system
implemented in **Spring Boot + Spring AI**.

This repository is designed as an **R&D and evaluation testbed** for
retrieval quality, system design trade-offs, and production-oriented
LLM integration — **not** as a chatbot demo or prompt playground.

---

## 🎯 Project Intent

This project exists to answer one question:

> *How do different retrieval strategies behave under controlled,
auditable, production-like conditions?*

The focus is on:
- retrieval correctness
- honest evaluation
- system-level trade-offs

---

## 🔍 Key Capabilities

- **Hybrid retrieval**
  - BM25 (lexical)
  - Vector search (semantic)
  - Reciprocal Rank Fusion (RRF)
- **Graph-based context expansion**
  - Neo4j knowledge graph
  - structural and semantic relations
- **Optional reranking**
  - LLM-based (strict JSON contracts)
  - heuristic baseline
  - hard fallbacks
- **Research-grade evaluation**
  - concept-level ground truth
  - reproducible metrics
  - offline + interactive execution
- **Evaluation UI**
  - manual experiment control
  - per-query inspection
  - configurable experiment parameters (`topK`)

---

## 🧠 High-Level Architecture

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
│ Reranking      │  (optional)
└───────┬────────┘
        │
┌───────▼────────┐
│ Context Chunks │
└────────────────┘
```

Retrieval and generation are **intentionally decoupled**.

---

## 🧩 Core Components

### Retrieval Layer
- **BM25** (Elasticsearch)
- **Dense vector search** (Elasticsearch `dense_vector`)
- **Rank fusion** using Reciprocal Rank Fusion (RRF)

### Knowledge Graph
- **Neo4j** graph of documents and chunks
- Structural relations:
  - `NEXT`, `PREVIOUS`, `PART_OF`
- Semantic relations:
  - `REFERENCES`, `IMPLEMENTS`, etc.
- Bounded K-hop expansion with safety limits

### Reranking
- Optional **LLM-based reranker**
- Strict JSON contracts
- Deterministic fallback behavior

### Ingestion / ETL
- Semantic document parsing (HTML / XML / Asciidoctor)
- Section-aware chunking
- Stable chunk identifiers (`chunk_ref`)
- Offline and cached embedding ingestion

---

## 🧪 Evaluation Methodology (Core Focus)

### Why Concept-Level Evaluation

Traditional chunk-level RAG evaluation is:
- brittle
- sensitive to chunking strategy
- difficult to audit

This project evaluates **logical concepts**, not raw text chunks.

### Core Principle

- **Chunks carry knowledge**
- **Concepts represent knowledge**

A retrieval is considered correct when:

> *Any retrieved chunk maps to any expected logical concept.*

### Ground Truth (Gold Concepts)

Concepts are defined **explicitly and manually** in a registry:

Examples:
- `AI_MODEL_API`
- `VECTOR_STORE_API`
- `TOOL_CALLING_API`

This ensures:
- no benchmark leakage
- no heuristic shortcuts
- full auditability

---

## 📊 Metrics

Metrics are computed at the **concept level**:

- `Recall@K` (primary signal)
- `MRR@K`
- `nDCG@K`
- `Precision@K` (diagnostic only)
- end-to-end latency

Binary relevance is used — no score inflation.

---

## 🖥 Evaluation UI (R&D Instrument)

The project includes a lightweight **Evaluation UI** designed for
interactive experimentation.

The UI allows:

- selecting evaluation suites (EASY / MEDIUM / HARD / API / RAG / CROSS_MODULE)
- configuring experiment parameters (e.g. `topK`)
- manually triggering evaluation runs
- inspecting aggregate metrics
- inspecting per-query results and expected concepts

### Experiment Parameters

`topK` is treated as an **experiment parameter**, not a static configuration:

- configurable directly in the UI
- default value: `10`
- sent explicitly with each evaluation run

All displayed metrics (`Recall@K`, `MRR@K`, `nDCG@K`) correspond exactly
to the selected `topK` value.

---

## 🚀 Running the Project

### Infrastructure

```bash
docker compose up -d
````

Services:

* Elasticsearch → `localhost:9200`
* Neo4j → `localhost:7687`
* Neo4j UI → `http://localhost:7474`

---

### LLM Dependency (Local Inference)

This project assumes access to a **local LLM runtime** for:

- embedding generation
- optional reranking
- optional reasoning components

By default, the system is configured to use **Ollama** running locally.

> Ollama is treated as an external dependency and is **not** included
> in the provided `docker-compose.yml`.

This design reflects a **production-oriented, on-prem friendly setup**,
where LLM runtimes are often managed separately due to:
- hardware requirements (CPU / GPU)
- security constraints
- cost and resource isolation

#### Prerequisites

Make sure Ollama is running locally:

```bash
ollama serve
```

---

### Application Configuration

```yaml
evaluation:
  enabled: true
  topK: 10
```

When enabled, evaluation runs automatically after ingestion.

---

### Start Application

```bash
./gradlew bootRun
```

---

## 🔬 What This Project Is (and Is Not)

### ✅ This project IS:

* a **research-grade RAG system**
* an evaluation and experimentation platform
* a reference architecture for Spring AI + hybrid retrieval

### ❌ This project is NOT:

* a chatbot UI
* a prompt-engineering demo
* a leaderboard-optimized benchmark hack

---

## ✨ Final Note

If you care about **retrieval correctness**, **evaluation honesty**
and **system design trade-offs** more than demos — this repository
is intentionally built for that purpose.
