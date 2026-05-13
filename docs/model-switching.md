# 模型切换契约

## 环境变量

```env
LLM_PROVIDER=OPENAI
FALLBACK_LLM_PROVIDER=DEEPSEEK
MOCK_MODE=false
OPENAI_API_KEY=
OPENAI_MODEL_PLANNER=gpt-4.1-mini
OPENAI_MODEL_ANALYSIS=gpt-4.1
DEEPSEEK_API_KEY=
DEEPSEEK_MODEL_PLANNER=deepseek-chat
DEEPSEEK_MODEL_ANALYSIS=deepseek-reasoner
```

## Provider 枚举

- `OPENAI`
- `DEEPSEEK`
- `MOCK`

## 切换规则

- `MOCK_MODE=true` 时强制 `LLM_PROVIDER=MOCK`，忽略真实 API Key。
- `LLM_PROVIDER` 失败且 `FALLBACK_LLM_PROVIDER` 非空时，允许切换一次。
- fallback 后必须记录 `provider_used` 和 `fallback_used=true`。
- 如果主模型和 fallback 都失败，节点失败并写 `LLM_PROVIDER_ERROR`。

## 节点模型选择

| 节点 | 默认模型级别 | 可用 Provider | 说明 |
|---|---|---|---|
| planner | low-cost | OPENAI, DEEPSEEK, MOCK | 生成查询和维度 |
| extract | low-cost | OPENAI, DEEPSEEK, MOCK | 多次调用，优先低成本 |
| analysis | high-quality | OPENAI, DEEPSEEK, MOCK | 关键结论 |
| review | high-quality | OPENAI, DEEPSEEK, MOCK | 审核幻觉和引用 |
| report | high-quality | OPENAI, DEEPSEEK, MOCK | 生成报告 |

## 额度不足处理

错误码映射：

- OpenAI 429/insufficient_quota -> `LLM_QUOTA_EXCEEDED`
- DeepSeek 429/余额不足 -> `LLM_QUOTA_EXCEEDED`
- 网络超时 -> `LLM_TIMEOUT`
- JSON 解析失败 -> `LLM_OUTPUT_SCHEMA_ERROR`

处理顺序：

1. 当前 provider 重试 1 次。
2. 切换到 `FALLBACK_LLM_PROVIDER`。
3. 如果 fallback 失败且 `MOCK_MODE_ALLOWED=true`，切换到 Mock 并标记 `degraded_mode=true`。
4. 仍失败则节点失败。

## token_usage 和 estimated_cost

每次调用必须记录：

```json
{
  "provider": "OPENAI",
  "model": "gpt-4.1-mini",
  "node_name": "planner",
  "prompt_version": "planner.v1",
  "prompt_tokens": 1200,
  "completion_tokens": 300,
  "total_tokens": 1500,
  "estimated_cost_usd": 0.000600,
  "fallback_used": false,
  "mock_mode": false,
  "called_at": "2026-05-14T10:01:00Z"
}
```

成本公式：

```text
estimated_cost_usd =
  prompt_tokens / 1_000_000 * input_price_per_1m_tokens +
  completion_tokens / 1_000_000 * output_price_per_1m_tokens
```

价格表必须配置化，不允许硬编码在业务逻辑里。

## Mock Provider

- 输出必须通过同一 Pydantic Schema。
- token_usage 可填 0。
- estimated_cost_usd 必须为 0。
- Mock 数据必须包含 citation 可追溯字段。

