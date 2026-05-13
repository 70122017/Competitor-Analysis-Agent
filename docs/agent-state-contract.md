# Agent State 契约

## State 版本

- 名称：`CompetitorWorkflowState`
- 当前版本：`state.v1`
- 序列化格式：JSON。
- 存储位置：`agent_state_snapshot.state_json`。
- 禁止保存：`raw_html`、完整 PDF 文本、完整网页正文、密钥、Cookie、个人敏感信息、超过 4000 tokens 的单字段正文。

## CompetitorWorkflowState 字段

```json
{
  "state_version": "state.v1",
  "task_id": "2f3d3d1c-7d20-4e3e-9a8b-8bb0b70c1111",
  "run_id": "4fbc6a6e-df60-41c1-8d8f-b72477773333",
  "status": "RUNNING",
  "current_node": "planner",
  "failed_node": null,
  "error_code": null,
  "error_message": null,
  "target_company": "Tesla",
  "competitors": ["BYD", "NIO", "XPeng"],
  "industry": "Electric Vehicle",
  "region": "CN",
  "language": "zh-CN",
  "objective": "比较产品、价格、渠道和市场定位",
  "options": {
    "mock_mode": true,
    "llm_provider": "MOCK",
    "fallback_llm_provider": "MOCK",
    "max_sources": 20,
    "max_crawl_pages_per_domain": 5,
    "rag_top_k": 8
  },
  "plan": {
    "search_queries": ["Tesla BYD NIO XPeng pricing 2026"],
    "analysis_dimensions": ["product", "pricing", "channel", "market_position"],
    "required_outputs": ["swot", "comparison_table", "recommendations"]
  },
  "search_results": [
    {
      "title": "Example source",
      "url": "https://example.com/source",
      "domain": "example.com",
      "snippet": "short snippet",
      "status": "PENDING"
    }
  ],
  "source_document_ids": ["73a6e5c9-183e-4c7e-9cda-111122223333"],
  "source_chunk_ids": ["5c97b5d1-6c8a-4906-926c-777788889999"],
  "extracted_fact_ids": ["0d4ea03f-bfe7-4663-8d6f-999900001111"],
  "rag_context_refs": [
    {
      "source_chunk_id": "5c97b5d1-6c8a-4906-926c-777788889999",
      "score": 0.87
    }
  ],
  "analysis_result": {
    "key_findings": [],
    "comparison_table": [],
    "risks": []
  },
  "review_result": {
    "score": 0.9,
    "issues": []
  },
  "report_id": null,
  "token_usage_total": {
    "prompt_tokens": 0,
    "completion_tokens": 0,
    "total_tokens": 0
  },
  "estimated_cost_usd_total": 0.0,
  "retry_count": 0,
  "created_at": "2026-05-14T10:00:00Z",
  "updated_at": "2026-05-14T10:00:00Z"
}
```

## 节点读写契约

| 节点 | 读取字段 | 写入字段 |
|---|---|---|
| `load_task` | `task_id`, `run_id` | `target_company`, `competitors`, `industry`, `region`, `language`, `objective`, `options` |
| `planner` | `target_company`, `competitors`, `industry`, `region`, `objective`, `options` | `plan`, `token_usage_total`, `estimated_cost_usd_total` |
| `search` | `plan.search_queries`, `options.max_sources` | `search_results` |
| `crawl` | `search_results`, `options.max_crawl_pages_per_domain` | `source_document_ids`，并回写 `source_document` |
| `clean_chunk` | `source_document_ids` | `source_chunk_ids`，并回写 `source_chunk` |
| `embed_index` | `source_chunk_ids` | `rag_context_refs.embedding_ref`，并写 Qdrant |
| `extract` | `source_chunk_ids`, `plan.analysis_dimensions` | `extracted_fact_ids`，并回写 `extracted_fact` |
| `rag_retrieve` | `objective`, `extracted_fact_ids`, `source_chunk_ids`, `options.rag_top_k` | `rag_context_refs` |
| `analysis` | `target_company`, `competitors`, `rag_context_refs`, `extracted_fact_ids` | `analysis_result`, `token_usage_total`, `estimated_cost_usd_total` |
| `review` | `analysis_result`, `extracted_fact_ids`, `rag_context_refs` | `review_result` |
| `report` | `analysis_result`, `review_result`, `rag_context_refs`, `language` | `report_id`，并回写 `report` 和 `report_citation` |
| `finalize` | `report_id`, `status` | `status`, `current_node` |

## 失败记录

节点失败时必须写入：

```json
{
  "status": "FAILED",
  "current_node": "extract",
  "failed_node": "extract",
  "error_code": "LLM_PROVIDER_ERROR",
  "error_message": "provider timeout after 30s"
}
```

同时必须回写：

- `task_run.status = FAILED`
- `task_run.failed_node`
- `task_run.error_code`
- `task_run.error_message`
- 一条 `agent_step_log`，`status = FAILED`
- 一条 `agent_state_snapshot`

## Retry 恢复规则

- 从同一 `run_id` 最近一条 `agent_state_snapshot` 恢复。
- `retry_count + 1`，最大默认 3 次。
- 如果失败在 `search` 前，可从 `planner` 后重试。
- 如果失败在 `crawl`、`clean_chunk`、`embed_index`，必须复用已有 `source_document_id` 和 `content_hash`，避免重复抓取。
- 如果失败在 `analysis`、`review`、`report`，必须复用已有 `extracted_fact_ids` 和 `rag_context_refs`。
- 幂等回写必须使用相同 `run_id`、`source_document_id`、`source_chunk_id`、`extracted_fact_id` 或 `report_id`。

## 不允许大字段

以下字段禁止保存大段正文或 raw_html：

- `search_results[].snippet`：最多 500 字。
- `plan`：只保存查询和维度，不保存 prompt 全文。
- `analysis_result`：只保存结构化结论，不保存完整模型中间推理。
- `review_result`：只保存审核结论和问题，不保存完整模型中间推理。
- `rag_context_refs`：只保存 chunk 引用和分数，不保存 chunk 全文。

