# 数据库契约

## 通用规则

- 数据库：PostgreSQL。
- 主键：UUID，字段名统一为表名语义 ID，例如 `task_id`、`run_id`。
- 时间：`timestamptz`，统一 UTC。
- JSON：使用 `jsonb`，只保存结构化摘要和引用，不保存 raw_html 或超长正文。
- 溯源：标记“是”的字段用于报告引用和证据追踪，不得随意删除或覆盖。

## 枚举

- `task_status`: `DRAFT`, `QUEUED`, `RUNNING`, `SUCCEEDED`, `FAILED`, `CANCELLED`
- `run_status`: `QUEUED`, `RUNNING`, `SUCCEEDED`, `FAILED`, `CANCELLED`, `RETRYING`
- `step_status`: `STARTED`, `SUCCEEDED`, `FAILED`, `SKIPPED`, `RETRYING`
- `source_type`: `WEB`, `SEARCH_RESULT`, `MANUAL_TEXT`, `MANUAL_FILE`, `MOCK`
- `crawl_status`: `PENDING`, `FETCHED`, `FAILED`, `BLOCKED_BY_ROBOTS`, `BLOCKED_BY_LOGIN`, `BLOCKED_BY_CAPTCHA`, `BLOCKED_BY_PAYWALL`, `RATE_LIMITED`, `UNSUPPORTED_CONTENT_TYPE`
- `fact_type`: `PRODUCT`, `PRICING`, `MARKET`, `CHANNEL`, `CUSTOMER`, `TECHNOLOGY`, `FINANCIAL`, `SWOT`, `OTHER`
- `report_status`: `DRAFT`, `REVIEWING`, `PUBLISHED`, `FAILED`
- `report_format`: `MARKDOWN`, `HTML`, `JSON`

## analysis_task

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| task_id | uuid pk | 分析任务 ID | - | 否 | 是 |
| title | varchar(200) | 任务标题 | - | 否 | 否 |
| target_company | varchar(200) | 目标公司 | - | 否 | 否 |
| competitors | jsonb | 竞品公司数组 | string[] | 否 | 否 |
| industry | varchar(120) | 行业 | - | 是 | 否 |
| region | varchar(20) | 地区，例如 CN、US、GLOBAL | - | 是 | 否 |
| language | varchar(20) | 输出语言，例如 zh-CN | - | 否 | 否 |
| objective | text | 分析目标 | - | 否 | 否 |
| status | varchar(30) | 任务状态 | task_status | 否 | 否 |
| latest_run_id | uuid | 最近一次运行 | task_run.run_id | 是 | 是 |
| options | jsonb | max_sources、report_format 等 | - | 否 | 否 |
| created_by | varchar(100) | 创建人 | - | 是 | 否 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |
| updated_at | timestamptz | 更新时间 | - | 否 | 否 |

## task_run

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| run_id | uuid pk | 运行 ID | - | 否 | 是 |
| task_id | uuid fk | 所属任务 | analysis_task.task_id | 否 | 是 |
| status | varchar(30) | 运行状态 | run_status | 否 | 否 |
| trigger_type | varchar(30) | USER、SCHEDULED、RETRY、MOCK_DEMO | - | 否 | 否 |
| mock_mode | boolean | 是否 Mock | - | 否 | 否 |
| llm_provider | varchar(30) | OPENAI、DEEPSEEK、MOCK | - | 否 | 否 |
| fallback_llm_provider | varchar(30) | OPENAI、DEEPSEEK、MOCK | - | 是 | 否 |
| current_node | varchar(80) | 当前节点 | - | 是 | 否 |
| failed_node | varchar(80) | 失败节点 | - | 是 | 否 |
| error_code | varchar(80) | 错误码 | - | 是 | 否 |
| error_message | text | 错误摘要 | - | 是 | 否 |
| started_at | timestamptz | 开始时间 | - | 是 | 否 |
| ended_at | timestamptz | 结束时间 | - | 是 | 否 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |

## agent_step_log

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| step_log_id | uuid pk | 步骤日志 ID | - | 否 | 是 |
| run_id | uuid fk | 运行 ID | task_run.run_id | 否 | 是 |
| task_id | uuid fk | 任务 ID | analysis_task.task_id | 否 | 是 |
| node_name | varchar(80) | LangGraph 节点名 | - | 否 | 否 |
| trace_id | varchar(120) | 跨服务链路追踪 ID | - | 是 | 是 |
| attempt_no | int | 当前节点尝试次数，从 1 开始 | - | 否 | 否 |
| status | varchar(30) | 步骤状态 | step_status | 否 | 否 |
| message | text | 简短说明 | - | 是 | 否 |
| input_ref | varchar(200) | 输入快照引用 | - | 是 | 是 |
| output_ref | varchar(200) | 输出快照引用 | - | 是 | 是 |
| token_usage | jsonb | prompt/completion/total tokens | - | 是 | 否 |
| prompt_tokens | int | Prompt token 数 | - | 是 | 否 |
| completion_tokens | int | Completion token 数 | - | 是 | 否 |
| total_tokens | int | 总 token 数 | - | 是 | 否 |
| prompt_version | varchar(40) | Prompt 版本 | - | 是 | 否 |
| model_name | varchar(120) | 实际调用模型名 | - | 是 | 否 |
| validation_errors | jsonb | LLM 输出或回写校验错误 | - | 是 | 否 |
| estimated_cost_usd | numeric(12,6) | 估算成本 | - | 是 | 否 |
| error_code | varchar(80) | 错误码 | - | 是 | 否 |
| error_message | text | 错误摘要 | - | 是 | 否 |
| started_at | timestamptz | 开始时间 | - | 否 | 否 |
| ended_at | timestamptz | 结束时间 | - | 是 | 否 |

## source_document

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| source_document_id | uuid pk | 来源文档 ID | - | 否 | 是 |
| task_id | uuid fk | 任务 ID | analysis_task.task_id | 否 | 是 |
| run_id | uuid fk | 运行 ID | task_run.run_id | 是 | 是 |
| title | varchar(500) | 标题 | - | 是 | 是 |
| url | text | 来源 URL | - | 是 | 是 |
| domain | varchar(255) | 域名 | - | 是 | 是 |
| source_type | varchar(30) | 来源类型 | source_type | 否 | 是 |
| crawl_status | varchar(50) | 抓取状态 | crawl_status | 否 | 否 |
| fetch_status | varchar(50) | 抓取/获取状态，兼容 Agent 回写 | crawl_status | 否 | 否 |
| content_hash | varchar(100) | 清洗后内容哈希 | - | 是 | 否 |
| canonical_url | text | 规范化 URL | - | 是 | 是 |
| reliability_score | numeric(4,3) | 来源可靠性评分，0 到 1 | - | 是 | 否 |
| clean_quality_score | numeric(4,3) | 清洗质量评分，0 到 1 | - | 是 | 否 |
| content_summary | text | 内容摘要，不超过 2000 字 | - | 是 | 否 |
| published_at | timestamptz | 资料发布时间 | - | 是 | 是 |
| fetched_at | timestamptz | 抓取时间 | - | 是 | 否 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |

## source_chunk

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| source_chunk_id | uuid pk | 分块 ID | - | 否 | 是 |
| source_document_id | uuid fk | 来源文档 ID | source_document.source_document_id | 否 | 是 |
| task_id | uuid fk | 任务 ID | analysis_task.task_id | 否 | 是 |
| source_url | text | 来源 URL 冗余，便于引用展示 | - | 是 | 是 |
| source_title | varchar(500) | 来源标题冗余，便于引用展示 | - | 是 | 是 |
| source_type | varchar(30) | 来源类型冗余 | source_type | 否 | 是 |
| reliability_score | numeric(4,3) | 来源可靠性评分冗余 | - | 是 | 否 |
| chunk_index | int | 文档内分块序号 | - | 否 | 是 |
| text | text | 清洗后的短分块文本，建议不超过 4000 tokens | - | 否 | 是 |
| token_count | int | token 数 | - | 是 | 否 |
| embedding_ref | varchar(200) | Qdrant point 引用 | - | 是 | 是 |
| metadata | jsonb | section、page、language 等 | - | 是 | 是 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |

## extracted_fact

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| extracted_fact_id | uuid pk | 事实 ID | - | 否 | 是 |
| task_id | uuid fk | 任务 ID | analysis_task.task_id | 否 | 是 |
| run_id | uuid fk | 运行 ID | task_run.run_id | 否 | 是 |
| source_document_id | uuid fk | 来源文档 | source_document.source_document_id | 否 | 是 |
| source_chunk_id | uuid fk | 来源分块 | source_chunk.source_chunk_id | 否 | 是 |
| fact_type | varchar(30) | 事实类型 | fact_type | 否 | 否 |
| claim | text | 可引用事实陈述 | - | 否 | 是 |
| metric_name | varchar(120) | 指标名 | - | 是 | 是 |
| metric_value | numeric(18,6) | 指标值 | - | 是 | 是 |
| metric_unit | varchar(50) | 指标单位 | - | 是 | 是 |
| confidence | numeric(4,3) | 0 到 1 置信度 | - | 否 | 否 |
| extraction_prompt_version | varchar(40) | Prompt 版本 | - | 否 | 否 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |

## report

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| report_id | uuid pk | 报告 ID | - | 否 | 是 |
| task_id | uuid fk | 任务 ID | analysis_task.task_id | 否 | 是 |
| run_id | uuid fk | 运行 ID | task_run.run_id | 否 | 是 |
| version | int | 报告版本 | - | 否 | 否 |
| is_active | boolean | 是否当前有效版本 | - | 否 | 否 |
| report_type | varchar(50) | 报告类型，例如 FINAL、DRAFT、REVIEW | - | 否 | 否 |
| status | varchar(30) | 报告状态 | report_status | 否 | 否 |
| format | varchar(30) | 报告格式 | report_format | 否 | 否 |
| title | varchar(300) | 报告标题 | - | 否 | 否 |
| summary | text | 摘要 | - | 是 | 否 |
| content | text | 报告正文 | - | 否 | 否 |
| review_score | numeric(4,3) | 审核评分 | - | 是 | 否 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |

## report_citation

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| citation_id | uuid pk | 引用 ID | - | 否 | 是 |
| report_id | uuid fk | 报告 ID | report.report_id | 否 | 是 |
| report_version | int | 引用所属报告版本 | - | 否 | 是 |
| source_document_id | uuid fk | 来源文档 | source_document.source_document_id | 否 | 是 |
| source_chunk_id | uuid fk | 来源分块 | source_chunk.source_chunk_id | 否 | 是 |
| extracted_fact_id | uuid fk | 事实 ID | extracted_fact.extracted_fact_id | 是 | 是 |
| section_key | varchar(100) | 报告章节 | - | 否 | 是 |
| quote | text | 短引用，建议不超过 500 字 | - | 是 | 是 |
| url | text | 来源 URL | - | 是 | 是 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |

## agent_state_snapshot

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| snapshot_id | uuid pk | 快照 ID | - | 否 | 是 |
| task_id | uuid fk | 任务 ID | analysis_task.task_id | 否 | 是 |
| run_id | uuid fk | 运行 ID | task_run.run_id | 否 | 是 |
| node_name | varchar(80) | 节点名 | - | 否 | 否 |
| state_version | varchar(40) | State schema 版本 | - | 否 | 否 |
| state_json | jsonb | 可恢复状态，不含 raw_html | - | 否 | 否 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |

## idempotency_record

| 字段 | 类型 | 含义 | 枚举 | 可空 | 溯源 |
|---|---|---|---|---|---|
| idempotency_key | varchar(120) pk | 幂等键 | - | 否 | 否 |
| request_id | varchar(120) | 请求 ID，用于防重复回写 | - | 否 | 是 |
| request_hash | varchar(100) | 请求哈希 | - | 否 | 否 |
| resource_type | varchar(50) | TASK_RUN、REPORT、EVIDENCE_BATCH | - | 否 | 否 |
| resource_id | uuid | 已创建资源 ID | - | 是 | 是 |
| response_json | jsonb | 首次响应摘要 | - | 是 | 否 |
| created_at | timestamptz | 创建时间 | - | 否 | 否 |
| expires_at | timestamptz | 过期时间 | - | 否 | 否 |
