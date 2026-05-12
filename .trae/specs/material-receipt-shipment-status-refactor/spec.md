# 收料单出运状态重构 Spec

## Why

当前收料单状态简化方案（移除 COMPLETED 状态和 shipmentStatus 字段）无法满足"我司负责运输"场景的业务需求。供应商直接送货的收料单可以直接完成入库，但需要我司运输的物料必须先提交、加入出运委托、订舱完成后才能最终入库。需要恢复 COMPLETED 状态和 shipmentStatus 字段，实现两种场景的差异化处理。

## What Changes

- **恢复** `MaterialReceiptStatus.COMPLETED` 状态
- **恢复** `MaterialBatch.shipmentStatus` 字段（CompleteStatus: NA/PENDING/ONGOING/COMPLETED）
- **修改** 收料单提交逻辑：不增加库存，根据运输方式设置 shipmentStatus
- **新增** 收料单完成逻辑：增加库存，校验 shipmentStatus
- **修改** 收料单撤销逻辑：校验 shipmentStatus 状态
- **修改** 出运委托添加物料逻辑：校验 shipmentStatus == PENDING，设置 ONGOING
- **修改** 出运委托移除物料逻辑：清除 materialShipment，回退 shipmentStatus 到 PENDING
- **修改** 订舱完成逻辑：设置 shipmentStatus == COMPLETED
- **修改** 结算条件：从 EFFECTIVE 改为 COMPLETED
- **修改** 前端界面：恢复完成按钮，显示 shipmentStatus

## Impact

- Affected specs: 收料单管理、出运委托管理、采购结算
- Affected code:
  - `MaterialReceiptStatus.java`
  - `MaterialBatch.java`
  - `MaterialReceiptService.java`
  - `MaterialReceiptActionChecker.java`
  - `MaterialReceiptController.java`
  - `DeliveryRequestService.java`
  - `BulkShipmentService.java`（或订舱完成触发点）
  - `PurchaseSettlementService.java`
  - `MaterialBatchRepository.java`
  - 前端相关组件

## ADDED Requirements

### Requirement: 收料单完成功能

系统应提供收料单完成功能，用于将已生效的收料单标记为已完成并生成库存。

#### Scenario: 供应商出运直接完成
- **WHEN** 收料单 `isOwnTransport = false` 且状态为 DRAFT
- **THEN** 用户点击"完成"按钮，收料单状态变为 COMPLETED，所有批次 shipmentStatus 设置为 NA，生成库存记录

#### Scenario: 我司出运完成
- **WHEN** 收料单 `isOwnTransport = true` 且状态为 EFFECTIVE，所有批次 shipmentStatus == COMPLETED
- **THEN** 用户点击"完成"按钮，收料单状态变为 COMPLETED，生成库存记录

#### Scenario: 我司出运未完成禁止完成
- **WHEN** 收料单 `isOwnTransport = true` 且存在批次 shipmentStatus != COMPLETED
- **THEN** 系统拒绝完成操作，提示"我司运输必须所有批次已出运完成"

### Requirement: 出运状态管理

系统应管理物料批次的出运状态，支持 NA/PENDING/ONGOING/COMPLETED 四种状态。

#### Scenario: 提交时设置出运状态
- **WHEN** 收料单提交
- **THEN** 若 `isOwnTransport = false`，所有批次 shipmentStatus = NA；若 `isOwnTransport = true`，所有批次 shipmentStatus = PENDING

#### Scenario: 加入出运委托设置 ONGOING
- **WHEN** 物料批次加入出运委托
- **THEN** shipmentStatus 设置为 ONGOING

#### Scenario: 移除出运委托回退 PENDING
- **WHEN** 物料批次从出运委托移除
- **THEN** 清除 materialShipment 关联，shipmentStatus 回退到 PENDING

#### Scenario: 订舱完成设置 COMPLETED
- **WHEN** 出运委托对应的订舱完成
- **THEN** 所有关联批次的 shipmentStatus 设置为 COMPLETED

## MODIFIED Requirements

### Requirement: 收料单提交功能

系统应提供收料单提交功能，用于将草稿收料单标记为已生效。

**修改内容**：
- 提交时不再生成库存记录
- 提交时根据 `isOwnTransport` 设置批次的 shipmentStatus
- 我司运输场景：提交时校验所有批次已安排出运委托（可选，根据业务需求）

#### Scenario: 供应商出运提交
- **WHEN** 收料单 `isOwnTransport = false` 且状态为 DRAFT
- **THEN** 用户点击"提交"按钮，收料单状态变为 EFFECTIVE，所有批次 shipmentStatus = NA

#### Scenario: 我司出运提交
- **WHEN** 收料单 `isOwnTransport = true` 且状态为 DRAFT
- **THEN** 用户点击"提交"按钮，收料单状态变为 EFFECTIVE，所有批次 shipmentStatus = PENDING

### Requirement: 收料单撤销功能

系统应提供收料单撤销功能，用于将已生效或已完成的收料单标记为已取消。

**修改内容**：
- 撤销时校验 shipmentStatus 状态
- shipmentStatus == ONGOING 时禁止撤销

#### Scenario: EFFECTIVE 状态撤销（shipmentStatus == PENDING）
- **WHEN** 收料单状态为 EFFECTIVE，所有批次 shipmentStatus == PENDING
- **THEN** 用户点击"撤销"按钮，收料单状态变为 CANCELED

#### Scenario: EFFECTIVE 状态撤销（shipmentStatus == ONGOING）
- **WHEN** 收料单状态为 EFFECTIVE，存在批次 shipmentStatus == ONGOING
- **THEN** 系统拒绝撤销，提示"批次已加入出运委托，请先撤销出运委托"

#### Scenario: COMPLETED 状态撤销
- **WHEN** 收料单状态为 COMPLETED
- **THEN** 用户点击"撤销"按钮，删除库存记录，收料单状态变为 CANCELED

### Requirement: 出运委托添加物料

系统应支持将物料批次添加到出运委托。

**修改内容**：
- 添加条件：收料单状态为 EFFECTIVE 且 shipmentStatus == PENDING
- 添加时设置 shipmentStatus = ONGOING

#### Scenario: 添加物料批次
- **WHEN** 物料批次收料单状态为 EFFECTIVE，shipmentStatus == PENDING，materialShipment IS NULL
- **THEN** 批次可添加到出运委托，添加后 shipmentStatus = ONGOING

#### Scenario: 禁止添加非 PENDING 状态批次
- **WHEN** 物料批次 shipmentStatus != PENDING
- **THEN** 系统拒绝添加，提示"批次出运状态不符合要求"

### Requirement: 采购结算条件

系统应在收料单完成后允许进行采购结算。

**修改内容**：
- 结算条件从 EFFECTIVE 改为 COMPLETED

#### Scenario: 结算校验
- **WHEN** 用户尝试对收料单进行结算
- **THEN** 系统校验收料单状态为 COMPLETED

## REMOVED Requirements

### Requirement: 收料单提交直接入库

**Reason**: 提交和入库分离，完成时才入库，支持我司运输场景的在途管理。

**Migration**: 已提交但未完成的收料单需要补充完成操作才能生成库存。

---

## 状态流转图

```
供应商出运：
  DRAFT ──完成──> COMPLETED ──撤销──> CANCELED
            │              │
            │ 库存增加     │ 库存删除
            ↓              ↓
          shipmentStatus=NA

我司出运：
  DRAFT ──提交──> EFFECTIVE ──加入出运──> ONGOING ──订舱完成──> COMPLETED状态批次 ──完成──> COMPLETED
            │              │                    │                    │              │
            │              │                    │                    │              │ 库存增加
            │ shipmentStatus                    │ shipmentStatus     │              ↓
            │ = PENDING                         │ = COMPLETED        │          
            ↓                                   ↓                    ↓
         不增加库存                         不增加库存            不增加库存

撤销路径：
  EFFECTIVE + shipmentStatus=PENDING → 可撤销 → CANCELED
  EFFECTIVE + shipmentStatus=ONGOING → 禁止撤销（需先撤销出运委托）
  COMPLETED → 可撤销 → CANCELED（删除库存）
```

## 数据库变更

需要恢复 `material_batch` 表的 `shipment_status` 字段：

```sql
-- 恢复 shipment_status 字段
ALTER TABLE material_batch ADD COLUMN shipment_status VARCHAR(20) DEFAULT 'NA';

-- 更新现有数据
-- 供应商出运的收料单，批次设置为 NA
UPDATE material_batch mb
JOIN material_receipt mr ON mb.material_receipt_id = mr.id
SET mb.shipment_status = 'NA'
WHERE mr.is_own_transport = FALSE OR mr.is_own_transport IS NULL;

-- 我司出运的收料单，根据 materialShipment 关联设置状态
UPDATE material_batch mb
SET mb.shipment_status = 'COMPLETED'
WHERE mb.material_shipment_id IS NOT NULL;

UPDATE material_batch mb
SET mb.shipment_status = 'PENDING'
WHERE mb.material_shipment_id IS NULL
AND EXISTS (
    SELECT 1 FROM material_receipt mr 
    WHERE mr.id = mb.material_receipt_id 
    AND mr.is_own_transport = TRUE
);
```