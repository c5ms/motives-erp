# 收料单入库状态重构 Spec

## Why

当前收料单使用 `COMPLETED` 状态表示"已完成入库"，语义模糊。入库是独立的业务动作，应独立表达。需要新增 `receiveStatus` 入库状态字段，将 `complete` 功能语义改为 `receive` 入库，实现状态维度正交化。

## What Changes

- **新增** `MaterialReceiptReceiveStatus` 枚举（PENDING/RECEIVED）
- **新增** `MaterialReceipt.receiveStatus` 字段
- **重命名** `MaterialReceiptService.complete()` → `receive()`
- **新增** `MaterialReceiptService.revokeReceive()` 方法（撤销入库）
- **修改** `MaterialReceiptService.revoke()` 方法（撤销生效）
- **修改** 下游依赖判断逻辑：`status == COMPLETED` → `status == EFFECTIVE && receiveStatus == RECEIVED`
- **移除** `MaterialReceiptStatus.COMPLETED` 状态（Phase 3）
- **修改** 前端界面：完成按钮改为入库按钮，新增撤销入库按钮

## Impact

- Affected specs: 收料单管理、采购结算、产线物料需求同步
- Affected code:
  - `MaterialReceiptStatus.java`（移除 COMPLETED）
  - `MaterialReceiptReceiveStatus.java`（新增）
  - `MaterialReceipt.java`（新增 receiveStatus）
  - `MaterialReceiptService.java`（重构 complete/receive/revoke）
  - `MaterialReceiptActionChecker.java`（新增 canReceive/canRevokeReceive）
  - `MaterialReceiptController.java`（新增 receive/revokeReceive 接口）
  - `PurchaseSettlementService.java`（修改结算条件）
  - `ProductionManager.java`（修改同步条件）
  - `MaterialReceiptDto.java`（新增 receiveStatus）
  - 前端相关组件

## ADDED Requirements

### Requirement: 收料单入库状态

系统应管理收料单的入库状态，使用独立枚举 `MaterialReceiptReceiveStatus`，支持 PENDING（待入库）和 RECEIVED（已入库）两种状态。

> **设计说明**：不复用 `CompleteStatus`，因为：
> - `CompleteStatus.NA` 表示"不适用/不需要"，语义不符
> - `CompleteStatus.COMPLETED` 与主状态 `MaterialReceiptStatus.COMPLETED` 易混淆
> - 入库状态是独立维度，应使用独立枚举

#### Scenario: 创建收料单
- **WHEN** 用户创建收料单
- **THEN** 收料单 `status = DRAFT`，`receiveStatus = PENDING`

#### Scenario: 提交收料单
- **WHEN** 用户提交收料单
- **THEN** 收料单 `status = EFFECTIVE`，`receiveStatus = PENDING`

#### Scenario: 入库收料单
- **WHEN** 用户入库收料单
- **THEN** 收料单 `status = EFFECTIVE`，`receiveStatus = RECEIVED`，生成库存记录

### Requirement: 收料单入库功能

系统应提供收料单入库功能，用于将已生效的收料单标记为已入库并生成库存。

#### Scenario: 供应商运输直接入库
- **WHEN** 收料单 `isOwnTransport = false`，状态为 DRAFT 或 EFFECTIVE
- **THEN** 用户点击"入库"按钮，`receiveStatus = RECEIVED`，生成库存记录

#### Scenario: 我司运输入库
- **WHEN** 收料单 `isOwnTransport = true`，状态为 EFFECTIVE，所有批次 `shipmentStatus == COMPLETED`
- **THEN** 用户点击"入库"按钮，`receiveStatus = RECEIVED`，生成库存记录

#### Scenario: 我司运输未出运完成禁止入库
- **WHEN** 收料单 `isOwnTransport = true`，存在批次 `shipmentStatus != COMPLETED`
- **THEN** 系统拒绝入库，提示"我司运输必须所有批次已出运完成"

### Requirement: 撤销入库功能

系统应提供撤销入库功能，用于将已入库的收料单撤销入库状态。

#### Scenario: 撤销入库
- **WHEN** 收料单 `status = EFFECTIVE`，`receiveStatus = RECEIVED`，未结算
- **THEN** 用户点击"撤销入库"按钮，`receiveStatus = PENDING`，删除库存记录

#### Scenario: 已结算禁止撤销入库
- **WHEN** 收料单已关联结算单
- **THEN** 系统拒绝撤销入库，提示"收料单已结算，不可撤销入库"

### Requirement: 撤销生效功能

系统应提供撤销生效功能，用于将已生效的收料单撤销生效状态。

#### Scenario: 撤销生效（未入库）
- **WHEN** 收料单 `status = EFFECTIVE`，`receiveStatus = PENDING`，批次未出运
- **THEN** 用户点击"撤销"按钮，`status = CANCELED`

#### Scenario: 已入库禁止直接撤销生效
- **WHEN** 收料单 `receiveStatus = RECEIVED`
- **THEN** 系统拒绝撤销生效，提示"请先撤销入库"

#### Scenario: 出运中禁止撤销生效
- **WHEN** 收料单存在批次 `shipmentStatus = ONGOING`
- **THEN** 系统拒绝撤销生效，提示"批次已出运，请先撤销出运委托"

## MODIFIED Requirements

### Requirement: 采购结算条件

系统应在收料单入库后允许进行采购结算。

**修改内容**：
- 结算条件从 `status == COMPLETED` 改为 `status == EFFECTIVE && receiveStatus == RECEIVED`

#### Scenario: 结算校验
- **WHEN** 用户尝试对收料单进行结算
- **THEN** 系统校验收料单 `status == EFFECTIVE && receiveStatus == RECEIVED`

### Requirement: 产线物料需求同步

系统应在收料单入库后同步产线物料需求的已收货数量。

**修改内容**：
- 同步条件从 `status == COMPLETED` 改为 `receiveStatus == RECEIVED`

#### Scenario: 同步已收货数量
- **WHEN** 收料单入库或撤销入库
- **THEN** 系统同步关联产线物料需求的已收货数量

## REMOVED Requirements

### Requirement: 收料单完成功能

**Reason**: 完成语义模糊，改为入库功能，语义更清晰。

**Migration**: 存量 `COMPLETED` 状态数据迁移为 `EFFECTIVE + RECEIVED`。

---

## 状态流转图

```
供应商运输：
  DRAFT + PENDING ──入库──> EFFECTIVE + RECEIVED ──撤销入库──> EFFECTIVE + PENDING ──撤销──> CANCELED + PENDING
       │                    │                        │                    │
       │                    │ 库存增加               │ 库存删除            │
       ↓                    ↓                        ↓                    ↓

我司运输：
  DRAFT + PENDING ──提交──> EFFECTIVE + PENDING ──出运完成──> EFFECTIVE + PENDING ──入库──> EFFECTIVE + RECEIVED
       │              │                    │              │                    │
       │              │ shipmentStatus     │ shipmentStatus│ 库存增加           │
       │              │ = PENDING          │ = COMPLETED   │                    │
       ↓              ↓                    ↓              ↓                    ↓

撤销路径（两步撤销）：
  EFFECTIVE + RECEIVED → 撤销入库 → EFFECTIVE + PENDING → 撤销生效 → CANCELED + PENDING
       │                    │              │              │
       │ 库存删除           │              │              │
       ↓                    ↓              ↓              ↓
```

## 状态组合矩阵

| status | receiveStatus | shipmentStatus | 业务含义 |
|--------|---------------|----------------|----------|
| DRAFT | PENDING | NA | 草稿，待入库 |
| EFFECTIVE | PENDING | NA | 已生效，供应商运输待入库 |
| EFFECTIVE | PENDING | PENDING | 已生效，我司运输待出运 |
| EFFECTIVE | PENDING | ONGOING | 已生效，我司运输出运中 |
| EFFECTIVE | PENDING | COMPLETED | 已生效，我司运输出运完成待入库 |
| EFFECTIVE | RECEIVED | * | 已入库 |
| CANCELED | PENDING | * | 已撤销 |

## 数据库变更

```sql
-- 新增 receive_status 字段
ALTER TABLE material_receipt ADD COLUMN receive_status VARCHAR(20) DEFAULT 'PENDING';

-- 存量数据迁移：COMPLETED → EFFECTIVE + RECEIVED
UPDATE material_receipt 
SET receive_status = 'RECEIVED', status = 'EFFECTIVE'
WHERE status = 'COMPLETED';

-- 存量数据迁移：非 COMPLETED → PENDING
UPDATE material_receipt 
SET receive_status = 'PENDING'
WHERE status != 'COMPLETED';
```

## 实施阶段

### Phase 1: 新增 receiveStatus（兼容模式）

- 新增 `MaterialReceiptReceiveStatus` 枚举（PENDING/RECEIVED）
- 新增 `MaterialReceipt.receiveStatus` 字段
- 保留 `COMPLETED` 状态，双写兼容
- 新增 `receive()` 和 `revokeReceive()` 方法
- 修改下游依赖判断逻辑

### Phase 2: 改造下游依赖

- 修改结算条件判断
- 修改产线同步条件判断
- 修改前端状态显示和按钮控制

### Phase 3: 移除 COMPLETED 状态

- 移除 `MaterialReceiptStatus.COMPLETED` 枚举
- 数据迁移：存量 COMPLETED → EFFECTIVE + RECEIVED
- 清理相关代码