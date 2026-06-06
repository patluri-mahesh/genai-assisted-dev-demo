# AI Code Review Agent

A Python script that uses OpenAI to review Java/Spring Boot code and identify issues.

## Setup

```bash
cd code-review-agent
pip install -r requirements.txt
export OPENAI_API_KEY=your-key-here
```

## Usage

```bash
# Review a single Java file
python review_agent.py --file ../rag-service/src/main/java/com/genai/rag/service/RagQueryService.java

# Review a git diff
git diff HEAD~1 HEAD > changes.diff
python review_agent.py --diff changes.diff
```

## What it checks

- 🔴 **HIGH** — Security: SQL injection, missing auth, exposed secrets
- 🟡 **MEDIUM** — Performance: N+1 queries, blocking calls, missing indexes
- 🟢 **LOW** — Code quality: long methods, code duplication, naming
- Spring best practices: transaction boundaries, bean scope
- Test coverage gaps
- API design issues
