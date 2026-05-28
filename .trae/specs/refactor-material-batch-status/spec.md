# MaterialBatchStatus 状态重构 Spec

## Why
当前 MaterialReceipt 有两个状态字段（status + receiveStatus），语义重叠且强同步逻辑复杂。MaterialBatch 需要独立的状态管理，为出货单控制预留扩展。

## What Changes
- **删除字段**：MaterialReceipt.receiveStatus 字段
- **重命名字段**：MaterialBatch.receiveStatus 改名为 `status`
- **新增枚举**：MaterialBatchStatus（PENDING/RECEIVED）
- **删除枚举**：MaterialReceiveStatus（垃圾代码清理）
- **修改同步逻辑**：MaterialReceiptService 入库/撤销逻辑
- **修改查询**：MaterialBatchRepository、MaterialReceiptRepository 相关查询
- **修改前端**：删除入库状态列，使用 MaterialBatchStatus 字典

## Impact
- Affected specs: 无
- Affected code:
  - 后端：MaterialReceipt.java, MaterialBatch.java, MaterialReceiveStatus.java, MaterialBatchStatus.java（新增）, MaterialReceiptService.java, MaterialBatchRepository.java, MaterialReceiptRepository.java, MaterialBatchDto.java, MaterialReceiptDto.java, MaterialReceiptVo.java, MaterialBatchConverter.java, MaterialReceiptConverter.java, MaterialReceiptActionChecker.java, ProductionManager.java, PurchaseSettlementService.java, MaterialBatchQuery.java, MaterialBatchService.java
  - 前端：MaterialBatchDto.ts, MaterialReceiptDto.ts, MaterialBatchQuery.ts, MaterialReceiptQuery.ts, MaterialBatchMgr.vue, MaterialReceiptMgr.vue, MaterialReceiptEdit.vue, PurchaseSettlementReceipts.vue, SysDictionary.ts, MaterialReceiveStatus.ts（删除）, MaterialBatchStatus.ts（新增）

## ADDED Requirements

### Requirement: MaterialBatchStatus 枚举定义
系统 SHALL 新增 MaterialBatchStatus 枚举，包含 PENDING（待入库）和 RECEIVED（已入库）两个状态。

#### Scenario: 枚举定义正确
- **WHEN** 系统定义 MaterialBatchStatus 枚举
- **THEN** 枚举包含 PENDING 和 RECEIVED 两个值
- **AND** 枚举位于 domain.core.model 包中

### Requirement: MaterialBatch 状态字段重命名
MaterialBatch 实体 SHALL 将 receiveStatus 字段重命名为 status，类型改为 MaterialBatchStatus。

#### Scenario: 字段重命名
- **WHEN** MaterialBatch 实体定义
- **THEN** 字段名为 status（原 receiveStatus）
- **AND** 字段类型为 MaterialBatchStatus
- **AND** 默认值为 PENDING

### Requirement: 入库同步逻辑修改
MaterialReceiptService.receive() 方法 SHALL 同步批次状态为 RECEIVED。

#### Scenario: 入库确认时同步状态
- **WHEN** 用户确认入库
- **THEN** MaterialReceipt.status = EFFECTIVE
- **AND** 所有 MaterialBatch.status = RECEIVED

### Requirement: 撤销同步逻辑修改
MaterialReceiptService.revoke() 方法 SHALL 回退批次状态为 PENDING。

#### Scenario: 撤销入库时回退状态
- **WHEN** 用户撤销入库
- **THEN** MaterialReceipt.status = CANCELED
- **AND** 所有 MaterialBatch.status = PENDING

## MODIFIED Requirements

### Requirement: MaterialReceipt 状态语义重新定义
MaterialReceiptStatus.status SHALL 承担入库状态语义。

**原语义**：单据状态（DRAFT/EFFECTIVE/CANCELED）
**新语义**：
- DRAFT = 待入库（收料单已创建，等待入库确认）
- EFFECTIVE = 已入库（收料单已入库确认）
- CANCELED = 已撤销

### Requirement: MaterialBatchRepository 查询修改
MaterialBatchRepository SHALL 修改查询方法使用新的 status 字段。

**原查询**：`findByMrIdAndReceiveStatus` 使用 receiveStatus 参数
**新查询**：参数类型改为 MaterialBatchStatus

### Requirement: MaterialReceiptRepository 查询修改
MaterialReceiptRepository SHALL 使用 status 字段替代 receiveStatus 查询。

**原查询**：`findAvailableForSettlement` 使用 `receiveStatus = 'RECEIVED'`
**新查询**：使用 `status = 'EFFECTIVE'`

### Requirement: MaterialReceiptActionChecker 校验逻辑修改
MaterialReceiptActionChecker SHALL 检查 status 而非 receiveStatus。

**原逻辑**：检查 `receiveStatus == RECEIVED`
**新逻辑**：检查 `status == EFFECTIVE`

## REMOVED Requirements

### Requirement: MaterialReceipt.receiveStatus 字段
**Reason**：字段冗余，与 status 语义重叠
**Migration**：删除数据库字段，历史数据根据 status 推断

### Requirement: MaterialReceiveStatus 枚举
**Reason**：垃圾代码清理，改用 MaterialBatchStatus
**Migration**：删除枚举文件，前端改用 MaterialBatchStatus 字典

### Requirement: MaterialReceiptDto.receiveStatus 字段
**Reason**：字段冗余，删除后简化 DTO 结构
**Migration**：删除字段，前端不再显示入库状态列

### Requirement: MaterialReceiptVo.receiveStatus 字段
**Reason**：字段冗余，删除后简化 VO 结构
**Migration**：删除字段

### Requirement: MaterialReceiptQuery.receiveStatus 查询条件
**Reason**：查询条件冗余，改用 status 查询
**Migration**：删除查询条件字段

### Requirement: 前端 MaterialReceiveStatus 字典
**Reason**：垃圾代码清理，改用 MaterialBatchStatus
**Migration**：删除字典定义，前端改用 MaterialBatchStatus