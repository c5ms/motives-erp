# Demo 场景选取指南

根据用户对「系统目标业务」的描述，选取或构造小业务场景，用于三类 demo。

---

## 通用备选场景（与用户业务无关时）

| 类型 | 场景 | 简单模式 | 复杂模式 | 下游模式 |
|------|------|----------|----------|----------|
| 标签/分类 | 标签管理 | 标签 CRUD | — | — |
| 字典 | 业务字典 | 字典项 CRUD | — | — |
| 订单 | 订单管理 | — | 订单 + 明细 | 审批单 → 订单 |
| 计划 | 计划与执行 | — | 计划 + 行项 | 计划 → 采购单 |
| 项目 | 项目协作 | 项目 CRUD | 任务 + 子任务 | 需求 → 任务 |

---

## 按用户业务描述映射

| 用户描述关键词 | 简单 demo | 复杂 demo | 下游 demo |
|----------------|-----------|-----------|-----------|
| AI辅助工具/AI工具平台/智能助手 | 工具模板/提示词模板 | 对话会话 + 消息 | 请求 → 任务/结果 |
| 进销存 | 客户/供应商 | 采购单 + 明细 | 采购计划 → 采购单 |
| 项目管理 | 项目 | 任务 + 子任务 | 需求 → 任务 |
| 门店/零售 | 门店 | 订单 + 行项 | 补货计划 → 入库单 |
| 生产/制造 | 工艺/工序 | 工单 + 工序 | 计划 → 工单 |
| 合同/法务 | 合同模板 | 合同 + 条款 | 审批 → 合同 |

---

## 简单 Demo 设计要点

- **单表聚合根**：如 Tag、Category、Partner（客户/供应商简化版）。
- **字段**：id、code、name、status、createdAt。
- **操作**：列表、新建、编辑、删除、提交/启用。
- **前端**：单文件 XxxMgr.vue，列表 + AppEditorWindow 弹窗。

---

## 复杂 Demo 设计要点

- **主从聚合**：如 Order + OrderItem、Plan + PlanLine。
- **主表**：单号、状态、关联 id（如 customerId）。
- **从表**：行号、数量、金额、关联 id。
- **操作**：tidy、addItem、removeItem、submit。
- **前端**：Mgr + domain/XxxEdit、子面板、@saved/@deleted。

---

## 下游 Demo 设计要点

- **上游**：可被下游引用的单据（如 Plan、Request）。
- **下游**：依赖上游创建的单据（如 Order、Task）。
- **接口**：`listAvailableXxxForYyy`、`addItemsFromXxx`。
- **前端**：putQuickActions 后跳转、onQuickAction 回填创建。

---

## 示例：AI 辅助工具平台场景

- **简单**：PromptTemplate（提示词模板）— 单表 CRUD，code、name、content、status。
- **复杂**：ChatSession（对话会话）+ ChatMessage — 主从，会话含多条消息。
- **下游**：AiRequest（AI 请求）→ 创建 ChatSession 并生成首条消息；请求转任务执行。

---

## 示例：进销存场景

- **简单**：Customer（客户）— 单表 CRUD。
- **复杂**：PurchaseOrder（采购单）+ PurchaseOrderItem — 主从。
- **下游**：PurchasePlan（采购计划）→ 创建 PurchaseOrder，计划行转订单行。
