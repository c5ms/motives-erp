---

## name: backend-development
description: 为 motives-erp 开发 Spring Boot 后端代码。用于创建领域实体、Service、Controller、DTO 或修改后端业务逻辑。不用于前端页面、数据库设计或运维脚本。

# 后端开发

执行后端实体/Service/Controller/DTO 任务时，按以下流程进行。

## 工作流程

1. **判定模式**
  - 是否有子实体（Item/Entry/Fee）？
    - 否 → 简单模式（参考 `assets/simple-mode-*.java`）
    - 是 → 高级模式（参考 `assets/advanced-mode-*.java`）
  - 是否需要跨聚合逻辑？
    - 明显跨多个聚合且复杂 → 高级模式 + Manager
    - 简单跨聚合 → 直接在 Service 内处理
  - 详细设计 → `domain-model.md` / `application-service.md`
2. **领域实体**：实体设计、聚合、上下游关系 → `references/domain-model.md`
3. **应用层**：Service/Manager 设计 → `references/application-service.md`
4. **查阅依赖**：调用关系与禁止行为 → `references/dependencies.md`
5. **参考场景**：通用业务场景 → `references/scenarios.md`
6. **DTO/Converter**：转换设计 → `references/dto-converter.md`；若详情/列表需按状态控制按钮或编辑能力 → `references/action.md`（`$action`）
7. **列表查询 API**（多条件分页）：→ `references/query-api.md`（对照 `search-api.md` 的搜索接口）

## 快速索引


| 任务                 | 参考文件                                      |
| ------------------ | ----------------------------------------- |
| 领域实体设计             | `domain-model.md`                         |
| 应用层设计              | `application-service.md`                  |
| Service/Manager 设计 | `application-service.md`                  |
| 何时抽取 Manager       | `application-service.md` → "何时抽取 Manager" |
| 代码结构概览             | `code-structure.md`                       |
| 依赖关系               | `dependencies.md`                         |
| 通用业务场景             | `scenarios.md`                            |
| DTO/Converter 设计   | `dto-converter.md`                        |
| 操作权限与前端 `$action` | `action.md`                               |
| Repository 设计      | `repository.md`                           |
| 搜索接口开发             | `search-api.md`                           |
| 分页查询接口（列表）         | `query-api.md`                            |



| 模板            | 文件                                        |
| ------------- | ----------------------------------------- |
| 简单模式（实体）      | `assets/simple-mode-entity-template.java`    |
| 简单模式（Service） | `assets/simple-mode-service-template.java`   |
| 高级模式（实体）      | `assets/advanced-mode-entity-template.java`  |
| 高级模式（Service） | `assets/advanced-mode-service-template.java` |


## 依赖方向

```
领域 (domain) ← 应用 (service) ← 接口 (controller)
     ↑              ↑
     └─────── 单向依赖 ───────┘
```


| 调用方            | 仅允许调用                        | 禁止                           |
| -------------- | ---------------------------- | ---------------------------- |
| **Controller** | Service                      | Converter、Repository、Manager |
| **Service**    | Repository、Manager、Converter | Controller、其它 Service、`EntityManager` |
| **Manager**    | Repository、领域实体              | Service、Controller、Converter、`EntityManager` |
| **Converter**  | 模型类、Repository（仅 id→Vo）      | Service、Manager              |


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

## 轻量借鉴原则

本项目**不要求完整 DDD 落地**；仅借鉴 DDD 的分包与分层职责来控制复杂度，开发以快速实现为主。


| 要求级别    | 内容                                                                                              |
| ------- | ----------------------------------------------------------------------------------------------- |
| **强约束** | 分层依赖：Controller → Service → Repository/Manager/Converter，禁止 Controller 直连 Repository、Service 互调；**禁止** Service/Manager 注入 `jakarta.persistence.EntityManager`（见 `references/dependencies.md`） |
| **建议**  | 分包贴近业务域；命名贴近业务语义；跨聚合逻辑建议放 Manager                                                               |
| **不强求** | 完整聚合、领域事件、战术模式全套、所有逻辑写实体                                                                        |


## 核心约定

- **Controller 只透传 DTO**：不直接返回实体
- **Service 负责转换**：使用 Converter 完成实体↔DTO
- **状态流转方法可写实体**：低成本高复用的 submit()、revoke()、tidy() 可放实体；复杂编排放 Service
- **应用用例写在 Service**：跨聚合编排、外部调用协调（必要时可引入 Manager）
- **禁止直接依赖 `EntityManager`**：应用层（`application.service` / `manager`）不得注入 `EntityManager`；持久化、引用代理、flush/refresh 等通过 **Repository** 与实体生命周期约定完成。反例：`com.motiveschina.erp.application.service.BulkShipmentCostService` 中字段 `entityManager` 调用 `getReference`、`flush`、`refresh`、`clear`
- **避免魔法值**：单号用 `DomainConstants.BIZ_XXX`，状态用枚举
- **优先使用 Hutool**：减少手写 null 检查，代码更简洁可靠

