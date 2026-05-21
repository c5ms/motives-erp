# ProductionScheduleMgr 平铺模式重构 Spec

## Why
ProductionScheduleMgr 当前使用 rich-cell 模式，单元格内嵌套多层信息，导致代码复杂度高、可读性差。参考 MaterialRequestMgr 的平铺模式，将嵌套信息拆分成独立列，提升代码可维护性。

## What Changes
- 将"状态"列拆分为：合同列、单价列、总价列、排产状态列
- 将"生产情况"列拆分为：进度列、手册列、交期列、排产数量列
- 将"走货情况"列拆分为：走货进度列、出运状态列、核料状态列
- 移除 `rich-cell-box` 样式类
- 简化单元格渲染逻辑

## Impact
- Affected code: `motives-erp-ui/src/application/view/manager/ProductionScheduleMgr.vue`
- Affected components: 可能需要新增或调整部分 cell 组件

## ADDED Requirements

### Requirement: 平铺列结构
ProductionScheduleMgr 表格 SHALL 采用平铺模式，每列显示单一信息项。

#### Scenario: 状态信息拆分
- **WHEN** 用户查看生产管理列表
- **THEN** 合同、单价、总价、排产状态分别显示在独立列中

#### Scenario: 生产情况拆分
- **WHEN** 用户查看生产管理列表
- **THEN** 生产进度、手册号、交期、排产数量分别显示在独立列中

#### Scenario: 走货情况拆分
- **WHEN** 用户查看生产管理列表
- **THEN** 走货进度、出运状态、核料状态分别显示在独立列中

## MODIFIED Requirements

### Requirement: 列定义重构
原有嵌套列定义 SHALL 改为独立列定义，移除 `rich-cell-box` 样式。

## REMOVED Requirements

### Requirement: rich-cell 模式
**Reason**: 嵌套结构增加代码复杂度，不符合平铺模式规范
**Migration**: 将嵌套内容拆分到独立列