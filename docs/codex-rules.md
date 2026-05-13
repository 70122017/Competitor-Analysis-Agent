# Codex/CC 协作规则

## 角色边界

- A：`backend/`、`db/`、`docs/api-contract.md`、`docs/database-contract.md` 的 Spring Boot、数据库和 API 契约负责人。
- B：`agent-service/`、`docs/agent-state-contract.md`、`docs/prompt-contract.md`、`docs/model-switching.md`、`docs/crawling-policy.md` 的 FastAPI、Agent、RAG、LLM 负责人。
- C：`frontend/`、`docs/phase-acceptance.md`、Demo、验收文档负责人。
- 共享文件：`docker-compose.yml`、`.env.example`、`docs/*`，修改前必须在 PR 中说明影响范围。

## 禁止事项

- 不允许随意修改固定技术栈：Next.js、Spring Boot 3.x、JDK 17、PostgreSQL、Flyway、FastAPI、LangGraph、Qdrant、LlamaIndex 或 LangChain、Docker Compose、OpenAI/DeepSeek/Mock。
- 不允许直接修改别人负责模块。确需修改时，先在 PR 描述中写明原因、接口影响和测试方式。
- 前端不允许绕过 Spring Boot 直接调用 FastAPI。
- 不允许修改稳定 API，除非先更新 `docs/api-contract.md` 并在 PR 中标注 `contract-change`。
- 不允许修改数据库字段、枚举、索引或约束，除非新增 Flyway migration 并更新 `docs/database-contract.md`。
- 不允许破坏 `MOCK_MODE`。任何模型、搜索、抓取、RAG、报告生成流程都必须在 Mock Mode 下可运行。
- 不允许在日志、数据库、Agent state 中保存密钥、完整 raw_html、超长正文或用户隐私信息。
- 不允许让 FastAPI 暴露给前端作为正式调用入口。

## 每次 AI 修改必须输出

- 修改文件：列出完整路径。
- 影响范围：说明影响 Spring Boot、FastAPI、Frontend、DB、Docker、Docs 中哪些部分。
- 运行命令：说明已执行或应执行的启动命令。
- 测试命令：说明已执行或应执行的测试命令。
- 回滚建议：说明可按文件回滚、migration 回滚或配置回退。

## 契约优先级

1. `docs/api-contract.md`
2. `docs/database-contract.md`
3. `docs/agent-state-contract.md`
4. `docs/prompt-contract.md`
5. 代码实现

当代码与文档冲突时，以契约文档为准，先改契约再改代码。

## Mock Mode 基线

- `MOCK_MODE=true` 时禁止真实 LLM 调用、真实搜索计费、真实抓取付费资源。
- Mock 输出必须结构化、可重复、字段完整。
- Mock Demo 必须支持创建任务、启动任务、查看步骤日志、查看来源、生成报告。

## 稳定 API 变更流程

1. 在 `docs/api-contract.md` 添加新字段或新版本路径。
2. 保留旧字段至少一个阶段，不做破坏性删除。
3. Spring Boot 和 FastAPI 同时支持兼容期。
4. 前端切换完成后再废弃旧字段。

## 数据库变更流程

1. 新增 Flyway 文件：`V{版本号}__{说明}.sql`。
2. 只允许向前迁移，不允许修改已合并 migration。
3. 字段删除必须先标记 deprecated，再在后续阶段迁移。
4. 溯源字段不得删除：`source_document_id`、`source_chunk_id`、`report_id`、`citation_id`。

