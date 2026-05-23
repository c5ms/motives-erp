# ShipmentOrder 货物到仓标记功能规范

## Why
当前系统中，货物到仓标记功能（`markMaterialShipmentStocked`）位于 `LogisticsAcceptanceService` 中，用于标记单个物料出运是否已到仓。随着物流订舱流程重构，物流相关功能应统一在 `ShipmentOrder` 中管理。需要在 `ShipmentOrder` 上新增类似的货物到仓标记功能，用于标记出货单商品明细是否已到仓。

## What Changes
- `ShipmentOrderGood.isLoaded` 字段重命名为 `isStocked`，语义更清晰
- `ShipmentOrderService` 新增 `markGoodStocked` 方法，用于标记出货单商品明细是否已到仓
- `ShipmentOrderController` 新增对应的 API 接口
- 前端 `shipmentOrderApi` 新增对应方法
- 数据库迁移：`is_loaded` 列重命名为 `is_stocked`

## Impact
- Affected specs: 物流订舱流程、出货单管理
- Affected code:
  - `ShipmentOrderGood.java` - 字段重命名
  - `ShipmentOrderService.java` - 新增货物到仓标记方法
  - `ShipmentOrderController.java` - 新增 API 接口
  - `shipmentOrderApi.ts` - 新增 `markGoodStocked` 方法
  - `ShipmentOrderGoodDto.ts` - 字段重命名
  - 前端页面 - 字段引用更新

## ADDED Requirements

### Requirement: ShipmentOrder 货物到仓标记
系统应允许物流人员通过 ShipmentOrder 模块标记出货单商品明细是否已到仓。

#### Scenario: 物流人员标记货物已到仓
- **WHEN** 物流人员在出货单页面点击"标记已到仓"按钮
- **THEN** 指定的 ShipmentOrderGood.isStocked 设置为 true
- **AND** 系统保存更改

#### Scenario: 物流人员取消货物到仓标记
- **WHEN** 物流人员点击"取消到仓"按钮
- **THEN** 指定的 ShipmentOrderGood.isStocked 设置为 false
- **AND** 系统保存更改

## MODIFIED Requirements

### Requirement: ShipmentOrderGood 字段重命名
系统应将 `isLoaded` 字段重命名为 `isStocked`，以更准确地表达业务语义。

#### Scenario: 字段重命名
- **WHEN** 系统执行数据库迁移
- **THEN** `shipment_order_good.is_loaded` 列重命名为 `is_stocked`
- **AND** `ShipmentOrderGood.isLoaded` 字段重命名为 `isStocked`

## 技术约束

### 约束1: API 路径
- 新 API: `shipmentOrder.markGoodStocked`

### 约束2: 参数
- `goodId`: 出货单商品明细ID（ShipmentOrderGood.id）
- `isStocked`: 是否已到仓（true=已到仓，false=取消到仓）

### 约束3: 实现方式
- 参考 `LogisticsAcceptanceService.markMaterialShipmentStocked` 的实现方式
- 操作 `ShipmentOrderGood.isStocked` 字段

### 约束4: 数据库迁移
- 列重命名：`is_loaded` → `is_stocked`
- 无数据迁移，仅结构变更
