# 重构物料出运 Spec

## Why
当前 MaterialShipment 通过 ExportOrder 间接关联 ShipmentOrder，业务流程复杂。用户需要直接在 ShipmentOrder 上添加物料出货，简化操作流程，ExportOrder 变为可选下游功能。

## What Changes
- MaterialShipment 实体添加 shipmentOrderId 字段（必填）
- MaterialShipment.exportOrderId 改为可选
- ShipmentOrder 新增物料出货管理功能
- **BREAKING** MaterialShipment 必须关联 ShipmentOrder
- 前端新增"添加物料"弹窗流程（选择采购合同 → 选择合同条目 → 填写出货信息）
- 后端新增物料出货管理接口
- 数据库迁移脚本添加 shipment_order_id 列并迁移数据

## Impact
- Affected specs: 物料出运管理、出口报关流程
- Affected code:
  - 后端：MaterialShipment 实体、MaterialBatch 实体、ShipmentOrderService、ShipmentOrderController
  - 前端：ShipmentOrderEdit.vue、MaterialShipmentDto.ts、shipmentOrderApi.ts
  - 数据库：material_shipment 表添加 shipment_order_id 列

## ADDED Requirements

### Requirement: MaterialShipment 直接关联 ShipmentOrder
MaterialShipment 实体 SHALL 直接关联 ShipmentOrder，建立物料出运与出货单的业务关联。

#### Scenario: 创建物料出运时必填出货单
- **WHEN** 用户创建物料出运
- **THEN** 系统要求必须关联出货单
- **AND** shipmentOrderId 字段为必填

#### Scenario: ExportOrder 可选关联
- **WHEN** 物料出运未被报关
- **THEN** exportOrderId 字段可为 null
- **AND** 物料出运可独立存在

### Requirement: 通过采购合同添加物料出货
用户 SHALL 通过采购合同条目创建物料批次和出货。

#### Scenario: 选择采购合同
- **WHEN** 用户点击"添加物料"按钮
- **THEN** 系统弹出采购合同选择弹窗
- **AND** 用户可按合同编号模糊查询
- **AND** 默认筛选状态为 EFFECTIVE

#### Scenario: 选择合同条目
- **WHEN** 用户双击合同行
- **THEN** 系统关闭合同选择弹窗
- **AND** 系统打开合同条目选择弹窗
- **AND** 显示该合同的条目列表
- **AND** 显示可用数量（采购数量 - 已结算数量）

#### Scenario: 可用数量提示
- **WHEN** 条目可用数量 = 0
- **THEN** 显示"已全部出货"（灰色文字）
- **AND** 禁止勾选该条目

#### Scenario: 批量填写出货信息
- **WHEN** 用户勾选多个条目并填写出货信息
- **THEN** 系统将出货信息批量应用到所有选中条目
- **AND** 出口数量默认 = 可用数量

#### Scenario: 数量校验
- **WHEN** 用户修改出口数量超过可用数量
- **THEN** 系统实时提示"超过可用数量，请重新填写"

#### Scenario: 确认添加
- **WHEN** 用户点击"确认添加"
- **THEN** 系统创建 MaterialBatch（purchaseOrderEntryId=合同条目ID，materialReceiptId=null）
- **AND** 系统创建 MaterialShipment（关联 MaterialBatch + ShipmentOrder）

### Requirement: 物料出货移除
用户 SHALL 能够移除未被报关的物料出货。

#### Scenario: 移除物料出货
- **WHEN** 物料出货 exportOrderId == null
- **THEN** 允许移除操作

#### Scenario: 禁止移除已报关物料
- **WHEN** 物料出货 exportOrderId != null
- **THEN** 禁止移除
- **AND** 提示"请联系关务退单"

### Requirement: ExportOrder 创建关联物料出货
创建 ExportOrder 时 SHALL 批量设置 ShipmentOrder 下所有 MaterialShipment.exportOrderId。

#### Scenario: 创建出口单
- **WHEN** 用户创建出口单并关联出货单
- **THEN** 系统批量设置该出货单下所有 MaterialShipment.exportOrderId
- **AND** 一个 ShipmentOrder 只能创建一个 ExportOrder

#### Scenario: 创建后禁止添加物料出货
- **WHEN** ShipmentOrder 已关联 ExportOrder
- **THEN** 禁止添加新的 MaterialShipment
- **AND** 提示"需关务退单后才能添加"

## MODIFIED Requirements

### Requirement: MaterialShipment 关联关系
MaterialShipment 的关联关系 SHALL 调整为：
- shipmentOrderId：必填，直接关联出货单
- exportOrderId：可选，关联出口单（报关时设置）

### Requirement: MaterialBatch 创建来源
MaterialBatch 的创建来源 SHALL 支持两种方式：
- 通过收料单创建（materialReceiptId != null）
- 通过合同条目创建（purchaseOrderEntryId != null，materialReceiptId = null）

## REMOVED Requirements
无

## 技术约束

### 约束1: 数据库迁移
```sql
ALTER TABLE material_shipment ADD COLUMN shipment_order_id BIGINT;
UPDATE material_shipment ms 
JOIN export_order eo ON ms.export_order_id = eo.id 
SET ms.shipment_order_id = eo.shipment_order_id;
```

### 约束2: API 接口
- `shipmentOrder.addMaterialsFromContract` - 添加物料出货
- `shipmentOrder.removeMaterial` - 移除物料出货
- `shipmentOrder.listMaterials` - 查询物料出货列表
- `shipmentOrder.updateMaterialExports` - 更新物料出货信息

### 约束3: Command 结构
```java
AddMaterialFromContractCommand {
  Long purchaseOrderEntryId;  // 合同条目ID
  BigDecimal exportQuantity;   // 出货数量
  BigDecimal totalGrossWeight; // 总毛重（可选）
  BigDecimal totalNetWeight;   // 总净重（可选）
  BigDecimal totalVolume;      // 总体积（可选）
  Integer totalPackages;       // 总件数（可选）
  String packagingMethod;      // 包装方式（可选）
}
```

### 约束4: 业务规则
- 添加 MaterialShipment：exportOrderId == null（未被报关）
- 不限制 ShipmentOrder 状态（DRAFT/EFFECTIVE 都可添加）
- 合同条目校验：PurchaseOrderEntry.status == EFFECTIVE
- 数量校验：出货数量 ≤ 采购数量 - 已结算数量
