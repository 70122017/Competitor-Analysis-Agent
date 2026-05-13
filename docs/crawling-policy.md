# 抓取策略契约

## 基本原则

- 只抓公开网页。
- 不绕过验证码、登录墙、付费墙、企业内网或访问控制。
- 不模拟登录。
- 不抓取明确禁止自动访问的页面。
- 不保存 raw_html，只保存清洗后的短文本、摘要、hash 和来源 URL。

## robots.txt 策略

- 抓取前读取目标域名 `robots.txt`。
- 如果 robots 明确禁止当前路径，状态记为 `BLOCKED_BY_ROBOTS`。
- robots 不可访问时允许抓取公开页面，但必须降低速率并记录 `robots_status=UNAVAILABLE`。
- sitemap 可作为候选来源，但仍受限速和域名策略约束。

## Domain 级限速

默认限制：

- 同一 domain 并发：1。
- 同一 domain 请求间隔：2 秒。
- 单任务每 domain 最大页面数：`max_crawl_pages_per_domain`，默认 5。
- 单任务最大来源数：`max_sources`，默认 20。

限速状态：

- 被 429 响应：`RATE_LIMITED`。
- 连续超时 3 次：停止该 domain。
- 5xx 可重试 2 次，指数退避。

## User-Agent

默认：

```text
CompetitorAnalysisAgent/1.0 (+contact: demo@example.com; purpose: academic-demo)
```

禁止伪装成浏览器真人用户来规避限制。

## 个人敏感信息过滤

抓取和清洗时必须过滤或脱敏：

- 邮箱：保留域名或替换为 `[EMAIL_REDACTED]`
- 手机号、身份证、护照号：替换为 `[PII_REDACTED]`
- 个人地址：替换为 `[ADDRESS_REDACTED]`
- Cookie、Token、Session ID：不得入库

## 搜索状态枚举

- `PENDING`：待处理
- `SEARCHED`：搜索成功
- `NO_RESULT`：无结果
- `SEARCH_PROVIDER_ERROR`：搜索服务错误
- `SEARCH_RATE_LIMITED`：搜索限流
- `SKIPPED_BY_POLICY`：策略跳过

## 抓取状态枚举

- `PENDING`：待抓取
- `FETCHED`：抓取成功
- `FAILED`：未知失败
- `BLOCKED_BY_ROBOTS`：robots 禁止
- `BLOCKED_BY_LOGIN`：需要登录
- `BLOCKED_BY_CAPTCHA`：验证码阻断
- `BLOCKED_BY_PAYWALL`：付费墙阻断
- `RATE_LIMITED`：限流
- `UNSUPPORTED_CONTENT_TYPE`：不支持的内容类型
- `TIMEOUT`：请求超时
- `PII_FILTERED`：已过滤敏感信息

## 抓取记录示例

```json
{
  "url": "https://example.com/report",
  "domain": "example.com",
  "robots_status": "ALLOWED",
  "crawl_status": "FETCHED",
  "http_status": 200,
  "content_type": "text/html",
  "content_hash": "sha256:abc123",
  "fetched_at": "2026-05-14T10:02:00Z",
  "pii_filtered": true
}
```

