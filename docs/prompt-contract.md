# Prompt 契约

## 通用规则

- 所有 prompt 必须有版本号，例如 `planner.v1`。
- 所有 LLM 输出必须是 JSON，必须通过 Pydantic 校验。
- 禁止编造事实、数字、排名、市场份额、融资金额、营收和用户量。
- 如果证据不足，必须输出 `insufficient_evidence: true` 或在字段中写 `unknown`。
- 所有结论必须引用 `source_chunk_id` 或 `extracted_fact_id`。

## Planner Prompt

- 版本：`planner.v1`
- 输入：任务目标、目标公司、竞品、行业、地区、语言、最大来源数。

Input Schema:

```json
{
  "task_id": "string",
  "target_company": "string",
  "competitors": ["string"],
  "industry": "string",
  "region": "string",
  "language": "string",
  "objective": "string",
  "max_sources": 20
}
```

Output Schema:

```json
{
  "prompt_version": "planner.v1",
  "search_queries": ["string"],
  "analysis_dimensions": ["product", "pricing", "channel", "market_position"],
  "required_outputs": ["swot", "comparison_table", "recommendations"],
  "insufficient_input": false,
  "clarification_questions": []
}
```

Pydantic:

```python
class PlannerOutput(BaseModel):
    prompt_version: Literal["planner.v1"]
    search_queries: list[str]
    analysis_dimensions: list[str]
    required_outputs: list[str]
    insufficient_input: bool
    clarification_questions: list[str]
```

## Extract Prompt

- 版本：`extract.v1`
- 输入：清洗后的 chunk、来源元数据、分析维度。

Input Schema:

```json
{
  "source_document_id": "uuid",
  "source_chunk_id": "uuid",
  "title": "string",
  "url": "string",
  "chunk_text": "string",
  "analysis_dimensions": ["string"]
}
```

Output Schema:

```json
{
  "prompt_version": "extract.v1",
  "facts": [
    {
      "fact_type": "PRICING",
      "claim": "string",
      "metric_name": "string|null",
      "metric_value": 123.45,
      "metric_unit": "USD|null",
      "confidence": 0.85,
      "source_document_id": "uuid",
      "source_chunk_id": "uuid"
    }
  ],
  "insufficient_evidence": false
}
```

Pydantic:

```python
class ExtractedFactItem(BaseModel):
    fact_type: Literal["PRODUCT", "PRICING", "MARKET", "CHANNEL", "CUSTOMER", "TECHNOLOGY", "FINANCIAL", "SWOT", "OTHER"]
    claim: str
    metric_name: str | None = None
    metric_value: float | None = None
    metric_unit: str | None = None
    confidence: float = Field(ge=0, le=1)
    source_document_id: UUID
    source_chunk_id: UUID

class ExtractOutput(BaseModel):
    prompt_version: Literal["extract.v1"]
    facts: list[ExtractedFactItem]
    insufficient_evidence: bool
```

## Analysis Prompt

- 版本：`analysis.v1`
- 输入：目标、竞品、事实 ID、RAG chunk 引用。

Output Schema:

```json
{
  "prompt_version": "analysis.v1",
  "key_findings": [
    {
      "finding": "string",
      "confidence": 0.8,
      "evidence_fact_ids": ["uuid"],
      "source_chunk_ids": ["uuid"]
    }
  ],
  "comparison_table": [
    {
      "dimension": "pricing",
      "target_company_value": "string",
      "competitor_values": {
        "BYD": "string"
      },
      "source_chunk_ids": ["uuid"]
    }
  ],
  "risks": [
    {
      "risk": "string",
      "severity": "MEDIUM",
      "source_chunk_ids": ["uuid"]
    }
  ],
  "insufficient_evidence": false
}
```

Pydantic:

```python
class AnalysisFinding(BaseModel):
    finding: str
    confidence: float = Field(ge=0, le=1)
    evidence_fact_ids: list[UUID]
    source_chunk_ids: list[UUID]

class ComparisonRow(BaseModel):
    dimension: str
    target_company_value: str
    competitor_values: dict[str, str]
    source_chunk_ids: list[UUID]

class AnalysisOutput(BaseModel):
    prompt_version: Literal["analysis.v1"]
    key_findings: list[AnalysisFinding]
    comparison_table: list[ComparisonRow]
    risks: list[dict]
    insufficient_evidence: bool
```

## Review Prompt

- 版本：`review.v1`
- 目的：检查是否存在无来源结论、数字编造、引用错配、过度推断。

Output Schema:

```json
{
  "prompt_version": "review.v1",
  "score": 0.9,
  "passed": true,
  "issues": [
    {
      "severity": "LOW",
      "issue_type": "MISSING_CITATION",
      "message": "string",
      "affected_section": "comparison_table"
    }
  ],
  "required_fixes": []
}
```

Pydantic:

```python
class ReviewIssue(BaseModel):
    severity: Literal["LOW", "MEDIUM", "HIGH"]
    issue_type: Literal["MISSING_CITATION", "UNSUPPORTED_NUMBER", "CONTRADICTION", "OVERCLAIM", "FORMAT_ERROR"]
    message: str
    affected_section: str

class ReviewOutput(BaseModel):
    prompt_version: Literal["review.v1"]
    score: float = Field(ge=0, le=1)
    passed: bool
    issues: list[ReviewIssue]
    required_fixes: list[str]
```

## Report Prompt

- 版本：`report.v1`
- 输出格式：Markdown + citation list。

Output Schema:

```json
{
  "prompt_version": "report.v1",
  "title": "新能源汽车竞品分析报告",
  "summary": "string",
  "content_markdown": "## 摘要\n...",
  "citations": [
    {
      "citation_id": "c001",
      "section_key": "summary",
      "source_document_id": "uuid",
      "source_chunk_id": "uuid",
      "extracted_fact_id": "uuid|null",
      "quote": "short quote",
      "url": "https://example.com"
    }
  ]
}
```

Pydantic:

```python
class ReportCitationOutput(BaseModel):
    citation_id: str
    section_key: str
    source_document_id: UUID
    source_chunk_id: UUID
    extracted_fact_id: UUID | None = None
    quote: str | None = None
    url: str | None = None

class ReportOutput(BaseModel):
    prompt_version: Literal["report.v1"]
    title: str
    summary: str
    content_markdown: str
    citations: list[ReportCitationOutput]
```

