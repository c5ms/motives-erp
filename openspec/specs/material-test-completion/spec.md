# Material Test Completion

物料测试完成功能规格说明。

### Requirement: 申请表单移除结果信息字段

物料测试申请表单 SHALL NOT 包含结果信息相关字段（报告号、报告日期、结算金额）。

#### Scenario: 新建申请时不显示结果信息字段
- **WHEN** 用户新建物料测试申请
- **THEN** 表单中不显示"结果信息"分隔符及其下的字段（报告号、报告日期、结算金额）

#### Scenario: 编辑草稿申请时不显示结果信息字段
- **WHEN** 用户编辑处于 DRAFT 状态的物料测试申请
- **THEN** 表单中不显示"结果信息"分隔符及其下的字段

#### Scenario: 查看已完成申请时可查看结果信息
- **WHEN** 用户查看处于 COMPLETED 状态的物料测试申请
- **THEN** 详情页面显示报告号和报告日期信息

### Requirement: 提供独立的完成操作入口

系统 SHALL 在物料测试申请处于 ONGOING（执行中）状态时提供完成操作入口。

#### Scenario: ONGOING 状态显示完成按钮
- **WHEN** 物料测试申请状态为 ONGOING
- **THEN** 列表页和详情页的操作栏显示"完成"按钮

#### Scenario: 非 ONGOING 状态不显示完成按钮
- **WHEN** 物料测试申请状态不是 ONGOING
- **THEN** 列表页和详情页的操作栏不显示"完成"按钮

#### Scenario: 点击完成按钮弹出完成对话框
- **WHEN** 用户点击"完成"按钮
- **THEN** 弹出完成对话框，包含报告号和报告日期输入字段

### Requirement: 完成时录入结果信息

用户 SHALL 在完成物料测试申请时录入报告号和报告日期。

#### Scenario: 成功完成测试
- **WHEN** 用户在完成对话框中填写报告号和报告日期并确认
- **THEN** 系统保存结果信息，状态流转为 COMPLETED

#### Scenario: 报告号为必填
- **WHEN** 用户在完成对话框中未填写报告号
- **THEN** 系统提示"报告号不能为空"，不允许提交

#### Scenario: 报告日期为必填
- **WHEN** 用户在完成对话框中未填写报告日期
- **THEN** 系统提示"报告日期不能为空"，不允许提交

#### Scenario: 完成前二次确认
- **WHEN** 用户点击完成对话框的确认按钮
- **THEN** 弹出二次确认对话框，显示测试项等信息

### Requirement: 保持状态流转逻辑

完成操作 SHALL 遵循现有状态流转规则，仅在 ONGOING 状态下执行。

#### Scenario: 非 ONGOING 状态完成失败
- **WHEN** 用户尝试对非 ONGOING 状态的申请执行完成操作
- **THEN** 后端返回错误"只有执行中状态可完成"

#### Scenario: 完成后状态变为 COMPLETED
- **WHEN** 用户成功完成物料测试申请
- **THEN** 申请状态变为 COMPLETED，可进行后续结算操作