# 订舱单状态优化 Spec

## Why

现有订舱单状态语义不清晰（DRAFT、SUBMITTED、BOOKING、BOOKED），无法准确反映业务流程中的"进仓"环节，且缺少撤销机制。

## What Changes

- 重新定义订舱单状态枚举，优化业务语义
- **BREAKING**：将 BOOKED 改为 COMPLETED，新增 WAREHOUSE_ARRANGING、WAREHOUSED 状态
- 新增撤销功能，已完成状态可按步骤回退
- 新增船务编辑权限，未完成状态可编辑主信息

## Impact

- Affected specs: 订舱单生命周期管理
- Affected code: ShipmentBookingStatus、ShipmentBooking、ShipmentBookingService、ShipmentBookingActionChecker

## ADDED Requirements

### Requirement: 新状态定义

系统 SHALL 使用以下状态枚举：

| 状态 | 中文名 | 业务含义 |
|------|--------|----------|
| DRAFT | 草稿 | 业务创建编辑 |
| PENDING | 待订舱 | 业务申请订舱，等待船务处理 |
| WAREHOUSE_ARRANGING | 带进仓 | 船务已安排进仓，等待物料入库 |
| WAREHOUSED | 已进仓 | 所有物料已确认进仓 |
| COMPLETED | 已完成 | 订舱流程结束 |

#### Scenario: 业务申请订舱

- **WHEN** 业务人员从出货单详情页面点击"申请订舱"
- **THEN** 系统创建订舱单，状态为 PENDING（待订舱）

#### Scenario: 船务安排进仓

- **WHEN** 船务人员在 PENDING 状态点击"安排进仓"，输入进仓号
- **THEN** 状态变为 WAREHOUSE_ARRANGING，系统自动分配物料装箱明细进仓编号

#### Scenario: 船务确认进仓

- **WHEN** 船务人员在 WAREHOUSE_ARRANGING 状态点击"已进仓"
- **THEN** 状态变为 WAREHOUSED

#### Scenario: 船务标记完成

- **WHEN** 船务人员在 WAREHOUSED 状态点击"完成"
- **THEN** 状态变为 COMPLETED

### Requirement: 撤销功能

系统 SHALL 支持已完成状态的撤销，按步骤回退：

#### Scenario: 撤销已完成

- **WHEN** 船务人员在 COMPLETED 状态点击"撤销"
- **THEN** 状态回退到 WAREHOUSED

#### Scenario: 撤销已进仓

- **WHEN** 船务人员在 WAREHOUSED 状态点击"撤销"
- **THEN** 状态回退到 WAREHOUSE_ARRANGING

#### Scenario: 撤销带进仓

- **WHEN** 船务人员在 WAREHOUSE_ARRANGING 状态点击"撤销"
- **THEN** 状态回退到 PENDING

### Requirement: 船务编辑权限

系统 SHALL 允许船务人员在未完成状态下编辑订舱单主信息：

#### Scenario: 船务编辑主信息

- **WHEN** 订舱单状态为 PENDING/WAREHOUSE_ARRANGING/WAREHOUSED
- **THEN** 船务人员可编辑以下字段：港口信息、收货方信息、箱型箱量、进仓信息、备注

## MODIFIED Requirements

### Requirement: 状态流转

原有状态流转（DRAFT → SUBMITTED → BOOKING → BOOKED）修改为：

DRAFT → PENDING → WAREHOUSE_ARRANGING → WAREHOUSED → COMPLETED

支持撤销回退：COMPLETED → WAREHOUSED → WAREHOUSE_ARRANGING → PENDING

## REMOVED Requirements

### Requirement: SUBMITTED 和 BOOKING 状态

**Reason**: 状态语义不清晰，无法反映"进仓"环节
**Migration**: SUBMITTED 替换为 PENDING，BOOKING 合并到 PENDING（船务处理阶段）