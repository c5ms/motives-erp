# 出运单三方表达重构 Spec

## Why

当前 ShipmentOrder 只有 customer 和 receiveFactory 字段，无法完整表达国际贸易中的三方关系（卖方、买方、收货方）。需要支持18种有效业务场景（国内/海外、客户/主体/工厂组合），实现完整的贸易角色表达。

## What Changes

* 新增 BuyerType 枚举（CUSTOMER/COMPANY/FACTORY）

* 新增 ConsigneeType 枚举（CUSTOMER/FACTORY）

* **BREAKING** ShipmentOrder 实体新增买方/收货方字段，移除 customer/receiveFactory 字段

* 应用层适配（Service、Converter、Dto、Query、ActionChecker）

* 数据库迁移脚本

## Impact

* Affected specs: ShipmentOrder 创建/编辑流程、ExportOrder 创建流程

* Affected code:

  * 领域层：ShipmentOrder.java、新增 BuyerType.java、新增 ConsigneeType.java

  * 应用层：ShipmentOrderService.java、ShipmentOrderConverter.java、ShipmentOrderDto.java、ShipmentOrderQuery.java、ShipmentOrderActionChecker.java

  * 关联服务：ExportOrderService.java、ExportOrderConverter.java、LogisticsSettlementService.java

  * 前端：ShipmentOrderDto.ts、ShipmentOrderEdit.vue、ShipmentOrderMgr.vue

## ADDED Requirements

### Requirement: 三方角色表达

系统 SHALL 提供完整的贸易三方角色表达能力。

#### Scenario: 卖方（出货账户）

* **WHEN** 创建出运单

* **THEN** 必须指定卖方（Company），作为出货账户

#### Scenario: 买方类型选择

* **WHEN** 创建出运单并选择买方类型

* **THEN** 根据 BuyerType（CUSTOMER/COMPANY/FACTORY）条件必填对应买方字段

#### Scenario: 收货方类型选择

* **WHEN** 创建出运单并选择收货方类型

* **THEN** 根据 ConsigneeType（CUSTOMER/FACTORY）条件必填对应收货方字段

### Requirement: BuyerType 枚举

系统 SHALL 提供 BuyerType 枚举定义。

| 枚举值      | 说明      | 必填字段          |
| -------- | ------- | ------------- |
| CUSTOMER | 客户      | buyerCustomer |
| COMPANY  | 主体（本公司） | buyerCompany  |
| FACTORY  | 工厂      | buyerFactory  |

### Requirement: ConsigneeType 枚举

系统 SHALL 提供 ConsigneeType 枚举定义。

| 枚举值      | 说明 | 必填字段              |
| -------- | -- | ----------------- |
| CUSTOMER | 客户 | consigneeCustomer |
| FACTORY  | 工厂 | consigneeFactory  |

### Requirement: 条件必填校验

系统 SHALL 根据类型字段进行条件必填校验。

#### Scenario: BuyerType=CUSTOMER

* **WHEN** buyerType = CUSTOMER

* **THEN** buyerCustomer 必填，buyerCompany 和 buyerFactory 必须为空

#### Scenario: BuyerType=COMPANY

* **WHEN** buyerType = COMPANY

* **THEN** buyerCompany 必填，禁止卖方=买方（company ≠ buyerCompany）

#### Scenario: BuyerType=FACTORY

* **WHEN** buyerType = FACTORY

* **THEN** buyerFactory 必填

#### Scenario: ConsigneeType=CUSTOMER

* **WHEN** consigneeType = CUSTOMER

* **THEN** consigneeCustomer 必填

#### Scenario: ConsigneeType=FACTORY

* **WHEN** consigneeType = FACTORY

* **THEN** consigneeFactory 必填

## MODIFIED Requirements

### Requirement: ShipmentOrder 实体字段

ShipmentOrder 实体 SHALL 包含以下字段：

| 字段                | 类型            |  必填 | 说明                         |
| ----------------- | ------------- | :-: | -------------------------- |
| company           | Company       |  ✅  | 卖方（出货账户）                   |
| buyerType         | BuyerType     |  ✅  | 买方类型                       |
| buyerCustomer     | Customer      |  条件 | buyerType=CUSTOMER 时必填     |
| buyerCompany      | Company       |  条件 | buyerType=COMPANY 时必填      |
| buyerFactory      | Factory       |  条件 | buyerType=FACTORY 时必填      |
| consigneeType     | ConsigneeType |  ✅  | 收货方类型                      |
| consigneeCustomer | Customer      |  条件 | consigneeType=CUSTOMER 时必填 |
| consigneeFactory  | Factory       |  条件 | consigneeType=FACTORY 时必填  |

### Requirement: ShipmentOrder 状态流转

ShipmentOrder 状态 SHALL 简化为三状态流转：

* DRAFT → EFFECTIVE（生效）

* EFFECTIVE → SHIPPED（出运完成）

## REMOVED Requirements

### Requirement: 旧字段移除

**Reason**: 三方表达重构，旧字段语义不清晰

**Migration**:

* customer → 根据 buyerType 映射到 buyerCustomer/buyerCompany/buyerFactory

* receiveFactory → 根据 consigneeType 映射到 consigneeCustomer/consigneeFactory

| 移除字段           | 替代方案                      |
| -------------- | ------------------------- |
| customer       | company（卖方）+ buyerXxx（买方） |
| receiveFactory | consigneeXxx（收货方）         |

