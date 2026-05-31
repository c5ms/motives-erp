# Tasks

- [ ] Task 1: 后端新增用户组用户管理接口
  - [ ] SubTask 1.1: 在 GroupController 中添加 `listUsers` 接口（查询组下所有用户）
  - [ ] SubTask 1.2: 在 GroupController 中添加 `listAvailableUsers` 接口（查询可添加用户）
  - [ ] SubTask 1.3: 在 GroupController 中添加 `addUser` 接口（添加用户到组）
  - [ ] SubTask 1.4: 在 GroupController 中添加 `removeUser` 接口（从组移除用户）
  - [ ] SubTask 1.5: 在 GroupService 中实现对应的方法
  - [ ] SubTask 1.6: 创建 GroupUserDto（组用户列表响应）和 AvailableUserQuery（可添加用户查询）

- [ ] Task 2: 前端扩展 GroupMgr.vue 用户管理功能
  - [ ] SubTask 2.1: 在 groupApi.ts 中添加新接口调用方法
  - [ ] SubTask 2.2: 在 GroupMgr.vue 表格添加"管理用户"操作按钮
  - [ ] SubTask 2.3: 创建用户管理窗口（显示组下用户列表）
  - [ ] SubTask 2.4: 实现添加用户功能（选择器选择用户并添加）
  - [ ] SubTask 2.5: 实现移除用户功能（点击移除按钮确认后移除）

- [ ] Task 3: 删除 UserDeptMgr 相关代码
  - [ ] SubTask 3.1: 删除前端 UserDeptMgr.vue 页面
  - [ ] SubTask 3.2: 删除前端 userDeptApi.ts
  - [ ] SubTask 3.3: 从 AppDescriptor.ts 移除 UserDeptMgr 菜单项和导入
  - [ ] SubTask 3.4: 从 SystemPages.ts 移除 UserDeptMgr 常量
  - [ ] SubTask 3.5: 从 permissions.ts 移除 UserDept 权限（可选，如其他地方使用则保留）
  - [ ] SubTask 3.6: 删除后端 UserDeptController.java
  - [ ] SubTask 3.7: 删除后端 UserDeptDto.java（如不再使用）
  - [ ] SubTask 3.8: 删除后端 UserDeptConverter.java（如不再使用）

- [ ] Task 4: 验证功能
  - [ ] SubTask 4.1: 运行后端编译测试 `./mvnw test`
  - [ ] SubTask 4.2: 运行前端类型检查 `npm run typecheck`
  - [ ] SubTask 4.3: 手动测试用户组用户管理功能

# Task Dependencies
- Task 2 依赖 Task 1 完成（需要后端接口）
- Task 3 可与 Task 1、Task 2 并行执行
- Task 4 依赖 Task 1、Task 2、Task 3 完成