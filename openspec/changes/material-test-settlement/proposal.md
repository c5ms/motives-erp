## Why

物料测试申请在完成后需要进行费用结算。当前系统后端已实现结算逻辑，但前端缺少结算操作入口，导致用户无法在界面上完成结算流程。需要补充前端结算功能，实现完整的测试申请闭环管理。

## What Changes

- 新增物料测试申请的结算操作入口（按钮）
- 新增结算对话框，支持录入结算金额
- 在列表和详情页显示结算状态标识
- 完善结算相关字段的显示逻辑

## Capabilities

### New Capabilities

- `material-test-settlement`: 物料测试申请结算功能，包括结算操作入口、结算对话框、结算状态展示

### Modified Capabilities

- `material-test-completion`: 扩展完成后的状态流转说明，补充结算环节

## Impact

**前端影响**:
- `MaterialTestRequestMgr.vue`: 新增结算按钮和结算对话框
- `MaterialTestRequestDto.ts`: 已包含结算字段，无需修改
- `materialTestRequestApi.ts`: 已包含结算API，无需修改

**后端影响**:
- 无需修改，结算逻辑已实现

**数据影响**:
- 无数据库结构变更
- 结算操作将更新 `settlementAmount` 和 `isSettled` 字段
