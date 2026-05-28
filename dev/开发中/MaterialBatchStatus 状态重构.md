## Step 3：生成任务名称

**任务名称**：MaterialBatchStatus 状态重构

---

## Step 4：任务文件内容

```markdown
# 开发任务：MaterialBatchStatus 状态重构

## 一、改造目标

将 MaterialBatch.receiveStatus 重构为独立的 MaterialBatchStatus，删除 MaterialReceipt.receiveStatus 冗余字段，使收料单和批次的状态管理更清晰。

---

## 二、问题诊断

### 现状问题
1. **字段冗余**：MaterialReceipt 有两个状态字段（status + receiveStatus），语义重叠
2. **强同步复杂**：MaterialBatch.receiveStatus 和 MaterialReceipt.receiveStatus 强同步，增加了业务复杂度
3. **语义不清晰**：MaterialReceiveStatus 只表示"入库状态"，但 MaterialBatch 需要扩展支持"先出运再入库"场景
4. **扩展受限**：MaterialBatchStatus 需要独立管理（收料单控制入库，出货单控制出运）

---

## 三、方案选择

### 选择了方案
- 删除 MaterialReceipt.receiveStatus 字段
- MaterialBatch.receiveStatus 改名为 `status`，类型改为 `MaterialBatchStatus`
- MaterialReceiptStatus.status 承担入库状态语义（DRAFT=待入库，EFFECTIVE=已入库）

### 为什么选择此方案
1. MaterialBatch 状态需要独立管理，为出货单控制预留扩展
2. MaterialReceipt.receiveStatus 字段冗余，删除后简化同步逻辑
3. 业务语义更清晰：单据状态（DRAFT/EFFECTIVE/CANCELED）+ 批次状态（PENDING/RECEIVED）

---

## 四、数据模型变更

### 实体字段变更

| 实体 | 字段 | 变更 |
|------|------|------|
| MaterialReceipt | receiveStatus | **删除** |
| MaterialBatch | receiveStatus | 改名为 `status`，类型改为 `MaterialBatchStatus` |

### 新增枚举

**MaterialBatchStatus.java**（新增）
```java
package com.motiveschina.erp.domain.core.model;

public enum MaterialBatchStatus implements DomainEnum {
    PENDING,    // 待入库
    RECEIVED    // 已入库
}
```

### 枚举语义重新定义

**MaterialReceiptStatus**（保持不变，重新定义语义）
- DRAFT = 待入库（收料单已创建，等待入库确认）
- EFFECTIVE = 已入库（收料单已入库确认）
- CANCELED = 已撤销

**MaterialBatchStatus**（新增）
- PENDING = 待入库（收料单控制）
- RECEIVED = 已入库（收料单控制）
- *其他状态预留*（出货单控制，暂不实现）

### 数据库迁移（后做）

```sql
-- material_batch 表
ALTER TABLE material_batch CHANGE COLUMN receive_status status VARCHAR(20);

-- material_receipt 表
ALTER TABLE material_receipt DROP COLUMN receive_status;
```

---

## 五、后端接口需求

### MaterialReceiptService.java（同步逻辑修改）

**receive() 方法**（入库确认）
```java
// 修改为：
receipt.setStatus(MaterialReceiptStatus.EFFECTIVE);
receipt.getItems().forEach(item -> {
    item.setStatus(MaterialBatchStatus.RECEIVED);
});
```

**revoke() 方法**（撤销入库）
```java
// 修改为：
receipt.setStatus(MaterialReceiptStatus.CANCELED);
receipt.getItems().forEach(item -> {
    item.setStatus(MaterialBatchStatus.PENDING);
});
```

### MaterialBatchRepository.java（查询修改）

- JPQL 查询列名：`receive_status` → `status`
- 方法名：`findByMrIdAndReceiveStatus` 保持不变（参数类型改为 MaterialBatchStatus）

### MaterialReceiptRepository.java（查询修改）

- 删除 `receiveStatus` 相关查询
- 使用 `status = 'EFFECTIVE'` 替代 `receiveStatus = 'RECEIVED'`

### 其他文件修改

| 文件 | 修改内容 |
|------|---------|
| MaterialBatchDto.java | 字段类型改为 MaterialBatchStatus |
| MaterialBatchVo.java | 字段类型改为 MaterialBatchStatus |
| MaterialBatchQuery.java | 查询条件类型修改 |
| MaterialBatchConverter.java | 转换逻辑修改 |
| MaterialBatchService.java | 查询构建修改 |
| MaterialReceiptDto.java | 删除 receiveStatus 字段 |
| MaterialReceiptVo.java | 删除 receiveStatus 字段 |
| MaterialReceiptConverter.java | 删除转换逻辑 |
| MaterialReceiptActionChecker.java | 校验逻辑：检查 status 而非 receiveStatus |
| ProductionManager.java | 查询逻辑修改 |
| PurchaseSettlementService.java | 查询逻辑修改 |

---

## 六、前端界面需求

### 状态显示修改

| 文件 | 修改内容 |
|------|---------|
| MaterialBatchMgr.vue | 状态列：使用 MaterialBatchStatus 字典 |
| MaterialReceiptMgr.vue | 删除入库状态列，改用单据状态列 |
| MaterialReceiptEdit.vue | 删除入库状态显示 |
| PurchaseSettlementReceipts.vue | 删除入库状态列 |

### Model 层修改

| 文件 | 修改内容 |
|------|---------|
| MaterialBatchDto.ts | 字段类型修改 |
| MaterialBatchQuery.ts | 查询条件类型修改 |
| MaterialReceiptDto.ts | 删除 receiveStatus 字段 |
| MaterialReceiptQuery.ts | 删除 receiveStatus 查询条件 |

### 字典修改

- 新增：`MaterialBatchStatus` 字典（PENDING/RECEIVED）
- 删除：`MaterialReceiveStatus` 字典

---

## 七、业务规则

### 入库同步规则

- MaterialReceipt 提交（DRAFT → EFFECTIVE）
- 所有 MaterialBatch.status 变为 RECEIVED

### 撤销同步规则

- MaterialReceipt 撤销（EFFECTIVE → CANCELED）
- 所有 MaterialBatch.status 变为 PENDING

### 出运预留

- MaterialBatchStatus 未来可扩展（IN_TRANSIT 等）
- 由出货单控制，暂不实现

---

## 八、验收标准

| 验收项 | 验证方式 |
|-------|---------|
| MaterialBatch.status 字段存在且类型为 MaterialBatchStatus | 代码检查 |
| MaterialReceipt.receiveStatus 字段已删除 | 代码检查 |
| MaterialBatchStatus 枚举定义正确（PENDING/RECEIVED） | 代码检查 |
| 入库同步逻辑正确（MaterialReceipt → MaterialBatch） | 功能测试 |
| 撤销同步逻辑正确（MaterialBatch 回退为 PENDING） | 功能测试 |
| 前端状态显示正确（MaterialBatchMgr） | UI 检查 |
| MaterialReceipt 页面入库状态列已删除 | UI 检查 |
| 后端编译通过 | `mvn test` |
| 前端类型检查通过 | `npm run typecheck` |
```

---