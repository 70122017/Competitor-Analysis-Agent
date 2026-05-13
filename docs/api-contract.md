# API 契约

## 通用规则

- 字段命名：JSON 使用 `snake_case`，Java/Python 内部可映射为各自风格。
- 时间格式：ISO-8601 UTC 字符串，例如 `2026-05-14T10:00:00Z`。
- ID 格式：UUID v4 字符串。
- 金额：`estimated_cost_usd` 使用 decimal number，保留 6 位以内。
- 分页参数：`page` 从 1 开始，`page_size` 默认 20，最大 100。
- 响应包裹格式：

```json
{
  "request_id": "req_20260514_0001",
  "data": {},
  "error": null
}
```

错误格式：

```json
{
  "request_id": "req_20260514_0001",
  "data": null,
  "error": {
    "error_code": "TASK_NOT_FOUND",
    "message": "analysis task not found",
    "details": {
      "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111"
    }
  }
}
```

## 通用错误码

| error_code | HTTP | 含义 |
|---|---:|---|
| VALIDATION_ERROR | 400 | 请求字段不合法 |
| UNAUTHORIZED | 401 | 未认证 |
| FORBIDDEN | 403 | 无权限 |
| TASK_NOT_FOUND | 404 | 任务不存在 |
| RUN_NOT_FOUND | 404 | 运行记录不存在 |
| REPORT_NOT_FOUND | 404 | 报告不存在 |
| IDEMPOTENCY_CONFLICT | 409 | 幂等键冲突 |
| TASK_STATUS_CONFLICT | 409 | 任务状态不允许当前操作 |
| AGENT_SERVICE_UNAVAILABLE | 503 | FastAPI 不可用 |
| LLM_PROVIDER_ERROR | 502 | 模型调用失败 |
| CRAWL_BLOCKED | 422 | 抓取策略禁止 |
| RATE_LIMITED | 429 | 请求被限流 |
| INTERNAL_ERROR | 500 | 未分类服务端错误 |

## 前端调用 Spring Boot

### 创建分析任务

- Method: `POST`
- Path: `/api/v1/analysis-tasks`

Request:

```json
{
  "title": "新能源汽车竞品分析",
  "target_company": "Tesla",
  "competitors": ["BYD", "NIO", "XPeng"],
  "industry": "Electric Vehicle",
  "region": "CN",
  "language": "zh-CN",
  "objective": "比较产品、价格、渠道和市场定位",
  "manual_sources": [
    {
      "title": "用户上传资料",
      "source_type": "MANUAL_TEXT",
      "content": "内部访谈摘要..."
    }
  ],
  "options": {
    "mock_mode": true,
    "max_sources": 20,
    "report_format": "MARKDOWN"
  }
}
```

Response:

```json
{
  "request_id": "req_20260514_0001",
  "data": {
    "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
    "status": "DRAFT",
    "created_at": "2026-05-14T10:00:00Z"
  },
  "error": null
}
```

### 启动任务

- Method: `POST`
- Path: `/api/v1/analysis-tasks/{task_id}/runs`
- Header: `Idempotency-Key: run_2f3d3d1c_001`

Request:

```json
{
  "triggered_by": "user_001",
  "mock_mode": true,
  "llm_provider": "MOCK",
  "fallback_llm_provider": "MOCK"
}
```

Response:

```json
{
  "request_id": "req_20260514_0002",
  "data": {
    "run_id": "4fbc6a6e-df60-41c1-8d8f-b72477773333",
    "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
    "status": "QUEUED"
  },
  "error": null
}
```

### 查询任务详情

- Method: `GET`
- Path: `/api/v1/analysis-tasks/{task_id}`

Response:

```json
{
  "request_id": "req_20260514_0003",
  "data": {
    "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
    "title": "新能源汽车竞品分析",
    "target_company": "Tesla",
    "competitors": ["BYD", "NIO", "XPeng"],
    "industry": "Electric Vehicle",
    "region": "CN",
    "language": "zh-CN",
    "status": "RUNNING",
    "latest_run_id": "4fbc6a6e-df60-41c1-8d8f-b72477773333",
    "created_at": "2026-05-14T10:00:00Z",
    "updated_at": "2026-05-14T10:03:00Z"
  },
  "error": null
}
```

### 查询运行日志

- Method: `GET`
- Path: `/api/v1/analysis-tasks/{task_id}/runs/{run_id}/steps`

Response:

```json
{
  "request_id": "req_20260514_0004",
  "data": {
    "items": [
      {
        "step_log_id": "9d3f4d45-df98-4bc1-85f8-2ac5c6664444",
        "node_name": "planner",
        "status": "SUCCEEDED",
        "started_at": "2026-05-14T10:01:00Z",
        "ended_at": "2026-05-14T10:01:05Z",
        "message": "plan generated",
        "token_usage": {
          "prompt_tokens": 1200,
          "completion_tokens": 300,
          "total_tokens": 1500
        },
        "estimated_cost_usd": 0.000000
      }
    ]
  },
  "error": null
}
```

### 查询来源和事实

- Method: `GET`
- Path: `/api/v1/analysis-tasks/{task_id}/sources`

Response:

```json
{
  "request_id": "req_20260514_0005",
  "data": {
    "documents": [
      {
        "source_document_id": "73a6e5c9-183e-4c7e-9cda-111122223333",
        "title": "BYD 2025 Annual Report",
        "url": "https://example.com/byd-report",
        "domain": "example.com",
        "source_type": "WEB",
        "crawl_status": "FETCHED",
        "published_at": "2026-03-01T00:00:00Z"
      }
    ],
    "facts": [
      {
        "extracted_fact_id": "0d4ea03f-bfe7-4663-8d6f-999900001111",
        "claim": "BYD increased overseas sales in 2025.",
        "confidence": 0.82,
        "source_document_id": "73a6e5c9-183e-4c7e-9cda-111122223333",
        "source_chunk_id": "5c97b5d1-6c8a-4906-926c-777788889999"
      }
    ]
  },
  "error": null
}
```

### 查询报告

- Method: `GET`
- Path: `/api/v1/analysis-tasks/{task_id}/reports/latest`

Response:

```json
{
  "request_id": "req_20260514_0006",
  "data": {
    "report_id": "c24f4d6a-6404-477e-9993-333344445555",
    "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
    "version": 1,
    "status": "PUBLISHED",
    "format": "MARKDOWN",
    "title": "新能源汽车竞品分析报告",
    "content": "## 摘要\n...",
    "citations": [
      {
        "citation_id": "c001",
        "source_document_id": "73a6e5c9-183e-4c7e-9cda-111122223333",
        "source_chunk_id": "5c97b5d1-6c8a-4906-926c-777788889999",
        "quote": "short quoted evidence",
        "url": "https://example.com/byd-report"
      }
    ],
    "created_at": "2026-05-14T10:10:00Z"
  },
  "error": null
}
```

## Spring Boot 调用 FastAPI

### 启动 Agent Workflow

- Method: `POST`
- Path: `/agent/v1/workflows/competitor-analysis/runs`

Request:

```json
{
  "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
  "run_id": "4fbc6a6e-df60-41c1-8d8f-b72477773333",
  "callback_base_url": "http://backend:8080/internal/api/v1",
  "target_company": "Tesla",
  "competitors": ["BYD", "NIO", "XPeng"],
  "industry": "Electric Vehicle",
  "region": "CN",
  "language": "zh-CN",
  "objective": "比较产品、价格、渠道和市场定位",
  "manual_source_document_ids": ["11111111-1111-1111-1111-111111111111"],
  "options": {
    "mock_mode": true,
    "llm_provider": "MOCK",
    "fallback_llm_provider": "MOCK",
    "max_sources": 20,
    "max_crawl_pages_per_domain": 5,
    "rag_top_k": 8
  }
}
```

Response:

```json
{
  "request_id": "req_agent_0001",
  "data": {
    "accepted": true,
    "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
    "run_id": "4fbc6a6e-df60-41c1-8d8f-b72477773333",
    "workflow_status": "ACCEPTED"
  },
  "error": null
}
```

### 查询 Agent 运行状态

- Method: `GET`
- Path: `/agent/v1/workflows/competitor-analysis/runs/{run_id}`

Response:

```json
{
  "request_id": "req_agent_0002",
  "data": {
    "run_id": "4fbc6a6e-df60-41c1-8d8f-b72477773333",
    "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
    "workflow_status": "RUNNING",
    "current_node": "rag_retrieve",
    "failed_node": null,
    "error_code": null,
    "error_message": null
  },
  "error": null
}
```

## FastAPI 回写 Spring Boot

### 回写步骤日志

- Method: `POST`
- Path: `/internal/api/v1/agent-runs/{run_id}/step-logs`

Request:

```json
{
  "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
  "node_name": "extract",
  "status": "SUCCEEDED",
  "message": "facts extracted",
  "input_ref": "state:v1:extract:input",
  "output_ref": "state:v1:extract:output",
  "error_code": null,
  "error_message": null,
  "token_usage": {
    "prompt_tokens": 2000,
    "completion_tokens": 600,
    "total_tokens": 2600
  },
  "estimated_cost_usd": 0.000000,
  "started_at": "2026-05-14T10:02:00Z",
  "ended_at": "2026-05-14T10:02:20Z"
}
```

Response: `{ "request_id": "req_cb_0001", "data": { "accepted": true }, "error": null }`

### 批量回写来源、分块、事实

- Method: `POST`
- Path: `/internal/api/v1/analysis-tasks/{task_id}/evidence:batch-upsert`

Request:

```json
{
  "run_id": "4fbc6a6e-df60-41c1-8d8f-b72477773333",
  "documents": [
    {
      "source_document_id": "73a6e5c9-183e-4c7e-9cda-111122223333",
      "title": "BYD 2025 Annual Report",
      "url": "https://example.com/byd-report",
      "domain": "example.com",
      "source_type": "WEB",
      "crawl_status": "FETCHED",
      "content_hash": "sha256:abc123",
      "published_at": "2026-03-01T00:00:00Z"
    }
  ],
  "chunks": [
    {
      "source_chunk_id": "5c97b5d1-6c8a-4906-926c-777788889999",
      "source_document_id": "73a6e5c9-183e-4c7e-9cda-111122223333",
      "chunk_index": 0,
      "text": "Short cleaned chunk text.",
      "token_count": 12,
      "embedding_ref": "qdrant:competitor_chunks:point_001"
    }
  ],
  "facts": [
    {
      "extracted_fact_id": "0d4ea03f-bfe7-4663-8d6f-999900001111",
      "source_document_id": "73a6e5c9-183e-4c7e-9cda-111122223333",
      "source_chunk_id": "5c97b5d1-6c8a-4906-926c-777788889999",
      "fact_type": "MARKET",
      "claim": "BYD increased overseas sales in 2025.",
      "metric_name": "overseas_sales_growth",
      "metric_value": null,
      "metric_unit": null,
      "confidence": 0.82
    }
  ]
}
```

Response: `{ "request_id": "req_cb_0002", "data": { "accepted": true }, "error": null }`

### 回写报告

- Method: `POST`
- Path: `/internal/api/v1/analysis-tasks/{task_id}/reports`

Request:

```json
{
  "run_id": "4fbc6a6e-df60-41c1-8d8f-b72477773333",
  "report_id": "c24f4d6a-6404-477e-9993-333344445555",
  "version": 1,
  "format": "MARKDOWN",
  "status": "PUBLISHED",
  "title": "新能源汽车竞品分析报告",
  "content": "## 摘要\n...",
  "summary": "Tesla、BYD、NIO、XPeng 在价格、渠道和技术叙事上差异明显。",
  "citations": [
    {
      "citation_id": "c001",
      "source_document_id": "73a6e5c9-183e-4c7e-9cda-111122223333",
      "source_chunk_id": "5c97b5d1-6c8a-4906-926c-777788889999",
      "quote": "short quoted evidence",
      "url": "https://example.com/byd-report"
    }
  ]
}
```

Response: `{ "request_id": "req_cb_0003", "data": { "accepted": true }, "error": null }`

### 回写运行状态

- Method: `PATCH`
- Path: `/internal/api/v1/agent-runs/{run_id}/status`

Request:

```json
{
  "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
  "status": "SUCCEEDED",
  "current_node": "done",
  "failed_node": null,
  "error_code": null,
  "error_message": null
}
```

Response: `{ "request_id": "req_cb_0004", "data": { "accepted": true }, "error": null }`

