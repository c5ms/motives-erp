# MaterialPurchaseSettlement 重命名规范

## Why
MaterialPurchaseSettlement 系列实体的命名与已重构的 PurchaseOrder、PurchaseRequest 不一致，存在冗余的 `Material` 前缀。为了保持命名一致性，提高代码可读性，需要将其重命名为 PurchaseSettlement。

## What Changes
- 重命名领域层实体：MaterialPurchaseSettlement → PurchaseSettlement
- 重命名领域层实体：MaterialPurchaseSettlementFee → PurchaseSettlementFee
- 重命名枚举：MaterialPurchaseSettlementStatus → PurchaseSettlementStatus
- 重命名应用层 Service、Controller、Converter、DTO、VO、Query 等
- 重命名前端 API、DTO、Vue 组件
- **重要**：更新前端组件的 kebab-case 标签名（如 `<material-purchase-settlement-select>` → `<purchase-settlement-select>`）
- 更新数据库表名：material_purchase_settlement → purchase_settlement

## Impact
- Affected specs: 采购结算模块
- Affected code:
  - 后端：domain/financial/settlement、application/service、application/controller、application/converter、application/model
  - 前端：api、model/dto、model/query、view/manager、view/domain、view/support

## ADDED Requirements
### Requirement: 命名一致性
系统 SHALL 保持实体命名一致性，去掉冗余的 Material 前缀。

#### Scenario: 实体重命名
- **WHEN** 重命名 MaterialPurchaseSettlement 系列实体
- **THEN** 所有相关文件、类名、变量名、数据库表名保持一致

### Requirement: 前端组件标签一致性
系统 SHALL 确保前端组件的 kebab-case 标签名与 PascalCase 组件名对应。

#### Scenario: 组件标签重命名
- **WHEN** 重命名 Vue 组件
- **THEN** 模板中的 kebab-case 标签名同步更新
- **AND** import 语句中的变量名同步更新

## MODIFIED Requirements
### Requirement: 数据库表名
数据库表名 SHALL 与实体名保持一致：
- material_purchase_settlement → purchase_settlement
- material_purchase_settlement_fee → purchase_settlement_fee

## REMOVED Requirements
### Requirement: Material 前缀
**Reason**: Material 前缀是冗余的，Purchase 已经表达了"采购"含义
**Migration**: 全局替换 MaterialPurchaseSettlement → PurchaseSettlement
