# ShipmentBooking 字段优化与界面优化 Spec

## Why

当前 ShipmentBooking（订舱单）存在以下问题：
1. **字段缺失**：缺少出货账户（company）和出货类型（businessMode），无法明确业务信息
2. **字段冗余**：存在买方相关字段、主要客户、产品名称等与物流操作无关的字段
3. **业务定位不清**：订舱单是物流操作单据，不需要关心买方信息

## What Changes

### 字段新增
- **新增字段**: `businessMode`（出货类型）- 与 ShipmentOrder 保持一致
- **新增字段**: `company`（出货账户）- 与 ShipmentOrder 保持一致

### 字段修改
- **修改字段**: `notifier` 长度从 100 改为 1000，支持多行文本

### 字段删除
- **删除字段**: `customer`（主要客户）- 订舱单不需要
- **删除字段**: `productName`（产品名称）- 订舱单不需要
- **删除字段**: `productNameEn`（产品名称英文）- 订舱单不需要
- **删除字段**: `consigneeType`、`consigneeCustomer`、`consigneeFactory` - 收货方类型相关字段（简化为直接填写收货人信息）
- **删除字段**: `totalEstimatedQty`、`totalEstimatedWeight`、`totalEstimatedVolume` - 预估信息从关联出运单汇总
- **删除字段**: `totalActualQty`、`totalActualWeight`、`totalActualVolume` - 实际信息从关联出运单汇总

### 界面优化
- **布局稳定化**: 使用 `disabled` 代替 `v-if`，所有字段始终显示
- **信息分组**: 基本信息面板、收货方信息面板、其他信息面板
- **步骤引导**: 创建界面添加步骤提示

## Impact

- Affected specs: 出运订舱流程
- Affected code:
  - `ShipmentBooking.java` - 新增 businessMode、company 字段，删除冗余字段，修改 notifier 长度
  - `ShipmentBookingDto.java` - 新增/删除对应字段
  - `ShipmentBookingConverter.java` - 新增/删除字段映射
  - `ShipmentBookingService.java` - 创建逻辑调整
  - `ShipmentBookingEdit.vue` - 新增字段、删除冗余字段、优化布局
  - `ShipmentBookingMgr.vue` - 优化创建界面布局
  - 数据库迁移脚本

## ADDED Requirements

### Requirement: 订舱单出货类型
系统应支持订舱单的出货类型管理。

#### Scenario: 创建订舱单时选择出货类型
- **WHEN** 用户创建订舱单
- **THEN** 必须选择出货类型（businessMode）
- **AND** 出货类型决定默认的货物类型（goodType）

#### Scenario: 出货类型与货物类型关系
- **WHEN** 用户选择出货类型
- **THEN** 系统自动设置货物类型：
  - MATERIAL_EXPORT_FOR_PRODUCTION → MATERIAL
  - MATERIAL_EXPORT_FOR_SALE → MATERIAL
  - OVERSEAS_BULK_DELIVERY → BULK
  - DOMESTIC_BULK_EXPORT → BULK
- **AND** 用户可手动修改货物类型

### Requirement: 订舱单出货账户
系统应支持订舱单的出货账户管理。

#### Scenario: 创建订舱单时选择出货账户
- **WHEN** 用户创建订舱单
- **THEN** 必须选择出货账户（company）
- **AND** 出货账户为当前用户有权限的公司主体

### Requirement: 通知方多行文本
系统应支持订舱单的通知方填写多个联系人。

#### Scenario: 填写通知方
- **WHEN** 用户填写通知方
- **THEN** 支持多行文本输入
- **AND** 最大长度为 1000 字符

### Requirement: 订舱单界面布局优化
系统应优化订舱单的界面布局，提升用户体验。

#### Scenario: 详情编辑界面布局
- **WHEN** 用户打开订舱单详情页
- **THEN** 按以下面板布局显示：

**基本信息面板：**
```
├── 第一行：出货类型 | 出货账户 | 货物类型
├── 第二行：起运港 | 目的港 | 计划入仓日期 | 计划交货日期
├── 第三行：柜型 | 柜量 | 运输方式
└── 第四行：发票号列表
```

**收货方信息面板：**
```
├── 收货人 | 收货人英文 | 收货人地址
└── 通知方（多行文本）
```

**其他信息面板：**
```
├── 装运联系人
├── 实际装箱日期
├── 费用分摊方式
└── 备注
```

- **AND** 所有字段始终显示，使用 disabled 控制可编辑状态
- **AND** 表单布局稳定，不会因选择不同而跳动

#### Scenario: 创建界面布局
- **WHEN** 用户创建订舱单
- **THEN** 界面按步骤引导显示：
  - 第一步：选择出货类型和出货账户
  - 第二步：填写收货方信息
  - 第三步：填写物流信息和其他信息
- **AND** 所有字段始终显示，使用 disabled 控制可编辑状态

## REMOVED Requirements

### Requirement: 订舱单买方信息
**Reason**: 订舱单是物流操作单据，不需要关心买方信息，买方信息由出运单管理。
**Migration**: 删除相关字段，现有数据可忽略。

### Requirement: 订舱单主要客户
**Reason**: 订舱单不需要主要客户字段，客户信息由出运单管理。
**Migration**: 删除 customer 字段，现有数据可忽略。

### Requirement: 订舱单产品名称
**Reason**: 订舱单不需要产品名称，货物信息通过货物类型和关联的出运单体现。
**Migration**: 删除 productName、productNameEn 字段，现有数据可忽略。

### Requirement: 订舱单收货方类型
**Reason**: 简化收货方信息，直接填写收货人、收货人英文、收货人地址即可，不需要关联客户/工厂。
**Migration**: 删除 consigneeType、consigneeCustomer、consigneeFactory 字段，保留 consignee、consigneeEn、consigneeAddress 字段。

### Requirement: 订舱单预估/实际汇总信息
**Reason**: 预估和实际的总数量、重量、体积应从关联的出运单汇总计算，不需要在订舱单层面存储。
**Migration**: 删除 totalEstimatedQty、totalEstimatedWeight、totalEstimatedVolume、totalActualQty、totalActualWeight、totalActualVolume 字段。

## MODIFIED Requirements

### Requirement: ShipmentBooking 实体字段
系统应调整 ShipmentBooking 实体的字段设计。

#### Scenario: 核心业务字段
- **WHEN** 保存 ShipmentBooking
- **THEN** 支持以下核心字段：
  - businessMode: 出货类型（必填）
  - company: 出货账户（必填）
  - goodType: 货物类型（必填，可从 businessMode 推断默认值）
  - notifier: 通知方（可选，最大 1000 字符）

#### Scenario: 收货方信息字段
- **WHEN** 保存 ShipmentBooking
- **THEN** 支持以下收货方字段：
  - consignee: 收货人（可编辑）
  - consigneeEn: 收货人英文（可编辑）
  - consigneeAddress: 收货人地址（可编辑）

## 技术约束

### 约束1: 字段必填性
- `businessMode` 创建时必填
- `company` 创建时必填
- `goodType` 创建时必填（可自动推断）

### 约束2: 界面布局原则
- 使用 `disabled` 代替 `v-if`，保持布局稳定
- 信息分组清晰
- 添加必要的提示信息

### 约束3: 前端表单布局
```
基本信息面板：
├── 第一行：出货类型 | 出货账户 | 货物类型
├── 第二行：起运港 | 目的港 | 计划入仓日期 | 计划交货日期
├── 第三行：柜型 | 柜量 | 运输方式
└── 第四行：发票号列表

收货方信息面板：
├── 收货人 | 收货人英文 | 收货人地址
└── 通知方（多行文本）

其他信息面板：
├── 装运联系人
├── 实际装箱日期
├── 费用分摊方式
└── 备注
```

## 参考既有功能

### 后端参考

| 参考功能 | 文件路径 | 参考点 |
|---------|---------|--------|
| ShipmentOrder businessMode | [ShipmentOrder.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/logistics/ShipmentOrder.java) | businessMode 字段定义 |
| ShipmentOrder company | [ShipmentOrder.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/logistics/ShipmentOrder.java) | company 字段定义 |
| BusinessMode 枚举 | [BusinessMode.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/core/model/BusinessMode.java) | 出货类型枚举定义 |

### 前端参考

| 参考功能 | 文件路径 | 参考点 |
|---------|---------|--------|
| ShipmentOrderEdit.vue | [ShipmentOrderEdit.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderEdit.vue) | 出货类型、出货账户选择组件、布局优化 |
| ShipmentBookingEdit.vue | [ShipmentBookingEdit.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentBookingEdit.vue) | 现有页面结构 |
| 出货单界面优化方案 | [出货单界面优化方案.md](file:///Users/wangzc/codes_motives/motives-erp/.trae/documents/出货单界面优化方案.md) | UI 设计思路 |
