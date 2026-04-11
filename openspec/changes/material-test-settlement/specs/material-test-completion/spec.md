# Material Test Completion (Delta)

物料测试完成功能规格说明（增量）。

## MODIFIED Requirements

### Requirement: 保持状态流转逻辑

完成操作 SHALL 遵循现有状态流转规则，仅在 ONGOING 状态下执行。

#### Scenario: 非 ONGOING 状态完成失败
- **WHEN** 用户尝试对非 ONGOING 状态的申请执行完成操作
- **THEN** 后端返回错误"只有执行中状态可完成"

#### Scenario: 完成后状态变为 COMPLETED
- **WHEN** 用户成功完成物料测试申请
- **THEN** 申请状态变为 COMPLETED，可进行后续结算操作

#### Scenario: 完成后可进行结算
- **WHEN** 物料测试申请完成并处于 COMPLETED 状态
- **THEN** 系统提供结算操作入口，允许用户录入结算金额
