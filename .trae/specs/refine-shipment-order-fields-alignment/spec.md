# ShipmentOrder 字段对齐线下订舱委托表 Spec

## Why

当前 ShipmentOrder 实体字段与业务线下使用的订舱委托表存在差异，部分字段线下未使用（customsType、buyer、seller），部分必要字段缺失（品名、发货人地址、到仓日期、付款方式、贸易条款、装箱时间等），导致数据录入不完整。

## What Changes

- 删除未使用字段：customsType、buyer、seller
- 添加缺失字段：productName、productNameEn、shipperAddress、consigneeEn、warehouseDate、paymentMethod、incoterms、packingDate
- **BREAKING** 删除字段需处理数据库迁移和现有数据兼容

## Impact

- Affected specs: 出货单创建、出货单编辑、出货单查询
- Affected code:
  - `ShipmentOrder.java` - 实体字段增删
  - `ShipmentOrderDto.java` - DTO 字段增删
  - `ShipmentOrderConverter.java` - 转换逻辑
  - `ShipmentOrderService.java` - 业务逻辑
  - `ShipmentOrderEdit.vue` - 前端编辑页面
  - `ShipmentOrderDto.ts` - 前端类型定义

## ADDED Requirements

### Requirement: 新增字段

系统 SHALL 在 ShipmentOrder 实体中添加以下字段：

| 字段 | 属性名 | 类型 | 字典/枚举 |
|-----|--------|------|----------|
| 品名中文 | productName | String(200) | - |
| 品名外文 | productNameEn | String(200) | - |
| 发货人地址 | shipperAddress | String(500) | - |
| 收货人外文 | consigneeEn | String(100) | - |
| 到仓日期 | warehouseDate | LocalDate | - |
| 付款方式 | paymentMethod | String(50) | BizDictionary.PaymentMethod |
| 贸易条款 | incoterms | Incoterms | domain.core.model.Incoterms |
| 装箱时间 | packingDate | LocalDate | - |

#### Scenario: 创建出货单填写新字段
- **GIVEN** 用户创建出货单
- **WHEN** 用户填写品名中文、品名外文、发货人地址、收货人外文、到仓日期、付款方式、贸易条款、装箱时间
- **THEN** 系统保存这些字段值

#### Scenario: 编辑出货单修改新字段
- **GIVEN** 出货单已创建
- **WHEN** 用户进入编辑模式修改品名、付款方式、贸易条款等字段
- **THEN** 系统更新字段值

## REMOVED Requirements

### Requirement: 删除未使用字段

**Reason**: 线下订舱委托表未使用这些字段，属于过度设计

系统 SHALL 从 ShipmentOrder 实体中删除以下字段：
- customsType（报关类型）
- buyer（买方公司）
- seller（卖方公司）

**Migration**: 
- 数据库迁移时删除对应列
- 现有数据中这些字段的值将被丢弃（不影响核心业务）

#### Scenario: 删除字段后兼容性
- **GIVEN** 系统已删除 customsType、buyer、seller 字段
- **WHEN** 查询历史出货单数据
- **THEN** 系统正常返回数据，不包含已删除字段