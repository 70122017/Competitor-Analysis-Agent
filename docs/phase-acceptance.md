# 阶段验收标准

## Phase 0：契约冻结

- 9 份文档存在且字段、错误码、枚举完整。
- A/B/C 均确认服务边界。
- 前端只调用 Spring Boot 的规则明确。
- Mock Mode 契约明确。

## Phase 1：Spring Boot 验收

- 可创建、查询、启动分析任务。
- 可记录 `task_run` 和 `agent_step_log`。
- 可接收 FastAPI 回写的来源、事实、报告和状态。
- Flyway 可从空库迁移成功。
- API 响应符合统一包裹格式。
- 验收命令：

```bash
./mvnw test
./mvnw spring-boot:run
```

## Phase 2：FastAPI 验收

- `/agent/v1/workflows/competitor-analysis/runs` 可接受 Spring Boot 请求。
- LangGraph 节点按 `load_task -> planner -> search -> crawl -> clean_chunk -> embed_index -> extract -> rag_retrieve -> analysis -> review -> report -> finalize` 执行。
- 每个节点写 step log。
- 失败时写 `failed_node`、`error_code`、`error_message`。
- Mock Provider 可生成完整结构化输出。
- 验收命令：

```bash
pytest
uvicorn app.main:app --reload
```

## Phase 3：前端验收

- 可创建任务。
- 可启动任务。
- 可查看任务状态、步骤日志、来源列表、事实列表、报告。
- 不出现直接调用 FastAPI 的代码或配置。
- 加载、失败、空状态完整。
- 验收命令：

```bash
npm run lint
npm run test
npm run dev
```

## Phase 4：Mock Demo 验收

- `.env` 中 `MOCK_MODE=true`。
- 无 OpenAI/DeepSeek Key 也可跑通。
- Demo 数据包含至少 1 个目标公司、3 个竞品、5 个来源、10 个事实、1 份报告。
- 报告每个关键结论至少有 1 个 citation。
- 刷新页面后任务和报告仍可查看。

## Phase 5：Docker 验收

- `docker compose up --build` 可启动：
  - frontend
  - backend
  - agent-service
  - postgres
  - qdrant
- Backend health check 正常。
- Agent health check 正常。
- PostgreSQL migration 自动执行。
- Qdrant collection 可创建或自动初始化。

## Phase 6：最终答辩验收

- 3 分钟内展示完整链路：创建任务、启动 Agent、查看日志、查看来源、查看报告。
- 能解释服务边界和为什么前端不直连 FastAPI。
- 能展示 Mock Mode 和模型切换。
- 能展示一条报告结论追溯到 `source_chunk`。
- 能说明失败重试、成本记录、抓取合规策略。

