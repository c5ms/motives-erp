# 出运状态和报关状态更新时机重构 Spec

## Why
当前批次添加到委托时立即设置 `shipmentProgress = ONGOING`，语义错误（还未分配订舱/报关）。批次层状态应跟随委托层状态同步推进。

## What Changes
- 删除 `DeliveryRequestService` 中添加物料时设置 `shipmentProgress = ONGOING` 的代码
- 在 `DeliveryBookingService` 分配订舱时同步更新批次 `shipmentProgress = ONGOING`
- 在 `DeliveryBookingService` 撤销订舱分配时同步回退批次 `shipmentProgress = PENDING`（当前是回退到 ONGOING）
- 在 `CustomsDeclarationService` 撤销报关分配时同步回退批次 `customsProgress = PENDING`（当前是回退到 ONGOING）

## Impact
- Affected code:
  - `DeliveryRequestService.java` (第481行删除设置ONGOING)
  - `DeliveryBookingService.java` (addDeliveryRequests添加批次状态更新，revoke修改回退目标)
  - `CustomsDeclarationService.java` (removeDeliveryRequest修改回退目标)

## MODIFIED Requirements

### Requirement: 批次出运状态更新时机
批次 `shipmentProgress` 状态更新时机：
- **添加物料到委托**：保持不变（删除当前设置ONGOING的代码）
- **分配订舱单**：`shipmentProgress: PENDING → ONGOING`
- **订舱确认完成**：`shipmentProgress: ONGOING → COMPLETED`
- **撤销订舱分配**：`shipmentProgress: 回退到 PENDING`（当前是回退到ONGOING，需修改）

### Requirement: 批次报关状态更新时机
批次 `customsProgress` 状态更新时机：
- **分配报关受理**：`customsProgress: PENDING → ONGOING`（已有）
- **报关提交完成**：`customsProgress: ONGOING → COMPLETED`（已有）
- **撤销报关分配**：`customsProgress: 回退到 PENDING`（当前是回退到ONGOING，需修改）

### Requirement: NA批次不参与流程
`shipmentProgress = NA` 或 `customsProgress = NA` 的批次不参与状态更新流程。

### Requirement: 状态只向前推进
已 `COMPLETED` 的状态不回退（除非撤销分配）。

## 修改清单

| 文件 | 操作 |
|------|------|
| `DeliveryRequestService.java:481` | **删除** 设置 `shipmentProgress = ONGOING` 的代码 |
| `DeliveryBookingService.java:addDeliveryRequests` | **添加** 分配订舱时同步更新批次 `shipmentProgress = ONGOING` |
| `DeliveryBookingService.java:revoke` | **修改** 撤销订舱时回退批次 `shipmentProgress = PENDING`（当前是ONGOING） |
| `CustomsDeclarationService.java:removeDeliveryRequest` | **修改** 撤销报关分配时回退批次 `customsProgress = PENDING`（当前是PENDING，已正确） |
| `CustomsDeclarationService.java:revoke` | **修改** 撤销报关生效时回退批次 `customsProgress = ONGOING`（当前是ONGOING，需改为PENDING） |