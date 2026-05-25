# ProductionSchedule.isShipped 属性添加 Spec

## Why
需要在生产排产中标记"走货是否完成"状态，便于前端直观展示和快速筛选。

## What Changes
- 在 `ProductionSchedule` 实体添加 `isShipped` 属性（Boolean 类型）
- 在 `ProductionScheduleDto` 添加 `isShipped` 属性
- 在前端 `ProductionScheduleDto.ts` 添加 `isShipped` 属性
- 在前端列表页面展示"走货"状态列
- 创建数据库迁移脚本添加 `is_shipped` 列

## Impact
- Affected code:
  - 后端: `ProductionSchedule.java`, `ProductionScheduleDto.java`, `ProductionScheduleConverter.java`
  - 前端: `ProductionScheduleDto.ts`, `ProductionScheduleMgr.vue`
- 数据库: `production_schedule` 表添加 `is_shipped` 列

## ADDED Requirements

### Requirement: 走货完成标记
系统应在 ProductionSchedule 实体提供 `isShipped` 属性，表示该排产是否已完成走货。

#### Scenario: 添加属性
- **WHEN** 开发添加 isShipped 属性
- **THEN** 实体、DTO、前端类型定义均包含该属性

#### Scenario: 前端展示
- **WHEN** 用户查看排产列表
- **THEN** 可看到"走货"列，显示"已完成"或"未完成"