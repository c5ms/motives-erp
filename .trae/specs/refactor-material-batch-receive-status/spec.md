# MaterialBatch 入库状态与出运流程重构 Spec

## Why
当前 MaterialReceipt 的 `shipmentResponsibility` 和 `customsResponsibility` 字段导致责任方判断逻辑复杂，且 ShipmentProgress/CustomsProgress 的 PENDING 状态语义不清晰。需要简化状态模型，让 MaterialBatch 独立拥有入库状态，支持更清晰的入库校验规则。

## What Changes
- **删除字段**：MaterialReceipt 的 `shipmentResponsibility` 和 `customsResponsibility`
- **删除状态**：ShipmentProgress 和 CustomsProgress 的 PENDING 状态
- **修改默认值**：MaterialBatch 的 shipmentProgress/customsProgress 默认值改为 NONE
- **修改出运条件**：shipmentProgress = NONE 才能添加到出运委托
- **修改入库校验**：基于 shipmentProgress/customsProgress 状态判断入库权限

## Impact
- Affected specs: 无
- Affected code:
  - 后端：MaterialReceipt.java, MaterialBatch.java, ShipmentProgress.java, CustomsProgress.java, MaterialReceiptService.java, ShipmentOrderService.java, DeliveryBookingService.java, CustomsDeclarationService.java
  - 前端：MaterialReceiptDto.ts, MaterialBatchDto.ts, MaterialReceiptSaveCommand.ts, ShipmentProgress.ts, CustomsProgress.ts

## ADDED Requirements

### Requirement: MaterialBatch 入库状态独立管理
MaterialBatch 实体 SHALL 独立拥有 `receiveStatus` 字段（已存在），用于标记入库状态。

#### Scenario: 提交收料单时初始化状态
- **WHEN** 用户提交收料单
- **THEN** 所有 MaterialBatch 的 receiveStatus = PENDING，shipmentProgress = NONE，customsProgress = NONE

#### Scenario: 入库确认时同步状态
- **WHEN** 用户确认入库
- **THEN** MaterialReceipt.receiveStatus = RECEIVED，所有 MaterialBatch.receiveStatus = RECEIVED

#### Scenario: 撤销入库时回退状态
- **WHEN** 用户撤销入库
- **THEN** MaterialReceipt.receiveStatus = PENDING，所有 MaterialBatch.receiveStatus = PENDING

### Requirement: 简化出运进度状态模型
ShipmentProgress 和 CustomsProgress SHALL 使用 NONE → ONGOING → COMPLETED 三状态模型。

#### Scenario: 删除 PENDING 状态
- **WHEN** 系统初始化批次出运进度
- **THEN** 使用 NONE（未参与出运）替代 PENDING（待出运）

#### Scenario: 添加到出运委托时设置 ONGOING
- **WHEN** MaterialBatch 添加到出运委托
- **THEN** shipmentProgress = ONGOING

#### Scenario: 物流完成时设置 COMPLETED
- **WHEN** 出运委托物流完成
- **THEN** MaterialBatch.shipmentProgress = COMPLETED

### Requirement: 出运委托添加条件
MaterialBatch SHALL 只有 shipmentProgress = NONE 时才能添加到出运委托。

#### Scenario: 正常添加
- **WHEN** shipmentProgress = NONE 且用户添加到出运委托
- **THEN** 允许添加，shipmentProgress 变为 ONGOING

#### Scenario: 禁止重复添加
- **WHEN** shipmentProgress = ONGOING 且用户尝试添加到出运委托
- **THEN** 禁止添加，提示"已在出运中"

#### Scenario: 禁止已完成添加
- **WHEN** shipmentProgress = COMPLETED 且用户尝试添加到出运委托
- **THEN** 禁止添加，提示"已完成出运"

### Requirement: 入库校验规则
入库操作 SHALL 基于 shipmentProgress 和 customsProgress 状态判断权限。

#### Scenario: 供应商运输入库
- **WHEN** shipmentProgress = NONE 且 customsProgress = NONE
- **THEN** 允许入库（供应商运输，不需要管理出运）

#### Scenario: 我司运输入库
- **WHEN** shipmentProgress = COMPLETED 且 customsProgress = COMPLETED
- **THEN** 允许入库（我司运输已完成）

#### Scenario: 在途禁止入库
- **WHEN** shipmentProgress = ONGOING 或 customsProgress = ONGOING
- **THEN** 禁止入库，提示"出运/报关未完成"

## MODIFIED Requirements

### Requirement: 删除 MaterialReceipt 责任方字段
MaterialReceipt SHALL 不再拥有 shipmentResponsibility 和 customsResponsibility 字段。

**原逻辑**：根据责任方判断是否需要出运/报关
**新逻辑**：根据 MaterialBatch 的 shipmentProgress/customsProgress 状态判断

### Requirement: MaterialBatch 默认状态变更
MaterialBatch 的 shipmentProgress 和 customsProgress 默认值 SHALL 为 NONE。

**原默认值**：NA（不出运/不报关）
**新默认值**：NONE（未参与出运/报关）

## REMOVED Requirements

### Requirement: ShipmentProgress.PENDING 状态
**Reason**：PENDING 状态语义不清晰，改为 NONE 表示"未参与出运"
**Migration**：历史数据 shipmentProgress = PENDING 改为 ONGOING（已在出运委托中）或 NONE（未在出运委托中）

### Requirement: CustomsProgress.PENDING 状态
**Reason**：PENDING 状态语义不清晰，改为 NONE 表示"未参与报关"
**Migration**：历史数据 customsProgress = PENDING 改为 ONGOING（已在报关委托中）或 NONE（未在报关委托中）

### Requirement: MaterialReceipt 责任方字段
**Reason**：责任方判断逻辑简化，直接使用批次状态判断
**Migration**：删除数据库字段，历史数据根据批次状态推断