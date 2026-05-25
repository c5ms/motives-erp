# 删除调厂功能 Spec

## Why
调厂功能与"一个订单一个排产"的核心需求存在冲突：调厂时会创建新的排产记录，导致一个订单对应多个排产。为简化系统架构，需要彻底删除调厂功能。

## What Changes
- **删除调厂模块**：删除 `ProductionTransfer` 相关的所有后端代码（实体、Service、Controller、Converter、DTO、Query、枚举）
- **删除排产状态 `TRANSFERRED`**：从 `ProductionScheduleStatus` 枚举中移除
- **删除调厂相关业务逻辑**：删除 `ProductionManager` 中的 `transferSchedule` 和 `revokeScheduleTransfer` 方法
- **删除前端调厂页面**：删除调厂管理页面、编辑页面、API、服务、DTO、枚举
- **删除路由和字典配置**：从前端路由和字典中移除调厂相关配置
- **删除数据库表**：删除 `production_transfer` 表

## Impact
- 受影响的模块：生产排产模块
- 受影响的文件：
  - 后端：9 个文件删除，7 个文件修改
  - 前端：8 个文件删除，4 个文件修改
  - 数据库：1 个表删除

## REMOVED Requirements

### Requirement: 调厂申请功能
**Reason**: 与"一个订单一个排产"需求冲突，调厂会创建新排产记录

**Migration**: 
- 排产未生效（DRAFT）状态：用户可直接编辑排产修改工厂
- 排产已生效（EFFECTIVE）状态：用户可取消排产后重新编辑工厂

### Requirement: 排产状态 TRANSFERRED
**Reason**: 该状态仅用于调厂功能，删除调厂后不再需要

**Migration**: 现有 `TRANSFERRED` 状态的排产需要手动处理（如有数据）

## MODIFIED Requirements

### Requirement: 排产状态枚举
`ProductionScheduleStatus` 枚举仅保留以下状态：
- `DRAFT`：草稿状态，可编辑、可删除
- `EFFECTIVE`：生效状态，可签合同
- `CONTRACTED`：已签合同状态

### Requirement: 排产权限检查
`ProductionScheduleActionChecker` 中删除调厂相关权限检查，修改拆分提示文案。

### Requirement: 排产状态流转
状态流转规则简化为：
- `DRAFT → EFFECTIVE`：用户提交排产
- `EFFECTIVE → CONTRACTED`：合同生效后自动变更
- `CONTRACTED → EFFECTIVE`：合同撤销后自动回退
