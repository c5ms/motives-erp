# 物料计划完整 CRUD 功能 Spec

## Why
MaterialRequestSchedules.vue 页面目前只能查看已做计划列表，缺少新增、编辑、删除功能，用户无法在此页面完成采购计划和调拨计划的完整管理，需要跳转到其他页面操作，效率低下。

## What Changes
- 在 MaterialRequestSchedules.vue 页面添加完整的增删改查功能
- 添加"采购"和"调拨"按钮用于新增计划
- 添加表格行点击事件用于编辑计划
- 添加操作列用于删除计划
- Dialog 表单和保存逻辑参考 MaterialScheduler.vue 的实现

## Impact
- Affected specs: MaterialRequestSchedules.vue 页面功能
- Affected code: MaterialRequestSchedules.vue（添加按钮、Dialog、操作列）

## ADDED Requirements

### Requirement: 新增采购计划功能
系统 SHALL 在 MaterialRequestSchedules.vue 页面提供"采购"按钮，点击后弹出采购计划 Dialog 进行新增。

#### Scenario: 点击采购按钮弹出新增 Dialog
- **WHEN** 用户点击"采购"按钮
- **THEN** 弹出采购计划 Dialog，标题为"新增采购计划"，表单数据初始化为空

#### Scenario: 采购 Dialog 表单内容
- **WHEN** 采购 Dialog 打开
- **THEN** 显示以下表单项：
  - 采购物料选择（MaterialSelectV2），默认选中当前物料
  - 采购数量输入（带自动调整按钮），默认填充待规划数量
  - 备注输入

#### Scenario: 保存新增采购计划
- **WHEN** 用户填写表单并点击保存
- **THEN** 调用 purchaseScheduleApi.saveSchedule 保存数据，刷新列表，关闭 Dialog，触发 changed 事件

### Requirement: 新增调拨计划功能
系统 SHALL 在 MaterialRequestSchedules.vue 页面提供"调拨"按钮，点击后弹出调拨计划 Dialog 进行新增。

#### Scenario: 点击调拨按钮弹出新增 Dialog
- **WHEN** 用户点击"调拨"按钮
- **THEN** 弹出调拨计划 Dialog，标题为"新增调拨计划"，表单数据初始化为空

#### Scenario: 调拨 Dialog 表单内容
- **WHEN** 调拨 Dialog 打开
- **THEN** 显示以下表单项：
  - 库存物料选择（StockSelectV2）
  - 调拨数量输入
  - 收料工厂选择（下拉列表）
  - 备注输入

#### Scenario: 保存新增调拨计划
- **WHEN** 用户填写表单并点击保存
- **THEN** 调用 materialTransferScheduleApi.saveSchedule 保存数据，刷新列表，关闭 Dialog，触发 changed 事件

### Requirement: 编辑采购计划功能
系统 SHALL 允许用户点击采购计划表格行进入编辑模式。

#### Scenario: 点击采购计划行进入编辑
- **WHEN** 用户点击采购计划表格行
- **THEN** 弹出采购计划 Dialog，标题为"编辑采购计划 #ID"，表单填充该计划数据

#### Scenario: 保存编辑采购计划
- **WHEN** 用户修改表单并点击保存
- **THEN** 调用 purchaseScheduleApi.saveSchedule 更新数据，刷新列表，关闭 Dialog，触发 changed 事件

#### Scenario: 已生效合同的采购计划不可编辑
- **WHEN** 采购计划已关联生效合同
- **THEN** 表单禁用编辑，保存按钮禁用

### Requirement: 编辑调拨计划功能
系统 SHALL 允许用户点击调拨计划表格行进入编辑模式。

#### Scenario: 点击调拨计划行进入编辑
- **WHEN** 用户点击调拨计划表格行
- **THEN** 弹出调拨计划 Dialog，标题为"编辑调拨计划 #ID"，表单填充该计划数据

#### Scenario: 保存编辑调拨计划
- **WHEN** 用户修改表单并点击保存
- **THEN** 调用 materialTransferScheduleApi.saveSchedule 更新数据，刷新列表，关闭 Dialog，触发 changed 事件

### Requirement: 删除采购计划功能
系统 SHALL 在表格操作列提供删除按钮用于删除采购计划。

#### Scenario: 点击删除采购计划
- **WHEN** 用户点击采购计划行的删除按钮
- **THEN** 弹出确认对话框，确认后调用 purchaseScheduleApi.deleteSchedule 删除，刷新列表，触发 changed 事件

#### Scenario: 已生效合同的采购计划不可删除
- **WHEN** 采购计划已关联生效合同
- **THEN** 删除按钮禁用或隐藏

### Requirement: 删除调拨计划功能
系统 SHALL 在表格操作列提供删除按钮用于删除调拨计划。

#### Scenario: 点击删除调拨计划
- **WHEN** 用户点击调拨计划行的删除按钮
- **THEN** 弹出确认对话框，确认后调用 materialTransferScheduleApi.deleteSchedule 删除，刷新列表，触发 changed 事件

### Requirement: 操作列设计
系统 SHALL 在表格右侧添加操作列，包含编辑和删除按钮。

#### Scenario: 操作列按钮显示
- **WHEN** 表格渲染
- **THEN** 每行显示"编辑"和"删除"按钮，根据计划状态控制按钮可用性