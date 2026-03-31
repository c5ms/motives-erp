---
name: backend-development
description: 为 motives-erp 开发 Spring Boot 后端代码。用于创建领域实体、Service、Controller、DTO 或修改后端业务逻辑。不用于前端页面、数据库设计或运维脚本。
---

# 后端开发

执行后端实体/Service/Controller/DTO 任务时，按以下流程进行。

## 工作流程

1. **判定模式**：简单模式 or 高级模式？→ `references/modes.md`
2. **阅读结构**：代码结构与分层 → `references/code-structure.md`
3. **查阅依赖**：调用关系与禁止行为 → `references/dependencies.md`
4. **参考场景**：通用业务场景 → `references/scenarios.md`
5. **DTO/Converter**：转换设计 → `references/dto-converter.md`
6. **列表查询 API**（多条件分页）：→ `references/query-api.md`（对照 `search-api.md` 的搜索接口）

## 快速索引

| 任务 | 参考文件 |
|------|----------|
| 开发模式选择 | `references/modes.md` |
| 代码结构 | `references/code-structure.md` |
| 依赖关系 | `references/dependencies.md` |
| 通用业务场景 | `references/scenarios.md` |
| DTO/Converter 设计 | `references/dto-converter.md` |
| Repository 设计 | `references/repository.md` |
| 搜索接口开发 | `references/search-api.md` |
| 分页查询接口（列表） | `references/query-api.md` |

| 模板 | 文件 |
|------|------|
| 简单模式（实体） | `assets/simple-mode-entity-template.java` |
| 简单模式（Service） | `assets/simple-mode-service-template.java` |
| 高级模式（实体） | `assets/advanced-mode-entity-template.java` |
| 高级模式（Service） | `assets/advanced-mode-service-template.java` |
| Action | `assets/action-template.java` |
| Action 校验 | `assets/action-checker-template.java` |

## 依赖方向

```
领域 (domain) ← 应用 (service) ← 接口 (controller)
     ↑              ↑
     └─────── 单向依赖 ───────┘
```

| 调用方 | 仅允许调用 | 禁止 |
|--------|------------|------|
| **Controller** | Service | Converter、Repository、Manager |
| **Service** | Repository、Manager、Converter | Controller、其它 Service |
| **Manager** | Repository、领域实体 | Service、Controller、Converter |
| **Converter** | 模型类、Repository（仅 id→Vo） | Service、Manager |

## 验证指南

**应该触发此 Skill：**
- "创建客户 Service"
- "开发后台接口"
- "开发应用逻辑"
- "设计订单实体"
- "添加 REST API 接口"
- "开发 DTO 转换逻辑"

**不应该触发：**
- "创建前端页面" → 使用 `frontend-development`
- "重命名类" → 使用 `refactoring`
- "设计数据库表" → 无对应 Skill

## 核心约定

- **Controller 只透传 DTO**：不直接返回实体
- **Service 负责转换**：使用 Converter 完成实体↔DTO
- **领域方法写在实体**：submit()、revoke()、tidy() 等状态流转方法
- **应用用例写在 Service**：跨聚合编排、外部调用协调
- **避免魔法值**：单号用 `DomainConstants.BIZ_XXX`，状态用枚举
- **优先使用 Hutool**：减少手写 null 检查，代码更简洁可靠