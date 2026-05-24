# 删除 ExportOrder.exportProgress 字段 Spec

## Why

出口单必须报关，exportProgress（报关状态）字段与 ExportOrderStatus 状态重复，增加了不必要的复杂性。简化为单一状态流：草稿 → 已提交 → 已完成。

## What Changes

- **BREAKING** 删除 ExportOrder.exportProgress 字段
- **BREAKING** 修改 ExportOrderStatus 枚举：DRAFT → SUBMITTED → COMPLETED
- 删除 ExportProgress 枚举
- 修改相关查询、服务、前端页面

## Impact

- Affected specs: 出口单管理、物料批次报关
- Affected code:
  - `ExportOrder.java` - 删除 exportProgress 字段及相关方法
  - `ExportOrderStatus.java` - 增加 SUBMITTED、COMPLETED 状态
  - `ExportProgress.java` - 删除枚举
  - `ExportOrderService.java` - 修改状态流转逻辑
  - `ExportOrderQuery.java` - 删除 exportProgress 查询条件
  - `ExportOrderRepository.java` - 删除 exportProgress 查询
  - `ExportOrderDto.java` - 删除 exportProgress 字段
  - `ExportOrderMgr.vue` - 删除报关状态列
  - `ExportOrderEdit.vue` - 删除报关状态显示，修改按钮逻辑
  - `MaterialBatch.java` - 检查是否依赖 exportProgress

## ADDED Requirements

### Requirement: ExportOrderStatus 状态流转

出口单状态 SHALL 采用三阶段流转：

| 状态 | 中文名 | 说明 |
|------|--------|------|
| DRAFT | 草稿 | 业务人员创建、编辑 |
| SUBMITTED | 已提交 | 业务人员提交，关务人员处理 |
| COMPLETED | 已完成 | 关务人员完成报关 |

#### Scenario: 业务人员提交出口单
- **GIVEN** 出口单处于 DRAFT 状态
- **WHEN** 业务人员点击"提交"
- **THEN** 状态变更为 SUBMITTED
- **AND** 关务人员可看到待处理出口单

#### Scenario: 关务人员完成报关
- **GIVEN** 出口单处于 SUBMITTED 状态
- **WHEN** 关务人员点击"完成报关"
- **THEN** 状态变更为 COMPLETED

#### Scenario: 撤销已提交出口单
- **GIVEN** 出口单处于 SUBMITTED 状态
- **WHEN** 业务人员点击"撤销"
- **THEN** 状态变更为 DRAFT

### Requirement: 按钮权限控制

系统 SHALL 根据状态控制按钮权限：

| 状态 | 可操作 |
|------|--------|
| DRAFT | 编辑、删除、提交 |
| SUBMITTED | 撤销、完成报关（关务人员） |
| COMPLETED | 无 |

## MODIFIED Requirements

### Requirement: ExportOrder 实体方法

删除以下方法：
- `allocateCustoms()` - 分配报关
- `completeCustoms()` - 完成报关
- `reopenCustoms()` - 重新开放报关

新增方法：
- `submit()` - 提交出口单（DRAFT → SUBMITTED）
- `revoke()` - 撤销出口单（SUBMITTED → DRAFT）
- `complete()` - 完成出口单（SUBMITTED → COMPLETED）

## REMOVED Requirements

### Requirement: ExportProgress 枚举

**Reason**: 出口单必须报关，报关状态与主状态重复
**Migration**: 
- NA/NONE/PENDING → DRAFT
- ONGOING → SUBMITTED
- COMPLETED → COMPLETED

### Requirement: exportProgress 字段

**Reason**: 与 ExportOrderStatus 功能重复
**Migration**: 数据库迁移脚本删除字段
