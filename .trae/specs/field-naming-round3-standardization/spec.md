# 第三轮：Order/Plan/Request 字段规范化 Spec

## Why
解决实体字段命名过于通用的问题，提高代码可读性和可维护性。当前 `order`、`plan`、`request` 等字段名不够明确，无法直观表达字段类型，容易造成理解歧义。

## What Changes
- 修改 3 个实体字段名，使其明确表达类型
- **BREAKING**：字段名变更会影响所有使用这些字段的代码

### 字段变更清单

| 实体 | 当前字段 | 目标字段 | 类型 |
|------|---------|---------|------|
| MaterialRegisterOrderItem | `order` | `materialRegisterOrder` | MaterialRegisterOrder |
| MaterialRequestItem | `plan` | `materialRequest` | MaterialRequest |
| ProductionMaterialRequestItem | `request` | `productionMaterialRequest` | ProductionMaterialRequest |

## Impact
- 影响范围：约 30+ 个文件
- 影响模块：物料管理、生产管理
- 影响层次：实体、DTO、Converter、Service、前端组件

## ADDED Requirements

### Requirement: 字段命名明确性
系统应确保所有实体引用字段使用完整类型名（去掉重复前缀），避免使用过于通用的名称。

#### Scenario: MaterialRegisterOrderItem 字段重命名
- **WHEN** 开发者查看 MaterialRegisterOrderItem 实体
- **THEN** 字段名应明确表达其类型为 MaterialRegisterOrder
- **AND** 字段名应为 `materialRegisterOrder` 而非 `order`

#### Scenario: MaterialRequestItem 字段重命名
- **WHEN** 开发者查看 MaterialRequestItem 实体
- **THEN** 字段名应明确表达其类型为 MaterialRequest
- **AND** 字段名应为 `materialRequest` 而非 `plan`

#### Scenario: ProductionMaterialRequestItem 字段重命名
- **WHEN** 开发者查看 ProductionMaterialRequestItem 实体
- **THEN** 字段名应明确表达其类型为 ProductionMaterialRequest
- **AND** 字段名应为 `productionMaterialRequest` 而非 `request`

## MODIFIED Requirements

### Requirement: 实体字段命名规范
所有实体引用字段必须遵循命名规范：使用完整类型名（去掉重复前缀），确保字段名能够明确表达其业务含义和类型。

**修改内容**：
- 新增 3 个字段的命名规范要求
- 明确禁止使用 `order`、`plan`、`request` 等通用名称

## REMOVED Requirements
无移除的需求。
