# 合并 MaterialExport 数量字段 Spec

## Why
MaterialExport 有两个数量字段：`expectedQty`（计划数量）和 `shipQuantity`（出运数量），但 `shipQuantity` 从未被设置值，导致总金额和关税金额计算结果为 null。这两个字段语义重复，需要合并为一个"出口数量"字段。

## What Changes
- **BREAKING** 删除 `MaterialExport.expectedQty` 字段
- 将 `MaterialExport.shipQuantity` 重命名为"出口数量"
- 数据库迁移：将 `expected_qty` 列数据迁移到 `ship_quantity` 列，然后删除 `expected_qty` 列

## Impact
- Affected code:
  - `MaterialExport.java` - 实体字段变更
  - `MaterialExportDto.java` - DTO 字段变更
  - `MaterialExportDto.ts` - 前端 DTO 变更
  - `ExportOrderService.java` - 添加物料时设置 shipQuantity
  - `ExportOrderMaterials.vue` - 前端列表显示

## ADDED Requirements

### Requirement: MaterialExport 数量字段统一
MaterialExport 实体 SHALL 只保留一个数量字段 `shipQuantity`（出口数量）。

#### Scenario: 添加物料到出口单
- **WHEN** 用户将收料批次添加到出口单
- **THEN** 系统将 MaterialBatch.expectedQty 的值设置到 MaterialExport.shipQuantity

#### Scenario: 价格计算
- **WHEN** 系统计算报关总金额或关税金额
- **THEN** 使用 shipQuantity 进行计算

## REMOVED Requirements

### Requirement: MaterialExport.expectedQty 字段
**Reason**: 与 shipQuantity 语义重复，从未被正确使用
**Migration**: 数据库迁移时将 expected_qty 值复制到 ship_quantity
