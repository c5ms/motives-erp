# 出运订舱分离重构规范

## Why
当前 ShipmentOrder 职责混乱，包含物流信息和业务信息混合。订舱流程与出运流程耦合，无法支持多个出运单合并订舱。需要将物流订舱职责分离到独立的 ShipmentBooking 实体。

## What Changes
- **新建 ShipmentBooking 实体**：承担物流订舱职责，包含物流字段和费用
- **简化 ShipmentOrder**：只保留业务核心信息，移除物流字段
- **费用迁移**：ShipmentFee 从关联 ShipmentOrder 改为关联 ShipmentBooking
- **状态分离**：ShipmentOrder 和 ShipmentBooking 各自独立生命周期
- **BREAKING**: ShipmentOrder 新增 booking 关联字段
- **BREAKING**: ShipmentFee.shipmentOrderId → bookingId
- **BREAKING**: 费用分摊改为在 ExportOrder 上执行

## Impact
- Affected specs: 出运订舱流程、费用管理、报关出口
- Affected code:
  - `ShipmentBooking.java` - 新增实体
  - `ShipmentOrder.java` - 简化，移除物流字段
  - `ShipmentFee.java` - 关联改为 booking
  - `ShipmentOrderService.java` - 简化流程
  - `ShipmentBookingService.java` - 新增
  - `ShipmentFeeAllocator.java` - 分摊逻辑调整
  - `ExportOrderService.java` - 创建时校验调整
  - 前端页面大量调整

## ADDED Requirements

### Requirement: ShipmentBooking 实体管理
系统应提供独立的出运订舱单管理功能。

#### Scenario: 创建订舱单
- **WHEN** 物流人员创建 ShipmentBooking
- **THEN** 系统生成订舱单号
- **AND** 可选择多个 EFFECTIVE 状态的 ShipmentOrder 关联
- **AND** 从关联的 ShipmentOrder 汇总客户、货物类型等信息

#### Scenario: 订舱单状态流转
- **WHEN** 物流人员操作订舱单
- **THEN** 状态按 DRAFT → SUBMITTED → BOOKING → BOOKED 流转
- **AND** 各状态有对应的操作权限

### Requirement: ShipmentOrder 简化
系统应简化 ShipmentOrder 为纯业务实体。

#### Scenario: 创建出运单
- **WHEN** 业务人员创建 ShipmentOrder
- **THEN** 只填写业务信息（客户、收货工厂、发票号等）
- **AND** 不包含物流字段

#### Scenario: 出运单状态流转
- **WHEN** 业务人员操作出运单
- **THEN** 状态按 DRAFT → EFFECTIVE → SHIPPED 流转
- **AND** EFFECTIVE 状态可被关联到 ShipmentBooking

### Requirement: 费用关联订舱单
系统应将费用关联到 ShipmentBooking。

#### Scenario: 添加订舱费用
- **WHEN** 物流人员在订舱单上添加费用
- **THEN** 费用关联到 ShipmentBooking
- **AND** 费用不再直接关联 ShipmentOrder

#### Scenario: 费用分摊
- **WHEN** 执行费用分摊
- **THEN** 分摊到 ExportOrder 上执行
- **AND** 使用 ExportOrder.feeAllocationMethod

### Requirement: 多出运单合并订舱
系统应支持多个 ShipmentOrder 合并到一个 ShipmentBooking。

#### Scenario: 合并订舱
- **WHEN** 物流人员创建 ShipmentBooking
- **AND** 选择多个 EFFECTIVE 状态的 ShipmentOrder
- **THEN** 所有选中的 ShipmentOrder 关联到同一个 ShipmentBooking
- **AND** 汇总货物信息

## MODIFIED Requirements

### Requirement: ExportOrder 创建条件
系统应调整 ExportOrder 创建时的校验逻辑。

#### Scenario: 创建出口单
- **WHEN** 用户创建 ExportOrder
- **THEN** 系统校验 ShipmentOrder 状态为 EFFECTIVE
- **AND** 物流信息从 ShipmentOrder.booking 获取

### Requirement: 物流结算查询
系统应调整物流结算查询逻辑。

#### Scenario: 查询费用
- **WHEN** 查询物流结算
- **THEN** 从 ShipmentBooking 查询费用
- **AND** 不再从 ShipmentOrder 查询

## REMOVED Requirements

### Requirement: ShipmentOrder 物流字段
**Reason**: 物流字段迁移到 ShipmentBooking
**Migration**:
- portOfLoading/portOfDestination → ShipmentBooking
- consignee/consigneeEn/consigneeAddress → ShipmentBooking
- notifier/loadingContact → ShipmentBooking
- warehouseDate/deliveryDate → ShipmentBooking
- containerType/containerQuantity → ShipmentBooking
- transportType → ShipmentBooking
- totalEstimatedQty/Weight/Volume → ShipmentBooking
- totalActualQty/Weight/Volume → ShipmentBooking
- packingDate → ShipmentBooking
- fees → ShipmentBooking

### Requirement: ShipmentOrder 订舱状态
**Reason**: 订舱状态独立为 ShipmentBooking 状态
**Migration**:
- shipmentProgress 字段删除
- markBooked/markShipped 方法移到 ShipmentBookingService

## 技术约束

### 约束1: 单向关联
- ShipmentOrder → ShipmentBooking（单向）
- ShipmentBooking 不反向持有 ShipmentOrder 列表

### 约束2: 费用分摊位置
- 费用分摊在 ExportOrder 上执行
- 使用 ExportOrder.feeAllocationMethod

### 约束3: 数据库迁移
- 新建 shipment_booking 表
- shipment_order 表移除物流字段，新增 booking_id
- shipment_fee 表 shipment_order_id → booking_id
- shipment_fee_allocation 表 shipment_order_id → booking_id

## 字段迁移清单

### ShipmentBooking（新增）

| 字段 | 来源 |
|------|------|
| no | 新生成 |
| customer | 从关联的 ShipmentOrder 汇总 |
| goodType | 从 ShipmentOrder 继承 |
| productName/productNameEn | 从 ShipmentOrder 继承 |
| invoiceNos | 从 ShipmentOrder 继承 |
| fees | 从 ShipmentOrder 迁移 |
| portOfLoading/portOfDestination | 从 ShipmentOrder 迁移 |
| consignee/consigneeEn/consigneeAddress | 从 ShipmentOrder 迁移 |
| notifier/loadingContact | 从 ShipmentOrder 迁移 |
| warehouseDate/deliveryDate | 从 ShipmentOrder 迁移 |
| containerType/containerQuantity | 从 ShipmentOrder 迁移 |
| transportType | 从 ShipmentOrder 迁移 |
| totalEstimatedQty/Weight/Volume | 从 ShipmentOrder 迁移 |
| totalActualQty/Weight/Volume | 从 ShipmentOrder 迁移 |
| packingDate | 从 ShipmentOrder 迁移 |
| feeAllocationMethod | 从 ShipmentOrder 迁移 |
| remark | 从 ShipmentOrder 迁移 |

### ShipmentOrder（简化后保留）

| 字段 | 说明 |
|------|------|
| no | 出运单号 |
| customer | 客户 |
| receiveFactory | 收货工厂 |
| goodType | 货物类型 |
| invoiceNo | 发票号（单个） |
| loadingNo | 装柜号 |
| paymentMethod | 付款方式 |
| incoterms | 贸易术语 |
| remark | 备注 |
| booking | 新增：关联 ShipmentBooking |
| status | DRAFT/EFFECTIVE/SHIPPED |

## 状态流转对比

### ShipmentOrder（简化）
```
DRAFT → EFFECTIVE → SHIPPED
  ↑        ↑         ↑
 创建    提交生效    实际出运
```

### ShipmentBooking（新增）
```
DRAFT → SUBMITTED → BOOKING → BOOKED
  ↑        ↑          ↑        ↑
 创建    业务提交    船务受理   订舱完成
```

## 风险点

| 风险 | 影响 | 建议 |
|------|------|------|
| 现有数据迁移 | 历史 ShipmentOrder 的物流数据需迁移到 ShipmentBooking | 编写数据迁移脚本 |
| 前端适配 | 大量页面依赖物流字段 | 前端同步修改 |
| 报关单据生成 | 依赖物流字段 | 改为从 booking 获取 |
