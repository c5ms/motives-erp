# 合并 CustomsRequest 到 DeliveryRequest Spec

## Why

当前系统中存在两个相似的实体：`DeliveryRequest`（出运委托）和 `CustomsRequest`（关务申请），它们都用于处理物流和报关流程，导致代码重复、维护成本高。合并后，`DeliveryRequest` 将统一表达物流申请和报关申请，可被 `DeliveryBooking`（订舱单）和 `CustomsDeclaration`（报关受理）处理。

## What Changes

- **BREAKING** 将 `CustomsRequest` 的所有属性和职责合并到 `DeliveryRequest`
- **BREAKING** 删除 `CustomsRequest` 实体及其相关文件
- **BREAKING** 删除 `BulkShipment` 和 `MaterialShipment` 中的 `customsRequestId` 字段
- 合并 `CustomsRequestService` 的方法到 `DeliveryRequestService`
- 合并 `CustomsRequestController` 的端点到 `DeliveryRequestController`
- 合并 `CustomsRequestDto` 的属性到 `DeliveryRequestDto`
- 合并 `CustomsRequestQuery` 的查询条件到 `DeliveryRequestQuery`
- 删除前端 `customsRequest` 相关页面和 API

## Impact

- Affected specs: 出运委托模块、报关受理模块、订舱模块
- Affected code:
  - 后端：`DeliveryRequest.java`, `DeliveryRequestService.java`, `DeliveryRequestController.java`, `DeliveryRequestDto.java`, `DeliveryRequestQuery.java`, `BulkShipment.java`, `MaterialShipment.java`
  - 后端删除：`CustomsRequest.java`, `CustomsRequestStatus.java`, `CustomsRequestRepository.java`, `CustomsRequestService.java`, `CustomsRequestController.java`, `CustomsRequestConverter.java`, `CustomsRequestDto.java`, `CustomsRequestVo.java`, `CustomsRequestQuery.java`
  - 前端删除：`customsRequestApi.ts`, `CustomsRequestDto.ts`, `CustomsRequestQuery.ts`, `CustomsRequestService.ts`, `CustomsRequestMgr.vue`, `CustomsRequestEdit.vue`, `CustomsRequestBulks.vue`, `CustomsRequestMaterials.vue`

## ADDED Requirements

### Requirement: DeliveryRequest 合并 CustomsRequest 属性

系统 SHALL 在 `DeliveryRequest` 实体中添加以下属性：

| 属性 | 类型 | 说明 |
|------|------|------|
| `buyer` | `Company` | 买方 |
| `seller` | `Company` | 卖方 |
| `businessMode` | `BusinessMode` | 业务模式 |
| `customMaster` | `String` | 申报地海关（4位海关代码） |
| `ieCustom` | `String` | 进出境海关（4位海关代码） |
| `tradeCountry` | `String` | 启运国/运抵国（6位国家代码） |
| `distinatePort` | `String` | 经停港/指运港（12位港口代码） |
| `entyPortCode` | `String` | 入境/出境口岸（16位口岸代码） |

#### Scenario: 合并属性后的 DeliveryRequest

- **WHEN** 系统启动
- **THEN** `DeliveryRequest` 实体包含所有原 `CustomsRequest` 特有属性

### Requirement: DeliveryRequest 合并 CustomsRequest 方法

系统 SHALL 在 `DeliveryRequest` 实体中添加以下方法：

| 方法 | 说明 |
|------|------|
| `determineBusinessMode()` | 根据卖方、买方、报关类型确定业务模式 |

#### Scenario: 业务模式判定

- **WHEN** 保存 DeliveryRequest
- **THEN** 系统自动判定并设置 businessMode

### Requirement: BulkShipment 和 MaterialShipment 移除 customsRequestId

系统 SHALL 删除 `BulkShipment` 和 `MaterialShipment` 实体中的 `customsRequestId` 字段。

#### Scenario: 使用 deliveryRequestId 替代

- **WHEN** 查询关联的出运委托
- **THEN** 使用 `deliveryRequestId` 字段

### Requirement: DeliveryRequestService 合并 CustomsRequestService 方法

系统 SHALL 在 `DeliveryRequestService` 中添加以下方法：

| 方法 | 说明 |
|------|------|
| `determineBusinessMode()` | 判定业务模式 |
| `validateSellerConsistencyBeforeSubmit()` | 提交前校验卖方一致性 |
| `calculateBulkShipmentTax()` | 计算大货出运税金 |
| `calculateMaterialShipmentTax()` | 计算物料出运税金 |
| `recalculateTaxRates()` | 重新计算税率 |

#### Scenario: 税金计算

- **WHEN** 添加走货计划到出运委托
- **THEN** 系统自动计算税金

### Requirement: DeliveryRequestDto 合并 CustomsRequestDto 属性

系统 SHALL 在 `DeliveryRequestDto` 中添加以下属性：

| 属性 | 类型 | 说明 |
|------|------|------|
| `buyerId` | `Long` | 买方ID |
| `buyer` | `CompanyVo` | 买方 |
| `sellerId` | `Long` | 卖方ID |
| `seller` | `CompanyVo` | 卖方 |
| `businessMode` | `BusinessMode` | 业务模式 |
| `customMaster` | `String` | 申报地海关 |
| `ieCustom` | `String` | 进出境海关 |
| `tradeCountry` | `String` | 启运国/运抵国 |
| `distinatePort` | `String` | 经停港/指运港 |
| `entyPortCode` | `String` | 入境/出境口岸 |

### Requirement: DeliveryRequestQuery 合并 CustomsRequestQuery 条件

系统 SHALL 在 `DeliveryRequestQuery` 中添加以下查询条件：

| 条件 | 类型 | 说明 |
|------|------|------|
| `customsProgress` | `CustomsProgress` | 报关进度 |

## MODIFIED Requirements

### Requirement: DeliveryRequestRepository 查询方法

`DeliveryRequestRepository` 的 `findAvailableRequestsForCustomsDeclaration` 方法已存在，无需修改。

### Requirement: 前端路由调整

系统 SHALL 删除 `customsRequest` 相关路由，统一使用 `deliveryRequest` 路由。

## REMOVED Requirements

### Requirement: CustomsRequest 实体

**Reason**: 已合并到 `DeliveryRequest`
**Migration**: 数据库数据需迁移，将 `customs_request` 表数据合并到 `delivery_request` 表

### Requirement: CustomsRequestStatus 枚举

**Reason**: 与 `DeliveryRequestStatus` 完全相同
**Migration**: 无需迁移

### Requirement: CustomsRequestRepository

**Reason**: 已合并到 `DeliveryRequestRepository`
**Migration**: 删除相关查询方法

### Requirement: CustomsRequestService

**Reason**: 已合并到 `DeliveryRequestService`
**Migration**: 方法已迁移

### Requirement: CustomsRequestController

**Reason**: 已合并到 `DeliveryRequestController`
**Migration**: 端点已迁移

### Requirement: 前端 customsRequest 相关页面

**Reason**: 功能已合并到 deliveryRequest 页面
**Migration**: 删除相关 Vue 组件和 API
