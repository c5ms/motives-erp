# [模块名称] 设计方案

> **简化规则**：以下章节按需填写，无相关内容时跳过并在文档中注明"不涉及"。
> - 无状态流转 → 跳过 3.2 状态设计
> - 无上下游交互 → 2.2 依赖图简化为文字描述
> - 单实体变更 → 可合并章节
> - 无新增接口 → 跳过 3.4 接口设计

---

## 1. 需求背景

> **用途**：明确为什么要做、达成什么目标、边界在哪里。

### 1.1 背景

[业务背景描述：当前问题、痛点、触发原因]

### 1.2 目标

[期望达成的业务目标，如：提升效率、减少错误、支持新业务场景]

### 1.3 范围

**做什么**：
- [功能点1]
- [功能点2]
- ...

**不做什么**：
- [明确排除的范围，避免蔓延]

---

## 2. 业务上下文

> **用途**：明确模块定位与上下游依赖关系。

### 2.1 模块定位

[本模块负责什么，在业务流程中的位置]

### 2.2 上下游依赖

> **用 mermaid 组件图表达模块间的调用关系**。

```mermaid
graph LR
    A[上游模块A] --> 本模块
    B[上游模块B] --> 本模块
    本模块 --> C[下游模块C]
    本模块 --> D[下游模块D]
```

### 2.3 依赖明细

> **补充说明调用方式、触发时机等细节**。

| 方向 | 模块 | 内容 | 调用方式/触发时机 |
|------|------|------|------------------|
| 上游 | [模块名] | [依赖内容] | [如：注入 Repository] |
| 上游 | [模块名] | [依赖内容] | [如：调用 Service] |
| 下游 | [模块名] | [提供内容] | [如：事件触发] |

---

## 3. 领域模型设计

> **表达方式**：推荐使用精简代码+注释，参考 `AGENTS.md` 规范，表达精准。
> **设计原则**：说明"新增什么、修改什么"，代码在开发阶段可直接复用。

### 3.1 实体设计

#### [实体名称]

**设计说明**：[为什么要设计/调整这个实体，解决什么业务问题]

```java
@Entity
public class [实体名] extends AbstractDomainRoot {

    // 新增：[属性的业务含义、与其他实体的关系]
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "[字段名]")
    private [类型] [属性名];

    // 新增：[行为的作用、调用时机]
    public [返回类型] [方法名]() {
        // 简单实现逻辑（可选）
    }
}
```

---

> **以下为参考示例（采购单完善模块），请根据实际模块独立设计，不要复制粘贴。**

#### MaterialPurchaseReceiptItem（收料条目）

**设计说明**：支持采购单场景的收料关联，让采购单生成的物料需求能够走合同收料流程。

```java
@Entity
public class MaterialPurchaseReceiptItem extends AbstractDomainRoot {

    // 新增：采购单场景的物料需求来源，与大货场景的生产需求互斥
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_request_id")
    private MaterialRequest materialRequest;

    // 新增：采购单场景的采购安排，用于跟踪收料进度
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_schedule_id")
    private MaterialPurchaseSchedule materialPurchaseSchedule;

    // 新增：场景判断，识别当前是采购单场景还是大货场景
    public boolean isPurchaseOrderScenario() {
        return materialRequest != null && materialPurchaseSchedule != null;
    }

    // 新增：场景完整性校验，确保同一场景的关联属性完整填写
    @PrePersist
    @PreUpdate
    public void tidy() {
        if (isPurchaseOrderScenario() && isProductionScenario()) {
            throw new IllegalStateException("采购单场景与大货场景不能同时存在");
        }
    }
}
```

---

#### MaterialPurchaseSchedule（采购安排）

**设计说明**：跟踪采购安排的收料进度，支持多次收料和收料完成判断。

```java
@Entity
public class MaterialPurchaseSchedule extends AbstractDomainRoot {

    // 新增：累计已收料数量，用于判断是否完成收料
    @Column(name = "received_qty", precision = 19, scale = 4)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    // 新增：开始收料，从合同生效转为部分收料
    public void markReceiving(BigDecimal firstReceivedQty) {
        AssertionUtils.must(this.status == MaterialPurchaseScheduleStatus.CONTRACT_EFFECTIVE, 
            "只有合同生效状态才能开始收料");
        this.status = MaterialPurchaseScheduleStatus.RECEIVING;
        this.receivedQty = firstReceivedQty;
    }

    // 新增：追加收料，累加收料数量并自动判断是否完成
    public void updateReceivedQty(BigDecimal additionalQty) {
        this.receivedQty = this.receivedQty.add(additionalQty);
        if (this.receivedQty.compareTo(this.purchaseQuantity) >= 0) {
            this.status = MaterialPurchaseScheduleStatus.RECEIVED;
        }
    }
}
```

---

#### MaterialPurchaseScheduleStatus（采购安排状态）

**设计说明**：新增收料状态，支持收料进度跟踪。

```java
public enum MaterialPurchaseScheduleStatus implements DomainEnum {
    
    CONTRACT_PENDING,    // 待合同
    CONTRACT_DRAFT,      // 合同草稿
    CONTRACT_EFFECTIVE,  // 合同生效
    
    RECEIVING,           // 新增：部分收料，已开始收料但未完成
    RECEIVED;            // 新增：收料完成，已收数量达到采购数量
}
```

> **参考示例结束。**

### 3.2 状态设计（涉及状态流转时填写）

> **适用条件**：实体有明确状态枚举和流转规则时才填写。
> **不适用场景**：无状态实体、简单启用/禁用标记（Boolean字段）。

**状态流转图**：

```
[待合同] --关联合同--> [合同草稿] --合同生效--> [合同生效]
                           |                      |
                           +--撤销合同--> [待合同]  |
                                                  |
                          [合同生效] --首次收料--> [部分收料]
                                                  |
                          [部分收料] --追加收料--> [收料完成]
```

**状态明细表**：

| 状态值 | 含义 | 可执行操作 | 说明 |
|--------|------|------------|------|
| CONTRACT_PENDING | 待合同 | 关联合同 | 采购安排已生成，等待关联合同 |
| CONTRACT_EFFECTIVE | 合同生效 | 收料、撤销合同 | 合同已生效，可以进行收料 |
| RECEIVING | 部分收料 | 追加收料 | 已开始收料，但未完成 |
| RECEIVED | 收料完成 | 无 | 收料数量已达采购数量（终态） |

**流转规则表**：

| 动作 | 前置状态 | 目标状态 | 业务规则 |
|------|----------|----------|----------|
| 首次收料 | CONTRACT_EFFECTIVE | RECEIVING | 收料数量 > 0 |
| 追加收料 | RECEIVING | RECEIVING/RECEIVED | 已收数量≥采购数量时自动转为 RECEIVED |
| 撤销合同 | CONTRACT_EFFECTIVE | CONTRACT_PENDING | 无未完成收料 |

### 3.3 业务规则

> **业务规则必须表格形式，确保规则清晰、可追溯**。

| 规则名称 | 规则描述 | 校验时机 | 实现位置 |
|----------|----------|----------|----------|
| [规则1] | [描述] | [提交时/保存时] | [Service/实体/Controller] |
| [规则2] | [描述] | [提交时/保存时] | [Service/实体/Controller] |

### 3.4 接口设计（涉及新接口时填写）

> **只列出 API 端点和作用，不需要 DTO 设计**。
> **API 使用动词风格**：`entity.save`、`entity.getById`、`entity.delete`、`entity.query` 等。

| API 端点 | 方法 | 作用 |
|----------|------|------|
| [entity].save | POST | 保存实体 |
| [entity].getById | GET | 根据 ID 获取实体 |
| [entity].delete | POST | 删除实体 |
| [entity].query | GET | 分页查询实体 |
| [entity].list | GET | 列表查询实体 |

---

## 4. 待确认事项

> **用途**：记录待确认的业务问题、技术问题。

| 事项 | 影响范围 | 状态 | 决策 |
|------|----------|------|------|
| [事项1] | [影响范围] | □ 待确认 / ✓ 已确认 | [决策结果] |

---

## 5. 实施任务

> **用途**：开发执行清单，每个任务可独立完成并验证。

**任务生成规则**：
- 格式：`- [ ] X.Y 任务描述`（分组编号 + 任务编号）
- 粒度：一个任务 = 一个代码文件或一个验证操作
- 顺序：按依赖排序（实体 → Repository → Service → Controller → 前端）
- 具体：包含文件名、位置、操作

> **重要**：以下仅为**格式参考示例**，实际任务需根据「3.1 实体设计」章节的具体内容生成。
> 必须将示例中的 ReceiptNote 替换为实际实体名，方法列表根据实际业务需求填写。
> **禁止直接复制示例任务**。

---

**格式参考示例**（以收料单模块为例）：

### 后端任务

- [ ] 1.1 创建实体类 ReceiptNote.java（domain/receipt）
- [ ] 1.2 创建枚举 ReceiptNoteStatus.java（domain/receipt）
- [ ] 1.3 创建 Repository ReceiptNoteRepository.java
- [ ] 1.4 创建 Service ReceiptNoteService.java（含 save、query、complete 方法）
- [ ] 1.5 创建 Converter ReceiptNoteConverter.java
- [ ] 1.6 创建 Controller ReceiptNoteController.java（receiptNote.* 端点）

### 前端任务

- [ ] 2.1 创建 DTO ReceiptNote.ts（model 目录）
- [ ] 2.2 创建 API receipt-note.ts（api 目录）
- [ ] 2.3 创建列表页 ReceiptNoteMgr.vue（view/manager 目录）
- [ ] 2.4 创建详情页 ReceiptNoteEdit.vue（view/domain 目录）

### 验证任务

- [ ] 3.1 后端编译验证（./mvnw clean compile -f motives-erp-service/pom.xml）
- [ ] 3.2 前端类型验证（pnpm vue-tsc --noEmit）

---

> **实际任务生成**：根据本方案的「3.1 实体设计」章节，替换上述示例中的实体名、方法、API路径等，生成实际可执行的任务清单。
