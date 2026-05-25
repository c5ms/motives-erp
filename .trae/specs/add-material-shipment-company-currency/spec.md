# MaterialShipment 增加 Company 和 Currency 字段继承 Spec

## Why
物料出运需要记录采购账户和币种信息，该信息来源于收料批次，用于业务追溯和成本核算。

## What Changes
- MaterialShipment 实体增加 `Company company` 字段，从 MaterialBatch#company 继承
- MaterialShipment 已有 `currency` 字段，修改转换逻辑从 MaterialBatch#purchaseCurrency 继承
- MaterialShipmentConverter 修改转换逻辑，优先从 MaterialBatch 读取 company 和 currency

## Impact
- Affected specs: 无
- Affected code:
  - 后端：MaterialShipment、MaterialShipmentConverter
  - 数据库：material_shipment 表增加 company_id 字段

## ADDED Requirements

### Requirement: MaterialShipment 实体增加 Company 字段
The system SHALL 为 MaterialShipment 实体增加 `company` 属性，类型为 `Company` 实体关联。

#### Scenario: 创建物料出运时记录采购账户
- **WHEN** 系统创建新的物料出运记录并关联收料批次
- **THEN** 系统自动从 MaterialBatch 的 `company` 属性读取值并记录到 MaterialShipment 的 `company` 属性

#### Scenario: 物料出运显示采购账户
- **WHEN** 用户查看物料出运详情或列表
- **THEN** 系统显示物料出运的采购账户信息（公司抬头）

### Requirement: MaterialShipment currency 从 MaterialBatch.purchaseCurrency 继承
The system SHALL 在创建物料出运时，从 MaterialBatch.purchaseCurrency 继承币种信息。

#### Scenario: 创建物料出运时记录币种
- **WHEN** 系统创建新的物料出运记录并关联收料批次
- **THEN** 系统自动从 MaterialBatch 的 `purchaseCurrency` 属性读取值并记录到 MaterialShipment 的 `currency` 属性

## MODIFIED Requirements

### Requirement: MaterialShipmentConverter.company 转换逻辑
原有逻辑：从 PurchaseOrder.company 读取
修改后：优先级调整为 MaterialShipment.company → MaterialBatch.company → PurchaseOrder.company

### Requirement: MaterialShipmentConverter.currency 转换逻辑
原有逻辑：优先从 MaterialShipment.currency 读取，为空时从 PurchaseOrder.currency 读取
修改后：优先级调整为 MaterialShipment.currency → MaterialBatch.purchaseCurrency → PurchaseOrder.currency