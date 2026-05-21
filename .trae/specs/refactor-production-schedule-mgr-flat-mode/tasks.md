# Tasks

- [x] Task 1: 分析当前列结构，确定拆分方案
  - [x] SubTask 1.1: 分析"状态"列内容，确定拆分为合同、单价、总价、排产状态四列
  - [x] SubTask 1.2: 分析"生产情况"列内容，确定拆分为进度、手册、交期、排产数量四列
  - [x] SubTask 1.3: 分析"走货情况"列内容，确定拆分为走货进度、出运状态、核料状态三列

- [x] Task 2: 重构表格列定义
  - [x] SubTask 2.1: 将"状态"列拆分为独立列
  - [x] SubTask 2.2: 将"生产情况"列拆分为独立列
  - [x] SubTask 2.3: 将"走货情况"列拆分为独立列
  - [x] SubTask 2.4: 移除 rich-cell-box 样式类

- [x] Task 3: 调整列宽和布局
  - [x] SubTask 3.1: 设置合理的列宽，确保信息完整显示
  - [x] SubTask 3.2: 调整列顺序，保持逻辑分组

- [x] Task 4: 验证功能完整性
  - [x] SubTask 4.1: 运行 npm run typecheck 确保类型正确
  - [x] SubTask 4.2: 手动验证页面显示正常

# Task Dependencies
- Task 2 depends on Task 1
- Task 3 depends on Task 2
- Task 4 depends on Task 3