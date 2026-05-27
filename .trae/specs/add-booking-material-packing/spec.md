# 订舱单物料装箱明细管理 Spec

## Why

当前订舱单（ShipmentBooking）详情页只能查看关联出运单的货物明细，但物流人员需要：
1. 在订舱单层面统一管理所有物料装箱明细（MaterialPacking）
2. 对物料装箱明细进行到仓登记和实际进舱信息（件数、重量、体积）编辑
3. 标记物料是否已进舱

## What Changes

- **后端增强**: MaterialPacking 增加 `shipmentBooking` 字段，当出运单关联订舱单时自动同步
- **后端新增**: ShipmentBookingService 增加查询订舱单下所有 MaterialPacking 的方法
- **后端新增**: ShipmentBookingService 增加更新 MaterialPacking 到仓和进舱信息的方法
- **前端新增**: 订舱单详情页增加"物料装箱明细"面板，支持行编辑模式
- **BREAKING**: MaterialPacking 实体新增 `shipment_booking_id` 字段

## Impact

- Affected specs: 出运订舱流程、物料装箱管理
- Affected code:
  - `MaterialPacking.java` - 新增 shipmentBooking 字段
  - `MaterialPackingRepository.java` - 新增 findByShipmentBookingId 方法
  - `ShipmentBookingService.java` - 新增查询和更新方法
  - `ShipmentBookingController.java` - 新增 REST 接口
  - `MaterialPackingDto.java` / `MaterialPackingDto.ts` - 新增 shipmentBookingId 字段
  - `ShipmentBookingEdit.vue` - 新增物料装箱明细面板
  - 新增 `ShipmentBookingMaterialPacking.vue` - 物料装箱明细编辑组件

## ADDED Requirements

### Requirement: MaterialPacking 关联订舱单
系统应在出运单关联订舱单时，自动将 MaterialPacking 关联到订舱单。

#### Scenario: 出运单关联订舱单时同步 MaterialPacking
- **WHEN** 出运单（ShipmentOrder）关联到订舱单（ShipmentBooking）
- **THEN** 该出运单下所有 MaterialPacking 的 `shipmentBookingId` 自动设置为订舱单ID
- **AND** 数据库字段 `shipment_booking_id` 更新

#### Scenario: 出运单取消关联订舱单时清除关联
- **WHEN** 出运单与订舱单解除关联
- **THEN** 该出运单下所有 MaterialPacking 的 `shipmentBookingId` 设置为 null

### Requirement: 订舱单查询物料装箱明细
系统应支持查询订舱单下所有物料装箱明细。

#### Scenario: 查询订舱单的物料装箱明细
- **WHEN** 调用 `getMaterialPackings(bookingId)`
- **THEN** 返回该订舱单下所有 MaterialPacking
- **AND** 按出运单分组显示，或按供应商排序

### Requirement: 物流人员编辑物料装箱明细
系统应支持物流人员在订舱单详情页编辑物料装箱明细的进舱信息。

#### Scenario: 编辑到仓状态
- **WHEN** 物流人员点击"标记到仓"
- **THEN** MaterialPacking 的 `isStocked` 设置为 true
- **AND** 记录操作时间

#### Scenario: 编辑实际进舱信息
- **WHEN** 物流人员编辑实际件数、重量、体积
- **THEN** 保存到 MaterialPacking 的 `actualQty`、`actualWeight`、`actualVolume`
- **AND** 仅允许编辑实际数据，预计数据不可修改

#### Scenario: 批量更新进舱信息
- **WHEN** 物流人员批量修改多条物料装箱明细
- **THEN** 一次性提交所有变更
- **AND** 显示变更成功数量

### Requirement: 订舱单详情页物料装箱明细面板
系统应在订舱单详情页增加物料装箱明细面板。

#### Scenario: 查看物料装箱明细面板
- **WHEN** 用户打开订舱单详情页
- **THEN** 显示"物料装箱明细"面板
- **AND** 面板位于"关联出运单"面板下方
- **AND** 显示所有 MaterialPacking 的列表

#### Scenario: 物料装箱明细列表字段
- **WHEN** 显示物料装箱明细列表
- **THEN** 显示以下字段：
  - 出运单编号（只读，可点击跳转）
  - 供应商（只读）
  - 货物类型（只读）
  - 包装单位（只读）
  - 预计件数/重量/体积（只读）
  - 实际件数/重量/体积（可编辑）
  - 到仓状态（可切换）
  - 负责人（只读）

## MODIFIED Requirements

### Requirement: MaterialPacking 实体字段
系统应扩展 MaterialPacking 实体的订舱单关联字段。

#### Scenario: 订舱单关联字段
- **WHEN** 保存 MaterialPacking
- **THEN** 支持以下字段：
  - shipmentBooking: 关联的订舱单（可为 null）
  - shipmentBookingId: 订舱单ID（冗余字段，便于查询）

## 技术约束

### 约束1: 关联同步时机
- 出运单关联订舱单时，通过 Service 层同步 MaterialPacking 的 bookingId
- 不使用数据库触发器或 JPA 级联

### 约束2: 编辑权限
- 只有订舱单状态为 DRAFT 或 SUBMITTED 时可编辑物料装箱明细
- BOOKED 状态后不可修改

### 约束3: 前端组件结构
```
ShipmentBookingEdit.vue
  └─ 基本信息面板
  └─ 关联出运单面板
  └─ 物料装箱明细面板（新增）
       └─ ShipmentBookingMaterialPacking.vue
            └─ 可编辑表格（行编辑模式）
```

### 约束4: 数据一致性
- MaterialPacking 的 shipmentBookingId 与 ShipmentOrder 的 bookingId 保持一致
- 取消关联时同步清除

## 参考既有功能

### 后端参考

| 参考功能 | 文件路径 | 参考点 |
|---------|---------|--------|
| MaterialPacking 实体 | [MaterialPacking.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/logistics/MaterialPacking.java) | 实体结构、字段定义 |
| ShipmentBookingService | [ShipmentBookingService.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentBookingService.java) | Service 层结构、关联方法 |
| ShipmentOrderService.saveGoods | [ShipmentOrderService.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentOrderService.java) | 批量保存货物明细模式 |

### 前端参考

| 参考功能 | 文件路径 | 参考点 |
|---------|---------|--------|
| ShipmentOrderGoods.vue | [ShipmentOrderGoods.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderGoods.vue) | 行编辑模式、表格结构 |
| ShipmentBookingOrderGoods.vue | [ShipmentBookingOrderGoods.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentBookingOrderGoods.vue) | 货物明细展示 |
| ShipmentBookingEdit.vue | [ShipmentBookingEdit.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentBookingEdit.vue) | 页面布局、面板结构 |
