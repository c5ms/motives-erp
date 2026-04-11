## Why

当前物料测试申请时就需要录入测试结果信息，但结果信息应在测试完成后才能确定。这导致申请时录入的结果数据缺乏依据，且流程不符合业务逻辑。

## What Changes

- 新增独立的测试完成功能，支持在完成时录入结果信息
- 申请时移除结果信息字段的录入
- 完成时可录入测试结果、结论等相关信息
- 支持完成状态的流转和记录

## Capabilities

### New Capabilities

- `material-test-completion`: 物料测试完成功能，包括结果录入、状态流转

### Modified Capabilities

（无现有相关规格需要修改）

## Impact

- **后端**：
  - MaterialTestController: 新增完成接口
  - MaterialTestService: 新增完成业务逻辑
  - MaterialTest: 可能需要调整字段定义

- **前端**：
  - 物料测试申请表单：移除结果信息字段
  - 新增/修改测试完成表单：支持结果录入

- **数据库**：检查是否需要新增字段存储结果信息