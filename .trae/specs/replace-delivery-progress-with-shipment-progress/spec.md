# DeliveryProgress 改用 ShipmentProgress 规范

## Why
DeliveryProgress 枚举存在语义分裂问题，不适合复用。DeliveryRequest 需要支持 NA 状态（如客户自提场景），而 ShipmentProgress 已包含 NA/PENDING/ONGOING/COMPLETED 完整语义，可统一出运进度语义。

## What Changes
- DeliveryRequest.deliveryProgress 改为 shipmentProgress，类型改为 ShipmentProgress
- DeliveryRequestDto.deliveryProgress 改为 shipmentProgress
- 删除 DeliveryProgress 枚举文件
- 前端 DTO 和字典映射同步更新
- 数据库字段迁移

## Impact
- Affected code:
  - `domain/delivery/DeliveryProgress.java` - 删除
  - `domain/delivery/DeliveryRequest.java` - 字段类型变更
  - `application/model/dto/DeliveryRequestDto.java` - 字段类型变更
  - `application/service/DeliveryBookingService.java` - 注释更新
  - 前端 `DeliveryRequestDto.ts`、`SysDictionary.ts`、`DeliveryRequestMgr.vue`

## ADDED Requirements

### Requirement: DeliveryRequest 使用 ShipmentProgress
DeliveryRequest 实体 SHALL 使用 ShipmentProgress 枚举表示出运进度状态。

#### Scenario: 字段定义
- **WHEN** 定义 DeliveryRequest 实体
- **THEN** 使用 `ShipmentProgress shipmentProgress` 字段，默认值为 `ShipmentProgress.PENDING`

#### Scenario: 业务校验
- **WHEN** 执行出运相关业务操作
- **THEN** 使用 ShipmentProgress 的 NA/PENDING/ONGOING/COMPLETED 状态进行判断

### Requirement: 删除 DeliveryProgress 枚举
系统 SHALL 删除 DeliveryProgress 枚举，所有引用改为 ShipmentProgress。

#### Scenario: 文件删除
- **WHEN** 清理冗余枚举
- **THEN** 删除 `DeliveryProgress.java` 文件

#### Scenario: 引用替换
- **WHEN** 编译项目
- **THEN** 所有 DeliveryProgress 引用已替换为 ShipmentProgress

## MODIFIED Requirements

### Requirement: DeliveryRequestDto 字段变更
DeliveryRequestDto 的 deliveryProgress 字段 SHALL 改为 shipmentProgress。

#### Scenario: DTO 字段定义
- **WHEN** 定义 DeliveryRequestDto
- **THEN** 使用 `ShipmentProgress shipmentProgress` 字段

## REMOVED Requirements

### Requirement: DeliveryProgress 枚举
**Reason**: 语义分裂，不适合复用，已被 ShipmentProgress 替代
**Migration**: 所有引用改为 ShipmentProgress