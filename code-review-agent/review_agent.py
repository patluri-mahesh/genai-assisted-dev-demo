#!/usr/bin/env python3
"""
AI-Powered Code Review Agent

Uses the OpenAI API to review Java/Spring Boot code diffs.
Detects: security issues, performance problems, code smells,
         missing tests, API design issues.

Usage:
    export OPENAI_API_KEY=your-key
    python review_agent.py --file MyService.java
    python review_agent.py --diff changes.diff
"""

import os
import sys
import argparse
import json
import urllib.request
import urllib.error

OPENAI_API_URL = "https://api.openai.com/v1/chat/completions"

SYSTEM_PROMPT = """You are a senior Java/Spring Boot code reviewer.
Review the provided code and identify:

1. SECURITY ISSUES: SQL injection, missing auth, exposed secrets, insecure deserialization
2. PERFORMANCE: N+1 queries, missing indexes, inefficient loops, blocking calls
3. CODE QUALITY: Long methods, missing validation, poor error handling, code duplication
4. SPRING BEST PRACTICES: Incorrect transaction boundaries, missing @Transactional, wrong scope
5. TEST COVERAGE: Untested edge cases, missing null checks, uncovered error paths
6. API DESIGN: Non-RESTful design, missing pagination, improper HTTP status codes

Format your response as JSON:
{
  "summary": "Brief overall assessment",
  "issues": [
    {
      "severity": "HIGH|MEDIUM|LOW",
      "category": "SECURITY|PERFORMANCE|CODE_QUALITY|SPRING|TESTING|API_DESIGN",
      "line": "approximate line or method name",
      "issue": "Description of the problem",
      "suggestion": "How to fix it"
    }
  ],
  "positives": ["Things done well"],
  "score": 1-10
}"""

def read_file(path: str) -> str:
    with open(path, "r", encoding="utf-8") as f:
        return f.read()

def call_openai(code: str, api_key: str) -> dict:
    payload = {
        "model": "gpt-3.5-turbo",
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": f"Review this code:\n\n```java\n{code}\n```"}
        ],
        "temperature": 0.2,
        "max_tokens": 2000
    }

    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(
        OPENAI_API_URL,
        data=data,
        headers={
            "Authorization": f"Bearer {api_key}",
            "Content-Type": "application/json"
        }
    )

    with urllib.request.urlopen(req) as response:
        result = json.loads(response.read().decode("utf-8"))
        content = result["choices"][0]["message"]["content"]
        # Strip markdown code fences if present
        content = content.strip().lstrip("```json").rstrip("```").strip()
        return json.loads(content)

def format_report(review: dict) -> str:
    lines = []
    lines.append("=" * 60)
    lines.append("AI CODE REVIEW REPORT")
    lines.append("=" * 60)
    lines.append(f"\nScore: {review.get('score', 'N/A')}/10")
    lines.append(f"Summary: {review.get('summary', '')}\n")

    issues = review.get("issues", [])
    if issues:
        lines.append(f"Issues Found ({len(issues)}):")
        lines.append("-" * 40)
        for issue in sorted(issues, key=lambda x: ["HIGH","MEDIUM","LOW"].index(x.get("severity","LOW"))):
            severity = issue.get("severity", "?")
            emoji = {"HIGH": "🔴", "MEDIUM": "🟡", "LOW": "🟢"}.get(severity, "⚪")
            lines.append(f"\n{emoji} [{severity}] {issue.get('category', '')} — {issue.get('line', '')}")
            lines.append(f"   Issue:      {issue.get('issue', '')}")
            lines.append(f"   Suggestion: {issue.get('suggestion', '')}")

    positives = review.get("positives", [])
    if positives:
        lines.append("\n✅ Positives:")
        for p in positives:
            lines.append(f"   - {p}")

    lines.append("\n" + "=" * 60)
    return "\n".join(lines)

def main():
    parser = argparse.ArgumentParser(description="AI Code Review Agent")
    parser.add_argument("--file", help="Java file to review")
    parser.add_argument("--diff", help="Git diff file to review")
    args = parser.parse_args()

    api_key = os.environ.get("OPENAI_API_KEY")
    if not api_key:
        print("Error: OPENAI_API_KEY environment variable not set")
        sys.exit(1)

    if not args.file and not args.diff:
        print("Error: Provide --file or --diff")
        parser.print_help()
        sys.exit(1)

    code = read_file(args.file or args.diff)
    print(f"Reviewing {args.file or args.diff}...")

    review = call_openai(code, api_key)
    print(format_report(review))

    # Save JSON report
    report_path = (args.file or args.diff).replace(".java", "").replace(".diff", "") + "_review.json"
    with open(report_path, "w") as f:
        json.dump(review, f, indent=2)
    print(f"\nFull report saved to: {report_path}")

if __name__ == "__main__":
    main()
