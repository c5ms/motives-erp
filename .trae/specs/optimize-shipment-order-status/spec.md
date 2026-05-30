# 出口单状态优化 Spec

## Why

现有出口单状态语义不清晰（DRAFT、EFFECTIVE、COMPLETED），无法准确反映业务流程中的"报关"环节，且缺少撤销机制。

## What Changes

- 重新定义出口单状态枚举，优化业务语义
- **BREAKING**：将 EFFECTIVE 改为 PENDING（待报关），COMPLETED 改为 DECLARED（已报关）
- 新增撤销功能，已完成状态可按步骤回退

## Impact

- Affected specs: 出口单生命周期管理
- Affected code: ShipmentOrderStatus、ShipmentOrder、ShipmentOrderService、ShipmentOrderActionChecker

## ADDED Requirements

### Requirement: 新状态定义

系统 SHALL 使用以下状态枚举：

| 状态 | 中文名 | 业务含义 |
|------|--------|----------|
| DRAFT | 草稿 | 业务创建编辑 |
| PENDING | 待报关 | 业务申请报关，等待船务处理 |
| DECLARED | 已报关 | 船务完成报关 |

#### Scenario: 业务申请报关

- **WHEN** 业务人员从出口单详情页面点击"申请报关"
- **THEN** 系统创建出口单，出口单状态变为 PENDING（待报关）

#### Scenario: 船务完成报关

- **WHEN** 船务人员在 PENDING 状态点击"完成报关"
- **THEN** 状态变为 DECLARED（已报关）

### Requirement: 撤销功能

系统 SHALL 支持已完成状态的撤销，按步骤回退：

#### Scenario: 撤销已报关

- **WHEN** 船务人员在 DECLARED 状态点击"撤销"
- **THEN** 状态回退到 PENDING

#### Scenario: 撤销待报关

- **WHEN** 业务人员在 PENDING 状态点击"撤销"
- **THEN** 状态回退到 DRAFT

## MODIFIED Requirements

### Requirement: 状态流转

原有状态流转（DRAFT → EFFECTIVE → COMPLETED）修改为：

DRAFT → PENDING → DECLARED

支持撤销回退：DECLARED → PENDING → DRAFT

## REMOVED Requirements

### Requirement: EFFECTIVE 和 COMPLETED 状态

**Reason**: 状态语义不清晰，无法反映"报关"环节
**Migration**: EFFECTIVE 替换为 PENDING（待报关），COMPLETED 替换为 DECLARED（已报关）