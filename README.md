# 🤖 GenAI Assisted Development Demo

A practical demonstration of AI-assisted backend development workflows:

1. **RAG Service** — A working Spring Boot RAG (Retrieval-Augmented Generation) pipeline using LangChain4j
2. **GitHub Copilot Patterns** — Real prompt patterns for Java/Spring Boot development
3. **AI Code Review Agent** — Python script that reviews code using OpenAI API

---

## What is RAG?

```
Your Documents (PDF, TXT)
        │
        ▼
  Text Extraction
        │
        ▼
  Chunking (500-char chunks with 200-char overlap)
        │
        ▼
  Embedding (all-MiniLM-L6-v2 — runs locally, no API key)
        │
        ▼
  Vector Store (in-memory cosine similarity search)
        │
        ▼
  ── At Query Time ──
        │
  User Question → Embed → Find Top-K Similar Chunks
        │
  Build Prompt (question + retrieved context)
        │
  LLM (OpenAI GPT) → Grounded Answer (no hallucination)
```

**Why RAG over plain LLM?**
- LLMs are trained on public data up to a cutoff date
- RAG grounds answers in YOUR private documents
- Dramatically reduces hallucination
- Allows citing exact sources

---

## Quick Start

```bash
git clone https://github.com/patluri-mahesh/genai-assisted-dev-demo.git
cd genai-assisted-dev-demo

# Optional: set OpenAI API key for real LLM answers
export OPENAI_API_KEY=your-key-here

# Start with Docker Compose
docker-compose up --build

# Service available at http://localhost:8095
```

## API Endpoints

```bash
# Upload a document (PDF or TXT)
curl -X POST http://localhost:8095/api/rag/upload \
  -F "file=@sample-documents/microservices-guide.txt"

# Ask a question
curl -X POST http://localhost:8095/api/rag/query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the database per service pattern?", "maxResults": 3}'

# List indexed documents
curl http://localhost:8095/api/rag/documents

# View query history
curl http://localhost:8095/api/rag/history

# Stats (document count, chunk count)
curl http://localhost:8095/api/rag/stats
```

## Demo Without API Key

The embedding model (all-MiniLM-L6-v2) runs **locally** — no API key needed.
Vector search works fully without any external API.
Without an OpenAI key, the LLM step returns a demo message.
Set `OPENAI_API_KEY` for real LLM-generated answers.

## Running Tests

```bash
cd rag-service
mvn test
```

## Project Structure

```
genai-assisted-dev-demo/
├── rag-service/                         # Spring Boot RAG pipeline
│   └── src/main/java/com/genai/rag/
│       ├── config/LangChainConfig.java  # EmbeddingModel + ChatLanguageModel beans
│       ├── vectorstore/                 # In-memory cosine similarity store
│       ├── embedding/EmbeddingService   # Text → float[] using MiniLM
│       ├── service/DocumentProcessor    # Parse → chunk → embed → index
│       ├── service/RagQueryService      # Embed question → search → prompt → LLM
│       ├── model/                       # Entities, DTOs, repositories
│       └── controller/RagController     # REST API
├── copilot-patterns/                    # GitHub Copilot prompt guides
│   ├── 01-entity-generation.md
│   ├── 02-repository-methods.md
│   ├── 03-test-generation.md
│   ├── 04-rest-controller.md
│   └── 05-sql-generation.md
├── code-review-agent/                   # Python AI code review script
│   ├── review_agent.py
│   └── README.md
├── sample-documents/                    # Sample docs to upload and query
│   ├── microservices-guide.txt
│   └── kafka-patterns.txt
├── docker-compose.yml
└── docs/
```

## Tech Stack

- Java 17, Spring Boot 3.2
- LangChain4j 0.24 — Java LLM framework
- all-MiniLM-L6-v2 — local embedding model (no API key)
- OpenAI GPT-3.5 — chat completion (optional)
- PDFBox — PDF text extraction
- PostgreSQL — document metadata + query history
- In-memory vector store with cosine similarity
- Python 3 — code review agent (stdlib only, no pip deps)
