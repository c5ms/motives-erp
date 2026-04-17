# [设计对象名称] 设计方案

---

## 1. 概述

### 1.1 需求背景

[描述整个需求到底要解决什么问题]

### 1.2 设计目标

[打算怎么解决这个问题]

### 1.3 影响范围

| 业务实体 | 影响类型 | 说明 |
|----------|----------|------|
| [实体名] | 新增/修改 | [影响说明] |

---

## 2. 用例分析

> **使用 Given-When-Then 表达重要用例，覆盖设计目标范围，可不考虑边缘用例**

| 用例名称 | Given（前置条件） | When（触发操作） | Then（业务结果） |
|----------|------------------|------------------|------------------|
| [用例名称] | [前置条件，如状态、数据存在等] | [触发操作] | [业务结果，如状态变更、数据更新等] |

---

> **格式示例**：

| 用例名称 | Given（前置条件） | When（触发操作） | Then（业务结果） |
|----------|------------------|------------------|------------------|
| 采购安排开始收料 | 采购安排处于「合同生效」状态 | 首次录入收料数量 | 状态变更为「部分收料」；累计收料数量更新；创建收料单并关联 |
| 采购安排完成收料 | 采购安排处于「部分收料」状态 | 累计收料数量 = 采购数量 | 状态变更为「收料完成」 |

---

## 3. 业务上下文

### 3.1 业务模型

#### [实体名称]

| 属性 | 类型 | 业务含义 | 必填 | 说明 |
|------|------|----------|------|------|
| [属性名] | [类型] | [含义] | ✓/✗ | [补充说明，如关联实体、枚举值等] |

---

> **格式示例**：

#### ReceiptNote（收料单）

| 属性 | 类型 | 业务含义 | 必填 | 说明 |
|------|------|----------|------|------|
| receiptDate | Date | 收料日期 | ✓ | 物料入库日期 |
| supplier | Supplier | 供应商 | ✓ | 关联供应商实体 |
| status | ReceiptNoteStatus | 状态 | ✓ | 枚举：草稿/已完成 |
| items | List&lt;ReceiptNoteItem&gt; | 收料条目 | ✓ | 单据明细（子实体） |

---

### 3.2 上下游依赖

> **用 mermaid 流程图表达实体间的调用关系，箭头标注调用方法**

```mermaid
graph LR
    A[上游实体] -->|"方法名(参数类型)"| B[本模块实体]
    B -->|关联| C[下游实体]
```

---

> **格式示例**：

```mermaid
graph LR
    A[MaterialPurchaseSchedule] -->|"markReceiving(BigDecimal)"| B[ReceiptNote]
    B -->|关联| C[Supplier]
```

---

### 3.3 接口设计

> 路由格式查阅项目现有 Controller 确认（如 dot notation: `resourceName.action`）

| 操作 | 接口命名 | 作用 |
|------|----------|------|
| 保存 | [资源名].save | 创建/更新实体 |
| 查询 | [资源名].query | 查询列表 |
| 详情 | [资源名].getById | 获取单条详情 |
| 删除 | [资源名].delete | 删除实体 |
| 提交 | [资源名].submit | 状态流转（生效） |

---

## 4. 待确认事项

| 事项 | 影响范围 | 状态 | 决策 |
|------|----------|------|------|
| [事项内容] | [影响范围] | □ 待确认 / ✓ 已确认 | [决策结果，待确认时留空] |

---

## 5. 实施任务

> **用途**：开发执行清单，每个任务可独立完成并验证。

### 任务生成前置步骤

1. **先查阅既有范式**：使用 `gitnexus_query` 和 `AGENTS.md` 场景索引了解现有代码风格
2. **符合范式则引用**：任务描述中标注参考文档，如"参考 page-simple.md"

**修改类型**：新增 / 修改 / 引用

**任务格式**：`- [ ] X.Y [操作类型] [文件名]（[目录]）—— [参考文档（可选）]`

> **重要**：以下仅为**格式参考示例**，实际任务需根据「3.1 业务模型」章节的具体内容生成。
> 必须将示例中的 ReceiptNote 替换为实际实体名，方法列表根据实际业务需求填写。
> **禁止直接复制示例任务**。

---

**格式参考示例**（以收料单模块为例）：

### 后端任务

- [ ] 1.1 新增 ReceiptNote.java（domain/receipt）—— 实体定义，参考 AGENTS.md 实体规范
- [ ] 1.2 新增 ReceiptNoteStatus.java（domain/receipt）—— 枚举定义
- [ ] 1.3 新增 ReceiptNoteRepository.java —— Repository，参考 AGENTS.md 查询规范
- [ ] 1.4 新增 ReceiptNoteService.java —— Service（含 save、query、complete 方法），参考 doc/backend/service.md
- [ ] 1.5 新增 ReceiptNoteConverter.java —— Converter，参考 doc/backend/converter.md
- [ ] 1.6 新增 ReceiptNoteController.java —— Controller（receiptNote.save/query/getById/delete），参考 doc/backend/controller.md

### 前端任务

- [ ] 2.1 新增 ReceiptNote.ts（model 目录）—— DTO 定义，参考 AGENTS.md 数据层规范
- [ ] 2.2 新增 receipt-note.ts（api 目录）—— API 封装，参考 AGENTS.md 数据层规范
- [ ] 2.3 新增 ReceiptNoteMgr.vue（view/manager 目录）—— 简单页面，参考 page-simple.md
- [ ] 2.4 新增 ReceiptNoteEdit.vue（view/domain 目录）—— 详情页，参考 page-advanced.md

### 验证任务

- [ ] 3.1 后端编译验证（./mvnw clean compile -f motives-erp-service/pom.xml）
- [ ] 3.2 前端类型验证（pnpm vue-tsc --noEmit）

---

> **实际任务生成**：根据本方案的「3.1 业务模型」章节，替换上述示例中的实体名，生成实际可执行的任务清单。每个任务必须标注操作类型（新增/修改/引用）和开发范式引用。