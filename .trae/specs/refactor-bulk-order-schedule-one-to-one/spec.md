# 大货订单与排产一对一关系 Spec

## Why
当前一个大货订单可以创建多个排产计划（通过拆分功能），导致业务复杂度增加。为简化系统架构，需要将关系改为一对一：一个大货订单只能有一个排产计划，大货订单直接持有排产引用。

## What Changes
- **删除拆分排产功能**：删除 `createEmptySchedule` 相关的后端和前端代码
- **修改实体关系**：`BulkOrder` 新增 `productionSchedule` 字段，`ProductionSchedule` 将 `@ManyToOne` 改为 `@OneToOne`
- **简化 Repository 方法**：`findByBulkOrderId` 返回类型从 `List` 改为 `Optional`
- **简化业务逻辑**：将所有遍历多个排产的逻辑改为单个排产处理
- **数据库迁移**：新增字段、添加唯一约束、迁移现有数据

## Impact
- 受影响的模块：大货订单模块、生产排产模块、物料需求模块
- 受影响的文件：
  - 后端：约 15 个文件修改
  - 前端：约 4 个文件修改
  - 数据库：1 个迁移脚本

## REMOVED Requirements

### Requirement: 拆分排产功能
**Reason**: 一对一关系后，无法创建多个排产，拆分功能无意义

**Migration**: 
- DRAFT 状态：用户直接编辑排产修改工厂、交期等信息
- 需要多个工厂：业务上不再支持，一个订单只能在一个工厂生产

### Requirement: 排产数量汇总
**Reason**: 一对一关系后，不再需要汇总多个排产的数量

**Migration**: 直接使用单个排产的数量

## MODIFIED Requirements

### Requirement: 大货订单实体
`BulkOrder` 实体新增字段：
- `productionSchedule`：`@OneToOne` 关联，直接持有排产引用

### Requirement: 排产实体
`ProductionSchedule` 实体修改关联：
- `bulkOrder`：从 `@ManyToOne` 改为 `@OneToOne`

### Requirement: 排产查询
`ProductionScheduleRepository.findByBulkOrderId` 返回类型：
- 从 `List<ProductionSchedule>` 改为 `Optional<ProductionSchedule>`

### Requirement: 排产进度同步
`ProductionManager.syncOrderScheduleProgress` 简化：
- 从遍历多个排产改为处理单个排产

### Requirement: 物料需求计算
`MaterialCalculator` 简化：
- 从遍历多个排产改为处理单个排产

### Requirement: 订单排产汇总
`BulkOrderConverter.enrichScheduleSummary` 简化：
- 从汇总多个排产改为直接使用单个排产数据

## ADDED Requirements

### Requirement: 数据库唯一约束
系统 SHALL 确保一个大货订单只能关联一个排产计划：
- `bulk_order.production_schedule_id` 添加唯一约束

#### Scenario: 创建排产时检查唯一性
- **WHEN** 为已生效订单自动创建排产
- **THEN** 检查是否已存在排产，存在则跳过创建

#### Scenario: 数据迁移
- **WHEN** 执行数据库迁移
- **THEN** 将现有 `production_schedule.bulk_order_id` 关系同步到 `bulk_order.production_schedule_id`
