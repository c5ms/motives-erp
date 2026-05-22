# ShipmentOrder 出货单功能 Spec

## Why
公司需要一个出货单据来管理贸易上的出货业务，支持用户自行录入商品列表，跟踪出货进度和进舱状态。

## What Changes
- 新增 ShipmentOrder 实体（出货单主表）
- 新增 ShipmentOrderGood 实体（出货商品明细，支持行编辑）
- 新增 ShipmentOrderStatus 枚举（DRAFT、EFFECTIVE）
- 新增后端 Service/Controller/Converter/Repository
- 新增前端 Manager/Edit/Items 组件
- 新增前端 API/DTO/Query 定义
- 新增数据库迁移脚本

## Impact
- 受影响模块：shipment（出货模块）
- 受影响代码：
  - 后端：`domain/shipment/order/`、`application/service/`、`application/controller/`
  - 前端：`application/view/manager/`、`application/view/domain/delivery/`、`application/api/`

## ADDED Requirements

### Requirement: ShipmentOrder 实体设计
系统 SHALL 提供 ShipmentOrder 实体，包含以下属性：
- 进舱编号（loadingNo）：用户输入，货代公司提供的编号
- 收料工厂（receiveFactory）：关联工厂实体
- 客户（customer）：关联客户实体
- 货物类型（goodType）：BULK/MATERIAL 枚举
- 出运发票号（invoiceNo）：物料类型自动生成
- 物流相关字段（参考 ExportOrder）：交付日期、起运港、目的港、发货人、收货人、通知人等

#### Scenario: 创建出货单
- **WHEN** 用户选择客户和货物类型创建出货单
- **THEN** 系统生成出货单编号，状态为 DRAFT

#### Scenario: 物流专员订仓流程
- **WHEN** 物流专员联系货代公司订仓
- **AND** 货代公司提供进舱编号
- **THEN** 物流专员将进舱编号录入出货单，业务可以往仓库送货

#### Scenario: 物料类型自动生成发票号
- **WHEN** 用户创建物料类型的出货单并提交
- **THEN** 系统自动生成出运发票号

### Requirement: ShipmentOrderGood 实体设计
系统 SHALL 提供 ShipmentOrderGood 实体，包含以下属性：
- 类型（goodType）：继承自 ShipmentOrder
- 包装单位（packingUnit）：字符串
- 预计件数（estimatedQty）：整数
- 预计重量（estimatedWeight）：BigDecimal
- 预计体积（estimatedVolume）：BigDecimal
- 实际件数（actualQty）：整数
- 实际重量（actualWeight）：BigDecimal
- 实际体积（actualVolume）：BigDecimal
- 是否已进舱（isLoaded）：boolean

#### Scenario: 用户录入商品
- **WHEN** 用户在出货单详情页点击添加商品
- **THEN** 系统创建新的商品明细行，用户可编辑所有字段

#### Scenario: 行编辑模式
- **WHEN** 用户编辑商品明细
- **THEN** 系统支持批量编辑、保存、删除操作

### Requirement: 生命周期管理
系统 SHALL 管理出货单生命周期：DRAFT → EFFECTIVE

#### Scenario: 提交出货单
- **WHEN** 用户提交草稿状态的出货单
- **THEN** 状态变更为 EFFECTIVE，物料类型自动生成发票号

#### Scenario: 撤销出货单
- **WHEN** 用户撤销生效状态的出货单
- **THEN** 状态回退为 DRAFT

### Requirement: 权限控制
系统 SHALL 通过后端 Action 机制控制按钮权限

#### Scenario: 编辑权限
- **WHEN** 出货单状态为 DRAFT
- **THEN** 允许编辑、删除、提交

#### Scenario: 撤销权限
- **WHEN** 出货单状态为 EFFECTIVE
- **THEN** 允许撤销

### Requirement: 前端实现
系统 SHALL 提供前端页面组件

#### Scenario: 列表页
- **WHEN** 用户访问出货单管理页面
- **THEN** 显示出货单列表，支持查询、新建、删除操作

#### Scenario: 详情页
- **WHEN** 用户点击出货单编号
- **THEN** 显示出货单详情页，包含基本信息和商品明细列表

#### Scenario: 商品明细行编辑
- **WHEN** 用户在详情页编辑商品明细
- **THEN** 支持新增、编辑、删除、批量保存操作

## MODIFIED Requirements
无

## REMOVED Requirements
无
