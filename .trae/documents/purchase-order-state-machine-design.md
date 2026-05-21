# 采购单状态机设计方案

## 一、需求分析

### 用户需求
1. **draft** - 草稿中（用户创建后的初始状态）
2. **reviewing** - 审批中（提交审批后的状态）
3. **effective** - 生效（审批通过后的状态）
4. **revoked** - 撤销（等效于draft，可以重新编辑和提交）
5. **invalid** - 作废（产生实际影响后的作废）

### 现有状态
- **DRAFT** - 草稿
- **REVIEW** - 审批中
- **REFUSE** - 拒绝（审批被拒绝）
- **EFFECTIVE** - 生效
- **REVOKED** - 撤销

### 对比分析
| 用户需求状态 | 现有状态 | 说明 |
|-------------|---------|------|
| draft | DRAFT | ✅ 对应 |
| reviewing | REVIEW | ✅ 对应，建议重命名为 REVIEWING |
| effective | EFFECTIVE | ✅ 对应 |
| revoked | REVOKED | ✅ 对应 |
| invalid | ❌ 无 | 🆕 新增状态 |
| ❌ 无 | REFUSE | ⚠️ 现有状态，用户需求中未提及 |

## 二、状态归属判定（按六域模型）

### 属性归属表

| 属性 | 身份域 | 需求域 | 计划域 | 执行域 | 结果域 | 约束域 | 归属判定 |
|------|:------:|:------:|:------:|:------:|:------:|:------:|----------|
| status | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | **结果域（最终状态）** |
| no | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | **身份域（本体）** |
| createdBy | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | **身份域（来源）** |
| supplierId | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | **身份域（去向）** |
| customerId | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | **身份域（去向）** |
| purpose | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | **需求域（原因）** |
| plannedQty | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | **计划域（目标值）** |
| actualQty | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | **执行域（实际值）** |
| completedAt | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | **结果域（时间点）** |

### 状态判定
- **status** 属于 **结果域**，描述"最终达成了什么状态"
- 状态是实体的生命周期投影，反映业务流程的阶段性结果

## 三、状态机设计

### 状态定义

```java
public enum PurchaseOrderStatus implements DomainEnum {
    DRAFT,        // 草稿（初始状态）
    REVIEWING,    // 审批中（原 REVIEW）
    EFFECTIVE,    // 生效（审批通过）
    REVOKED,      // 撤销（等效于草稿）
    REFUSED,      // 拒绝（审批拒绝，原 REFUSE）
    INVALID       // 作废（产生实际影响后的作废）
}
```

### 状态转换规则

#### 状态转换矩阵

| 当前状态 | 可转换状态 | 触发条件 | 业务含义 |
|---------|-----------|---------|---------|
| DRAFT | REVIEWING | 提交审批 | 草稿提交进入审批流程 |
| REVIEWING | EFFECTIVE | 审批通过 | 审批通过后生效 |
| REVIEWING | REFUSED | 审批拒绝 | 审批被拒绝 |
| REVIEWING | REVOKED | 撤销审批 | 审批过程中撤销 |
| EFFECTIVE | REVOKED | 撤销生效 | 生效后撤销（未产生实际影响） |
| EFFECTIVE | INVALID | 作废 | 生效后作废（已产生实际影响） |
| REVOKED | REVIEWING | 重新提交 | 撤销后重新提交审批 |
| REFUSED | REVIEWING | 重新提交 | 拒绝后重新提交审批 |
| REFUSED | DRAFT | 回退草稿 | 拒绝后回退到草稿状态 |

#### 状态转换图

```mermaid
stateDiagram-v2
    [*] --> DRAFT: 创建采购单
    DRAFT --> REVIEWING: 提交审批
    REVIEWING --> EFFECTIVE: 审批通过
    REVIEWING --> REFUSED: 审批拒绝
    REVIEWING --> REVOKED: 撤销审批
    EFFECTIVE --> REVOKED: 撤销生效（未产生实际影响）
    EFFECTIVE --> INVALID: 作废（已产生实际影响）
    REVOKED --> REVIEWING: 重新提交
    REFUSED --> REVIEWING: 重新提交
    REFUSED --> DRAFT: 回退草稿
    DRAFT --> [*]: 删除
    REVOKED --> [*]: 删除
    REFUSED --> [*]: 删除
```

### 状态特性分析

| 状态 | 可编辑 | 可删除 | 可提交审批 | 可撤销 | 业务含义 |
|------|:------:|:------:|:----------:|:------:|----------|
| DRAFT | ✅ | ✅ | ✅ | ❌ | 草稿状态，可自由编辑 |
| REVIEWING | ❌ | ❌ | ❌ | ✅ | 审批中，不可编辑 |
| EFFECTIVE | ❌ | ❌ | ❌ | ✅ | 生效状态，可撤销或作废 |
| REVOKED | ✅ | ✅ | ✅ | ❌ | 撤销状态，等效于草稿 |
| REFUSED | ✅ | ✅ | ✅ | ❌ | 拒绝状态，可重新提交 |
| INVALID | ❌ | ❌ | ❌ | ❌ | 作废状态，不可操作 |

### 状态分组

#### 可编辑组（DRAFT、REVOKED、REFUSED）
- **共同特征**：可以修改内容、重新提交审批
- **业务含义**：未进入正式流程或流程中断
- **权限控制**：用户可以编辑、删除、重新提交

#### 不可编辑组（REVIEWING、EFFECTIVE、INVALID）
- **REVIEWING**：审批流程中，等待审批结果
- **EFFECTIVE**：已生效，产生业务约束
- **INVALID**：已作废，历史记录状态

## 四、关键问题确认

### 问题1：REFUSE 状态是否保留？

**现状分析**：
- 现有代码中 REFUSE 状态被广泛使用
- PurchaseOrderActionChecker 中明确允许 REFUSE 状态编辑、删除、提交
- PurchaseSchedule 状态转换中包含 REFUSE 状态处理

**建议**：**保留 REFUSE 状态**，理由如下：
1. 审批拒绝是真实业务场景，需要明确区分
2. REFUSE 状态允许重新编辑和提交，符合业务需求
3. 与现有代码兼容，避免大规模重构

**重命名建议**：REFUSE → REFUSED（更符合状态命名规范）

### 问题2：INVALID 状态的使用场景？

**业务定义**：产生实际影响后的作废

**触发条件**：
- 采购单已生效（EFFECTIVE）
- 已产生实际业务影响（如：已收货、已结算、已关联其他单据）
- 需要标记为作废，但保留历史记录

**与 REVOKED 的区别**：
- **REVOKED**：撤销生效，未产生实际影响，可重新编辑
- **INVALID**：作废生效，已产生实际影响，不可恢复

**判定标准**：
| 影响类型 | REVOKED | INVALID |
|---------|:-------:|:-------:|
| 无收货记录 | ✅ | ❌ |
| 有收货记录 | ❌ | ✅ |
| 无结算记录 | ✅ | ❌ |
| 有结算记录 | ❌ | ✅ |
| 无关联单据 | ✅ | ❌ |
| 有关联单据 | ❌ | ✅ |

### 问题3：状态命名规范？

**建议命名**：
- DRAFT（草稿）- 保持不变
- REVIEWING（审批中）- 原 REVIEW，更符合语义
- EFFECTIVE（生效）- 保持不变
- REVOKED（撤销）- 保持不变
- REFUSED（拒绝）- 原 REFUSE，更符合状态命名规范
- INVALID（作废）- 新增状态

**命名原则**：
- 使用形容词或动词过去式，表达状态而非动作
- 避免使用动词现在式（如 REVIEW），容易与动作混淆

## 五、实施步骤

### 步骤1：更新状态枚举
1. 重命名 REVIEW → REVIEWING
2. 重命名 REFUSE → REFUSED
3. 新增 INVALID 状态
4. 保持向后兼容（数据库迁移）

### 步骤2：更新状态转换方法
1. PurchaseOrder 实体类：
   - review() → reviewing()
   - refuse() → refused()
   - 新增 invalid() 方法
2. 添加状态转换校验规则

### 步骤3：更新权限控制
1. PurchaseOrderActionChecker：
   - 更新状态判断逻辑
   - 新增 INVALID 状态的权限控制
2. 添加作废操作的权限校验

### 步骤4：更新审批处理器
1. PurchaseOrderReviewHandler：
   - 更新状态转换逻辑
   - 添加作废处理逻辑

### 步骤5：数据库迁移
1. 更新现有数据的状态值：
   - REVIEW → REVIEWING
   - REFUSE → REFUSED
2. 保持数据一致性

### 步骤6：前端适配
1. 更新前端状态显示
2. 更新状态字典
3. 更新操作按钮权限

## 六、风险评估

### 高风险项
1. **状态重命名**：影响现有数据和代码
   - 缓解措施：数据库迁移脚本 + 代码兼容层
2. **新增 INVALID 状态**：需要明确的判定标准
   - 缓解措施：制定明确的作废判定规则

### 中风险项
1. **权限控制变更**：影响用户操作
   - 缓解措施：充分测试权限控制逻辑
2. **审批流程变更**：影响审批流转
   - 缓解措施：保持审批流程兼容性

### 低风险项
1. **前端适配**：UI 显示变更
   - 缓解措施：渐进式更新前端代码

## 七、待确认问题

### 问题1：REFUSE 状态是否保留？
- **选项A**：保留 REFUSE 状态（推荐）
- **选项B**：移除 REFUSE 状态，合并到 REVOKED

### 问题2：INVALID 状态的判定标准？
- **选项A**：基于业务影响判定（推荐）
  - 有收货记录 → INVALID
  - 有结算记录 → INVALID
  - 有关联单据 → INVALID
- **选项B**：基于用户手动选择
  - 用户选择作废 → INVALID
  - 用户选择撤销 → REVOKED

### 问题3：状态重命名策略？
- **选项A**：立即重命名（推荐）
  - REVIEW → REVIEWING
  - REFUSE → REFUSED
- **选项B**：保持现有命名
  - 保持 REVIEW
  - 保持 REFUSE

## 八、建议方案

### 推荐方案
1. **保留 REFUSE 状态**，重命名为 REFUSED
2. **新增 INVALID 状态**，基于业务影响判定
3. **重命名 REVIEW → REVIEWING**，符合命名规范
4. **保持向后兼容**，通过数据库迁移实现

### 状态机最终设计

```java
public enum PurchaseOrderStatus implements DomainEnum {
    DRAFT,        // 草稿（初始状态）
    REVIEWING,    // 审批中
    EFFECTIVE,    // 生效
    REVOKED,      // 撤销（等效于草稿）
    REFUSED,      // 拒绝（可重新提交）
    INVALID       // 作废（已产生实际影响）
}
```

### 状态转换规则（最终版）

| 当前状态 | 目标状态 | 触发动作 | 前置条件 | 后置影响 |
|---------|---------|---------|---------|---------|
| DRAFT | REVIEWING | submit() | 无 | 进入审批流程 |
| REVIEWING | EFFECTIVE | approve() | 审批通过 | 生效，联动采购计划 |
| REVIEWING | REFUSED | reject() | 审批拒绝 | 回退，可重新编辑 |
| REVIEWING | REVOKED | revoke() | 审批中撤销 | 回退到草稿等效状态 |
| EFFECTIVE | REVOKED | revoke() | 无实际影响 | 撤销，联动采购计划回退 |
| EFFECTIVE | INVALID | invalidate() | 有实际影响 | 作废，保留历史记录 |
| REVOKED | REVIEWING | submit() | 无 | 重新提交审批 |
| REFUSED | REVIEWING | submit() | 无 | 重新提交审批 |
| REFUSED | DRAFT | reset() | 无 | 回退到草稿状态 |

### 权限控制矩阵（最终版）

| 操作 | DRAFT | REVIEWING | EFFECTIVE | REVOKED | REFUSED | INVALID |
|------|:-----:|:---------:|:---------:|:-------:|:-------:|:-------:|
| 编辑 | ✅ | ❌ | ❌ | ✅ | ✅ | ❌ |
| 删除 | ✅ | ❌ | ❌ | ✅ | ✅ | ❌ |
| 提交审批 | ✅ | ❌ | ❌ | ✅ | ✅ | ❌ |
| 撤销 | ❌ | ✅ | ✅ | ❌ | ❌ | ❌ |
| 作废 | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ |
| 重新生成 | ✅ | ❌ | ❌ | ✅ | ✅ | ❌ |