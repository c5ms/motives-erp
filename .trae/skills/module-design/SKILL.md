---
name: module-design
description: 新模块开发专用。利用 feature-design 调研和分析需求，设计实现方案，然后落盘设计方案 + 任务清单到 doc。
---

# 模块设计

新模块开发专用：方案设计 + 任务清单生成，输出到 `motives-erp-service/doc/功能设计/<模块短名>/`。

**核心流程**：完整执行 feature-design 调研需求 → 领域模型完整建模 → 落盘。

## 触发判定

**应该触发**：开发新模块、新增管理功能、从零设计模块

**不应该触发**：创建 Service/列表页 → `backend-development`/`frontend-development`；优化现有模块 → `feature-design`

## 工作流

### 步骤 1：调研

`gitnexus_query({query: "模块关键词"})` 或浏览 `doc/`，提取可复用模式。

### 步骤 2：输入确认

缺失时生成待确认清单：功能目标、范围边界、模块短名。

**模块短名推断**：`order`、`customer`、`sample`、`customs`、`purchase`、`production`、`shipment`、`settlement`、`material`，或拼音首字母。

### 步骤 3：完整执行 feature-design

**必须完整走完 feature-design 流程**，与用户深入调研需求：

1. **业务分析师调研**：确认业务问题、角色、约束、痛点
2. **选择设计方向**：展示方向表让用户勾选
3. **初始设计**：输出设计文档
4. **逐角色评审**：系统架构师、QA、财务顾问、数据管理员、业务员代表依次评审
5. **评审通过后输出最终设计**

**不要跳过调研和评审**，这是保证领域模型完整性的关键。

### 步骤 4：领域模型完整建模

基于 feature-design 最终设计，完成领域模型建模：

- **识别所有实体**：聚合根、子实体、值对象，一个都不能漏
- **定义状态枚举**：覆盖所有业务场景的状态值
- **设计状态流转**：完整流转路径 + 每个状态的可操作
- **明确上下游依赖**：调用哪些模块、被哪些模块调用
- **实体字段设计**：核心字段 + 关联关系

**完整性检查**：
- 所有业务对象都已建模？
- 状态流转覆盖所有场景？
- 上下游依赖是否遗漏？

### 步骤 5：落盘

**目录**：`motives-erp-service/doc/功能设计/<模块短名>/`

**文件**：`<模块短名>-设计方案.md`、`<模块短名>-任务清单.md`

---

## 设计方案结构

**必须包含**：需求背景、开发目标（MVP/后续）、使用人群、**领域模型设计**、核心业务规则、待确认问题

---

## 领域模型设计要求

**只输出：业务定位 + 关系图 + 实体代码 + 状态枚举 + 状态流转**

### 业务定位与上下游依赖

- 模块边界与业务范围
- 上下游依赖：调用哪些模块、被哪些模块调用

### 领域对象关系图

用文本图形展示实体关系：

```
PaymentRequest（付款申请）
    │
    ├── company（付款方）
    ├── supplier（收款方）
    └── factory（收款方）
```

### 实体设计

直接输出 Java 代码（包路径 + 字段 + 关联）：

```java
// 包路径：com.motiveschina.erp.domain.payment
@Entity
@Table(name = "payment_request")
public class PaymentRequest extends AbstractDomainRoot {

    private OrderNo no;
    private PaymentRequestBiz biz;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;
    
    private PaymentRequestStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime paidAt;
}
```

### 状态枚举

```java
public enum PaymentRequestStatus implements DomainEnum {
    DRAFT,       // 草稿
    SUBMITTED,   // 已提交
    PAID         // 已付款
}
```

### 状态流转

```
DRAFT → SUBMITTED → PAID
  ↑_________|（撤销）
```

流转规则：
- 草稿可提交、可删除
- 已提交可撤销、可确认付款
- 已付款不可变更

---

## 任务清单结构

```markdown
# <模块中文名>任务清单

## 0. 前置
- [ ] 确认关键信息

## 1. 前端开发
- [ ] 阅读前端 Skill
- [ ] 具体任务（根据设计动态生成）

## 2. 后端开发
- [ ] 阅读后端 Skill
- [ ] 具体任务（根据设计动态生成）

## 3. 联调与验收
- [ ] 关键路径联调

## 4. 收尾
- [ ] 整体复核代码
```

---

## 质量门槛

- [ ] 已完整执行 feature-design 流程（调研 + 方向选择 + 评审）
- [ ] 目录与文件名符合规范
- [ ] 领域模型完整建模：所有实体、完整状态流转、上下游依赖明确
- [ ] 任务清单包含前置 + 前端 + 后端 + 联调

---

## 与其他技能的关系

```
feature-design → module-design → frontend/backend-development
```

- "设计功能" → `feature-design`
- "开发模块" → `module-design`
- "优化现有模块" → `feature-design`