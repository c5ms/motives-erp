# Material Test Settlement

物料测试申请结算功能规格说明。

## ADDED Requirements

### Requirement: 提供独立的结算操作入口

系统 SHALL 在物料测试申请处于 COMPLETED（已完成）且未结算状态时提供结算操作入口。

#### Scenario: COMPLETED 未结算状态显示结算按钮
- **WHEN** 物料测试申请状态为 COMPLETED 且 isSettled 为 false
- **THEN** 列表页和详情页的操作栏显示"结算"按钮

#### Scenario: 已结算状态不显示结算按钮
- **WHEN** 物料测试申请已结算 (isSettled 为 true)
- **THEN** 列表页和详情页的操作栏不显示"结算"按钮

#### Scenario: 非 COMPLETED 状态不显示结算按钮
- **WHEN** 物料测试申请状态不是 COMPLETED
- **THEN** 列表页和详情页的操作栏不显示"结算"按钮

#### Scenario: 点击结算按钮弹出结算对话框
- **WHEN** 用户点击"结算"按钮
- **THEN** 弹出结算对话框，显示报告号、报告日期（只读）和结算金额输入字段

### Requirement: 结算时录入结算金额

用户 SHALL 在结算物料测试申请时录入结算金额。

#### Scenario: 成功结算测试申请
- **WHEN** 用户在结算对话框中填写结算金额并确认
- **THEN** 系统保存结算金额，设置 isSettled 为 true

#### Scenario: 结算金额为必填
- **WHEN** 用户在结算对话框中未填写结算金额
- **THEN** 系统提示"结算金额不能为空"，不允许提交

#### Scenario: 结算金额必须大于零
- **WHEN** 用户在结算对话框中填写小于等于零的结算金额
- **THEN** 系统提示"结算金额必须大于零"，不允许提交

#### Scenario: 结算前二次确认
- **WHEN** 用户点击结算对话框的确认按钮
- **THEN** 弹出二次确认对话框，显示报告号、报告日期和结算金额等信息

### Requirement: 保持状态流转逻辑

结算操作 SHALL 遵循现有状态流转规则，仅在 COMPLETED 状态下执行。

#### Scenario: 非 COMPLETED 状态结算失败
- **WHEN** 用户尝试对非 COMPLETED 状态的申请执行结算操作
- **THEN** 后端返回错误"只有已完成状态可结算"

#### Scenario: 重复结算失败
- **WHEN** 用户尝试对已结算的申请执行结算操作
- **THEN** 后端返回错误"已结算，不可重复结算"

#### Scenario: 结算后状态保持 COMPLETED
- **WHEN** 用户成功结算物料测试申请
- **THEN** 申请状态保持 COMPLETED，isSettled 设置为 true

### Requirement: 列表中展示结算状态

系统 SHALL 在物料测试申请列表中清晰展示结算状态。

#### Scenario: 已结算申请显示结算金额
- **WHEN** 物料测试申请已结算
- **THEN** 列表的"结算金额"列显示具体金额

#### Scenario: 未结算申请显示占位符
- **WHEN** 物料测试申请未结算
- **THEN** 列表的"结算金额"列显示 "-" 或空白

#### Scenario: 结算金额格式化显示
- **WHEN** 物料测试申请已结算
- **THEN** 结算金额按货币格式显示（保留两位小数）
