# 委托进度推断与报关方向重构 Spec

## Why
当前委托的 shipmentProgress 和 customsProgress 在创建时默认为 PENDING，语义不准确。委托是否需要出运/报关应由物料属性推断，而非预设。报关方向（CustomsType）应由用户明确声明，删除 NA 值避免歧义。

## What Changes
- **BREAKING** DeliveryRequest 初始值改为 NA，由物料属性推断是否需要出运/报关
- **BREAKING** CustomsType 枚举删除 NA，只保留 EXPORT/IMPORT
- 添加推断方法 inferProgressFromMaterials/inferProgressFromBulks
- 提交时动态校验必填字段（根据 progress 判断）

## Impact
- Affected specs: 出运委托模块、报关受理模块
- Affected code:
  - `DeliveryRequest.java` (初始值、推断方法)
  - `DeliveryRequestService.java` (addMaterials/removeMaterial/addBulks/removeBulk/submit)
  - `CustomsType.java` (删除 NA)
  - 前端 `DeliveryRequestMgr.vue`, `SysDictionary.ts`
  - 数据库迁移脚本

## ADDED Requirements

### Requirement: 委托进度初始值为 NA
系统 SHALL 在 DeliveryRequest 创建时设置：
- `shipmentProgress = ShipmentProgress.NA`
- `customsProgress = CustomsProgress.NA`

#### Scenario: 创建委托时初始值
- **WHEN** 创建新的 DeliveryRequest
- **THEN** shipmentProgress 和 customsProgress 均为 NA

### Requirement: 委托进度由物料属性推断
系统 SHALL 在添加/删除物料时自动推断委托进度：
- 存在物料 progress != NA → 委托 progress = PENDING
- 无物料或所有物料 progress = NA → 委托 progress = NA

#### Scenario: 添加物料时推断
- **WHEN** 添加物料到委托
- **THEN** 系统调用 inferProgressFromMaterials 更新 shipmentProgress 和 customsProgress

#### Scenario: 删除物料时推断
- **WHEN** 从委托删除物料
- **THEN** 系统重新推断 shipmentProgress 和 customsProgress

### Requirement: 大货默认需要出运和报关
系统 SHALL 在添加大货时设置：
- shipmentProgress = PENDING
- customsProgress = PENDING

#### Scenario: 添加大货时推断
- **WHEN** 添加大货到委托
- **THEN** 系统调用 inferProgressFromBulks 设置进度为 PENDING

### Requirement: 提交时动态校验必填字段
系统 SHALL 在提交委托时根据 progress 动态校验：
- shipmentProgress != NA → 出运字段必填（运输方式、船期、起运港、目的港）
- customsProgress != NA → 报关字段必填（报关方向、申报地海关、进出境海关、启运国/运抵国）

#### Scenario: 需要出运时校验
- **WHEN** 提交委托且 shipmentProgress != NA
- **THEN** 校验运输方式、船期、起运港、目的港必填

#### Scenario: 需要报关时校验
- **WHEN** 提交委托且 customsProgress != NA
- **THEN** 校验报关方向、申报地海关、进出境海关、启运国/运抵国必填

### Requirement: CustomsType 删除 NA
系统 SHALL 删除 CustomsType.NA 枚举值，只保留：
- EXPORT（出口报关）
- IMPORT（进口报关）

#### Scenario: 报关方向无 NA 选项
- **WHEN** 用户选择报关方向
- **THEN** 只能选择 EXPORT 或 IMPORT

## MODIFIED Requirements

### Requirement: DeliveryRequest 推断方法
系统 SHALL 在 DeliveryRequest 实体中添加以下方法：

| 方法 | 说明 |
|------|------|
| `inferProgressFromMaterials(Collection<MaterialShipment>)` | 根据物料批次推断进度 |
| `inferProgressFromBulks(Collection<BulkShipment>)` | 根据大货推断进度 |

### Requirement: DeliveryRequestService 调用推断
系统 SHALL 在以下方法结尾调用推断方法：

| 方法 | 调用 |
|------|------|
| `addMaterials()` | `request.inferProgressFromMaterials(materialShipments)` |
| `removeMaterial()` | 重新推断 |
| `removeMaterialShipment()` | 重新推断 |
| `addBulks()` | `request.inferProgressFromBulks(added)` |
| `removeBulk()` | 重新推断 |

## REMOVED Requirements

### Requirement: CustomsType.NA 枚举值
**Reason**: 报关方向应由用户明确声明，NA 值导致歧义
**Migration**: 数据库中 customs_type = 'NA' 的记录需清理为 NULL

## 待确认问题

| 问题 | 待确认 |
|------|--------|
| customsType 字段位置 | DeliveryRequest 中的 customsType 字段是否保留？ |
| 大货场景 | 大货是否默认都需要出运+报关？ |
| 前端显示 | customsProgress=NA 时，是否隐藏报关方向选择？ |