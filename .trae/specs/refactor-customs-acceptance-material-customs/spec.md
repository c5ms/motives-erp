# 报关受理物料报关信息补充功能重构 Spec

## Why

之前实现的接口命名和业务概念有误：
1. 接口应该返回物料列表（MaterialDto），而不是 MissingDeclarationElementDto
2. 业务动作是"补充报关信息"，而不是"更新申报要素"
3. 存在无用的代码需要清理

## What Changes

- 重命名接口：`getMaterialDeclarationElements` → `listMaterials`
- 返回类型改为 `MaterialDto`
- 重命名更新接口：`updateMaterialDeclarationElements` → `updateCustomsInfo`
- Command 重命名为 `UpdateMaterialCustomsCommand`
- 清理无用的 DTO、Command、方法
- 前端组件相应调整

## Impact

- Affected specs: 报关受理模块
- Affected code:
  - `CustomsAcceptanceService.java` - 重命名方法
  - `CustomsAcceptanceController.java` - 重命名端点
  - 新增 `UpdateMaterialCustomsCommand.java`
  - 删除 `FillDeclarationElementCommand.java`（如果只用于此场景）
  - `customsAcceptanceApi.ts` - 重命名 API 方法
  - `CustomsAcceptanceMaterialElements.vue` - 调整数据结构

## ADDED Requirements

### Requirement: 物料列表查询接口

系统 SHALL 提供查询报关受理下所有物料的接口。

#### Scenario: 查询物料列表
- **WHEN** 用户调用 `GET customsAcceptance.listMaterials?id={acceptanceId}`
- **THEN** 系统返回该报关受理关联的所有物料（MaterialDto 列表）

#### Scenario: 返回数据
- **WHEN** 查询成功
- **THEN** 返回完整的 MaterialDto，包含报关相关字段（hsCode、gdsModelDesc、customsUnit、domesticSource、customsAt）

### Requirement: 物料报关信息补充接口

系统 SHALL 提供补充物料报关信息的接口。

#### Scenario: 批量补充报关信息
- **WHEN** 用户调用 `POST customsAcceptance.updateMaterialCustomsInfo` 
- **THEN** 系统更新物料的报关信息（hsCode、gdsModelDesc、customsUnit、domesticSource），并记录更新时间

#### Scenario: 更新时间记录
- **WHEN** 报关信息更新成功
- **THEN** 物料的 `customsAt` 字段更新为当前时间

## REMOVED Requirements

### Requirement: getMaterialDeclarationElements 接口

**Reason**: 接口命名错误，应返回物料列表而非申报要素
**Migration**: 使用 `listMaterials` 替代

### Requirement: updateMaterialDeclarationElements 接口

**Reason**: 方法命名错误，业务动作是"补充报关信息"
**Migration**: 使用 `updateMaterialCustomsInfo` 替代

### Requirement: FillDeclarationElementCommand

**Reason**: 命名不符合业务语义
**Migration**: 使用 `UpdateMaterialCustomsCommand` 替代

### Requirement: MissingDeclarationElementDto（此场景）

**Reason**: 应直接使用 MaterialDto
**Migration**: 使用 MaterialDto 替代
