# Git 工作流

## 分支规则

- `main`：稳定演示分支，只接受经过验收的 PR。
- `dev`：日常集成分支，A/B/C 的 feature 分支都合并到这里。
- `feature/*`：个人开发分支。

## 分支命名

- A：`feature/a-backend-{short-topic}`，例如 `feature/a-backend-task-api`
- B：`feature/b-agent-{short-topic}`，例如 `feature/b-agent-workflow`
- C：`feature/c-frontend-{short-topic}`，例如 `feature/c-frontend-demo`
- 文档：`feature/docs-{short-topic}`
- 修复：`fix/{owner}-{short-topic}`

## Commit 规范

格式：`type(scope): summary`

类型：

- `docs`: 文档
- `feat`: 新功能
- `fix`: 修复
- `test`: 测试
- `refactor`: 重构
- `chore`: 构建、配置、脚本
- `db`: 数据库 migration

示例：

- `docs(contract): add api and database contracts`
- `feat(backend): create analysis task api`
- `db(flyway): add source document tables`

## PR 模板

```md
## 变更概述

## 修改文件

## 影响范围
- [ ] Frontend
- [ ] Spring Boot
- [ ] FastAPI
- [ ] PostgreSQL/Flyway
- [ ] Qdrant
- [ ] Docker
- [ ] Docs

## 契约变更
- [ ] 无契约变更
- [ ] 已更新 docs/api-contract.md
- [ ] 已更新 docs/database-contract.md
- [ ] 已更新 docs/agent-state-contract.md
- [ ] 已更新 docs/prompt-contract.md

## Mock Mode
- [ ] MOCK_MODE=true 已验证

## 运行命令

## 测试命令

## 回滚建议

## 风险和待确认
```

## 合并前检查项

- 契约文档已同步。
- 没有前端直连 FastAPI。
- 没有绕过 Flyway 修改数据库。
- `MOCK_MODE=true` 可启动并跑通 Demo。
- API 错误码符合 `docs/api-contract.md`。
- 报告引用能追溯到 `source_chunk_id`。
- Docker Compose 配置未破坏其他服务。
- PR 至少一名非本人审查。

## 冲突处理流程

1. 先确认冲突文件归属。
2. 自己负责模块内冲突由自己解决。
3. 共享契约冲突以最新 `docs/*contract.md` 为准。
4. 数据库 migration 冲突只新增更高版本，不改已合并文件。
5. 解决后重新运行相关测试和 Mock Demo。

