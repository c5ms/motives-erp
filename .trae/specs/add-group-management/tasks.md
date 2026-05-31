# Tasks

- [x] Task 1: 创建用户组管理页面 GroupMgr.vue
  - [x] SubTask 1.1: 创建页面基础结构，包含查询表单、列表表格、编辑窗口
  - [x] SubTask 1.2: 实现查询功能（按组名称、是否启用筛选）
  - [x] SubTask 1.3: 实现新建功能（填写组编号、组名称、钉钉部门、组类型、是否启用）
  - [x] SubTask 1.4: 实现编辑功能（点击名称进入编辑，修改信息并保存）
  - [x] SubTask 1.5: 实现删除功能（删除按钮确认后删除）
  - [x] SubTask 1.6: 实现启用/禁用切换（通过active字段控制）

- [x] Task 2: 注册页面到系统
  - [x] SubTask 2.1: 在 SystemPages.ts 中添加 GroupMgr 页面名称常量
  - [x] SubTask 2.2: 在 AppDescriptor.ts 中导入 GroupMgr 组件并添加菜单项
  - [x] SubTask 2.3: 检查并添加权限定义（如 permissions.ts 中缺少 Group 权限）

- [x] Task 3: 验证功能
  - [x] SubTask 3.1: 运行 npm run typecheck 确保类型正确（GroupMgr.vue无类型错误）
  - [ ] SubTask 3.2: 手动测试页面功能（查询、新建、编辑、删除、启用禁用）

# Task Dependencies
- Task 2 依赖 Task 1 完成
- Task 3 依赖 Task 2 完成