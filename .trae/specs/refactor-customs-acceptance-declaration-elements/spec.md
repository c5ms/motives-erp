# 报关受理申报要素补充功能重构 Spec

## Why

当前报关受理的申报要素补充功能将大货和物料混在一起处理，逻辑耦合度高。需要拆分为两套独立的逻辑，提高代码可维护性和业务清晰度。同时，物料出运的申报信息应从物料主数据获取，避免数据冗余。

## What Changes

- 后台新增独立的物料申报要素查询/更新接口
- 后台新增独立的成衣申报要素查询/更新接口
- 前端拆分为物料申报要素面板和成衣申报要素面板
- MaterialShipment 的报关相关属性标记为过时，改为从 Material 主数据获取
- 成衣的显示和处理待定

## Impact

- Affected specs: 报关受理模块、物料出运模块
- Affected code:
  - `CustomsAcceptanceController.java` - 新增物料/成衣独立接口
  - `CustomsAcceptanceService.java` - 新增物料/成衣独立方法
  - `MaterialShipment.java` - 报关属性标记过时
  - `MaterialShipmentDto.java` - 报关属性标记过时
  - `MaterialShipmentConverter.java` - 从 Material 获取报关信息
  - `CustomsAcceptanceElements.vue` - 拆分为物料/成衣独立组件
  - `customsAcceptanceApi.ts` - 新增物料/成衣独立 API

## ADDED Requirements

### Requirement: 物料申报要素查询接口

系统 SHALL 提供独立的物料申报要素查询接口。

#### Scenario: 查询报关受理下的所有物料
- **WHEN** 用户调用 `customsAcceptance.getMaterialDeclarationElements(acceptanceId)`
- **THEN** 系统返回该报关受理关联的所有物料的申报要素信息

#### Scenario: 返回数据结构
- **WHEN** 查询成功
- **THEN** 返回物料ID、物料编号、物料名称、HS编码、申报要素、报关单位、境内货源地

### Requirement: 物料申报要素更新接口

系统 SHALL 提供独立的物料申报要素更新接口。

#### Scenario: 批量更新物料申报要素
- **WHEN** 用户调用 `customsAcceptance.updateMaterialDeclarationElements(acceptanceId, commands)`
- **THEN** 系统将申报要素更新到 Material 主数据

#### Scenario: 更新后数据同步
- **WHEN** 物料申报要素更新成功
- **THEN** 后续报关自动使用最新的物料主数据申报信息

### Requirement: 成衣申报要素查询接口

系统 SHALL 提供独立的成衣申报要素查询接口。

#### Scenario: 查询报关受理下的所有款式
- **WHEN** 用户调用 `customsAcceptance.getStyleDeclarationElements(acceptanceId)`
- **THEN** 系统返回该报关受理关联的所有款式的申报要素信息

#### Scenario: 返回数据结构
- **WHEN** 查询成功
- **THEN** 返回款式ID、款式编号、款式名称、HS编码、申报要素、报关单位、境内货源地

### Requirement: 成衣申报要素更新接口

系统 SHALL 提供独立的成衣申报要素更新接口。

#### Scenario: 批量更新款式申报要素
- **WHEN** 用户调用 `customsAcceptance.updateStyleDeclarationElements(acceptanceId, commands)`
- **THEN** 系统将申报要素更新到 Style 主数据

### Requirement: 物料出运申报信息显示

系统 SHALL 从物料主数据获取申报信息用于显示。

#### Scenario: 物料出运列表显示申报信息
- **WHEN** 用户查看物料出运明细
- **THEN** 系统从关联的 Material 主数据获取 HS编码、申报要素、报关单位、境内货源地

#### Scenario: MaterialShipment 报关属性标记过时
- **WHEN** 开发者使用 MaterialShipment 的 hsCode、brand、inlandOrigin 属性
- **THEN** 系统提示这些属性已过时，应从 Material 主数据获取

### Requirement: 前端物料申报要素面板

系统 SHALL 提供独立的物料申报要素编辑面板。

#### Scenario: 面板显示
- **WHEN** 用户打开报关受理详情页且货物类型为物料
- **THEN** 显示物料申报要素面板

#### Scenario: 编辑保存
- **WHEN** 用户编辑并保存物料申报要素
- **THEN** 调用 `updateMaterialDeclarationElements` 接口更新物料主数据

### Requirement: 前端成衣申报要素面板

系统 SHALL 提供独立的成衣申报要素编辑面板。

#### Scenario: 面板显示
- **WHEN** 用户打开报关受理详情页且货物类型为成衣
- **THEN** 显示成衣申报要素面板

#### Scenario: 编辑保存
- **WHEN** 用户编辑并保存成衣申报要素
- **THEN** 调用 `updateStyleDeclarationElements` 接口更新款式主数据

## MODIFIED Requirements

### Requirement: 报关受理详情页布局

系统 SHALL 根据货物类型显示对应的申报要素面板。

#### Scenario: 物料类型显示物料面板
- **WHEN** 报关受理货物类型为 MATERIAL
- **THEN** 显示物料申报要素面板，不显示成衣面板

#### Scenario: 成衣类型显示成衣面板
- **WHEN** 报关受理货物类型为 BULK
- **THEN** 显示成衣申报要素面板，不显示物料面板

## REMOVED Requirements

### Requirement: 统一的申报要素查询接口

**Reason**: 拆分为物料和成衣独立接口，逻辑更清晰
**Migration**: 使用 `getMaterialDeclarationElements` 或 `getStyleDeclarationElements` 替代

### Requirement: 统一的申报要素更新接口

**Reason**: 拆分为物料和成衣独立接口，逻辑更清晰
**Migration**: 使用 `updateMaterialDeclarationElements` 或 `updateStyleDeclarationElements` 替代
